package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.GoogleSignInButton
import com.example.data.SiteRepository
import com.example.data.StoredSiteState
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.utils.SiteJsonCodec
import com.example.utils.SmkUtils
import com.example.viewmodel.SmkUiState
import com.example.viewmodel.SmkViewModel

@Composable
fun AdminScreen(
    uiState: SmkUiState,
    storedState: StoredSiteState,
    viewModel: SmkViewModel,
    onPrepareOwnerSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onExitAdmin: () -> Unit
) {
    if (!uiState.isAdminAuthenticated) {
        AdminLoginGate(
            userEmail = uiState.userEmail,
            isCloudAdmin = uiState.isCloudAdmin,
            failedAttempts = uiState.failedAttempts,
            lockSeconds = uiState.lockSecondsRemaining,
            onUnlock = viewModel::attemptAdminLogin,
            onPrepareOwnerSignIn = onPrepareOwnerSignIn,
            onAuthError = { viewModel.showToast(it) },
            onSignOut = onSignOut,
            onBack = onExitAdmin
        )
        return
    }

    val context = LocalContext.current
    val draft = storedState.draftData
    var searchQuery by remember { mutableStateOf("") }

    // Active editor dialogs
    var editSlide by remember { mutableStateOf<HeroSlide?>(null) }
    var showNewSlide by remember { mutableStateOf(false) }

    var editService by remember { mutableStateOf<ServiceItem?>(null) }
    var showNewService by remember { mutableStateOf(false) }

    var editProduct by remember { mutableStateOf<PartProduct?>(null) }
    var showNewProduct by remember { mutableStateOf(false) }

    var editCategory by remember { mutableStateOf<PartCategory?>(null) }
    var showNewCategory by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<PartCategory?>(null) }

    var editReview by remember { mutableStateOf<ReviewItem?>(null) }
    var showNewReview by remember { mutableStateOf(false) }

    var editGallery by remember { mutableStateOf<GalleryItem?>(null) }
    var showNewGallery by remember { mutableStateOf(false) }

    var editTeam by remember { mutableStateOf<TeamMember?>(null) }
    var showNewTeam by remember { mutableStateOf(false) }

    var confirmDeleteAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SmkWhite)
    ) {
        // Admin Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SmkBlack)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onExitAdmin, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to site", tint = SmkWhite)
                    }
                    Column {
                        Text("SMK ADMIN STUDIO", style = MaterialTheme.typography.titleLarge, color = SmkWhite)
                        Text(
                            text = when {
                                uiState.isCloudSyncing -> "Syncing to Cloud Firestore..."
                                uiState.isCloudAdmin && storedState.isCloudSynced -> "Cloud Live Sync Active • ${uiState.userEmail}"
                                else -> "Local Preview • v${draft.version}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SmkRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmkButton(
                        text = if (uiState.isCloudAdmin) "Export" else "Publish",
                        onClick = { viewModel.exportAndPublishData() },
                        variant = SmkButtonVariant.PRIMARY_RED,
                        compact = true
                    )
                    IconButton(onClick = viewModel::logoutAdmin, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = "Lock admin", tint = SmkWhite)
                    }
                }
            }

            // Cloud Sync / Security Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(SmkWhite12)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (uiState.isCloudAdmin) {
                        "Permanent Cloud Sync: Every spare part, photo, and service edit you save stays live for all customers until you delete it."
                    } else {
                        "Password unlocked. Connect the workshop owner Google account (${SiteRepository.OWNER_EMAIL}) below so uploaded parts sync live to all customers."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = SmkWhite75
                )
            }

            // Section selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminSection.entries.forEach { sec ->
                    SmkChip(
                        label = sec.label,
                        selected = uiState.adminSection == sec,
                        onClick = {
                            searchQuery = ""
                            viewModel.selectAdminSection(sec)
                        },
                        onDark = true
                    )
                }
            }
        }

        // Main Section Content
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (uiState.adminSection) {
                AdminSection.DASHBOARD -> {
                    item {
                        SmkCard(elevation = 12.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (uiState.isCloudAdmin) "PERMANENT CLOUD DATABASE ACTIVE" else "LOCAL PREVIEW MODE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SmkRed
                                )
                                    Text(
                                        text = if (uiState.isCloudAdmin) {
                                            "Any product you upload, edit, or delete here saves directly to Cloud Firestore and stays visible to every app user until you remove or unpublish it."
                                        } else {
                                            "Connect the workshop owner Google account (${SiteRepository.OWNER_EMAIL}) to publish spare parts permanently to Cloud Firestore for all users."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SmkBlack
                                    )
                                    if (uiState.cloudError != null) {
                                        Text(
                                            text = "Sync notice: ${uiState.cloudError}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SmkRed
                                        )
                                    }
                                    if (uiState.isCloudAdmin) {
                                        SmkButton(
                                            text = if (storedState.isCloudSeeded) "Re-Sync Default Catalog to Cloud" else "Publish Default Catalog to Cloud",
                                            onClick = { viewModel.syncDefaultCatalogToCloud(force = true) },
                                            variant = SmkButtonVariant.DARK_BLACK,
                                            compact = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else if (uiState.userEmail.isBlank()) {
                                        GoogleSignInButton(
                                            onAuthSuccess = { onPrepareOwnerSignIn() },
                                            onAuthError = { viewModel.showToast(it) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        SmkButton(
                                            text = "Switch Google Account (${uiState.userEmail})",
                                            onClick = onSignOut,
                                            variant = SmkButtonVariant.DARK_BLACK,
                                            compact = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                SmkCheckboxRow(
                                    label = "Preview Mode (inspect local draft changes)",
                                    checked = storedState.previewMode,
                                    onCheckedChange = viewModel::setPreviewMode
                                )
                                Text(
                                    text = "Cloud seeded: ${if (storedState.isCloudSeeded) "Yes" else "Pending"}  •  Payload: ${uiState.dataSizeKb} KB",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (uiState.dataSizeKb > 3500) SmkRed else SmkBlack70
                                )
                            }
                        }
                    }

                    item {
                        val counts = listOf(
                            Triple("Products", draft.products.size, AdminSection.PRODUCTS),
                            Triple("Categories", draft.categories.size, AdminSection.CATEGORIES),
                            Triple("Services", draft.services.size, AdminSection.SERVICES),
                            Triple("Hero Slides", draft.slides.size, AdminSection.SLIDES),
                            Triple("Reviews", draft.reviews.size, AdminSection.REVIEWS),
                            Triple("Gallery", draft.gallery.size, AdminSection.GALLERY)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            counts.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { (label, count, target) ->
                                        SmkCard(
                                            elevation = 10.dp,
                                            onClick = { viewModel.selectAdminSection(target) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Text(count.toString(), style = MaterialTheme.typography.displayMedium, color = SmkRed)
                                                Text(label.uppercase(), style = MaterialTheme.typography.labelLarge, color = SmkBlack)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SmkButton("Add Product", { showNewProduct = true }, modifier = Modifier.weight(1f))
                            SmkButton("Backup / Export", { viewModel.selectAdminSection(AdminSection.BACKUP) }, variant = SmkButtonVariant.DARK_BLACK, modifier = Modifier.weight(1f))
                        }
                    }
                }

                AdminSection.SLIDES -> {
                    item {
                        AdminSectionToolbar("Hero Slides", "Add Slide", searchQuery, { searchQuery = it }) {
                            showNewSlide = true
                        }
                    }
                    val list = draft.slides.filter { it.headline.contains(searchQuery, ignoreCase = true) }
                    items(list.size) { idx ->
                        val slide = list[idx]
                        AdminEntityRow(
                            image = slide.image,
                            title = slide.headline.replace("*", ""),
                            subtitle = if (slide.published) "Published • ${slide.overlay}% overlay" else "Hidden",
                            onEdit = { editSlide = slide },
                            onDuplicate = { viewModel.upsertSlide(slide.copy(id = SmkUtils.newId("slide"), headline = "${slide.headline} (Copy)")) },
                            onDelete = { confirmDeleteAction = "Delete slide?" to { viewModel.deleteSlide(slide.id) } },
                            onMoveUp = { viewModel.moveSlide(idx, -1) },
                            onMoveDown = { viewModel.moveSlide(idx, 1) }
                        )
                    }
                }

                AdminSection.SERVICES -> {
                    item {
                        AdminSectionToolbar("Services", "Add Service", searchQuery, { searchQuery = it }) {
                            showNewService = true
                        }
                    }
                    val list = draft.services.filter { it.title.contains(searchQuery, ignoreCase = true) }
                    items(list.size) { idx ->
                        val srv = list[idx]
                        AdminEntityRow(
                            image = srv.image,
                            title = srv.title,
                            subtitle = "${srv.category} • ${if (srv.published) "Published" else "Hidden"}",
                            onEdit = { editService = srv },
                            onDuplicate = { viewModel.upsertService(srv.copy(id = SmkUtils.newId("srv"), title = "${srv.title} Copy")) },
                            onDelete = { confirmDeleteAction = "Delete ${srv.title}?" to { viewModel.deleteService(srv.id) } },
                            onMoveUp = { viewModel.moveService(idx, -1) },
                            onMoveDown = { viewModel.moveService(idx, 1) }
                        )
                    }
                }

                AdminSection.CATEGORIES -> {
                    item {
                        AdminSectionToolbar("Part Categories", "Add Category", searchQuery, { searchQuery = it }) {
                            showNewCategory = true
                        }
                    }
                    val list = draft.categories.filter { it.name.contains(searchQuery, ignoreCase = true) }
                    items(list.size) { idx ->
                        val cat = list[idx]
                        val prodCount = draft.products.count { it.categoryId == cat.id }
                        AdminEntityRow(
                            image = "slot://hero_parts",
                            title = cat.name,
                            subtitle = "$prodCount products linked",
                            onEdit = { editCategory = cat },
                            onDelete = {
                                if (prodCount > 0) {
                                    categoryToDelete = cat
                                } else {
                                    confirmDeleteAction = "Delete category ${cat.name}?" to {
                                        viewModel.deleteCategoryOrMoveProducts(cat.id, null)
                                    }
                                }
                            }
                        )
                    }
                }

                AdminSection.PRODUCTS -> {
                    item {
                        AdminSectionToolbar("Spare Parts", "Add Part", searchQuery, { searchQuery = it }) {
                            showNewProduct = true
                        }
                    }
                    val catMap = draft.categories.associateBy { it.id }
                    val list = draft.products.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                            it.partNumber.contains(searchQuery, ignoreCase = true)
                    }
                    items(list.size) { idx ->
                        val p = list[idx]
                        AdminEntityRow(
                            image = p.images.firstOrNull() ?: "slot://hero_parts",
                            title = p.name,
                            subtitle = "${catMap[p.categoryId]?.name ?: "Part"} • ${SmkUtils.formatKes(p.price)} • ${if (p.stock) "In stock" else "Out"}",
                            onEdit = { editProduct = p },
                            onDuplicate = {
                                viewModel.upsertProduct(p.copy(id = SmkUtils.newId("prod"), name = "${p.name} (Copy)", created = System.currentTimeMillis()))
                            },
                            onDelete = { confirmDeleteAction = "Delete ${p.name}?" to { viewModel.deleteProduct(p.id) } }
                        )
                    }
                }

                AdminSection.REVIEWS -> {
                    item {
                        AdminSectionToolbar("Reviews", "Add Review", searchQuery, { searchQuery = it }) {
                            showNewReview = true
                        }
                    }
                    val list = draft.reviews.filter {
                        it.name.contains(searchQuery, ignoreCase = true) || it.car.contains(searchQuery, ignoreCase = true)
                    }
                    items(list.size) { idx ->
                        val r = list[idx]
                        AdminEntityRow(
                            image = r.photo.ifBlank { "slot://workshop_bay" },
                            title = "${r.name} (${r.rating}★)" + if (r.isSample) " [Sample]" else "",
                            subtitle = "${r.car} • ${if (r.published) "Published" else "Hidden"}",
                            onEdit = { editReview = r },
                            onDelete = { confirmDeleteAction = "Delete review?" to { viewModel.deleteReview(r.id) } }
                        )
                    }
                }

                AdminSection.GALLERY -> {
                    item {
                        AdminSectionToolbar("Gallery", "Add Photo", searchQuery, { searchQuery = it }) {
                            showNewGallery = true
                        }
                    }
                    items(draft.gallery.size) { idx ->
                        val g = draft.gallery[idx]
                        AdminEntityRow(
                            image = g.image,
                            title = g.caption,
                            subtitle = g.category,
                            onEdit = { editGallery = g },
                            onDelete = { confirmDeleteAction = "Delete photo?" to { viewModel.deleteGallery(g.id) } }
                        )
                    }
                }

                AdminSection.TEAM -> {
                    item {
                        AdminSectionToolbar("Team", "Add Member", searchQuery, { searchQuery = it }) {
                            showNewTeam = true
                        }
                    }
                    items(draft.team.size) { idx ->
                        val t = draft.team[idx]
                        AdminEntityRow(
                            image = t.photo,
                            title = t.name + if (t.isSample) " [Sample]" else "",
                            subtitle = t.role,
                            onEdit = { editTeam = t },
                            onDelete = { confirmDeleteAction = "Delete member?" to { viewModel.deleteTeam(t.id) } }
                        )
                    }
                }

                AdminSection.ABOUT -> {
                    item {
                        AboutAndStatsEditor(
                            about = draft.about,
                            stats = draft.site.stats,
                            onSave = viewModel::updateAboutAndStats
                        )
                    }
                }

                AdminSection.SETTINGS -> {
                    item {
                        SiteSettingsEditor(
                            site = draft.site,
                            onSaveSite = viewModel::updateSiteConfig,
                            onChangePassword = viewModel::changeAdminPassword
                        )
                    }
                }

                AdminSection.BACKUP -> {
                    item {
                        BackupPanel(
                            draft = draft,
                            lastExportTime = storedState.lastExportTime,
                            onExport = {
                                viewModel.exportAndPublishData { json ->
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_SUBJECT, "subaru-mechanics-data.json")
                                        putExtra(Intent.EXTRA_TEXT, json)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Export data.json"))
                                }
                            },
                            onCopyJson = {
                                val json = SiteJsonCodec.encode(draft)
                                SmkUtils.copyToClipboard(context, "data.json", json)
                            },
                            onImportJson = viewModel::importSiteJson,
                            onReset = viewModel::resetToSampleData
                        )
                    }
                }
            }
        }
    }

    // Active Editor Dialogs
    if (showNewSlide || editSlide != null) {
        SlideEditorDialog(editSlide, { showNewSlide = false; editSlide = null }, viewModel::importPhotoFromPicker) {
            viewModel.upsertSlide(it)
            showNewSlide = false; editSlide = null
        }
    }
    if (showNewService || editService != null) {
        ServiceEditorDialog(editService, { showNewService = false; editService = null }, viewModel::importPhotoFromPicker) {
            viewModel.upsertService(it)
            showNewService = false; editService = null
        }
    }
    if (showNewProduct || editProduct != null) {
        ProductEditorDialog(editProduct, draft.categories, { showNewProduct = false; editProduct = null }, viewModel::importPhotoFromPicker) {
            viewModel.upsertProduct(it)
            showNewProduct = false; editProduct = null
        }
    }
    if (showNewCategory || editCategory != null) {
        CategoryEditorDialog(editCategory, { showNewCategory = false; editCategory = null }) {
            viewModel.upsertCategory(it)
            showNewCategory = false; editCategory = null
        }
    }
    if (showNewReview || editReview != null) {
        ReviewEditorDialog(editReview, { showNewReview = false; editReview = null }) {
            viewModel.upsertReview(it)
            showNewReview = false; editReview = null
        }
    }
    if (showNewGallery || editGallery != null) {
        GalleryEditorDialog(editGallery, { showNewGallery = false; editGallery = null }, viewModel::importPhotoFromPicker) {
            viewModel.upsertGallery(it)
            showNewGallery = false; editGallery = null
        }
    }
    if (showNewTeam || editTeam != null) {
        TeamEditorDialog(editTeam, { showNewTeam = false; editTeam = null }, viewModel::importPhotoFromPicker) {
            viewModel.upsertTeam(it)
            showNewTeam = false; editTeam = null
        }
    }

    // Category Delete Move Protection Dialog
    if (categoryToDelete != null) {
        val cat = categoryToDelete!!
        val otherCats = draft.categories.filter { it.id != cat.id }
        var targetName by remember { mutableStateOf(otherCats.firstOrNull()?.name.orEmpty()) }
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            containerColor = SmkWhite,
            title = { Text("Category Has Products", color = SmkBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cannot delete \"${cat.name}\" while products are inside it. Choose another category to move them to:", color = SmkBlack70)
                    if (otherCats.isNotEmpty()) {
                        SmkDropdownField("Move products to", targetName, otherCats.map { it.name }, { targetName = it })
                    } else {
                        Text("Create another category first before deleting this one.", color = SmkRed)
                    }
                }
            },
            confirmButton = {
                if (otherCats.isNotEmpty()) {
                    TextButton(onClick = {
                        val destId = otherCats.find { it.name == targetName }?.id
                        viewModel.deleteCategoryOrMoveProducts(cat.id, destId)
                        categoryToDelete = null
                    }) { Text("MOVE & DELETE", color = SmkRed) }
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) { Text("CANCEL", color = SmkBlack) }
            }
        )
    }

    // Confirm Delete Modal
    if (confirmDeleteAction != null) {
        val (msg, action) = confirmDeleteAction!!
        AlertDialog(
            onDismissRequest = { confirmDeleteAction = null },
            containerColor = SmkWhite,
            title = { Text("Confirm Delete", color = SmkBlack) },
            text = { Text(msg, color = SmkBlack70) },
            confirmButton = {
                TextButton(onClick = { action(); confirmDeleteAction = null }) { Text("DELETE", color = SmkRed) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAction = null }) { Text("CANCEL", color = SmkBlack) }
            }
        )
    }
}

