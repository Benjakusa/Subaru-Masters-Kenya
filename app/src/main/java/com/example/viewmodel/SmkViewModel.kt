package com.example.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SeedData
import com.example.data.SiteRepository
import com.example.data.StoredSiteState
import com.example.model.*
import com.example.utils.SiteJsonCodec
import com.example.utils.SmkUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface CloudStreamState<out T> {
    data object Loading : CloudStreamState<Nothing>
    data class Success<T>(val data: T) : CloudStreamState<T>
    data class Error(val message: String) : CloudStreamState<Nothing>
}

data class SmkUiState(
    val currentPage: AppPage = AppPage.HOME,
    val pageHistory: List<AppPage> = emptyList(),
    val preselectedServiceTitle: String? = null,
    val selectedProductId: String? = null,
    val lightboxImage: String? = null,
    val lightboxCaption: String = "",
    val showImageCredits: Boolean = false,
    val partsFilter: PartsFilterState = PartsFilterState(),
    val toastMessage: String? = null,
    // Auth & Admin session state
    val userEmail: String = "",
    val isCloudAdmin: Boolean = false,
    val isAdminAuthenticated: Boolean = false,
    val isCloudSyncing: Boolean = false,
    val cloudError: String? = null,
    val adminSection: AdminSection = AdminSection.DASHBOARD,
    val failedAttempts: Int = 0,
    val lockSecondsRemaining: Int = 0,
    val lastExportedJson: String? = null,
    val dataSizeKb: Int = 0
)

