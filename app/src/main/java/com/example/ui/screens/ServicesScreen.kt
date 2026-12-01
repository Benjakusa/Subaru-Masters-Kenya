package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.utils.SmkUtils

@Composable
fun ServicesScreen(
    data: SiteData,
    listState: LazyListState,
    onNavigate: (AppPage) -> Unit,
    onBookService: (String) -> Unit,
    onOpenCredits: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedFaqIndex by remember { mutableStateOf<Int?>(0) }

    val filteredServices = remember(data.services, selectedCategory) {
        data.services
            .filter { it.published }
            .sortedBy { it.order }
            .filter { selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(SmkWhite)
    ) {
        item {
            SmkPageBanner(
                title = "4 Specialist Service Pillars",
                breadcrumb = "Services",
                subtitle = "Routine maintenance & diagnostics, engine & transmission, suspension/brakes/steering, and electrical & bodywork.",
                imageSlot = "slot://hero_service"
            )
        }

        // Intro + Category Filter Tabs
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "FOUR SERVICE PILLARS",
                    title = "Select a Service Pillar",
                    intro = "Serving Lang'ata, Karen, and Nairobi from Academy Road (MQ73+368) • Price Tier: $$."
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SERVICE_CATEGORIES.forEach { cat ->
                        SmkChip(
                            label = cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }
        }

        // Service Cards
        items(filteredServices.size, key = { filteredServices[it].id }) { idx ->
            val service = filteredServices[idx]
            ServiceDetailCard(
                service = service,
                onBookClick = { onBookService(service.title) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        // How it works + Pricing Note
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SmkCard(isDark = true, elevation = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "PRICE TIER: $$ (COMPETITIVE SPECIALIST)",
                            style = MaterialTheme.typography.labelLarge,
                            color = SmkRed
                        )
                        Text(
                            text = "Mid-range specialist pricing with genuine parts & ex-Japan options.",
                            style = MaterialTheme.typography.titleLarge,
                            color = SmkWhite
                        )
                        Text(
                            text = "Send your chassis code (e.g. GC8, GG2, GH2, SF, SG, SH, BP5, BP9, BS9) on WhatsApp for a fast KES estimate or flat-bed recovery quote.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SmkWhite75
                        )
                        SmkButton(
                            text = "WhatsApp Direct (+254 743 216 316)",
                            onClick = {
                                SmkUtils.openDirectWhatsAppLink(
                                    context,
                                    data.site.directWhatsappUrl,
                                    data.site.whatsapp,
                                    "${data.site.greeting}, I'd like an estimate for Subaru service."
                                )
                            },
                            variant = SmkButtonVariant.PRIMARY_RED
                        )
                    }
                }
            }
        }

        // FAQ Accordion (One open at a time)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SmkBlack04)
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "FREQUENT QUESTIONS",
                    title = "Service & Repair FAQ"
                )
                data.faq.forEachIndexed { idx, faq ->
                    val isOpen = expandedFaqIndex == idx
                    SmkCard(
                        elevation = if (isOpen) 14.dp else 8.dp,
                        onClick = { expandedFaqIndex = if (isOpen) null else idx },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 40.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = faq.q,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                    color = if (isOpen) SmkRed else SmkBlack,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (isOpen) "Collapse" else "Expand",
                                    tint = if (isOpen) SmkRed else SmkBlack
                                )
                            }
                            AnimatedVisibility(visible = isOpen) {
                                Text(
                                    text = faq.a,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SmkBlack70,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SmkCtaBanner(
                site = data.site,
                onWhatsAppClick = {
                    SmkUtils.openWhatsApp(
                        context,
                        data.site.whatsapp,
                        "${data.site.greeting}, I'd like to book a service."
                    )
                },
                onBookClick = { onNavigate(AppPage.CONTACT) }
            )
        }

        item {
            SmkFooter(site = data.site, onNavigate = onNavigate, onOpenCredits = onOpenCredits)
        }
    }
}

@Composable
private fun ServiceDetailCard(
    service: ServiceItem,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SmkCard(elevation = 12.dp, modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
            SmkStockImage(
                imageSlotOrPath = service.image,
                contentDescription = service.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(AngledCornerShape)
                    .background(SmkRed)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = service.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = SmkWhite
                )
            }
        }

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = service.title.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = SmkBlack
            )
            Text(
                text = service.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = SmkBlack70
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "WHAT'S INCLUDED",
                    style = MaterialTheme.typography.labelSmall,
                    color = SmkRed
                )
                service.included.take(3).forEach { bullet ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(SmkBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = SmkWhite, modifier = Modifier.size(11.dp))
                        }
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodySmall,
                            color = SmkBlack
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            SmkButton(
                text = "Book This Service",
                onClick = onBookClick,
                variant = SmkButtonVariant.PRIMARY_RED,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
