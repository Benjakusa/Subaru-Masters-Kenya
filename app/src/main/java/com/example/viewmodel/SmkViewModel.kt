package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SeedData
import com.example.data.SiteRepository
import com.example.data.StoredSiteState
import com.example.model.*
import com.example.utils.SiteJsonCodec
import com.example.utils.SmkUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SmkUiState(
    val currentPage: AppPage = AppPage.HOME,
    val pageHistory: List<AppPage> = emptyList(),
    val preselectedServiceTitle: String? = null,
    val selectedProductId: String? = null,
    val lightboxImage: String? = null,
    val lightboxCaption: String = "",
    val showImageCredits: Boolean = false,
    val showAdminDrawer: Boolean = false,
    val partsFilter: PartsFilterState = PartsFilterState(),
    val toastMessage: String? = null,
    // Admin session state
    val isAdminAuthenticated: Boolean = false,
    val adminSection: AdminSection = AdminSection.DASHBOARD,
    val failedAttempts: Int = 0,
    val lockSecondsRemaining: Int = 0,
    val lastExportedJson: String? = null,
    val dataSizeKb: Int = 0
)

class SmkViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SiteRepository(application)

    private val _uiState = MutableStateFlow(SmkUiState())
    val uiState: StateFlow<SmkUiState> = _uiState.asStateFlow()

    val storedState: StateFlow<StoredSiteState> = repository.stateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = StoredSiteState(
            publishedData = SeedData.create(),
            draftData = SeedData.create(),
            previewMode = true,
            hasUnsavedChanges = false,
            lastExportTime = "Not yet exported"
        )
    )

    val activeSiteData: StateFlow<SiteData> = combine(storedState, _uiState) { stored, ui ->
        if (stored.previewMode || ui.currentPage == AppPage.ADMIN) stored.draftData else stored.publishedData
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SeedData.create())

    init {
        viewModelScope.launch {
            storedState.collect {
                val kb = SiteJsonCodec.encode(it.draftData).toByteArray(Charsets.UTF_8).size / 1024
                _uiState.update { state -> state.copy(dataSizeKb = kb) }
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
            delay(2800)
            _uiState.update { state ->
                if (state.toastMessage == message) state.copy(toastMessage = null) else state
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

        val currentHash = storedState.value.draftData.site.adminHash.ifBlank { SeedData.DEFAULT_ADMIN_HASH }
        val enteredHash = SmkUtils.sha256(password)
        if (enteredHash == currentHash) {
            _uiState.update {
                it.copy(
                    isAdminAuthenticated = true,
                    failedAttempts = 0,
                    lockSecondsRemaining = 0
                )
            }
            showToast("Admin unlocked")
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
            showToast(if (enabled) "Preview mode ON (showing draft changes)" else "Preview mode OFF (showing published data)")
        }
    }

    // --- Admin Draft Mutations ---
    private fun mutateDraft(transform: (SiteData) -> SiteData) {
        viewModelScope.launch {
            val updated = transform(storedState.value.draftData)
            repository.saveDraft(updated)
        }
    }

    fun upsertSlide(slide: HeroSlide) {
        mutateDraft { data ->
            val exists = data.slides.any { it.id == slide.id }
            val next = if (exists) data.slides.map { if (it.id == slide.id) slide else it } else data.slides + slide
            data.copy(slides = next)
        }
        showToast("Slide saved to draft")
    }

    fun deleteSlide(id: String) {
        mutateDraft { data -> data.copy(slides = data.slides.filterNot { it.id == id }) }
        showToast("Slide deleted")
    }

    fun moveSlide(index: Int, delta: Int) {
        mutateDraft { data -> data.copy(slides = moveItem(data.slides, index, delta)) }
    }

    fun upsertService(service: ServiceItem) {
        mutateDraft { data ->
            val exists = data.services.any { it.id == service.id }
            val next = if (exists) data.services.map { if (it.id == service.id) service else it } else data.services + service
            data.copy(services = next)
        }
        showToast("Service saved to draft")
    }

    fun deleteService(id: String) {
        mutateDraft { data -> data.copy(services = data.services.filterNot { it.id == id }) }
        showToast("Service deleted")
    }

    fun moveService(index: Int, delta: Int) {
        mutateDraft { data -> data.copy(services = moveItem(data.services, index, delta)) }
    }

    fun upsertCategory(category: PartCategory) {
        mutateDraft { data ->
            val exists = data.categories.any { it.id == category.id }
            val next = if (exists) data.categories.map { if (it.id == category.id) category else it } else data.categories + category
            data.copy(categories = next)
        }
        showToast("Category saved")
    }

    fun deleteCategoryOrMoveProducts(categoryId: String, moveToCategoryId: String?) {
        val currentProducts = storedState.value.draftData.products
        val hasProducts = currentProducts.any { it.categoryId == categoryId }
        if (hasProducts && moveToCategoryId == null) {
            showToast("Category still has products. Move them first.")
            return
        }
        mutateDraft { data ->
            val updatedProducts = if (moveToCategoryId != null) {
                data.products.map { if (it.categoryId == categoryId) it.copy(categoryId = moveToCategoryId) else it }
            } else data.products
            data.copy(
                categories = data.categories.filterNot { it.id == categoryId },
                products = updatedProducts
            )
        }
        showToast("Category removed")
    }

    fun upsertProduct(product: PartProduct) {
        mutateDraft { data ->
            val exists = data.products.any { it.id == product.id }
            val next = if (exists) data.products.map { if (it.id == product.id) product else it } else listOf(product) + data.products
            data.copy(products = next)
        }
        showToast("Product saved to draft")
    }

    fun deleteProduct(id: String) {
        mutateDraft { data -> data.copy(products = data.products.filterNot { it.id == id }) }
        showToast("Product deleted")
    }

    fun upsertReview(review: ReviewItem) {
        mutateDraft { data ->
            val exists = data.reviews.any { it.id == review.id }
            val next = if (exists) data.reviews.map { if (it.id == review.id) review else it } else listOf(review) + data.reviews
            data.copy(reviews = next)
        }
        showToast("Review saved")
    }

    fun deleteReview(id: String) {
        mutateDraft { data -> data.copy(reviews = data.reviews.filterNot { it.id == id }) }
        showToast("Review deleted")
    }

    fun upsertGallery(item: GalleryItem) {
        mutateDraft { data ->
            val exists = data.gallery.any { it.id == item.id }
            val next = if (exists) data.gallery.map { if (it.id == item.id) item else it } else listOf(item) + data.gallery
            data.copy(gallery = next)
        }
        showToast("Gallery item saved")
    }

    fun deleteGallery(id: String) {
        mutateDraft { data -> data.copy(gallery = data.gallery.filterNot { it.id == id }) }
        showToast("Gallery item deleted")
    }

    fun upsertTeam(member: TeamMember) {
        mutateDraft { data ->
            val exists = data.team.any { it.id == member.id }
            val next = if (exists) data.team.map { if (it.id == member.id) member else it } else data.team + member
            data.copy(team = next)
        }
        showToast("Team member saved")
    }

    fun deleteTeam(id: String) {
        mutateDraft { data -> data.copy(team = data.team.filterNot { it.id == id }) }
        showToast("Team member deleted")
    }

    fun updateAboutAndStats(about: AboutContent, stats: List<StatItem>) {
        mutateDraft { data ->
            data.copy(
                about = about,
                site = data.site.copy(stats = stats)
            )
        }
        showToast("About & stats updated")
    }

    fun updateSiteConfig(config: SiteConfig) {
        mutateDraft { data -> data.copy(site = config) }
        showToast("Site settings saved")
    }

    fun changeAdminPassword(newPassword: String) {
        if (newPassword.length < 6) {
            showToast("Password must be at least 6 characters")
            return
        }
        mutateDraft { data ->
            data.copy(site = data.site.copy(adminHash = SmkUtils.sha256(newPassword)))
        }
        showToast("Admin password updated")
    }

    fun exportAndPublishData(onJsonReady: (String) -> Unit = {}) {
        viewModelScope.launch {
            val json = repository.exportAndPublishDraft(storedState.value.draftData)
            _uiState.update { it.copy(lastExportedJson = json) }
            onJsonReady(json)
            showToast("Published & exported data.json (v${storedState.value.draftData.version + 1})")
        }
    }

    fun importSiteJson(jsonText: String) {
        viewModelScope.launch {
            repository.importJson(jsonText)
                .onSuccess { showToast("Imported data.json (v${it.version})") }
                .onFailure { showToast("Import failed: ${it.message}") }
        }
    }

    fun resetToSampleData() {
        viewModelScope.launch {
            repository.resetToSeed()
            showToast("Reset to default sample data")
        }
    }

    fun importPhotoFromPicker(uri: Uri, maxDim: Int, onResult: (String) -> Unit) {
        viewModelScope.launch {
            repository.processPickedImage(uri, maxDim)
                .onSuccess { path ->
                    onResult(path)
                    showToast("Photo optimized & attached")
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
