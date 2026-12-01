package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.model.*
import com.example.utils.SiteJsonCodec
import com.example.utils.SmkUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.smkDataStore: DataStore<Preferences> by preferencesDataStore(name = "smk_site_store")

data class StoredSiteState(
    val publishedData: SiteData,
    val draftData: SiteData,
    val previewMode: Boolean,
    val hasUnsavedChanges: Boolean,
    val lastExportTime: String,
    val isCloudSynced: Boolean = false,
    val isCloudSeeded: Boolean = false
)

class SiteRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    context: Context
) {
    private val appContext = context.applicationContext

    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = FirebaseAuth.getInstance(),
        context = context.applicationContext
    )

    companion object {
        const val OWNER_EMAIL = "twinsistersgraphics@gmail.com"
        private const val SETTINGS_DOC_ID = "main"
        private const val MAX_JPEG_BYTES = 95_000
    }

    private object Keys {
        val PUBLISHED_JSON = stringPreferencesKey("published_json")
        val DRAFT_JSON = stringPreferencesKey("draft_json")
        val PREVIEW_MODE = booleanPreferencesKey("preview_mode")
        val HAS_UNSAVED = booleanPreferencesKey("has_unsaved")
        val LAST_EXPORT = stringPreferencesKey("last_export")
        val ADMIN_HASH = stringPreferencesKey("admin_hash")
        val LOCAL_BOOKINGS_JSON = stringPreferencesKey("local_bookings_json")
    }

    val localAdminHashFlow: Flow<String> = appContext.smkDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_HASH]?.takeIf { it.isNotBlank() } ?: SeedData.DEFAULT_ADMIN_HASH
    }

    suspend fun saveAdminHash(hash: String) {
        appContext.smkDataStore.edit { prefs ->
            prefs[Keys.ADMIN_HASH] = hash
        }
    }

    fun isOwnerEmail(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(OWNER_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    suspend fun checkIsCloudAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (isOwnerEmail()) return true
        val uid = user.uid
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    val localStateFlow: Flow<StoredSiteState> = appContext.smkDataStore.data.map { prefs ->
        val seed = SeedData.create()
        val pubJson = prefs[Keys.PUBLISHED_JSON]
        val draftJson = prefs[Keys.DRAFT_JSON]

        val published = pubJson?.let { SiteJsonCodec.decodeAndValidate(it).getOrNull() } ?: seed
        val draft = draftJson?.let { SiteJsonCodec.decodeAndValidate(it).getOrNull() } ?: published

        StoredSiteState(
            publishedData = published,
            draftData = draft,
            previewMode = prefs[Keys.PREVIEW_MODE] ?: false,
            hasUnsavedChanges = prefs[Keys.HAS_UNSAVED] ?: false,
            lastExportTime = prefs[Keys.LAST_EXPORT] ?: "Synced via Cloud Firestore"
        )
    }

    private fun <T> observeCollection(
        collectionName: String,
        uid: String,
        includeUnpublished: Boolean,
        mapper: (DocumentSnapshot) -> T?
    ): Flow<List<T>> = flow {
        val query = if (includeUnpublished) {
            db.collection(collectionName)
        } else {
            db.collection(collectionName).whereEqualTo("published", true)
        }
        query.snapshots()
            .map { snapshot -> snapshot.documents.mapNotNull(mapper) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                val activeUid = auth.currentUser?.uid.orEmpty()
                if (exceptionToLog != null && activeUid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, collectionName)
                }
                throw error
            }
            .collect { emit(it) }
    }

    fun observeCloudCatalog(uid: String, ownerMode: Boolean): Flow<StoredSiteState> {
        val productsFlow = observeCollection("products", uid, ownerMode, ::docToProduct)
        val categoriesFlow = observeCollection("categories", uid, ownerMode, ::docToCategory)
        val servicesFlow = observeCollection("services", uid, ownerMode, ::docToService)
        val slidesFlow = observeCollection("slides", uid, ownerMode, ::docToSlide)
        val reviewsFlow = observeCollection("reviews", uid, ownerMode, ::docToReview)
        val galleryFlow = observeCollection("gallery", uid, ownerMode, ::docToGallery)
        val teamFlow = observeCollection("team", uid, ownerMode, ::docToTeam)
        val settingsFlow = observeCollection("settings", uid, ownerMode) { doc ->
            val raw = doc.getString("siteJson") ?: return@observeCollection null
            doc.id to raw
        }

        val catalogFlow = combine(
            productsFlow,
            categoriesFlow,
            servicesFlow,
            slidesFlow,
            reviewsFlow
        ) { products, categories, services, slides, reviews ->
            CatalogPartA(products, categories, services, slides, reviews)
        }

        val metaFlow = combine(
            galleryFlow,
            teamFlow,
            settingsFlow,
            localStateFlow
        ) { gallery, team, settingsList, local ->
            CatalogPartB(gallery, team, settingsList, local)
        }

        return combine(catalogFlow, metaFlow) { partA, partB ->
            val seed = SeedData.create()
            val remoteSettingsDoc = partB.settingsList.firstOrNull { it.first == SETTINGS_DOC_ID }
                ?: partB.settingsList.firstOrNull()
            val decodedSettings = remoteSettingsDoc?.second?.let {
                SiteJsonCodec.decodeAndValidate(it).getOrNull()
            }
            val isSeeded = remoteSettingsDoc != null

            val resolvedSite = decodedSettings?.site ?: partB.local.publishedData.site
            val resolvedAbout = decodedSettings?.about ?: partB.local.publishedData.about
            val resolvedFaq = decodedSettings?.faq?.ifEmpty { seed.faq } ?: partB.local.publishedData.faq

            val mergedProducts = if (isSeeded || partA.products.isNotEmpty()) {
                if (isSeeded) partA.products else mergeById(seed.products, partA.products)
            } else seed.products

            val mergedCategories = if (isSeeded) {
                partA.categories.sortedBy { it.order }
            } else {
                mergeById(seed.categories, partA.categories).sortedBy { it.order }
            }

            val mergedServices = if (isSeeded) {
                partA.services.sortedBy { it.order }
            } else {
                mergeById(seed.services, partA.services).sortedBy { it.order }
            }

            val mergedSlides = if (isSeeded) partA.slides else mergeById(seed.slides, partA.slides)
            val mergedReviews = if (isSeeded) partA.reviews else mergeById(seed.reviews, partA.reviews)
            val mergedGallery = if (isSeeded) partB.gallery else mergeById(seed.gallery, partB.gallery)
            val mergedTeam = if (isSeeded) partB.team else mergeById(seed.team, partB.team)

            val cloudData = SiteData(
                version = decodedSettings?.version ?: partB.local.publishedData.version,
                site = resolvedSite,
                about = resolvedAbout,
                slides = mergedSlides,
                services = mergedServices,
                categories = mergedCategories,
                products = mergedProducts,
                reviews = mergedReviews,
                gallery = mergedGallery,
                team = mergedTeam,
                faq = resolvedFaq
            )

            partB.local.copy(
                publishedData = cloudData,
                draftData = cloudData,
                isCloudSynced = true,
                isCloudSeeded = isSeeded
            )
        }
    }

    fun observeUserBookings(userId: String): Flow<List<BookingRecord>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/bookings"
        db.collection("users").document(userId).collection("bookings")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull(::docToBooking)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
            .collect { emit(it) }
    }

    fun observeLocalBookings(): Flow<List<BookingRecord>> = appContext.smkDataStore.data.map { prefs ->
        val raw = prefs[Keys.LOCAL_BOOKINGS_JSON] ?: return@map emptyList()
        runCatching {
            val arr = org.json.JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                BookingRecord(
                    id = o.optString("id"),
                    userId = o.optString("userId"),
                    fullName = o.optString("fullName"),
                    phone = o.optString("phone"),
                    carModel = o.optString("carModel"),
                    carYear = o.optString("carYear"),
                    plate = o.optString("plate"),
                    service = o.optString("service"),
                    preferredDate = o.optString("preferredDate"),
                    timeSlot = o.optString("timeSlot"),
                    notes = o.optString("notes")
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveLocalBooking(booking: BookingRecord): Result<Unit> = runCatching {
        val current = observeLocalBookings().first()
        val withId = if (booking.id.isBlank()) booking.copy(id = SmkUtils.newId("book")) else booking
        val updated = (listOf(withId) + current).take(20)
        val arr = org.json.JSONArray().apply {
            updated.forEach { b ->
                put(org.json.JSONObject().apply {
                    put("id", b.id)
                    put("userId", b.userId)
                    put("fullName", b.fullName)
                    put("phone", b.phone)
                    put("carModel", b.carModel)
                    put("carYear", b.carYear)
                    put("plate", b.plate)
                    put("service", b.service)
                    put("preferredDate", b.preferredDate)
                    put("timeSlot", b.timeSlot)
                    put("notes", b.notes)
                })
            }
        }
        appContext.smkDataStore.edit { prefs ->
            prefs[Keys.LOCAL_BOOKINGS_JSON] = arr.toString()
        }
        Unit
    }

    suspend fun saveUserBooking(booking: BookingRecord): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in with Google before saving a booking."))
        val docId = booking.id.ifBlank { SmkUtils.newId("book") }
        val docRef = db.collection("users").document(uid).collection("bookings").document(docId)
        return try {
            val payload = mapOf(
                "userId" to uid,
                "fullName" to booking.fullName.trim().take(120),
                "phone" to booking.phone.trim().take(24),
                "carModel" to booking.carModel.trim().take(100),
                "carYear" to booking.carYear.trim().take(10),
                "plate" to booking.plate.trim().take(24).takeIf { it.isNotEmpty() },
                "service" to booking.service.trim().take(140),
                "preferredDate" to booking.preferredDate.trim().take(40),
                "timeSlot" to booking.timeSlot.trim().take(60),
                "notes" to booking.notes.trim().take(500).takeIf { it.isNotEmpty() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultCatalogToCloudIfNeeded(force: Boolean = false): Result<Boolean> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Google Sign-In required"))
        if (!checkIsCloudAdmin()) {
            return Result.failure(SecurityException("Only authorized workshop admins can seed cloud data"))
        }
        return try {
            val settingsRef = db.collection("settings").document(SETTINGS_DOC_ID)
            val existingSettings = settingsRef.get().await()
            if (existingSettings.exists() && !force) {
                return Result.success(false)
            }
            val seed = SeedData.create()
            val batch = db.batch()

            seed.categories.forEach { cat ->
                val ref = db.collection("categories").document(cat.id)
                batch.set(ref, categoryCreateMap(cat, uid))
            }
            seed.products.forEach { prod ->
                val ref = db.collection("products").document(prod.id)
                batch.set(ref, productCreateMap(prod, uid))
            }
            seed.services.forEach { srv ->
                val ref = db.collection("services").document(srv.id)
                batch.set(ref, serviceCreateMap(srv, uid))
            }
            seed.slides.forEach { slide ->
                val ref = db.collection("slides").document(slide.id)
                batch.set(ref, slideCreateMap(slide, uid))
            }
            seed.reviews.forEach { rev ->
                val ref = db.collection("reviews").document(rev.id)
                batch.set(ref, reviewCreateMap(rev, uid))
            }
            seed.gallery.forEach { gal ->
                val ref = db.collection("gallery").document(gal.id)
                batch.set(ref, galleryCreateMap(gal, uid))
            }
            seed.team.forEach { member ->
                val ref = db.collection("team").document(member.id)
                batch.set(ref, teamCreateMap(member, uid))
            }
            val settingsSiteOnly = seed.copy(
                site = seed.site.copy(adminHash = ""),
                products = emptyList(),
                categories = emptyList(),
                services = emptyList(),
                slides = emptyList(),
                reviews = emptyList(),
                gallery = emptyList(),
                team = emptyList()
            )
            batch.set(
                settingsRef,
                mapOf(
                    "siteJson" to SiteJsonCodec.encode(settingsSiteOnly),
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "settings/$SETTINGS_DOC_ID")
            Result.failure(e)
        }
    }

    // --- Cloud Mutations (Admin Studio -> Firestore) ---

    suspend fun upsertCloudProduct(product: PartProduct): Result<Unit> =
        upsertDocument(
            collection = "products",
            id = product.id.ifBlank { SmkUtils.newId("prod") },
            createMap = { uid -> productCreateMap(product, uid) },
            updateMap = { productUpdateMap(product) }
        )

    suspend fun deleteCloudProduct(id: String): Result<Unit> =
        deleteDocument("products", id)

    suspend fun upsertCloudCategory(category: PartCategory): Result<Unit> =
        upsertDocument(
            collection = "categories",
            id = category.id.ifBlank { SmkUtils.newId("cat") },
            createMap = { uid -> categoryCreateMap(category, uid) },
            updateMap = { categoryUpdateMap(category) }
        )

    suspend fun deleteCloudCategory(id: String): Result<Unit> =
        deleteDocument("categories", id)

    suspend fun upsertCloudService(service: ServiceItem): Result<Unit> =
        upsertDocument(
            collection = "services",
            id = service.id.ifBlank { SmkUtils.newId("srv") },
            createMap = { uid -> serviceCreateMap(service, uid) },
            updateMap = { serviceUpdateMap(service) }
        )

    suspend fun deleteCloudService(id: String): Result<Unit> =
        deleteDocument("services", id)

    suspend fun upsertCloudSlide(slide: HeroSlide): Result<Unit> =
        upsertDocument(
            collection = "slides",
            id = slide.id.ifBlank { SmkUtils.newId("slide") },
            createMap = { uid -> slideCreateMap(slide, uid) },
            updateMap = { slideUpdateMap(slide) }
        )

    suspend fun deleteCloudSlide(id: String): Result<Unit> =
        deleteDocument("slides", id)

    suspend fun upsertCloudReview(review: ReviewItem): Result<Unit> =
        upsertDocument(
            collection = "reviews",
            id = review.id.ifBlank { SmkUtils.newId("rev") },
            createMap = { uid -> reviewCreateMap(review, uid) },
            updateMap = { reviewUpdateMap(review) }
        )

    suspend fun deleteCloudReview(id: String): Result<Unit> =
        deleteDocument("reviews", id)

    suspend fun upsertCloudGallery(item: GalleryItem): Result<Unit> =
        upsertDocument(
            collection = "gallery",
            id = item.id.ifBlank { SmkUtils.newId("gal") },
            createMap = { uid -> galleryCreateMap(item, uid) },
            updateMap = { galleryUpdateMap(item) }
        )

    suspend fun deleteCloudGallery(id: String): Result<Unit> =
        deleteDocument("gallery", id)

    suspend fun upsertCloudTeam(member: TeamMember): Result<Unit> =
        upsertDocument(
            collection = "team",
            id = member.id.ifBlank { SmkUtils.newId("team") },
            createMap = { uid -> teamCreateMap(member, uid) },
            updateMap = { teamUpdateMap(member) }
        )

    suspend fun deleteCloudTeam(id: String): Result<Unit> =
        deleteDocument("team", id)

    suspend fun saveCloudSettings(siteData: SiteData): Result<Unit> {
        val compact = siteData.copy(
            site = siteData.site.copy(adminHash = ""),
            products = emptyList(),
            categories = emptyList(),
            services = emptyList(),
            slides = emptyList(),
            reviews = emptyList(),
            gallery = emptyList(),
            team = emptyList()
        )
        val json = SiteJsonCodec.encode(compact)
        return upsertDocument(
            collection = "settings",
            id = SETTINGS_DOC_ID,
            createMap = { uid ->
                mapOf(
                    "siteJson" to json,
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            },
            updateMap = {
                mapOf(
                    "siteJson" to json,
                    "published" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
        )
    }

    private suspend fun upsertDocument(
        collection: String,
        id: String,
        createMap: (String) -> Map<String, Any>,
        updateMap: () -> Map<String, Any>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Google Sign-In required"))
        val docRef = db.collection(collection).document(id)
        var op = OperationType.WRITE
        return try {
            val existing = docRef.get().await()
            if (existing.exists()) {
                op = OperationType.UPDATE
                docRef.update(updateMap()).await()
            } else {
                op = OperationType.CREATE
                docRef.set(createMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, docRef.path)
            Result.failure(e)
        }
    }

    private suspend fun deleteDocument(collection: String, id: String): Result<Unit> {
        auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Google Sign-In required"))
        val docRef = db.collection(collection).document(id)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Local DataStore Caching & JSON Export/Import ---

    suspend fun saveDraft(draft: SiteData) {
        val json = SiteJsonCodec.encode(draft)
        appContext.smkDataStore.edit { prefs ->
            prefs[Keys.DRAFT_JSON] = json
            prefs[Keys.HAS_UNSAVED] = true
        }
    }

    suspend fun setPreviewMode(enabled: Boolean) {
        appContext.smkDataStore.edit { prefs ->
            prefs[Keys.PREVIEW_MODE] = enabled
        }
    }

    suspend fun exportAndPublishDraft(draft: SiteData): String {
        val next = draft.copy(version = draft.version + 1)
        val json = SiteJsonCodec.encode(next)
        val timestamp = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
        appContext.smkDataStore.edit { prefs ->
            prefs[Keys.PUBLISHED_JSON] = json
            prefs[Keys.DRAFT_JSON] = json
            prefs[Keys.HAS_UNSAVED] = false
            prefs[Keys.LAST_EXPORT] = timestamp
        }
        return json
    }

    suspend fun importJson(jsonText: String): Result<SiteData> {
        val parsed = SiteJsonCodec.decodeAndValidate(jsonText)
        parsed.onSuccess { imported ->
            val encoded = SiteJsonCodec.encode(imported)
            appContext.smkDataStore.edit { prefs ->
                prefs[Keys.PUBLISHED_JSON] = encoded
                prefs[Keys.DRAFT_JSON] = encoded
                prefs[Keys.HAS_UNSAVED] = false
            }
        }
        return parsed
    }

    suspend fun resetToSeed(): SiteData {
        val seed = SeedData.create()
        val encoded = SiteJsonCodec.encode(seed)
        appContext.smkDataStore.edit { prefs ->
            prefs[Keys.PUBLISHED_JSON] = encoded
            prefs[Keys.DRAFT_JSON] = encoded
            prefs[Keys.HAS_UNSAVED] = false
            prefs[Keys.LAST_EXPORT] = "Reset to default data"
        }
        return seed
    }

    suspend fun getCurrentDraftSizeKb(): Int {
        val current = localStateFlow.first()
        return SiteJsonCodec.encode(current.draftData).toByteArray(Charsets.UTF_8).size / 1024
    }

    /**
     * Imports a photo picked via Android Photo Picker (PickVisualMedia),
     * resizes down to max 540px and compresses JPEG bytes <= 95 KB so Base64
     * fits safely inside Cloud Firestore documents and syncs across all devices.
     */
    suspend fun processPickedImage(uri: Uri, maxDim: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = appContext.contentResolver
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Unable to read selected image")
            require(rawBytes.size <= 10 * 1024 * 1024) {
                "Image exceeds 10 MB limit (${rawBytes.size / (1024 * 1024)} MB)"
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            val origW = bounds.outWidth
            val origH = bounds.outHeight
            require(origW > 0 && origH > 0) { "Unsupported image format" }

            val cappedDim = minOf(maxDim, 540)
            var sampleSize = 1
            while (origW / sampleSize > cappedDim * 2 || origH / sampleSize > cappedDim * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: error("Failed to decode image")

            var currentBitmap = scaleBitmapToMax(decoded, cappedDim)
            if (currentBitmap != decoded) decoded.recycle()

            var encodedBytes = ByteArray(0)
            var quality = 76
            var step = 0
            while (step < 5) {
                val out = ByteArrayOutputStream()
                currentBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encodedBytes = out.toByteArray()
                if (encodedBytes.size <= MAX_JPEG_BYTES) break
                quality = (quality - 14).coerceAtLeast(35)
                if (quality == 35 && encodedBytes.size > MAX_JPEG_BYTES) {
                    val smaller = scaleBitmapToMax(currentBitmap, (maxOf(currentBitmap.width, currentBitmap.height) * 0.75f).toInt())
                    if (smaller != currentBitmap) {
                        currentBitmap.recycle()
                        currentBitmap = smaller
                    }
                }
                step++
            }
            currentBitmap.recycle()
            require(encodedBytes.size <= MAX_JPEG_BYTES * 2) {
                "Image is too large for cloud sync. Please pick a smaller image."
            }

            val base64 = Base64.encodeToString(encodedBytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$base64"
        }
    }

    private fun scaleBitmapToMax(source: Bitmap, maxDim: Int): Bitmap {
        val scale = minOf(1f, maxDim.toFloat() / maxOf(source.width, source.height).coerceAtLeast(1))
        if (scale >= 1f) return source
        val targetW = (source.width * scale).toInt().coerceAtLeast(1)
        val targetH = (source.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }

    // --- Payload Builders Matching firestore.rules 1:1 ---

    private fun productCreateMap(p: PartProduct, uid: String): Map<String, Any> =
        mapOf(
            "name" to p.name.trim().take(160),
            "categoryId" to p.categoryId.trim().take(128),
            "price" to p.price,
            "comparePrice" to p.comparePrice,
            "stock" to p.stock,
            "models" to p.models.take(20),
            "partNumber" to p.partNumber.trim().take(80),
            "summary" to p.summary.trim().take(400),
            "description" to p.description.trim().take(4000),
            "images" to p.images.filter { it.length <= 245_000 }.take(4),
            "featured" to p.featured,
            "published" to p.published,
            "created" to (if (p.created > 0L) p.created else System.currentTimeMillis()),
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>

    private fun productUpdateMap(p: PartProduct): Map<String, Any> =
        mapOf(
            "name" to p.name.trim().take(160),
            "categoryId" to p.categoryId.trim().take(128),
            "price" to (p.price ?: FieldValue.delete()),
            "comparePrice" to (p.comparePrice ?: FieldValue.delete()),
            "stock" to p.stock,
            "models" to p.models.take(20),
            "partNumber" to p.partNumber.trim().take(80),
            "summary" to p.summary.trim().take(400),
            "description" to p.description.trim().take(4000),
            "images" to p.images.filter { it.length <= 245_000 }.take(4),
            "featured" to p.featured,
            "published" to p.published,
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun categoryCreateMap(c: PartCategory, uid: String): Map<String, Any> =
        mapOf(
            "slug" to c.slug.ifBlank { SmkUtils.slugify(c.name) }.take(128),
            "name" to c.name.trim().take(100),
            "order" to c.order,
            "published" to c.published,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun categoryUpdateMap(c: PartCategory): Map<String, Any> =
        mapOf(
            "slug" to c.slug.ifBlank { SmkUtils.slugify(c.name) }.take(128),
            "name" to c.name.trim().take(100),
            "order" to c.order,
            "published" to c.published,
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun serviceCreateMap(s: ServiceItem, uid: String): Map<String, Any> =
        mapOf(
            "slug" to s.slug.ifBlank { SmkUtils.slugify(s.title) }.take(128),
            "category" to s.category.trim().take(80),
            "title" to s.title.trim().take(140),
            "summary" to s.summary.trim().take(600),
            "included" to s.included.take(10),
            "image" to s.image.take(245_000),
            "published" to s.published,
            "order" to s.order,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun serviceUpdateMap(s: ServiceItem): Map<String, Any> =
        mapOf(
            "slug" to s.slug.ifBlank { SmkUtils.slugify(s.title) }.take(128),
            "category" to s.category.trim().take(80),
            "title" to s.title.trim().take(140),
            "summary" to s.summary.trim().take(600),
            "included" to s.included.take(10),
            "image" to s.image.take(245_000),
            "published" to s.published,
            "order" to s.order,
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun slideCreateMap(s: HeroSlide, uid: String): Map<String, Any> =
        mapOf(
            "image" to s.image.take(245_000),
            "headline" to s.headline.trim().take(200),
            "text" to s.text.trim().take(400),
            "btn1Label" to s.btn1Label.trim().take(80),
            "btn1Link" to s.btn1Link.trim().take(120),
            "btn2Label" to s.btn2Label.trim().take(80),
            "btn2Link" to s.btn2Link.trim().take(120),
            "align" to s.align.trim().take(20),
            "overlay" to s.overlay.coerceIn(0, 90),
            "published" to s.published,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun slideUpdateMap(s: HeroSlide): Map<String, Any> =
        mapOf(
            "image" to s.image.take(245_000),
            "headline" to s.headline.trim().take(200),
            "text" to s.text.trim().take(400),
            "btn1Label" to s.btn1Label.trim().take(80),
            "btn1Link" to s.btn1Link.trim().take(120),
            "btn2Label" to s.btn2Label.trim().take(80),
            "btn2Link" to s.btn2Link.trim().take(120),
            "align" to s.align.trim().take(20),
            "overlay" to s.overlay.coerceIn(0, 90),
            "published" to s.published,
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun reviewCreateMap(r: ReviewItem, uid: String): Map<String, Any> =
        mapOf(
            "name" to r.name.trim().take(100),
            "car" to r.car.trim().take(100),
            "service" to r.service.trim().take(100),
            "rating" to r.rating.coerceIn(1, 5),
            "text" to r.text.trim().take(1200),
            "date" to r.date.trim().take(40),
            "photo" to r.photo.take(245_000),
            "published" to r.published,
            "sampleItem" to r.isSample,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun reviewUpdateMap(r: ReviewItem): Map<String, Any> =
        mapOf(
            "name" to r.name.trim().take(100),
            "car" to r.car.trim().take(100),
            "service" to r.service.trim().take(100),
            "rating" to r.rating.coerceIn(1, 5),
            "text" to r.text.trim().take(1200),
            "date" to r.date.trim().take(40),
            "photo" to r.photo.take(245_000),
            "published" to r.published,
            "sampleItem" to r.isSample,
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun galleryCreateMap(g: GalleryItem, uid: String): Map<String, Any> =
        mapOf(
            "image" to g.image.take(245_000),
            "caption" to g.caption.trim().take(240),
            "category" to g.category.trim().take(60),
            "published" to g.published,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun galleryUpdateMap(g: GalleryItem): Map<String, Any> =
        mapOf(
            "image" to g.image.take(245_000),
            "caption" to g.caption.trim().take(240),
            "category" to g.category.trim().take(60),
            "published" to g.published,
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun teamCreateMap(t: TeamMember, uid: String): Map<String, Any> =
        mapOf(
            "name" to t.name.trim().take(100),
            "role" to t.role.trim().take(120),
            "photo" to t.photo.take(245_000),
            "link" to t.link.take(240),
            "sampleItem" to t.isSample,
            "published" to t.published,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun teamUpdateMap(t: TeamMember): Map<String, Any> =
        mapOf(
            "name" to t.name.trim().take(100),
            "role" to t.role.trim().take(120),
            "photo" to t.photo.take(245_000),
            "link" to t.link.take(240),
            "sampleItem" to t.isSample,
            "published" to t.published,
            "updatedAt" to FieldValue.serverTimestamp()
        )

    // --- Safe DocumentSnapshot Mappers (Zero Long->Int Cast Crashes) ---

    private fun docToProduct(doc: DocumentSnapshot): PartProduct? {
        val name = doc.getString("name") ?: return null
        return PartProduct(
            id = doc.id,
            name = name,
            categoryId = doc.getString("categoryId").orEmpty(),
            price = doc.getLong("price")?.toInt(),
            comparePrice = doc.getLong("comparePrice")?.toInt(),
            stock = doc.getBoolean("stock") ?: true,
            models = (doc.get("models") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            partNumber = doc.getString("partNumber").orEmpty(),
            summary = doc.getString("summary").orEmpty(),
            description = doc.getString("description").orEmpty(),
            images = (doc.get("images") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            featured = doc.getBoolean("featured") ?: false,
            published = doc.getBoolean("published") ?: true,
            created = doc.getLong("created") ?: 0L,
            createdBy = doc.getString("createdBy").orEmpty()
        )
    }

    private fun docToCategory(doc: DocumentSnapshot): PartCategory? {
        val name = doc.getString("name") ?: return null
        return PartCategory(
            id = doc.id,
            slug = doc.getString("slug").orEmpty().ifBlank { SmkUtils.slugify(name) },
            name = name,
            order = (doc.getLong("order") ?: 0L).toInt(),
            published = doc.getBoolean("published") ?: true,
            createdBy = doc.getString("createdBy").orEmpty()
        )
    }

    private fun docToService(doc: DocumentSnapshot): ServiceItem? {
        val title = doc.getString("title") ?: return null
        return ServiceItem(
            id = doc.id,
            slug = doc.getString("slug").orEmpty().ifBlank { SmkUtils.slugify(title) },
            category = doc.getString("category").orEmpty(),
            title = title,
            summary = doc.getString("summary").orEmpty(),
            included = (doc.get("included") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            image = doc.getString("image").orEmpty().ifBlank { "slot://hero_service" },
            published = doc.getBoolean("published") ?: true,
            order = (doc.getLong("order") ?: 0L).toInt(),
            createdBy = doc.getString("createdBy").orEmpty()
        )
    }

    private fun docToSlide(doc: DocumentSnapshot): HeroSlide? {
        val headline = doc.getString("headline") ?: return null
        return HeroSlide(
            id = doc.id,
            image = doc.getString("image").orEmpty().ifBlank { "slot://hero_service" },
            headline = headline,
            text = doc.getString("text").orEmpty(),
            btn1Label = doc.getString("btn1Label").orEmpty(),
            btn1Link = doc.getString("btn1Link").orEmpty().ifBlank { "contact" },
            btn2Label = doc.getString("btn2Label").orEmpty(),
            btn2Link = doc.getString("btn2Link").orEmpty(),
            align = doc.getString("align").orEmpty().ifBlank { "start" },
            overlay = (doc.getLong("overlay") ?: 65L).toInt().coerceIn(0, 90),
            published = doc.getBoolean("published") ?: true,
            createdBy = doc.getString("createdBy").orEmpty()
        )
    }

    private fun docToReview(doc: DocumentSnapshot): ReviewItem? {
        val name = doc.getString("name") ?: return null
        return ReviewItem(
            id = doc.id,
            name = name,
            car = doc.getString("car").orEmpty(),
            service = doc.getString("service").orEmpty(),
            rating = (doc.getLong("rating") ?: 5L).toInt().coerceIn(1, 5),
            text = doc.getString("text").orEmpty(),
            date = doc.getString("date").orEmpty(),
            photo = doc.getString("photo").orEmpty(),
            published = doc.getBoolean("published") ?: true,
            isSample = doc.getBoolean("sampleItem") ?: doc.getBoolean("isSample") ?: false,
            createdBy = doc.getString("createdBy").orEmpty()
        )
    }

    private fun docToGallery(doc: DocumentSnapshot): GalleryItem? {
        val caption = doc.getString("caption") ?: return null
        return GalleryItem(
            id = doc.id,
            image = doc.getString("image").orEmpty().ifBlank { "slot://workshop_bay" },
            caption = caption,
            category = doc.getString("category").orEmpty().ifBlank { "Workshop" },
            published = doc.getBoolean("published") ?: true,
            createdBy = doc.getString("createdBy").orEmpty()
        )
    }

    private fun docToTeam(doc: DocumentSnapshot): TeamMember? {
        val name = doc.getString("name") ?: return null
        return TeamMember(
            id = doc.id,
            name = name,
            role = doc.getString("role").orEmpty(),
            photo = doc.getString("photo").orEmpty().ifBlank { "slot://hero_engine" },
            link = doc.getString("link").orEmpty(),
            isSample = doc.getBoolean("sampleItem") ?: doc.getBoolean("isSample") ?: false,
            published = doc.getBoolean("published") ?: true,
            createdBy = doc.getString("createdBy").orEmpty()
        )
    }

    private fun docToBooking(doc: DocumentSnapshot): BookingRecord? {
        val fullName = doc.getString("fullName") ?: return null
        return BookingRecord(
            id = doc.id,
            userId = doc.getString("userId").orEmpty(),
            fullName = fullName,
            phone = doc.getString("phone").orEmpty(),
            carModel = doc.getString("carModel").orEmpty(),
            carYear = doc.getString("carYear").orEmpty(),
            plate = doc.getString("plate").orEmpty(),
            service = doc.getString("service").orEmpty(),
            preferredDate = doc.getString("preferredDate").orEmpty(),
            timeSlot = doc.getString("timeSlot").orEmpty(),
            notes = doc.getString("notes").orEmpty()
        )
    }

    private inline fun <T> mergeById(seedList: List<T>, remoteList: List<T>): List<T> {
        if (remoteList.isEmpty()) return seedList
        val idOf: (T) -> String = { item ->
            when (item) {
                is PartProduct -> item.id
                is PartCategory -> item.id
                is ServiceItem -> item.id
                is HeroSlide -> item.id
                is ReviewItem -> item.id
                is GalleryItem -> item.id
                is TeamMember -> item.id
                else -> ""
            }
        }
        val remoteIds = remoteList.map(idOf).toSet()
        return remoteList + seedList.filter { idOf(it) !in remoteIds }
    }

    private data class CatalogPartA(
        val products: List<PartProduct>,
        val categories: List<PartCategory>,
        val services: List<ServiceItem>,
        val slides: List<HeroSlide>,
        val reviews: List<ReviewItem>
    )

    private data class CatalogPartB(
        val gallery: List<GalleryItem>,
        val team: List<TeamMember>,
        val settingsList: List<Pair<String, String>>,
        val local: StoredSiteState
    )
}
