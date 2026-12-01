package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppPage
import com.example.model.SiteConfig
import com.example.ui.theme.*
import com.example.utils.SmkUtils

/**
 * Custom inline vector-drawn WhatsApp bubble icon (no emoji, pure White or Red).
 */
@Composable
fun WhatsAppVectorIcon(
    tint: Color = SmkWhite,
    modifier: Modifier = Modifier.size(20.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = w * 0.42f
        val center = Offset(w * 0.5f, h * 0.48f)

        // Outer speech circle
        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = w * 0.11f)
        )
        // Speech tail bottom-left
        val tail = Path().apply {
            moveTo(w * 0.22f, h * 0.72f)
            lineTo(w * 0.12f, h * 0.90f)
            lineTo(w * 0.34f, h * 0.82f)
            close()
        }
        drawPath(tail, color = tint)

        // Inner phone receiver curve
        val receiver = Path().apply {
            moveTo(w * 0.37f, h * 0.34f)
            cubicTo(
                w * 0.33f, h * 0.50f,
                w * 0.48f, h * 0.64f,
                w * 0.64f, h * 0.60f
            )
        }
        drawPath(
            path = receiver,
            color = tint,
            style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun SmkTopBar(
    site: SiteConfig,
    isPreviewMode: Boolean,
    hasDraftChanges: Boolean,
    onMenuClick: () -> Unit,
    onLogoClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onTogglePreview: ((Boolean) -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smkShadow(elevation = 10.dp)
            .background(SmkWhite)
    ) {
        // Slim black info bar with hours/location
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SmkBlack)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Academy Rd, Lang'ata (MQ73+368)  •  Mon–Sat 8–6",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = SmkWhite75,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = site.phone,
                style = MaterialTheme.typography.labelSmall,
                color = SmkRed
            )
        }

        // Preview ribbon when admin draft has unsaved changes
        AnimatedVisibility(visible = isPreviewMode && hasDraftChanges) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SmkRed)
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PREVIEW MODE: Showing local draft changes",
                    style = MaterialTheme.typography.labelSmall,
                    color = SmkWhite
                )
                if (onTogglePreview != null) {
                    Text(
                        text = "VIEW LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SmkWhite,
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(SmkBlack)
                            .clickable { onTogglePreview(false) }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Main white header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Open navigation menu",
                        tint = SmkBlack
                    )
                }

                // Angled Red SMK badge + Wordmark
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.clickable(onClick = onLogoClick)
                ) {
                    Box(
                        modifier = Modifier
                            .smkShadow(elevation = 6.dp, shape = AngledCornerShape, isRedAccent = true)
                            .clip(AngledCornerShape)
                            .background(SmkRed)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SMK",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = SmkWhite
                        )
                    }
                    Column {
                        Text(
                            text = "SUBARU MASTER",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 17.sp
                            ),
                            color = SmkBlack
                        )
                        Text(
                            text = "MECHANICS KENYA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                letterSpacing = 1.sp
                            ),
                            color = SmkRed
                        )
                    }
                }
            }

            // Compact WhatsApp CTA button in header
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .smkShadow(elevation = 8.dp, isRedAccent = true)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SmkRed)
                    .clickable(onClick = onWhatsAppClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WhatsAppVectorIcon(tint = SmkWhite, modifier = Modifier.size(16.dp))
                    Text(
                        text = "WHATSAPP",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = SmkWhite
                    )
                }
            }
        }
    }
}

@Composable
fun SmkBottomNavBar(
    currentPage: AppPage,
    onSelectPage: (AppPage) -> Unit
) {
    val items = listOf(
        Triple(AppPage.HOME, Icons.Filled.Home, "Home"),
        Triple(AppPage.SERVICES, Icons.Filled.Build, "Services"),
        Triple(AppPage.PARTS, Icons.Filled.ShoppingBag, "Parts"),
        Triple(AppPage.REVIEWS, Icons.Filled.Star, "Reviews"),
        Triple(AppPage.CONTACT, Icons.Filled.Call, "Book")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .smkShadow(elevation = 16.dp, isDarkSurface = true)
            .background(SmkBlack)
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (page, icon, label) ->
            val selected = currentPage == page
            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) SmkRed else Color.Transparent)
                    .clickable { onSelectPage(page) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) SmkWhite else SmkWhite75,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (selected) SmkWhite else SmkWhite75,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SmkNavigationRail(
    currentPage: AppPage,
    onSelectPage: (AppPage) -> Unit
) {
    val pages = listOf(
        Triple(AppPage.HOME, Icons.Filled.Home, "Home"),
        Triple(AppPage.ABOUT, Icons.Filled.Info, "About"),
        Triple(AppPage.SERVICES, Icons.Filled.Build, "Services"),
        Triple(AppPage.PARTS, Icons.Filled.ShoppingBag, "Parts"),
        Triple(AppPage.REVIEWS, Icons.Filled.Star, "Reviews"),
        Triple(AppPage.CONTACT, Icons.Filled.Call, "Contact")
    )
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(88.dp)
            .smkShadow(elevation = 14.dp, isDarkSurface = true)
            .background(SmkBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 16.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        pages.forEach { (page, icon, label) ->
            val selected = currentPage == page
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) SmkRed else Color.Transparent)
                    .clickable { onSelectPage(page) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) SmkWhite else SmkWhite75,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (selected) SmkWhite else SmkWhite75
                )
            }
        }
    }
}