class SmkViewModel(
    private val repository: SiteRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val isVerifiedOwner: Boolean,
    initialPage: AppPage = AppPage.HOME,
    initialAdminUnlocked: Boolean = false
) : ViewModel() {

    private companion object {
        const val TAG = "SmkViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private val adminHashState: StateFlow<String> = repository.localAdminHashFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, SeedData.DEFAULT_ADMIN_HASH)

    private val _uiState = MutableStateFlow(
        SmkUiState(
            currentPage = initialPage,
            userEmail = currentUserEmail,
            isCloudAdmin = isVerifiedOwner,
            isAdminAuthenticated = initialAdminUnlocked
        )
    )
    val uiState: StateFlow<SmkUiState> = _uiState.asStateFlow()

    val cloudCatalogState: StateFlow<CloudStreamState<StoredSiteState>> =
        repository.observeCloudCatalog(currentUserId, isVerifiedOwner)
            .map<StoredSiteState, CloudStreamState<StoredSiteState>> { CloudStreamState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing Firestore catalog", rootError)
                emit(CloudStreamState.Error(rootError.localizedMessage ?: "Failed to sync catalog"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudStreamState.Loading
            )

    val storedState: StateFlow<StoredSiteState> = cloudCatalogState
        .map { stream ->
            when (stream) {
                is CloudStreamState.Success -> stream.data
                else -> StoredSiteState(
                    publishedData = SeedData.create(),
                    draftData = SeedData.create(),
                    previewMode = false,
                    hasUnsavedChanges = false,
                    lastExportTime = "Syncing with Cloud Firestore..."
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StoredSiteState(
                publishedData = SeedData.create(),
                draftData = SeedData.create(),
                previewMode = false,
                hasUnsavedChanges = false,
                lastExportTime = "Connecting..."
            )
        )

    val userBookingsState: StateFlow<CloudStreamState<List<BookingRecord>>> =
        (if (currentUserId.isBlank()) {
            repository.observeLocalBookings()
        } else {
            repository.observeUserBookings(currentUserId)
        })
            .map<List<BookingRecord>, CloudStreamState<List<BookingRecord>>> { CloudStreamState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing bookings", rootError)
                emit(CloudStreamState.Error(rootError.localizedMessage ?: "Failed to load bookings"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudStreamState.Loading
            )

    val activeSiteData: StateFlow<SiteData> = combine(storedState, _uiState) { stored, ui ->
        if (stored.previewMode || ui.currentPage == AppPage.ADMIN) stored.draftData else stored.publishedData
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SeedData.create())

    init {
        if (currentUserId.isNotBlank()) {
            viewModelScope.launch {
                val isAdmin = repository.checkIsCloudAdmin()
                _uiState.update { it.copy(isCloudAdmin = isAdmin) }
                if (isAdmin) {
                    repository.seedDefaultCatalogToCloudIfNeeded(force = false)
                }
            }
        }

        viewModelScope.launch {
            cloudCatalogState.collect { stream ->
                when (stream) {
                    is CloudStreamState.Error -> {
                        _uiState.update { it.copy(cloudError = stream.message) }
                    }
                    is CloudStreamState.Success -> {
                        val kb = SiteJsonCodec.encode(stream.data.draftData).toByteArray(Charsets.UTF_8).size / 1024
                        _uiState.update { it.copy(cloudError = null, dataSizeKb = kb) }
                    }
                    CloudStreamState.Loading -> Unit
                }
            }
        }
    }

    fun navigateTo(page: AppPage, resetProductModal: Boolean = true) {
        _uiState.update { state ->
            if (state.currentPage == page) {
                state.copy(
                    selectedProductId = if (resetProductModal) null else state.selectedProductId
                )
            } else {
                state.copy(
                    pageHistory = (state.pageHistory + state.currentPage).takeLast(12),
                    currentPage = page,
                    selectedProductId = if (resetProductModal) null else state.selectedProductId
                )
            }
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value
        if (current.lightboxImage != null) {
            closeLightbox()
            return true
        }
        if (current.selectedProductId != null) {
            closeProductDetail()
            return true
        }
        if (current.showImageCredits) {
            toggleImageCredits(false)
            return true
        }
        if (current.pageHistory.isNotEmpty()) {
            val prev = current.pageHistory.last()
            _uiState.update {
                it.copy(
                    currentPage = prev,
                    pageHistory = it.pageHistory.dropLast(1)
                )
            }
            return true
        }
        if (current.currentPage != AppPage.HOME) {
            _uiState.update { it.copy(currentPage = AppPage.HOME) }
            return true
        }
        return false
    }

    fun navigateByLink(link: String) {
        when (link.lowercase().trim()) {
            "home" -> navigateTo(AppPage.HOME)
            "about" -> navigateTo(AppPage.ABOUT)
            "services" -> navigateTo(AppPage.SERVICES)
            "parts" -> navigateTo(AppPage.PARTS)
            "reviews" -> navigateTo(AppPage.REVIEWS)
            "contact" -> navigateTo(AppPage.CONTACT)
            "admin" -> navigateTo(AppPage.ADMIN)
        }
    }

    fun bookService(serviceTitle: String) {
        _uiState.update {
            it.copy(
                pageHistory = (it.pageHistory + it.currentPage).takeLast(12),
                currentPage = AppPage.CONTACT,
                preselectedServiceTitle = serviceTitle
            )
        }
    }

    fun clearPreselectedService() {
        _uiState.update { it.copy(preselectedServiceTitle = null) }
    }

    fun openProductDetail(productId: String) {
        _uiState.update {
            it.copy(
                currentPage = AppPage.PARTS,
                selectedProductId = productId
            )
        }
    }

    fun closeProductDetail() {
        _uiState.update { it.copy(selectedProductId = null) }
    }

    fun openLightbox(image: String, caption: String = "") {
        _uiState.update { it.copy(lightboxImage = image, lightboxCaption = caption) }
    }

    fun closeLightbox() {
        _uiState.update { it.copy(lightboxImage = null, lightboxCaption = "") }
    }

    fun toggleImageCredits(show: Boolean) {
        _uiState.update { it.copy(showImageCredits = show) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
        viewModelScope.launch {
            delay(3000)
            _uiState.update { state ->
                if (state.toastMessage == message) state.copy(toastMessage = null) else state
            }
        }
    }

    // --- Customer Booking Persistence ---
    fun submitBookingRecord(booking: BookingRecord) {
        viewModelScope.launch {
            if (currentUserId.isNotBlank()) {
                repository.saveUserBooking(booking)
                    .onSuccess { showToast("Booking saved to your account history") }
                    .onFailure {
                        repository.saveLocalBooking(booking)
                        showToast("Booking ready for WhatsApp")
                    }
            } else {
                repository.saveLocalBooking(booking)
                showToast("Booking saved & ready for WhatsApp")
            }
        }
    }

    // --- Parts Shop Filtering ---
    fun updatePartsSearch(query: String) {
        _uiState.update { it.copy(partsFilter = it.partsFilter.copy(query = query, page = 1)) }
    }

    fun selectPartsCategory(categoryId: String?) {
        _uiState.update { it.copy(partsFilter = it.partsFilter.copy(categoryId = categoryId, page = 1)) }
    }

    fun togglePartsModel(model: String) {
        _uiState.update { state ->
            val current = state.partsFilter.selectedModels
            val updated = if (model in current) current - model else current + model
            state.copy(partsFilter = state.partsFilter.copy(selectedModels = updated, page = 1))
        }
    }

    fun updatePartsMaxPrice(maxPrice: Int) {
        _uiState.update { it.copy(partsFilter = it.partsFilter.copy(maxPriceKes = maxPrice, page = 1)) }
    }

    fun toggleInStockOnly(only: Boolean) {
        _uiState.update { it.copy(partsFilter = it.partsFilter.copy(inStockOnly = only, page = 1)) }
    }

    fun updatePartsSort(sort: PartsSortOrder) {
        _uiState.update { it.copy(partsFilter = it.partsFilter.copy(sortOrder = sort, page = 1)) }
    }

    fun setPartsPage(page: Int) {
        _uiState.update { it.copy(partsFilter = it.partsFilter.copy(page = page.coerceAtLeast(1))) }
    }

    fun clearPartsFilters() {
        _uiState.update { it.copy(partsFilter = PartsFilterState()) }
    }

    // --- Admin Auth & Lockout ---
    fun attemptAdminLogin(password: String) {
        val ui = _uiState.value
        if (ui.lockSecondsRemaining > 0) return

        val currentHash = adminHashState.value.ifBlank { SeedData.DEFAULT_ADMIN_HASH }
        val enteredHash = SmkUtils.sha256(password)
        if (enteredHash == currentHash) {
            _uiState.update {
                it.copy(
                    isAdminAuthenticated = true,
                    failedAttempts = 0,
                    lockSecondsRemaining = 0
                )
            }
            showToast(
                if (ui.isCloudAdmin) "Admin unlocked (Cloud Sync Active)"
                else "Admin unlocked — connect owner Google account to sync live"
            )
        } else {
            val attempts = ui.failedAttempts + 1
            if (attempts >= 5) {
                _uiState.update { it.copy(failedAttempts = 0, lockSecondsRemaining = 60) }
                startLockoutCountdown()
            } else {
                _uiState.update { it.copy(failedAttempts = attempts) }
                showToast("Incorrect password (${5 - attempts} attempts left)")
            }
        }
    }

    private fun startLockoutCountdown() {
        viewModelScope.launch {
            while (_uiState.value.lockSecondsRemaining > 0) {
                delay(1000)
                _uiState.update {
                    it.copy(lockSecondsRemaining = (it.lockSecondsRemaining - 1).coerceAtLeast(0))
                }
            }
        }
    }

    fun logoutAdmin() {
        _uiState.update { it.copy(isAdminAuthenticated = false, adminSection = AdminSection.DASHBOARD) }
    }

    fun selectAdminSection(section: AdminSection) {
        _uiState.update { it.copy(adminSection = section) }
    }

    fun setPreviewMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setPreviewMode(enabled)
            showToast(if (enabled) "Preview mode ON" else "Preview mode OFF (showing live catalog)")
        }
    }

    fun syncDefaultCatalogToCloud(force: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCloudSyncing = true) }
            repository.seedDefaultCatalogToCloudIfNeeded(force = force)
                .onSuccess { seeded ->
                    showToast(if (seeded) "Catalog synced permanently to Cloud Firestore" else "Cloud catalog is already up to date")
                }
                .onFailure { err ->
                    showToast(err.localizedMessage ?: "Only verified workshop owner can seed cloud catalog")
                }
            _uiState.update { it.copy(isCloudSyncing = false) }
        }
    }

    // --- Admin Mutations (Cloud Firestore + Local Cache) ---
    private fun mutateLocalDraft(transform: (SiteData) -> SiteData) {
        viewModelScope.launch {
            val updated = transform(storedState.value.draftData)
            repository.saveDraft(updated)
        }
    }

    private fun runCloudMutation(
        successMessage: String,
        localFallback: (SiteData) -> SiteData,
        cloudAction: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            if (_uiState.value.isCloudAdmin) {
                _uiState.update { it.copy(isCloudSyncing = true) }
                cloudAction()
                    .onSuccess { showToast(successMessage) }
                    .onFailure { err ->
                        showToast("Cloud save failed: ${err.localizedMessage ?: "Permission denied"}")
                    }
                _uiState.update { it.copy(isCloudSyncing = false) }
            } else {
                mutateLocalDraft(localFallback)
                showToast("Saved locally only. Sign in with ${SiteRepository.OWNER_EMAIL} to publish to all users.")
            }
        }
    }

    fun upsertSlide(slide: HeroSlide) {
        runCloudMutation(
            successMessage = "Slide saved permanently to cloud",
            localFallback = { data ->
                val exists = data.slides.any { it.id == slide.id }
                val next = if (exists) data.slides.map { if (it.id == slide.id) slide else it } else data.slides + slide
                data.copy(slides = next)
            }
        ) { repository.upsertCloudSlide(slide) }
    }

    fun deleteSlide(id: String) {
        runCloudMutation(
            successMessage = "Slide removed from cloud",
            localFallback = { data -> data.copy(slides = data.slides.filterNot { it.id == id }) }
        ) { repository.deleteCloudSlide(id) }
    }

    fun moveSlide(index: Int, delta: Int) {
        mutateLocalDraft { data -> data.copy(slides = moveItem(data.slides, index, delta)) }
    }

    fun upsertService(service: ServiceItem) {
        runCloudMutation(
            successMessage = "Service saved permanently to cloud",
            localFallback = { data ->
                val exists = data.services.any { it.id == service.id }
                val next = if (exists) data.services.map { if (it.id == service.id) service else it } else data.services + service
                data.copy(services = next)
            }
        ) { repository.upsertCloudService(service) }
    }

    fun deleteService(id: String) {
        runCloudMutation(
            successMessage = "Service deleted from cloud",
            localFallback = { data -> data.copy(services = data.services.filterNot { it.id == id }) }
        ) { repository.deleteCloudService(id) }
    }

    fun moveService(index: Int, delta: Int) {
        val current = storedState.value.draftData.services
        val reordered = moveItem(current, index, delta)
        if (reordered == current) return
        viewModelScope.launch {
            if (_uiState.value.isCloudAdmin) {
                reordered.forEachIndexed { idx, srv ->
                    repository.upsertCloudService(srv.copy(order = idx + 1))
                }
                showToast("Service order updated in cloud")
            } else {
                mutateLocalDraft { it.copy(services = reordered) }
            }
        }
    }

    fun upsertCategory(category: PartCategory) {
        runCloudMutation(
            successMessage = "Category saved permanently to cloud",
            localFallback = { data ->
                val exists = data.categories.any { it.id == category.id }
                val next = if (exists) data.categories.map { if (it.id == category.id) category else it } else data.categories + category
                data.copy(categories = next)
            }
        ) { repository.upsertCloudCategory(category) }
    }

    fun deleteCategoryOrMoveProducts(categoryId: String, moveToCategoryId: String?) {
        val currentProducts = storedState.value.draftData.products
        val affectedProducts = currentProducts.filter { it.categoryId == categoryId }
        if (affectedProducts.isNotEmpty() && moveToCategoryId == null) {
            showToast("Category still has products. Move them first.")
            return
        }
        viewModelScope.launch {
            if (_uiState.value.isCloudAdmin) {
                _uiState.update { it.copy(isCloudSyncing = true) }
                if (moveToCategoryId != null) {
                    affectedProducts.forEach { prod ->
                        repository.upsertCloudProduct(prod.copy(categoryId = moveToCategoryId))
                    }
                }
                repository.deleteCloudCategory(categoryId)
                    .onSuccess { showToast("Category removed from cloud") }
                    .onFailure { showToast("Failed: ${it.localizedMessage}") }
                _uiState.update { it.copy(isCloudSyncing = false) }
            } else {
                mutateLocalDraft { data ->
                    val updatedProducts = if (moveToCategoryId != null) {
                        data.products.map { if (it.categoryId == categoryId) it.copy(categoryId = moveToCategoryId) else it }
                    } else data.products
                    data.copy(
                        categories = data.categories.filterNot { it.id == categoryId },
                        products = updatedProducts
                    )
                }
                showToast("Category removed locally")
            }
        }
    }

    fun upsertProduct(product: PartProduct) {
        runCloudMutation(
            successMessage = "Product uploaded permanently — customers see it until you delete it",
            localFallback = { data ->
                val exists = data.products.any { it.id == product.id }
                val next = if (exists) data.products.map { if (it.id == product.id) product else it } else listOf(product) + data.products
                data.copy(products = next)
            }
        ) { repository.upsertCloudProduct(product) }
    }

    fun deleteProduct(id: String) {
        runCloudMutation(
            successMessage = "Product permanently deleted from catalog",
            localFallback = { data -> data.copy(products = data.products.filterNot { it.id == id }) }
        ) { repository.deleteCloudProduct(id) }
    }

    fun upsertReview(review: ReviewItem) {
        runCloudMutation(
            successMessage = "Review saved to cloud",
            localFallback = { data ->
                val exists = data.reviews.any { it.id == review.id }
                val next = if (exists) data.reviews.map { if (it.id == review.id) review else it } else listOf(review) + data.reviews
                data.copy(reviews = next)
            }
        ) { repository.upsertCloudReview(review) }
    }

    fun deleteReview(id: String) {
        runCloudMutation(
            successMessage = "Review deleted from cloud",
            localFallback = { data -> data.copy(reviews = data.reviews.filterNot { it.id == id }) }
        ) { repository.deleteCloudReview(id) }
    }

    fun upsertGallery(item: GalleryItem) {
        runCloudMutation(
            successMessage = "Gallery photo saved permanently to cloud",
            localFallback = { data ->
                val exists = data.gallery.any { it.id == item.id }
                val next = if (exists) data.gallery.map { if (it.id == item.id) item else it } else listOf(item) + data.gallery
                data.copy(gallery = next)
            }
        ) { repository.upsertCloudGallery(item) }
    }

    fun deleteGallery(id: String) {
        runCloudMutation(
            successMessage = "Gallery photo deleted from cloud",
            localFallback = { data -> data.copy(gallery = data.gallery.filterNot { it.id == id }) }
        ) { repository.deleteCloudGallery(id) }
    }

    fun upsertTeam(member: TeamMember) {
        runCloudMutation(
            successMessage = "Team profile saved to cloud",
            localFallback = { data ->
                val exists = data.team.any { it.id == member.id }
                val next = if (exists) data.team.map { if (it.id == member.id) member else it } else data.team + member
                data.copy(team = next)
            }
        ) { repository.upsertCloudTeam(member) }
    }

    fun deleteTeam(id: String) {
        runCloudMutation(
            successMessage = "Team member removed from cloud",
            localFallback = { data -> data.copy(team = data.team.filterNot { it.id == id }) }
        ) { repository.deleteCloudTeam(id) }
    }

    fun updateAboutAndStats(about: AboutContent, stats: List<StatItem>) {
        val next = storedState.value.draftData.copy(
            about = about,
            site = storedState.value.draftData.site.copy(stats = stats)
        )
        runCloudMutation(
            successMessage = "About & stats updated across all devices",
            localFallback = { next }
        ) { repository.saveCloudSettings(next) }
    }

    fun updateSiteConfig(config: SiteConfig) {
        val next = storedState.value.draftData.copy(site = config)
        runCloudMutation(
            successMessage = "Site settings updated across all devices",
            localFallback = { next }
        ) { repository.saveCloudSettings(next) }
    }

    fun changeAdminPassword(newPassword: String) {
        if (newPassword.length < 6) {
            showToast("Password must be at least 6 characters")
            return
        }
        viewModelScope.launch {
            repository.saveAdminHash(SmkUtils.sha256(newPassword))
            showToast("Admin password updated")
        }
    }

    fun exportAndPublishData(onJsonReady: (String) -> Unit = {}) {
        viewModelScope.launch {
            val currentDraft = storedState.value.draftData
            if (_uiState.value.isCloudAdmin) {
                repository.saveCloudSettings(currentDraft)
            }
            val json = repository.exportAndPublishDraft(currentDraft)
            _uiState.update { it.copy(lastExportedJson = json) }
            onJsonReady(json)
            showToast("Published & exported backup (v${currentDraft.version + 1})")
        }
    }

    fun importSiteJson(jsonText: String) {
        viewModelScope.launch {
            repository.importJson(jsonText)
                .onSuccess { imported ->
                    if (_uiState.value.isCloudAdmin) {
                        repository.saveCloudSettings(imported)
                        imported.categories.forEach { repository.upsertCloudCategory(it) }
                        imported.products.forEach { repository.upsertCloudProduct(it) }
                        imported.services.forEach { repository.upsertCloudService(it) }
                        imported.slides.forEach { repository.upsertCloudSlide(it) }
                        imported.reviews.forEach { repository.upsertCloudReview(it) }
                        imported.gallery.forEach { repository.upsertCloudGallery(it) }
                        imported.team.forEach { repository.upsertCloudTeam(it) }
                    }
                    showToast("Imported backup (v${imported.version})")
                }
                .onFailure { showToast("Import failed: ${it.message}") }
        }
    }

    fun resetToSampleData() {
        viewModelScope.launch {
            val seed = repository.resetToSeed()
            if (_uiState.value.isCloudAdmin) {
                repository.seedDefaultCatalogToCloudIfNeeded(force = true)
            }
            showToast("Reset to default Subaru Master Mechanics Kenya catalog (v${seed.version})")
        }
    }

    fun importPhotoFromPicker(uri: Uri, maxDim: Int, onResult: (String) -> Unit) {
        viewModelScope.launch {
            repository.processPickedImage(uri, maxDim)
                .onSuccess { path ->
                    onResult(path)
                    showToast("Photo compressed for permanent cloud sync")
                }
                .onFailure { err ->
                    showToast(err.message ?: "Could not process image")
                }
        }
    }

    private fun <T> moveItem(list: List<T>, index: Int, delta: Int): List<T> {
        val target = index + delta
        if (index !in list.indices || target !in list.indices) return list
        val mutable = list.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(target, item)
        return mutable
    }
}