@Composable
private fun AdminLoginGate(
    userEmail: String,
    isCloudAdmin: Boolean,
    failedAttempts: Int,
    lockSeconds: Int,
    onUnlock: (String) -> Unit,
    onPrepareOwnerSignIn: () -> Unit,
    onAuthError: (String) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SmkBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        SmkCard(elevation = 24.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("ADMIN SIGN IN", style = MaterialTheme.typography.headlineMedium, color = SmkBlack)
                Text(
                    text = if (isCloudAdmin) {
                        "Owner Google account ($userEmail) verified. Enter your admin password to unlock Admin Studio."
                    } else {
                        "Only the workshop admin signs in here. Public visitors can browse the entire app without signing in."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SmkBlack70
                )
                SmkTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Admin Password",
                    placeholder = "Enter admin password",
                    isPassword = true,
                    error = when {
                        lockSeconds > 0 -> "Too many attempts. Locked for ${lockSeconds}s"
                        failedAttempts > 0 -> "Wrong password (${5 - failedAttempts} attempts remaining)"
                        else -> null
                    }
                )
                SmkButton(
                    text = if (lockSeconds > 0) "Locked (${lockSeconds}s)" else "Sign In to Admin",
                    onClick = { onUnlock(password) },
                    enabled = lockSeconds == 0,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isCloudAdmin) {
                    if (userEmail.isBlank()) {
                        GoogleSignInButton(
                            onAuthSuccess = { onPrepareOwnerSignIn() },
                            onAuthError = onAuthError,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        SmkButton(
                            text = "Switch Google Account ($userEmail)",
                            onClick = onSignOut,
                            variant = SmkButtonVariant.DARK_BLACK,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                SmkButton(
                    text = "Back to Public Site",
                    onClick = onBack,
                    variant = SmkButtonVariant.LIGHT_WHITE,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AdminSectionToolbar(
    title: String,
    addLabel: String,
    query: String,
    onQueryChange: (String) -> Unit,
    onAddClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title.uppercase(), style = MaterialTheme.typography.headlineMedium, color = SmkBlack)
            SmkButton(addLabel, onClick = onAddClick, icon = Icons.Filled.Add, compact = true)
        }
        SmkTextField(query, onQueryChange, "Filter $title", placeholder = "Search...")
    }
}

@Composable
private fun AdminEntityRow(
    image: String,
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDuplicate: (() -> Unit)? = null,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null
) {
    SmkCard(elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SmkStockImage(
                imageSlotOrPath = image,
                contentDescription = title,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), color = SmkBlack, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SmkBlack70, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row {
                if (onMoveUp != null) {
                    IconButton(onClick = onMoveUp, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Move up", tint = SmkBlack)
                    }
                }
                if (onMoveDown != null) {
                    IconButton(onClick = onMoveDown, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Move down", tint = SmkBlack)
                    }
                }
                if (onDuplicate != null) {
                    IconButton(onClick = onDuplicate, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicate", tint = SmkBlack)
                    }
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = SmkBlack)
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = SmkRed)
                }
            }
        }
    }
}

@Composable
private fun AboutAndStatsEditor(
    about: AboutContent,
    stats: List<StatItem>,
    onSave: (AboutContent, List<StatItem>) -> Unit
) {
    var heading by remember(about) { mutableStateOf(about.heading) }
    var story by remember(about) { mutableStateOf(about.story) }
    var mission by remember(about) { mutableStateOf(about.mission) }
    var vision by remember(about) { mutableStateOf(about.vision) }
    var statPairs by remember(stats) { mutableStateOf(stats) }

    SmkCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("ABOUT & STATS", style = MaterialTheme.typography.headlineMedium, color = SmkBlack)
            SmkTextField(heading, { heading = it }, "About Heading")
            SmkTextField(story, { story = it }, "Our Story", singleLine = false, minLines = 5)
            SmkTextField(mission, { mission = it }, "Mission", singleLine = false, minLines = 2)
            SmkTextField(vision, { vision = it }, "Vision", singleLine = false, minLines = 2)
            Text("4 WORKSHOP STATS", style = MaterialTheme.typography.labelLarge, color = SmkRed)
            statPairs.forEachIndexed { idx, stat ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmkTextField(
                        value = stat.value,
                        onValueChange = { v -> statPairs = statPairs.mapIndexed { i, s -> if (i == idx) s.copy(value = v) else s } },
                        label = "Value ${idx + 1}",
                        modifier = Modifier.weight(0.7f)
                    )
                    SmkTextField(
                        value = stat.label,
                        onValueChange = { l -> statPairs = statPairs.mapIndexed { i, s -> if (i == idx) s.copy(label = l) else s } },
                        label = "Label ${idx + 1}",
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
            SmkButton("Save About & Stats", onClick = {
                onSave(about.copy(heading = heading, story = story, mission = mission, vision = vision), statPairs)
            }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SiteSettingsEditor(
    site: SiteConfig,
    onSaveSite: (SiteConfig) -> Unit,
    onChangePassword: (String) -> Unit
) {
    var name by remember(site) { mutableStateOf(site.name) }
    var tagline by remember(site) { mutableStateOf(site.tagline) }
    var phone by remember(site) { mutableStateOf(site.phone) }
    var localPhone by remember(site) { mutableStateOf(site.localPhone) }
    var whatsapp by remember(site) { mutableStateOf(site.whatsapp) }
    var directWhatsappUrl by remember(site) { mutableStateOf(site.directWhatsappUrl) }
    var email by remember(site) { mutableStateOf(site.email) }
    var location by remember(site) { mutableStateOf(site.location) }
    var plusCode by remember(site) { mutableStateOf(site.plusCode) }
    var priceTier by remember(site) { mutableStateOf(site.priceTier) }
    var mapUrl by remember(site) { mutableStateOf(site.mapEmbed) }
    var greeting by remember(site) { mutableStateOf(site.greeting) }
    var allowSunday by remember(site) { mutableStateOf(site.allowSundayBooking) }
    var whatsappErr by remember { mutableStateOf<String?>(null) }

    var newPass by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SmkCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("SITE SETTINGS", style = MaterialTheme.typography.headlineMedium, color = SmkBlack)
                SmkTextField(name, { name = it }, "Business Name")
                SmkTextField(tagline, { tagline = it }, "Tagline / Bio", singleLine = false, minLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmkTextField(phone, { phone = it }, "Phone (+254...)", modifier = Modifier.weight(1f))
                    SmkTextField(localPhone, { localPhone = it }, "Local Phone", modifier = Modifier.weight(1f))
                }
                SmkTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it.filter { ch -> ch.isDigit() }; whatsappErr = null },
                    label = "WhatsApp Number (2547XXXXXXXX)",
                    error = whatsappErr,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                SmkTextField(directWhatsappUrl, { directWhatsappUrl = it }, "Direct WhatsApp Link")
                SmkTextField(email, { email = it }, "Email")
                SmkTextField(location, { location = it }, "Physical Location")
                SmkTextField(plusCode, { plusCode = it }, "Plus Code")
                SmkTextField(priceTier, { priceTier = it }, "Price Tier")
                SmkTextField(mapUrl, { mapUrl = it }, "Google Maps URL (https://...)")
                SmkTextField(greeting, { greeting = it }, "Default WhatsApp Greeting")
                SmkCheckboxRow("Allow Sunday Service Bookings", allowSunday, { allowSunday = it })
                SmkButton("Save Site Settings", onClick = {
                    if (!SmkUtils.isValidWhatsAppDigits(whatsapp)) {
                        whatsappErr = "Must match 2547XXXXXXXX or 2541XXXXXXXX"
                    } else {
                        onSaveSite(
                            site.copy(
                                name = name.trim(),
                                tagline = tagline.trim(),
                                phone = phone.trim(),
                                localPhone = localPhone.trim(),
                                whatsapp = whatsapp.trim(),
                                directWhatsappUrl = directWhatsappUrl.trim(),
                                email = email.trim(),
                                location = location.trim(),
                                plusCode = plusCode.trim(),
                                priceTier = priceTier.trim(),
                                mapEmbed = mapUrl.trim(),
                                greeting = greeting.trim(),
                                allowSundayBooking = allowSunday
                            )
                        )
                    }
                }, modifier = Modifier.fillMaxWidth())
            }
        }

        SmkCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CHANGE ADMIN PASSWORD", style = MaterialTheme.typography.titleMedium, color = SmkBlack)
                SmkTextField(newPass, { newPass = it }, "New Passcode (min 6 chars)", isPassword = true)
                SmkButton("Update Passcode", onClick = {
                    onChangePassword(newPass)
                    newPass = ""
                }, variant = SmkButtonVariant.DARK_BLACK, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun BackupPanel(
    draft: SiteData,
    lastExportTime: String,
    onExport: () -> Unit,
    onCopyJson: () -> Unit,
    onImportJson: (String) -> Unit,
    onReset: () -> Unit
) {
    var importText by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SmkCard(elevation = 12.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("EXPORT & SHARE DATA.JSON", style = MaterialTheme.typography.titleLarge, color = SmkBlack)
                Text("Last export: $lastExportTime  •  Version: ${draft.version}", style = MaterialTheme.typography.bodySmall, color = SmkRed)
                SmkButton("Publish & Share data.json", onClick = onExport, modifier = Modifier.fillMaxWidth())
                SmkButton("Copy data.json to Clipboard", onClick = onCopyJson, variant = SmkButtonVariant.DARK_BLACK, modifier = Modifier.fillMaxWidth())
            }
        }

        SmkCard(elevation = 12.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("IMPORT DATA.JSON", style = MaterialTheme.typography.titleLarge, color = SmkBlack)
                SmkTextField(importText, { importText = it }, "Paste valid data.json", singleLine = false, minLines = 4)
                SmkButton("Validate & Import JSON", onClick = {
                    if (importText.isNotBlank()) {
                        onImportJson(importText)
                        importText = ""
                    }
                }, variant = SmkButtonVariant.PRIMARY_RED, modifier = Modifier.fillMaxWidth())
            }
        }

        SmkCard(elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("RESET TO SAMPLE DATA", style = MaterialTheme.typography.titleMedium, color = SmkRed)
                SmkButton("Reset All Content", onClick = { confirmReset = true }, variant = SmkButtonVariant.DARK_BLACK, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = SmkWhite,
            title = { Text("Reset to Sample Data?", color = SmkBlack) },
            text = { Text("This replaces all local edits with the default Subaru Mechanics Kenya catalog.", color = SmkBlack70) },
            confirmButton = {
                TextButton(onClick = { onReset(); confirmReset = false }) { Text("RESET", color = SmkRed) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("CANCEL", color = SmkBlack) }
            }
        )
    }
}
