package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SiteData
import com.example.utils.SiteJsonCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.smkDataStore: DataStore<Preferences> by preferencesDataStore(name = "smk_site_store")

data class StoredSiteState(
    val publishedData: SiteData,
    val draftData: SiteData,
    val previewMode: Boolean,
    val hasUnsavedChanges: Boolean,
    val lastExportTime: String
)

class SiteRepository(private val context: Context) {

    private object Keys {
        val PUBLISHED_JSON = stringPreferencesKey("published_json")
        val DRAFT_JSON = stringPreferencesKey("draft_json")
        val PREVIEW_MODE = booleanPreferencesKey("preview_mode")
        val HAS_UNSAVED = booleanPreferencesKey("has_unsaved")
        val LAST_EXPORT = stringPreferencesKey("last_export")
    }

    val stateFlow: Flow<StoredSiteState> = context.smkDataStore.data.map { prefs ->
        val seed = SeedData.create()
        val pubJson = prefs[Keys.PUBLISHED_JSON]
        val draftJson = prefs[Keys.DRAFT_JSON]

        val published = pubJson?.let { SiteJsonCodec.decodeAndValidate(it).getOrNull() } ?: seed
        val draft = draftJson?.let { SiteJsonCodec.decodeAndValidate(it).getOrNull() } ?: published

        StoredSiteState(
            publishedData = published,
            draftData = draft,
            previewMode = prefs[Keys.PREVIEW_MODE] ?: true,
            hasUnsavedChanges = prefs[Keys.HAS_UNSAVED] ?: false,
            lastExportTime = prefs[Keys.LAST_EXPORT] ?: "Not yet exported"
        )
    }

    suspend fun saveDraft(draft: SiteData) {
        val json = SiteJsonCodec.encode(draft)
        context.smkDataStore.edit { prefs ->
            prefs[Keys.DRAFT_JSON] = json
            prefs[Keys.HAS_UNSAVED] = true
        }
    }

    suspend fun setPreviewMode(enabled: Boolean) {
        context.smkDataStore.edit { prefs ->
            prefs[Keys.PREVIEW_MODE] = enabled
        }
    }

    suspend fun exportAndPublishDraft(draft: SiteData): String {
        val next = draft.copy(version = draft.version + 1)
        val json = SiteJsonCodec.encode(next)
        val timestamp = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
        context.smkDataStore.edit { prefs ->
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
            context.smkDataStore.edit { prefs ->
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
        context.smkDataStore.edit { prefs ->
            prefs[Keys.PUBLISHED_JSON] = encoded
            prefs[Keys.DRAFT_JSON] = encoded
            prefs[Keys.HAS_UNSAVED] = false
            prefs[Keys.LAST_EXPORT] = "Reset to sample data"
        }
        return seed
    }

    suspend fun getCurrentDraftSizeKb(): Int {
        val current = stateFlow.first()
        return SiteJsonCodec.encode(current.draftData).toByteArray(Charsets.UTF_8).size / 1024
    }

    /**
     * Imports an image picked via Android Photo Picker (PickVisualMedia),
     * rejects files > 8 MB, resizes down to maxDim (1920 hero, 900 product, 1000 other),
     * saves compressed JPEG (quality 80) into app-private storage, and returns local://path.
     */
    suspend fun processPickedImage(uri: Uri, maxDim: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Unable to read selected image")
            require(rawBytes.size <= 8 * 1024 * 1024) {
                "Image exceeds 8 MB limit (${rawBytes.size / (1024 * 1024)} MB)"
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            val origW = bounds.outWidth
            val origH = bounds.outHeight
            require(origW > 0 && origH > 0) { "Unsupported image format" }

            var sampleSize = 1
            while (origW / sampleSize > maxDim * 2 || origH / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: error("Failed to decode image")

            val scale = minOf(1f, maxDim.toFloat() / maxOf(decoded.width, decoded.height))
            val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else decoded

            val dir = File(context.filesDir, "smk_images").apply { mkdirs() }
            val outFile = File(dir, "img_${UUID.randomUUID().toString().take(8)}.jpg")
            FileOutputStream(outFile).use { fos ->
                resized.compress(Bitmap.CompressFormat.JPEG, 80, fos)
            }
            resized.recycle()
            "local://${outFile.absolutePath}"
        }
    }
}
