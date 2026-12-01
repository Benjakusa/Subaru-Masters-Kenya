package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.utils.SmkUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    data: SiteData,
    listState: LazyListState,
    onNavigate: (AppPage) -> Unit,
    onNavigateByLink: (String) -> Unit,
    onBookService: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenCredits: () -> Unit
) {
    val context = LocalContext.current
    val publishedSlides = remember(data.slides) { data.slides.filter { it.published } }
    val publishedServices = remember(data.services) {
        data.services.filter { it.published }.sortedBy { it.order }.take(6)
    }
    val featuredParts = remember(data.products) {
        val pub = data.products.filter { it.published }
        val feat = pub.filter { it.featured }
        (feat.ifEmpty { pub }).take(4)
    }
    val publishedReviews = remember(data.reviews) { data.reviews.filter { it.published } }
    val categoryMap = remember(data.categories) { data.categories.associateBy { it.id } }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(SmkWhite)
    ) {
        // 1) HERO SLIDER
        item {
            HeroSliderSection(
                slides = publishedSlides,
                onButtonAction = { link ->
                    if (link.equals("whatsapp", ignoreCase = true)) {
                        SmkUtils.openWhatsApp(
                            context,
                            data.site.whatsapp,
                            "${data.site.greeting}, I'd like to enquire about Subaru service or parts."
                        )
                    } else {
                        onNavigateByLink(link)
                    }
                }
            )
        }

        // 2) OVERLAPPING HIGHLIGHT STRIP
        item {
            HighlightStripSection(
                modifier = Modifier
                    .offset(y = (-24).dp)
                    .padding(horizontal = 16.dp)
            )
        }

        // 3) ABOUT TEASER
        item {
            AboutTeaserSection(
                onReadMore = { onNavigate(AppPage.ABOUT) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
            )
        }

        // 4) SERVICES PREVIEW (6 cards + View all services)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SmkBlack04)
                    .padding(horizontal = 20.dp, vertical = 40.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "FOUR SERVICE PILLARS",
                    title = "Mechanical, Electrical & Bodywork",
                    intro = "Routine maintenance & GH2 kits, engine & CVT specialists, suspension & hydraulic steering, plus electrical & spray painting."
                )

                publishedServices.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { service ->
                            ServicePreviewCard(
                                service = service,
                                onBookClick = { onBookService(service.title) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                SmkButton(
                    text = "View All Services",
                    onClick = { onNavigate(AppPage.SERVICES) },
                    variant = SmkButtonVariant.DARK_BLACK,
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 5) STATS BAND (BLACK)
        item {
            StatsBandSection(stats = data.site.stats)
        }

        // 6) FEATURED SPARE PARTS
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 40.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "GENUINE & EX-JAPAN SPARES",
                    title = "Featured Subaru Parts",
                    intro = "Genuine parts and low-mileage ex-Japan engines & gearboxes with delivery across Kenya and East Africa."
                )

                featuredParts.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { product ->
                            val catName = categoryMap[product.categoryId]?.name ?: "Spare Part"
                            FeaturedPartCard(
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
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                SmkButton(
                    text = "Shop All Spare Parts",
                    onClick = { onNavigate(AppPage.PARTS) },
                    variant = SmkButtonVariant.PRIMARY_RED,
                    icon = Icons.Filled.ShoppingBag,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 7) PROCESS STEPS (01 Book -> 02 Inspect & quote -> 03 Repair -> 04 Collect)
        item {
            ProcessStepsSection()
        }

        // 8) TESTIMONIALS SLIDER
        if (publishedReviews.isNotEmpty()) {
            item {
                TestimonialsSection(
                    reviews = publishedReviews,
                    onSeeAll = { onNavigate(AppPage.REVIEWS) }
                )
            }
        }

        // 9) CTA BANNER & FOOTER
        item {
            SmkCtaBanner(
                site = data.site,
                onWhatsAppClick = {
                    SmkUtils.openWhatsApp(
                        context,
                        data.site.whatsapp,
                        "${data.site.greeting}, my Subaru is due for service."
                    )
                },
                onBookClick = { onNavigate(AppPage.CONTACT) }
            )
        }

        item {
            SmkFooter(
                site = data.site,
                onNavigate = onNavigate,
                onOpenCredits = onOpenCredits
            )
        }
    }
}

@Composable
private fun HeroSliderSection(
    slides: List<HeroSlide>,
    onButtonAction: (String) -> Unit
) {
    if (slides.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(slides.size, pagerState.currentPage) {
        if (slides.size > 1) {
            delay(6000)
            val next = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(430.dp)
            .background(SmkBlack)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { idx ->
            val slide = slides[idx]
            Box(modifier = Modifier.fillMaxSize()) {
                SmkStockImage(
                    imageSlotOrPath = slide.image,
                    contentDescription = slide.headline.replace("*", ""),
                    darkOverlayPercent = slide.overlay,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 56.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(SmkRed)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "SLIDE ${idx + 1} OF ${slides.size}  •  ACADEMY RD, LANG'ATA",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmkWhite
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    HighlightedHeadline(
                        rawHeadline = slide.headline.uppercase(),
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 33.sp, lineHeight = 37.sp),
                        baseColor = SmkWhite
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = slide.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SmkWhite90,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (slide.btn1Label.isNotBlank()) {
                            SmkButton(
                                text = slide.btn1Label,
                                onClick = { onButtonAction(slide.btn1Link) },
                                variant = SmkButtonVariant.PRIMARY_RED
                            )
                        }
                        if (slide.btn2Label.isNotBlank()) {
                            SmkButton(
                                text = slide.btn2Label,
                                onClick = { onButtonAction(slide.btn2Link) },
                                variant = SmkButtonVariant.LIGHT_WHITE
                            )
                        }
                    }
                }
            }
        }

        // Prev/Next shadowed round arrows & dot indicators
        if (slides.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 34.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    slides.indices.forEach { dotIdx ->
                        val active = dotIdx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 28.dp else 10.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (active) SmkRed else SmkWhite75)
                                .clickable { scope.launch { pagerState.animateScrollToPage(dotIdx) } }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = {
                            val prev = if (pagerState.currentPage == 0) slides.lastIndex else pagerState.currentPage - 1
                            scope.launch { pagerState.animateScrollToPage(prev) }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .smkShadow(elevation = 10.dp, shape = CircleShape, isDarkSurface = true)
                            .clip(CircleShape)
                            .background(SmkBlack)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous slide",
                            tint = SmkWhite
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = (pagerState.currentPage + 1) % slides.size
                            scope.launch { pagerState.animateScrollToPage(next) }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .smkShadow(elevation = 10.dp, shape = CircleShape, isRedAccent = true)
                            .clip(CircleShape)
                            .background(SmkRed)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next slide",
                            tint = SmkWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightStripSection(modifier: Modifier = Modifier) {
    val highlights = listOf(
        Triple(Icons.Filled.Verified, "Genuine & Ex-Japan", "Genuine parts & tested units"),
        Triple(Icons.Filled.Engineering, "Experienced Crew", "Mechanical, electrical & body"),
        Triple(Icons.Filled.LocalShipping, "East Africa Delivery", "Kenya & regional dispatch"),
        Triple(Icons.AutoMirrored.Filled.ReceiptLong, "Mid-Range $$ Tier", "Competitive specialist quotes")
    )
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        highlights.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { (icon, title, sub) ->
                    SmkCard(
                        elevation = 14.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SmkRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = SmkWhite, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(
                                    text = title.uppercase(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = SmkBlack
                                )
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SmkBlack70,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutTeaserSection(
    onReadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SmkStockImage(
                imageSlotOrPath = "slot://workshop_bay",
                contentDescription = "Subaru workshop bay on hydraulic lift",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .smkShadow(elevation = 14.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            // Angled red 10+ Years badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
                    .smkShadow(elevation = 10.dp, shape = AngledCornerShape, isRedAccent = true)
                    .clip(AngledCornerShape)
                    .background(SmkRed)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "10+ YEARS SUBARU FOCUS",
                    style = MaterialTheme.typography.labelLarge,
                    color = SmkWhite
                )
            }
        }

        SmkSectionHeader(
            eyebrow = "ABOUT OUR GARAGE",
            title = "Subaru Master Mechanics Kenya",
            intro = "Academy Road, Lang'ata (serving Lang'ata & Karen): performance and reliability based on genuine parts and professional workmanship."
        )

        val bullets = listOf(
            "Impreza (GC8, GG2, GH2, 22B), Forester (SF, SG, SH) & Legacy/Outback (BP5, BP9, BS9)",
            "Full mechanical, auto-electrical, accident panel beating, spray painting & polishing",
            "Genuine spares & low-mileage ex-Japan engines/gearboxes delivered across East Africa"
        )
        bullets.forEach { item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(SmkRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = SmkWhite, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmkBlack
                )
            }
        }

        SmkButton(
            text = "Our Story & Team",
            onClick = onReadMore,
            variant = SmkButtonVariant.PRIMARY_RED,
            icon = Icons.AutoMirrored.Filled.ArrowForward
        )
    }
}

@Composable
private fun ServicePreviewCard(
    service: ServiceItem,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SmkCard(
        elevation = 10.dp,
        onClick = onBookClick,
        modifier = modifier
    ) {
        SmkStockImage(
            imageSlotOrPath = service.image,
            contentDescription = service.title,
            duotoneTint = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        )
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = service.category.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SmkRed
            )
            Text(
                text = service.title.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = SmkBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = service.summary,
                style = MaterialTheme.typography.bodySmall,
                color = SmkBlack70,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "BOOK SERVICE →",
                style = MaterialTheme.typography.labelSmall,
                color = SmkRed
            )
        }
    }
}

@Composable
fun StatsBandSection(stats: List<StatItem>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SmkBlack)
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        stats.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { stat ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .smkShadow(elevation = 10.dp, isDarkSurface = true)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SmkBlack)
                    ) {
                        CountUpStat(
                            valueText = stat.value,
                            label = stat.label,
                            isSample = stat.isSample,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedPartCard(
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
                    text = if (product.stock) "IN STOCK" else "ASK STOCK",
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
                text = SmkUtils.formatKes(product.price),
                style = MaterialTheme.typography.titleMedium,
                color = SmkRed
            )
            SmkButton(
                text = "Order",
                onClick = onOrderWhatsApp,
                variant = SmkButtonVariant.PRIMARY_RED,
                compact = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ProcessStepsSection() {
    val steps = listOf(
        Triple("01", "BOOK", "Message us on WhatsApp or pick your date & model in the Booking tab."),
        Triple("02", "INSPECT & QUOTE", "We run a physical + OBD scan check and send an itemized KES quote."),
        Triple("03", "REPAIR", "Once you approve, our Subaru technicians fit parts to torque spec."),
        Triple("04", "COLLECT", "Road-tested, cleaned, and handed over with clear service notes.")
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SmkBlack)
            .padding(horizontal = 20.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SmkSectionHeader(
            eyebrow = "HOW IT WORKS",
            title = "Four Straightforward Steps",
            onDarkBackground = true
        )
        steps.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { (num, title, desc) ->
                    SmkCard(
                        isDark = true,
                        elevation = 12.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = num,
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = SmkRed
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = SmkWhite
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = SmkWhite75
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TestimonialsSection(
    reviews: List<ReviewItem>,
    onSeeAll: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { reviews.size })
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SmkSectionHeader(
            eyebrow = "OWNER FEEDBACK",
            title = "What Subaru Drivers Say"
        )
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(end = 28.dp),
            pageSpacing = 12.dp
        ) { idx ->
            val review = reviews[idx]
            SmkCard(elevation = 12.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StarRatingBar(rating = review.rating)
                        Text(
                            text = review.date,
                            style = MaterialTheme.typography.bodySmall,
                            color = SmkBlack55
                        )
                    }
                    Text(
                        text = "\"${review.text}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SmkBlack,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    Column {
                        Text(
                            text = review.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = SmkBlack
                        )
                        Text(
                            text = "${review.car} • ${review.service}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SmkRed
                        )
                    }
                }
            }
        }

        SmkButton(
            text = "All Reviews & Gallery",
            onClick = onSeeAll,
            variant = SmkButtonVariant.DARK_BLACK,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