@Composable
fun SmkDrawerContent(
    currentPage: AppPage,
    site: SiteConfig,
    userEmail: String,
    onNavigate: (AppPage) -> Unit,
    onSignOut: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val menuItems = listOf(
        Triple(AppPage.HOME, Icons.Filled.Home, "Home"),
        Triple(AppPage.ABOUT, Icons.Filled.Info, "About Us"),
        Triple(AppPage.SERVICES, Icons.Filled.Build, "Services & FAQ"),
        Triple(AppPage.PARTS, Icons.Filled.ShoppingBag, "Spare Parts Shop"),
        Triple(AppPage.REVIEWS, Icons.Filled.Star, "Reviews & Gallery"),
        Triple(AppPage.CONTACT, Icons.Filled.EventAvailable, "Contact & Booking")
    )

    ModalDrawerSheet(
        drawerContainerColor = SmkBlack,
        drawerContentColor = SmkWhite,
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SUBARU MASTER",
                            style = MaterialTheme.typography.titleLarge,
                            color = SmkWhite
                        )
                        Text(
                            text = "MECHANICS KENYA",
                            style = MaterialTheme.typography.labelLarge,
                            color = SmkRed
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close menu", tint = SmkWhite)
                    }
                }
                Box(modifier = Modifier.width(48.dp).height(4.dp).background(SmkRed))
                Spacer(Modifier.height(10.dp))

                menuItems.forEach { (page, icon, title) ->
                    val selected = currentPage == page
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (selected) SmkRed else SmkWhite12)
                            .clickable {
                                onNavigate(page)
                                onClose()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = SmkWhite, modifier = Modifier.size(20.dp))
                        Text(
                            text = title.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = SmkWhite
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${site.phone} (${site.localPhone})\n${site.location}\nPlus Code: ${site.plusCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SmkWhite75
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (site.social.facebook.isNotBlank()) {
                        Text(
                            text = "FB: ${site.social.facebookHandle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmkRed,
                            modifier = Modifier.clickable {
                                SmkUtils.openExternalUrl(context, site.social.facebook)
                            }
                        )
                    }
                    if (site.social.instagram.isNotBlank()) {
                        Text(
                            text = "IG: ${site.social.instagramHandle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmkWhite90,
                            modifier = Modifier.clickable {
                                SmkUtils.openExternalUrl(context, site.social.instagram)
                            }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SmkWhite12)
                        .clickable {
                            onNavigate(AppPage.ADMIN)
                            onClose()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ADMIN STUDIO",
                        style = MaterialTheme.typography.labelMedium,
                        color = SmkWhite75
                    )
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Open Admin Studio",
                        tint = SmkRed,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (userEmail.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SmkWhite12)
                            .clickable {
                                onClose()
                                onSignOut()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = SmkWhite75,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "SIGN OUT",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmkRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmkPageBanner(
    title: String,
    breadcrumb: String,
    subtitle: String,
    imageSlot: String = "slot://hero_service"
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(SmkBlack)
    ) {
        SmkStockImage(
            imageSlotOrPath = imageSlot,
            contentDescription = title,
            darkOverlayPercent = 72,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = "HOME / ${breadcrumb.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = SmkRed
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = SmkWhite
            )
            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.width(60.dp).height(5.dp).background(SmkRed))
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmkWhite90,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SmkCtaBanner(
    site: SiteConfig,
    onWhatsAppClick: () -> Unit,
    onBookClick: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SmkRed)
            .padding(horizontal = 20.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "IS YOUR SUBARU DUE FOR SERVICE?",
            style = MaterialTheme.typography.headlineLarge,
            color = SmkWhite
        )
        Text(
            text = "Chat directly with our workshop desk on WhatsApp or call ${site.phone} for honest advice and fast booking.",
            style = MaterialTheme.typography.bodyLarge,
            color = SmkWhite90
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SmkButton(
                text = "WhatsApp Us",
                onClick = onWhatsAppClick,
                variant = SmkButtonVariant.LIGHT_WHITE,
                modifier = Modifier.weight(1f)
            )
            SmkButton(
                text = "Call Now",
                onClick = { SmkUtils.dialPhone(context, site.phone) },
                variant = SmkButtonVariant.DARK_BLACK,
                icon = Icons.Filled.Call,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "Or schedule online in our Contact & Booking section →",
            style = MaterialTheme.typography.labelMedium,
            color = SmkWhite,
            modifier = Modifier
                .clickable(onClick = onBookClick)
                .padding(vertical = 6.dp)
        )
    }
}

@Composable
fun SmkFooter(
    site: SiteConfig,
    onNavigate: (AppPage) -> Unit,
    onOpenCredits: () -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth().background(SmkBlack)) {
        // Bold Red top accent bar (shadow-only style, no lines)
        Box(modifier = Modifier.fillMaxWidth().height(6.dp).background(SmkRed))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = site.name.uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SmkWhite
                )
                Text(
                    text = site.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmkWhite75
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "QUICK LINKS",
                        style = MaterialTheme.typography.labelLarge,
                        color = SmkRed
                    )
                    listOf(
                        AppPage.HOME to "Home",
                        AppPage.ABOUT to "About Us",
                        AppPage.SERVICES to "Services",
                        AppPage.PARTS to "Spare Parts",
                        AppPage.REVIEWS to "Reviews & Gallery",
                        AppPage.CONTACT to "Contact & Booking"
                    ).forEach { (page, label) ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SmkWhite90,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 32.dp)
                                .clickable { onNavigate(page) }
                                .padding(vertical = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "WORKSHOP DESK",
                        style = MaterialTheme.typography.labelLarge,
                        color = SmkRed
                    )
                    Text(
                        text = "${site.phone} / ${site.localPhone}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SmkWhite,
                        modifier = Modifier.clickable { SmkUtils.dialPhone(context, site.phone) }
                    )
                    Text(
                        text = site.location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SmkWhite75
                    )
                    Text(
                        text = "Plus Code: ${site.plusCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SmkWhite75
                    )
                    Text(
                        text = "Tier: ${site.priceTier}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SmkRed
                    )
                    Text(
                        text = site.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = SmkWhite75
                    )
                    if (site.social.facebook.isNotBlank()) {
                        Text(
                            text = "Facebook: ${site.social.facebookHandle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmkWhite90,
                            modifier = Modifier.clickable {
                                SmkUtils.openExternalUrl(context, site.social.facebook)
                            }
                        )
                    }
                    if (site.social.instagram.isNotBlank()) {
                        Text(
                            text = "Instagram: ${site.social.instagramHandle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmkWhite90,
                            modifier = Modifier.clickable {
                                SmkUtils.openExternalUrl(context, site.social.instagram)
                            }
                        )
                    }
                }
            }

            // Bottom utility row: Image credits + Discreet Admin link
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(SmkWhite12)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "© 2026 ${site.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SmkWhite75
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Image credits",
                        style = MaterialTheme.typography.labelMedium,
                        color = SmkWhite,
                        modifier = Modifier.clickable(onClick = onOpenCredits)
                    )
                    Text(
                        text = "Admin",
                        style = MaterialTheme.typography.labelMedium,
                        color = SmkRed,
                        modifier = Modifier.clickable { onNavigate(AppPage.ADMIN) }
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingWhatsAppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waScale"
    )
    Box(
        modifier = modifier
            .scale(pulse)
            .size(56.dp)
            .smkShadow(elevation = 16.dp, shape = CircleShape, isRedAccent = true)
            .clip(CircleShape)
            .background(SmkRed)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        WhatsAppVectorIcon(tint = SmkWhite, modifier = Modifier.size(26.dp))
    }
}

@Composable
fun LightboxDialog(
    imageSlotOrPath: String,
    caption: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SmkBlack85)
                .clickable(onClick = onDismiss)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .smkShadow(elevation = 24.dp, isDarkSurface = true)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SmkBlack)
                    .clickable(enabled = false) {}
            ) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
                    SmkStockImage(
                        imageSlotOrPath = imageSlotOrPath,
                        contentDescription = caption.ifBlank { "Enlarged workshop photo" },
                        contentScale = ContentScale.Crop,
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
                        Icon(Icons.Filled.Close, contentDescription = "Close lightbox", tint = SmkWhite)
                    }
                }
                if (caption.isNotBlank()) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SmkWhite,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ImageCreditsDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        SmkCard(elevation = 24.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "VISUAL ASSETS",
                    title = "Image Credits",
                    intro = "Placeholder workshop and parts photography bundled in this app are editorial renders for Subaru Master Mechanics Kenya. Photos uploaded by the workshop admin sync globally via Cloud Firestore."
                )
                SmkButton(
                    text = "Close",
                    onClick = onDismiss,
                    variant = SmkButtonVariant.DARK_BLACK,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
