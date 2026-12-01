package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.utils.SmkUtils
import java.util.Locale

@Composable
fun ReviewsGalleryScreen(
    data: SiteData,
    listState: LazyListState,
    onOpenLightbox: (String, String) -> Unit,
    onNavigate: (AppPage) -> Unit,
    onOpenCredits: () -> Unit
) {
    val context = LocalContext.current
    val publishedReviews = remember(data.reviews) { data.reviews.filter { it.published } }

    val serviceFilters = remember(publishedReviews) {
        listOf("All") + publishedReviews.map { it.service }.distinct()
    }
    var selectedService by remember { mutableStateOf("All") }
    var selectedGalleryCat by remember { mutableStateOf("All") }

    val filteredReviews = remember(publishedReviews, selectedService) {
        publishedReviews.filter { selectedService == "All" || it.service == selectedService }
    }
    val filteredGallery = remember(data.gallery, selectedGalleryCat) {
        data.gallery.filter { selectedGalleryCat == "All" || it.category.equals(selectedGalleryCat, ignoreCase = true) }
    }

    val averageRating = remember(publishedReviews) {
        if (publishedReviews.isEmpty()) 5.0 else publishedReviews.map { it.rating }.average()
    }

    // Leave a review form state
    var revName by remember { mutableStateOf("") }
    var revCar by remember { mutableStateOf("") }
    var revStars by remember { mutableStateOf(5) }
    var revMessage by remember { mutableStateOf("") }
    var revError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(SmkWhite)
    ) {
        item {
            SmkPageBanner(
                title = "Reviews & Workshop Gallery",
                breadcrumb = "Reviews",
                subtitle = "Owner feedback and real work from our Subaru service bays.",
                imageSlot = "slot://workshop_bay"
            )
        }

        // Rating Summary Card
        item {
            SmkCard(
                isDark = true,
                elevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = String.format(Locale.US, "%.1f / 5.0", averageRating),
                            style = MaterialTheme.typography.displayMedium,
                            color = SmkRed
                        )
                        Text(
                            text = "BASED ON ${publishedReviews.size} REVIEWS",
                            style = MaterialTheme.typography.labelMedium,
                            color = SmkWhite75
                        )
                    }
                    StarRatingBar(rating = averageRating.toInt().coerceIn(1, 5), starSize = 24.dp)
                }
            }
        }

        // Service Filter Chips
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmkSectionHeader(eyebrow = "OWNER REVIEWS", title = "Filter by Service")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    serviceFilters.forEach { srv ->
                        SmkChip(
                            label = srv,
                            selected = selectedService == srv,
                            onClick = { selectedService = srv }
                        )
                    }
                }
            }
        }

        // Review Cards
        items(filteredReviews.size, key = { filteredReviews[it].id }) { idx ->
            val review = filteredReviews[idx]
            var expanded by remember(review.id) { mutableStateOf(false) }

            SmkCard(
                elevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StarRatingBar(rating = review.rating)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (review.isSample) {
                                Box(
                                    modifier = Modifier
                                        .background(SmkBlack)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "SAMPLE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = SmkWhite
                                    )
                                }
                            }
                            Text(review.date, style = MaterialTheme.typography.bodySmall, color = SmkBlack55)
                        }
                    }

                    Text(
                        text = review.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SmkBlack,
                        maxLines = if (expanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (review.text.length > 130) {
                        Text(
                            text = if (expanded) "Show less" else "Read more",
                            style = MaterialTheme.typography.labelMedium,
                            color = SmkRed,
                            modifier = Modifier.clickable { expanded = !expanded }
                        )
                    }

                    if (review.photo.isNotBlank()) {
                        SmkStockImage(
                            imageSlotOrPath = review.photo,
                            contentDescription = "${review.car} workshop photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onOpenLightbox(review.photo, "${review.car} — ${review.service}") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(review.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), color = SmkBlack)
                            Text(review.car, style = MaterialTheme.typography.bodySmall, color = SmkRed)
                        }
                        Box(
                            modifier = Modifier
                                .background(SmkBlack08)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(review.service, style = MaterialTheme.typography.labelSmall, color = SmkBlack)
                        }
                    }
                }
            }
        }

        // Our Work Gallery
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SmkBlack)
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "OUR WORK",
                    title = "Workshop Gallery",
                    onDarkBackground = true
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GALLERY_CATEGORIES.forEach { cat ->
                        SmkChip(
                            label = cat,
                            selected = selectedGalleryCat == cat,
                            onClick = { selectedGalleryCat = cat },
                            onDark = true
                        )
                    }
                }

                filteredGallery.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { item ->
                            SmkCard(
                                isDark = true,
                                elevation = 12.dp,
                                onClick = { onOpenLightbox(item.image, item.caption) },
                                modifier = Modifier.weight(1f)
                            ) {
                                SmkStockImage(
                                    imageSlotOrPath = item.image,
                                    contentDescription = item.caption,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                                )
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = item.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SmkRed
                                    )
                                    Text(
                                        text = item.caption,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SmkWhite,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Leave a Review Form (opens WhatsApp pre-filled)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "SHARE YOUR EXPERIENCE",
                    title = "Leave a Review",
                    intro = "Reviews are sent to our WhatsApp desk and published after verification."
                )

                SmkCard(elevation = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmkTextField(
                            value = revName,
                            onValueChange = { revName = it; revError = null },
                            label = "Your Name *",
                            placeholder = "e.g. Brian K."
                        )
                        SmkTextField(
                            value = revCar,
                            onValueChange = { revCar = it; revError = null },
                            label = "Subaru Model & Year *",
                            placeholder = "e.g. 2015 Forester XT"
                        )
                        Column {
                            Text("YOUR RATING", style = MaterialTheme.typography.labelMedium, color = SmkBlack)
                            Spacer(Modifier.height(4.dp))
                            StarRatingBar(
                                rating = revStars,
                                interactive = true,
                                onRatingChanged = { revStars = it },
                                starSize = 28.dp
                            )
                        }
                        SmkTextField(
                            value = revMessage,
                            onValueChange = { revMessage = it; revError = null },
                            label = "Review Message *",
                            placeholder = "Share how the service or spare parts experience went...",
                            singleLine = false,
                            minLines = 3,
                            maxLength = 400
                        )
                        if (revError != null) {
                            Text(revError!!, style = MaterialTheme.typography.bodySmall, color = SmkRed)
                        }
                        SmkButton(
                            text = "Send Review via WhatsApp",
                            onClick = {
                                if (revName.isBlank() || revCar.isBlank() || revMessage.isBlank()) {
                                    revError = "Please enter your name, Subaru model, and message."
                                } else {
                                    val msg = buildString {
                                        appendLine("Hello Subaru Master Mechanics Kenya, here is my workshop review:")
                                        appendLine("Name: ${revName.trim()}")
                                        appendLine("Car: ${revCar.trim()}")
                                        appendLine("Rating: $revStars / 5 stars")
                                        append("Review: ${revMessage.trim()}")
                                    }
                                    SmkUtils.openWhatsApp(context, data.site.whatsapp, msg)
                                }
                            },
                            variant = SmkButtonVariant.PRIMARY_RED,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item {
            SmkCtaBanner(
                site = data.site,
                onWhatsAppClick = {
                    SmkUtils.openWhatsApp(context, data.site.whatsapp, "${data.site.greeting}, I'd like to book a service.")
                },
                onBookClick = { onNavigate(AppPage.CONTACT) }
            )
        }

        item {
            SmkFooter(site = data.site, onNavigate = onNavigate, onOpenCredits = onOpenCredits)
        }
    }
}
