package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.utils.SmkUtils

private val STOCK_SLOTS = listOf(
    "slot://hero_service" to "WRX Bay",
    "slot://hero_parts" to "Parts Counter",
    "slot://hero_engine" to "Boxer Engine",
    "slot://workshop_bay" to "Forester Lift"
)

@Composable
fun ImagePickerRow(
    currentImage: String,
    maxDim: Int,
    onPickImage: (Uri, Int, (String) -> Unit) -> Unit,
    onImageSelected: (String) -> Unit
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickImage(uri, maxDim, onImageSelected)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("IMAGE SOURCE", style = MaterialTheme.typography.labelMedium, color = SmkBlack)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmkButton(
                text = "Pick Photo",
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                variant = SmkButtonVariant.PRIMARY_RED,
                icon = Icons.Filled.AddPhotoAlternate,
                compact = true
            )
            STOCK_SLOTS.forEach { (slot, label) ->
                SmkChip(
                    label = label,
                    selected = currentImage == slot,
                    onClick = { onImageSelected(slot) }
                )
            }
        }
        var urlInput by remember(currentImage) {
            mutableStateOf(if (currentImage.startsWith("https://")) currentImage else "")
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            SmkTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                label = "Or Image HTTPS URL",
                placeholder = "https://...",
                modifier = Modifier.weight(1f)
            )
            SmkButton(
                text = "Use",
                onClick = {
                    val clean = urlInput.trim()
                    if (clean.startsWith("https://")) {
                        onImageSelected(clean)
                    }
                },
                variant = SmkButtonVariant.DARK_BLACK,
                compact = true
            )
        }
        if (currentImage.isNotBlank()) {
            SmkStockImage(
                imageSlotOrPath = currentImage,
                contentDescription = "Selected preview",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun SlideEditorDialog(
    initial: HeroSlide?,
    onDismiss: () -> Unit,
    onPickImage: (Uri, Int, (String) -> Unit) -> Unit,
    onSave: (HeroSlide) -> Unit
) {
    var headline by remember { mutableStateOf(initial?.headline ?: "Expert *Subaru* service") }
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var image by remember { mutableStateOf(initial?.image ?: "slot://hero_service") }
    var btn1Label by remember { mutableStateOf(initial?.btn1Label ?: "Book a service") }
    var btn1Link by remember { mutableStateOf(initial?.btn1Link ?: "contact") }
    var btn2Label by remember { mutableStateOf(initial?.btn2Label ?: "") }
    var btn2Link by remember { mutableStateOf(initial?.btn2Link ?: "services") }
    var overlay by remember { mutableStateOf((initial?.overlay ?: 65).toFloat()) }
    var published by remember { mutableStateOf(initial?.published ?: true) }

    EditorModalShell(
        title = if (initial == null) "Add Hero Slide" else "Edit Hero Slide",
        onDismiss = onDismiss
    ) {
        ImagePickerRow(image, 1920, onPickImage) { image = it }
        SmkTextField(headline, { headline = it }, "Headline (wrap *word* for red)")
        SmkTextField(text, { text = it }, "Supporting Text", singleLine = false, minLines = 2)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmkTextField(btn1Label, { btn1Label = it }, "Primary Button", modifier = Modifier.weight(1f))
            SmkDropdownField("Link", btn1Link, listOf("contact", "services", "parts", "reviews", "about", "whatsapp"), { btn1Link = it }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmkTextField(btn2Label, { btn2Label = it }, "Secondary Button", modifier = Modifier.weight(1f))
            SmkDropdownField("Link", btn2Link, listOf("services", "parts", "contact", "reviews", "about", "whatsapp"), { btn2Link = it }, Modifier.weight(1f))
        }
        Text("DARK OVERLAY: ${overlay.toInt()}%", style = MaterialTheme.typography.labelMedium, color = SmkBlack)
        Slider(value = overlay, onValueChange = { overlay = it }, valueRange = 0f..90f, colors = SliderDefaults.colors(thumbColor = SmkRed, activeTrackColor = SmkRed))
        SmkCheckboxRow("Published on site", published, { published = it })
        SmkButton("Save Slide", onClick = {
            onSave(
                HeroSlide(
                    id = initial?.id ?: SmkUtils.newId("slide"),
                    image = image,
                    headline = headline.ifBlank { "Subaru Mechanics *Kenya*" },
                    text = text,
                    btn1Label = btn1Label,
                    btn1Link = btn1Link,
                    btn2Label = btn2Label,
                    btn2Link = btn2Link,
                    overlay = overlay.toInt(),
                    published = published
                )
            )
        }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun ServiceEditorDialog(
    initial: ServiceItem?,
    onDismiss: () -> Unit,
    onPickImage: (Uri, Int, (String) -> Unit) -> Unit,
    onSave: (ServiceItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Routine Maintenance & Diagnostics") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var includedRaw by remember { mutableStateOf(initial?.included?.joinToString("\n") ?: "") }
    var image by remember { mutableStateOf(initial?.image ?: "slot://hero_service") }
    var published by remember { mutableStateOf(initial?.published ?: true) }

    EditorModalShell(
        title = if (initial == null) "Add Service" else "Edit Service",
        onDismiss = onDismiss
    ) {
        ImagePickerRow(image, 1000, onPickImage) { image = it }
        SmkTextField(title, { title = it }, "Service Title *")
        SmkDropdownField("Category", category, SERVICE_CATEGORIES.filter { it != "All" }, { category = it })
        SmkTextField(summary, { summary = it }, "Summary", singleLine = false, minLines = 2)
        SmkTextField(includedRaw, { includedRaw = it }, "Included Items (one per line)", singleLine = false, minLines = 3)
        SmkCheckboxRow("Published", published, { published = it })
        SmkButton("Save Service", onClick = {
            if (title.isNotBlank()) {
                val inc = includedRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(4)
                onSave(
                    ServiceItem(
                        id = initial?.id ?: SmkUtils.newId("srv"),
                        slug = SmkUtils.slugify(title),
                        category = category,
                        title = title.trim(),
                        summary = summary.trim(),
                        included = inc.ifEmpty { listOf("Full inspection", "Clear KES estimate") },
                        image = image,
                        published = published,
                        order = initial?.order ?: 99
                    )
                )
            }
        }, modifier = Modifier.fillMaxWidth())
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductEditorDialog(
    initial: PartProduct?,
    categories: List<PartCategory>,
    onDismiss: () -> Unit,
    onPickImage: (Uri, Int, (String) -> Unit) -> Unit,
    onSave: (PartProduct) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var categoryId by remember { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id.orEmpty()) }
    var priceText by remember { mutableStateOf(initial?.price?.toString() ?: "") }
    var compareText by remember { mutableStateOf(initial?.comparePrice?.toString() ?: "") }
    var partNumber by remember { mutableStateOf(initial?.partNumber ?: "") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var stock by remember { mutableStateOf(initial?.stock ?: true) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }
    var published by remember { mutableStateOf(initial?.published ?: true) }
    var selectedModels by remember {
        mutableStateOf(
            initial?.models?.toSet() ?: setOf("Impreza (GC8, GG2, GH2, 22B)", "Forester (SF, SG, SH)")
        )
    }
    var images by remember { mutableStateOf(initial?.images?.ifEmpty { listOf("slot://hero_parts") } ?: listOf("slot://hero_parts")) }

    val selectedCategoryName = categories.find { it.id == categoryId }?.name ?: "Select Category"

    EditorModalShell(
        title = if (initial == null) "Add Spare Part" else "Edit Spare Part",
        onDismiss = onDismiss
    ) {
        Text("PRODUCT IMAGES (UP TO 4)", style = MaterialTheme.typography.labelMedium, color = SmkBlack)
        ImagePickerRow(images.firstOrNull().orEmpty(), 900, onPickImage) { newImg ->
            images = (listOf(newImg) + images).distinct().take(4)
        }
        SmkTextField(name, { name = it }, "Part Name *")
        SmkDropdownField(
            label = "Category *",
            selected = selectedCategoryName,
            options = categories.map { it.name },
            onSelect = { chosen ->
                categories.find { it.name == chosen }?.let { categoryId = it.id }
            }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmkTextField(
                value = priceText,
                onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                label = "Price KES (blank = Ask)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            SmkTextField(
                value = compareText,
                onValueChange = { compareText = it.filter { ch -> ch.isDigit() } },
                label = "Compare-at KES",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        SmkTextField(partNumber, { partNumber = it }, "Part / Reference Code (Optional)")
        SmkTextField(summary, { summary = it }, "Short Summary", singleLine = false, minLines = 2)
        SmkTextField(description, { description = it }, "Full Description", singleLine = false, minLines = 3)

        Text("COMPATIBLE SUBARU MODELS", style = MaterialTheme.typography.labelMedium, color = SmkBlack)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SUBARU_MODELS.forEach { m ->
                SmkChip(
                    label = m,
                    selected = m in selectedModels,
                    onClick = {
                        selectedModels = if (m in selectedModels) selectedModels - m else selectedModels + m
                    }
                )
            }
        }

        SmkCheckboxRow("In stock", stock, { stock = it })
        SmkCheckboxRow("Featured on Home page", featured, { featured = it })
        SmkCheckboxRow("Published in Shop", published, { published = it })

        SmkButton("Save Spare Part", onClick = {
            if (name.isNotBlank() && categoryId.isNotBlank()) {
                onSave(
                    PartProduct(
                        id = initial?.id ?: SmkUtils.newId("prod"),
                        name = name.trim(),
                        categoryId = categoryId,
                        price = priceText.toIntOrNull(),
                        comparePrice = compareText.toIntOrNull(),
                        stock = stock,
                        models = selectedModels.toList(),
                        partNumber = partNumber.trim(),
                        summary = summary.trim(),
                        description = description.trim(),
                        images = images,
                        featured = featured,
                        published = published,
                        created = initial?.created ?: System.currentTimeMillis()
                    )
                )
            }
        }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun ReviewEditorDialog(
    initial: ReviewItem?,
    onDismiss: () -> Unit,
    onSave: (ReviewItem) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var car by remember { mutableStateOf(initial?.car ?: "") }
    var service by remember { mutableStateOf(initial?.service ?: "Full Service") }
    var rating by remember { mutableStateOf(initial?.rating ?: 5) }
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: "Dec 2026") }
    var published by remember { mutableStateOf(initial?.published ?: true) }
    var isSample by remember { mutableStateOf(initial?.isSample ?: false) }

    EditorModalShell(if (initial == null) "Add Review" else "Edit Review", onDismiss) {
        SmkTextField(name, { name = it }, "Owner Name *")
        SmkTextField(car, { car = it }, "Subaru Car *")
        SmkTextField(service, { service = it }, "Service Completed")
        Text("RATING", style = MaterialTheme.typography.labelMedium, color = SmkBlack)
        StarRatingBar(rating = rating, interactive = true, onRatingChanged = { rating = it })
        SmkTextField(text, { text = it }, "Review Text *", singleLine = false, minLines = 3)
        SmkTextField(date, { date = it }, "Date")
        SmkCheckboxRow("Tag as Sample", isSample, { isSample = it })
        SmkCheckboxRow("Published", published, { published = it })
        SmkButton("Save Review", onClick = {
            if (name.isNotBlank() && text.isNotBlank()) {
                onSave(
                    ReviewItem(
                        id = initial?.id ?: SmkUtils.newId("rev"),
                        name = name.trim(),
                        car = car.trim(),
                        service = service.trim(),
                        rating = rating,
                        text = text.trim(),
                        date = date.trim(),
                        photo = initial?.photo ?: "",
                        published = published,
                        isSample = isSample
                    )
                )
            }
        }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun GalleryEditorDialog(
    initial: GalleryItem?,
    onDismiss: () -> Unit,
    onPickImage: (Uri, Int, (String) -> Unit) -> Unit,
    onSave: (GalleryItem) -> Unit
) {
    var image by remember { mutableStateOf(initial?.image ?: "slot://workshop_bay") }
    var caption by remember { mutableStateOf(initial?.caption ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Workshop") }

    EditorModalShell(if (initial == null) "Add Gallery Photo" else "Edit Gallery Photo", onDismiss) {
        ImagePickerRow(image, 1000, onPickImage) { image = it }
        SmkDropdownField("Category", category, GALLERY_CATEGORIES.filter { it != "All" }, { category = it })
        SmkTextField(caption, { caption = it }, "Caption *")
        SmkButton("Save Photo", onClick = {
            if (caption.isNotBlank()) {
                onSave(GalleryItem(initial?.id ?: SmkUtils.newId("gal"), image, caption.trim(), category))
            }
        }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun TeamEditorDialog(
    initial: TeamMember?,
    onDismiss: () -> Unit,
    onPickImage: (Uri, Int, (String) -> Unit) -> Unit,
    onSave: (TeamMember) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var role by remember { mutableStateOf(initial?.role ?: "") }
    var photo by remember { mutableStateOf(initial?.photo ?: "slot://hero_engine") }
    var isSample by remember { mutableStateOf(initial?.isSample ?: true) }

    EditorModalShell(if (initial == null) "Add Team Member" else "Edit Team Member", onDismiss) {
        ImagePickerRow(photo, 1000, onPickImage) { photo = it }
        SmkTextField(name, { name = it }, "Name *")
        SmkTextField(role, { role = it }, "Role *")
        SmkCheckboxRow("Tag as Sample", isSample, { isSample = it })
        SmkButton("Save Member", onClick = {
            if (name.isNotBlank() && role.isNotBlank()) {
                onSave(TeamMember(initial?.id ?: SmkUtils.newId("team"), name.trim(), role.trim(), photo, "", isSample))
            }
        }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun CategoryEditorDialog(
    initial: PartCategory?,
    onDismiss: () -> Unit,
    onSave: (PartCategory) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    EditorModalShell(if (initial == null) "Add Category" else "Edit Category", onDismiss) {
        SmkTextField(name, { name = it }, "Category Name *")
        SmkButton("Save Category", onClick = {
            if (name.isNotBlank()) {
                onSave(
                    PartCategory(
                        id = initial?.id ?: SmkUtils.newId("cat"),
                        slug = SmkUtils.slugify(name),
                        name = name.trim(),
                        order = initial?.order ?: 99
                    )
                )
            }
        }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun EditorModalShell(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SmkBlack85)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            SmkCard(
                elevation = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SmkBlack)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title.uppercase(), style = MaterialTheme.typography.titleLarge, color = SmkWhite)
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close editor", tint = SmkWhite)
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = content
                    )
                }
            }
        }
    }
}
