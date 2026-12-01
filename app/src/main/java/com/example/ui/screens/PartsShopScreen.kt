package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.utils.SmkUtils
import kotlinx.coroutines.delay

private const val PAGE_SIZE = 12

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PartsShopScreen(
    data: SiteData,
    filterState: PartsFilterState,
    selectedProductId: String?,
    listState: LazyListState,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onModelToggle: (String) -> Unit,
    onMaxPriceChange: (Int) -> Unit,
    onInStockToggle: (Boolean) -> Unit,
    onSortChange: (PartsSortOrder) -> Unit,
    onPageChange: (Int) -> Unit,
    onClearFilters: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onCloseProduct: () -> Unit,
    onOpenLightbox: (String, String) -> Unit,
    onNavigate: (AppPage) -> Unit,
    onOpenCredits: () -> Unit
) {
    val context = LocalContext.current
    var searchInput by remember(filterState.query) { mutableStateOf(filterState.query) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // Debounced search
    LaunchedEffect(searchInput) {
        delay(220)
        if (searchInput != filterState.query) {
            onSearchChange(searchInput)
        }
    }

    val categoryMap = remember(data.categories) { data.categories.associateBy { it.id } }
    val publishedProducts = remember(data.products) { data.products.filter { it.published } }

    val categoryCounts = remember(publishedProducts, data.categories) {
        data.categories.associate { cat ->
            cat.id to publishedProducts.count { it.categoryId == cat.id }
        }
    }

    val filteredProducts = remember(publishedProducts, filterState, categoryMap) {
        val q = filterState.query.trim().lowercase()
        publishedProducts
            .filter { p ->
                val catName = categoryMap[p.categoryId]?.name.orEmpty().lowercase()
                val matchesQuery = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.summary.lowercase().contains(q) ||
                    p.description.lowercase().contains(q) ||
                    p.partNumber.lowercase().contains(q) ||
                    catName.contains(q) ||
                    p.models.any { it.lowercase().contains(q) }
                val matchesCat = filterState.categoryId == null || p.categoryId == filterState.categoryId
                val matchesModels = filterState.selectedModels.isEmpty() ||
                    filterState.selectedModels.any { selected ->
                        val selectedBase = selected.substringBefore(" (").trim().lowercase()
                        p.models.any { pm ->
                            pm.equals(selected, ignoreCase = true) ||
                                pm.lowercase().contains(selectedBase) ||
                                selected.lowercase().contains(pm.lowercase())
                        }
                    }
                val matchesPrice = p.price == null || p.price <= filterState.maxPriceKes
                val matchesStock = !filterState.inStockOnly || p.stock
                matchesQuery && matchesCat && matchesModels && matchesPrice && matchesStock
            }
            .let { list ->
                when (filterState.sortOrder) {
                    PartsSortOrder.NEWEST -> list.sortedByDescending { it.created }
                    PartsSortOrder.PRICE_LOW_HIGH -> list.sortedBy { it.price ?: Int.MAX_VALUE }
                    PartsSortOrder.PRICE_HIGH_LOW -> list.sortedByDescending { it.price ?: -1 }
                    PartsSortOrder.NAME_ASC -> list.sortedBy { it.name.lowercase() }
                }
            }
    }

    val totalPages = remember(filteredProducts.size) {
        ((filteredProducts.size + PAGE_SIZE - 1) / PAGE_SIZE).coerceAtLeast(1)
    }
    val safePage = filterState.page.coerceIn(1, totalPages)
    val pagedProducts = remember(filteredProducts, safePage) {
        val from = (safePage - 1) * PAGE_SIZE
        val to = minOf(from + PAGE_SIZE, filteredProducts.size)
        if (from < to) filteredProducts.subList(from, to) else emptyList()
    }

    val hasActiveFilters = filterState.query.isNotBlank() ||
        filterState.categoryId != null ||
        filterState.selectedModels.isNotEmpty() ||
        filterState.inStockOnly ||
        filterState.maxPriceKes < 250_000

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(SmkWhite)
    ) {
        item {
            SmkPageBanner(
                title = "Genuine & Ex-Japan Parts",
                breadcrumb = "Parts Shop",
                subtitle = "Genuine parts, GH2 service kits & low-mileage ex-Japan engines/gearboxes — delivered across Kenya & East Africa.",
                imageSlot = "slot://hero_parts"
            )
        }

        // Search + Filter trigger + Sort bar
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SmkBlack04)
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmkTextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    label = "Search Spare Parts",
                    placeholder = "Search pads, timing belt, Forester, CVTF..."
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmkButton(
                        text = "Filters" + if (hasActiveFilters) " (Active)" else "",
                        onClick = { showFilterSheet = true },
                        variant = if (hasActiveFilters) SmkButtonVariant.PRIMARY_RED else SmkButtonVariant.DARK_BLACK,
                        icon = Icons.Filled.FilterList,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )

                    var sortExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        SmkButton(
                            text = filterState.sortOrder.label,
                            onClick = { sortExpanded = true },
                            variant = SmkButtonVariant.LIGHT_WHITE,
                            icon = Icons.Filled.SwapVert,
                            compact = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { sortExpanded = false },
                            containerColor = SmkWhite
                        ) {
                            PartsSortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            order.label,
                                            color = if (order == filterState.sortOrder) SmkRed else SmkBlack
                                        )
                                    },
                                    onClick = {
                                        onSortChange(order)
                                        sortExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Quick Category Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmkChip(
                        label = "All (${publishedProducts.size})",
                        selected = filterState.categoryId == null,
                        onClick = { onCategorySelect(null) }
                    )
                    data.categories.sortedBy { it.order }.forEach { cat ->
                        val cnt = categoryCounts[cat.id] ?: 0
                        SmkChip(
                            label = "${cat.name} ($cnt)",
                            selected = filterState.categoryId == cat.id,
                            onClick = {
                                onCategorySelect(if (filterState.categoryId == cat.id) null else cat.id)
                            }
                        )
                    }
                }

                // Active Filter Summary + Clear
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredProducts.size} ${if (filteredProducts.size == 1) "part" else "parts"} found",
                        style = MaterialTheme.typography.labelLarge,
                        color = SmkBlack
                    )
                    if (hasActiveFilters) {
                        Text(
                            text = "CLEAR FILTERS",
                            style = MaterialTheme.typography.labelMedium,
                            color = SmkRed,
                            modifier = Modifier
                                .clickable {
                                    searchInput = ""
                                    onClearFilters()
                                }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Empty state with WhatsApp inquiry
        if (pagedProducts.isEmpty()) {
            item {
                SmkCard(
                    elevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SearchOff,
                            contentDescription = null,
                            tint = SmkRed,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "NO MATCHING PARTS LISTED",
                            style = MaterialTheme.typography.titleLarge,
                            color = SmkBlack
                        )
                        Text(
                            text = "We source parts daily for all Subaru models. Ask our parts desk directly on WhatsApp.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SmkBlack70
                        )
                        SmkButton(
                            text = "Ask Us on WhatsApp",
                            onClick = {
                                val term = filterState.query.ifBlank { "Subaru spare part" }
                                SmkUtils.openWhatsApp(
                                    context,
                                    data.site.whatsapp,
                                    "${data.site.greeting}, do you have stock for: $term?"
                                )
                            },
                            variant = SmkButtonVariant.PRIMARY_RED,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            val rows = pagedProducts.chunked(2)
            items(rows.size) { rowIdx ->
                val pair = rows[rowIdx]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { product ->
                        val catName = categoryMap[product.categoryId]?.name ?: "Spare Part"
                        ShopProductCard(
                            product = product,
                            categoryName = catName,
                            onDetails = { onOpenProduct(product.id) },
                            onOrderWhatsApp = {
                                SmkUtils.openWhatsApp(
                                    context,
                                    data.site.whatsapp,
                                    SmkUtils.buildProductWhatsAppMessage(product, catName)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            // Pagination
            if (totalPages > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmkButton(
                            text = "Prev",
                            onClick = { onPageChange(safePage - 1) },
                            enabled = safePage > 1,
                            variant = SmkButtonVariant.DARK_BLACK,
                            compact = true
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = "PAGE $safePage OF $totalPages",
                            style = MaterialTheme.typography.labelLarge,
                            color = SmkBlack
                        )
                        Spacer(Modifier.width(14.dp))
                        SmkButton(
                            text = "Next",
                            onClick = { onPageChange(safePage + 1) },
                            enabled = safePage < totalPages,
                            variant = SmkButtonVariant.DARK_BLACK,
                            compact = true
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            SmkFooter(site = data.site, onNavigate = onNavigate, onOpenCredits = onOpenCredits)
        }
    }

    // Bottom Sheet Filter Drawer
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = SmkWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FILTER SPARE PARTS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SmkBlack
                    )
                    Text(
                        text = "RESET ALL",
                        style = MaterialTheme.typography.labelMedium,
                        color = SmkRed,
                        modifier = Modifier.clickable {
                            searchInput = ""
                            onClearFilters()
                        }
                    )
                }

                // In stock only toggle
                SmkCheckboxRow(
                    label = "In stock only (hide ask-availability items)",
                    checked = filterState.inStockOnly,
                    onCheckedChange = onInStockToggle
                )

                // Max Price KES slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "MAX PRICE: ${SmkUtils.formatKes(filterState.maxPriceKes)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SmkBlack
                    )
                    Slider(
                        value = filterState.maxPriceKes.toFloat(),
                        onValueChange = { onMaxPriceChange(it.toInt()) },
                        valueRange = 5_000f..250_000f,
                        colors = SliderDefaults.colors(
                            thumbColor = SmkRed,
                            activeTrackColor = SmkRed,
                            inactiveTrackColor = SmkBlack14
                        )
                    )
                }

                // Compatible Subaru Models checkboxes
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "COMPATIBLE SUBARU MODELS",
                        style = MaterialTheme.typography.labelLarge,
                        color = SmkRed
                    )
                    SUBARU_MODELS.forEach { model ->
                        SmkCheckboxRow(
                            label = model,
                            checked = model in filterState.selectedModels,
                            onCheckedChange = { onModelToggle(model) }
                        )
                    }
                }

                SmkButton(
                    text = "Show ${filteredProducts.size} Parts",
                    onClick = { showFilterSheet = false },
                    variant = SmkButtonVariant.PRIMARY_RED,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Product Detail Modal
    val selectedProduct = remember(selectedProductId, data.products) {
        selectedProductId?.let { id -> data.products.find { it.id == id } }
    }
    if (selectedProduct != null) {
        val catName = categoryMap[selectedProduct.categoryId]?.name ?: "Spare Part"
        val related = remember(selectedProduct, publishedProducts) {
            publishedProducts
                .filter { it.id != selectedProduct.id }
                .sortedByDescending { it.categoryId == selectedProduct.categoryId }
                .take(4)
        }
        ProductDetailsDialog(
            product = selectedProduct,
            categoryName = catName,
            relatedProducts = related,
            whatsappDigits = data.site.whatsapp,
            onDismiss = onCloseProduct,
            onOpenLightbox = onOpenLightbox,
            onSelectRelated = { onOpenProduct(it.id) }
        )
    }
}

@Composable
private fun ShopProductCard(
    product: PartProduct,
    categoryName: String,
    onDetails: () -> Unit,
    onOrderWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    SmkCard(
        elevation = 12.dp,
        onClick = onDetails,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
            SmkStockImage(
                imageSlotOrPath = product.images.firstOrNull() ?: "slot://hero_parts",
                contentDescription = product.name,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(if (product.stock) SmkBlack else SmkRed)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (product.stock) "IN STOCK" else "ASK AVAILABILITY",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = SmkWhite
                )
            }
        }

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = categoryName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SmkRed,
                maxLines = 1
            )
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = SmkBlack,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.summary,
                style = MaterialTheme.typography.bodySmall,
                color = SmkBlack70,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.models.take(3).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = SmkBlack55,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = SmkUtils.formatKes(product.price),
                    style = MaterialTheme.typography.titleMedium,
                    color = SmkRed
                )
                if (product.comparePrice != null && product.price != null && product.comparePrice > product.price) {
                    Text(
                        text = SmkUtils.formatKes(product.comparePrice),
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = TextDecoration.LineThrough
                        ),
                        color = SmkBlack55
                    )
                }
            }

            SmkButton(
                text = "Order on WhatsApp",
                onClick = onOrderWhatsApp,
                variant = SmkButtonVariant.PRIMARY_RED,
                compact = true,
                modifier = Modifier.fillMaxWidth()
            )
            SmkButton(
                text = "Details",
                onClick = onDetails,
                variant = SmkButtonVariant.DARK_BLACK,
                compact = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductDetailsDialog(
    product: PartProduct,
    categoryName: String,
    relatedProducts: List<PartProduct>,
    whatsappDigits: String,
    onDismiss: () -> Unit,
    onOpenLightbox: (String, String) -> Unit,
    onSelectRelated: (PartProduct) -> Unit
) {
    val context = LocalContext.current
    val galleryImages = product.images.ifEmpty { listOf("slot://hero_parts") }.take(4)
    var activeImageIdx by remember(product.id) { mutableStateOf(0) }
    val activeImage = galleryImages.getOrElse(activeImageIdx) { galleryImages.first() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SmkBlack85)
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            SmkCard(
                elevation = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Main image + Close
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clickable { onOpenLightbox(activeImage, product.name) }
                    ) {
                        SmkStockImage(
                            imageSlotOrPath = activeImage,
                            contentDescription = product.name,
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SmkRed)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close details", tint = SmkWhite)
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .background(SmkBlack85)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("TAP TO ZOOM", style = MaterialTheme.typography.labelSmall, color = SmkWhite)
                        }
                    }

                    // Gallery thumbnails
                    if (galleryImages.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            galleryImages.forEachIndexed { idx, img ->
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .smkShadow(
                                            elevation = if (idx == activeImageIdx) 12.dp else 4.dp,
                                            isRedAccent = idx == activeImageIdx
                                        )
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable { activeImageIdx = idx }
                                ) {
                                    SmkStockImage(
                                        imageSlotOrPath = img,
                                        contentDescription = "Thumbnail ${idx + 1}",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = categoryName.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = SmkRed
                            )
                            Box(
                                modifier = Modifier
                                    .background(if (product.stock) SmkBlack else SmkRed)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (product.stock) "IN STOCK" else "ASK AVAILABILITY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SmkWhite
                                )
                            }
                        }

                        Text(
                            text = product.name.uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = SmkBlack
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = SmkUtils.formatKes(product.price),
                                style = MaterialTheme.typography.headlineLarge,
                                color = SmkRed
                            )
                            if (product.comparePrice != null && product.price != null && product.comparePrice > product.price) {
                                Text(
                                    text = SmkUtils.formatKes(product.comparePrice),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    color = SmkBlack55
                                )
                            }
                        }

                        if (product.partNumber.isNotBlank()) {
                            Text(
                                text = "Reference Code: ${product.partNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SmkBlack70
                            )
                        }

                        Text(
                            text = product.description.ifBlank { product.summary },
                            style = MaterialTheme.typography.bodyLarge,
                            color = SmkBlack
                        )

                        if (product.models.isNotEmpty()) {
                            Text(
                                text = "COMPATIBLE MODELS",
                                style = MaterialTheme.typography.labelLarge,
                                color = SmkBlack
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                product.models.forEach { m ->
                                    SmkChip(label = m, selected = false, onClick = {})
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SmkButton(
                                text = "Order on WhatsApp",
                                onClick = {
                                    SmkUtils.openWhatsApp(
                                        context,
                                        whatsappDigits,
                                        SmkUtils.buildProductWhatsAppMessage(product, categoryName)
                                    )
                                },
                                variant = SmkButtonVariant.PRIMARY_RED,
                                modifier = Modifier.weight(1.4f)
                            )
                            SmkButton(
                                text = "Copy Link",
                                onClick = {
                                    SmkUtils.copyToClipboard(
                                        context,
                                        "Part link",
                                        "https://subarumechanics.co.ke/#/parts?product=${product.id}"
                                    )
                                },
                                variant = SmkButtonVariant.DARK_BLACK,
                                icon = Icons.Filled.ContentCopy,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (relatedProducts.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "RELATED PARTS",
                                style = MaterialTheme.typography.titleMedium,
                                color = SmkBlack
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                relatedProducts.forEach { rel ->
                                    SmkCard(
                                        elevation = 8.dp,
                                        onClick = { onSelectRelated(rel) },
                                        modifier = Modifier.width(150.dp)
                                    ) {
                                        SmkStockImage(
                                            imageSlotOrPath = rel.images.firstOrNull() ?: "slot://hero_parts",
                                            contentDescription = rel.name,
                                            modifier = Modifier.fillMaxWidth().height(90.dp)
                                        )
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                rel.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SmkBlack,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                SmkUtils.formatKes(rel.price),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SmkRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
