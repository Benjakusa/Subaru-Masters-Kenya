package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppPage
import com.example.model.SiteData
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.utils.SmkUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    data: SiteData,
    listState: LazyListState,
    onNavigate: (AppPage) -> Unit,
    onOpenCredits: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(SmkWhite)
    ) {
        item {
            SmkPageBanner(
                title = "Subaru Master Mechanics Kenya",
                breadcrumb = "About",
                subtitle = "Mechanical, electrical & bodywork specialists on Academy Rd, Lang'ata (serving Lang'ata & Karen) • Price tier: $$",
                imageSlot = "slot://workshop_bay"
            )
        }

        // Our Story + Image Collage
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1.2f)) {
                        SmkStockImage(
                            imageSlotOrPath = "slot://workshop_bay",
                            contentDescription = "Subaru Forester lifted in service bay",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .smkShadow(elevation = 14.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                                .clip(AngledCornerShape)
                                .background(SmkRed)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "10+ YEARS",
                                style = MaterialTheme.typography.labelLarge,
                                color = SmkWhite
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(0.8f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmkStockImage(
                            imageSlotOrPath = "slot://hero_engine",
                            contentDescription = "Subaru boxer engine diagnostics",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .smkShadow(elevation = 10.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        SmkStockImage(
                            imageSlotOrPath = "slot://hero_parts",
                            contentDescription = "Subaru spare parts counter",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .smkShadow(elevation = 10.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                SmkSectionHeader(
                    eyebrow = "OUR STORY",
                    title = data.about.heading
                )

                Text(
                    text = data.about.story,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SmkBlack
                )
            }
        }

        // Mission, Vision, Values
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SmkBlack04)
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "MISSION & VALUES",
                    title = "How We Work Every Day"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SmkCard(elevation = 12.dp, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("MISSION", style = MaterialTheme.typography.labelLarge, color = SmkRed)
                            Text(data.about.mission, style = MaterialTheme.typography.bodyMedium, color = SmkBlack)
                        }
                    }
                    SmkCard(elevation = 12.dp, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("VISION", style = MaterialTheme.typography.labelLarge, color = SmkRed)
                            Text(data.about.vision, style = MaterialTheme.typography.bodyMedium, color = SmkBlack)
                        }
                    }
                }

                data.about.values.forEach { value ->
                    SmkCard(elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = value.title.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = SmkBlack
                            )
                            Text(
                                text = value.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SmkBlack70
                            )
                        }
                    }
                }
            }
        }

        // Why Subaru owners choose us (6-item checklist)
        item {
            val reasons = listOf(
                "Dedicated Subaru general repair garage: mechanical, electrical & body works",
                "Genuine parts + low-mileage ex-Japan engines & gearboxes with East Africa delivery",
                "Flat-bed recovery through to full engine swap & running restoration",
                "Electric-to-hydraulic steering conversions & precision brake rotor skimming",
                "Full accident panel beating, colour-matched spray painting, buffing & polishing",
                "Competitive mid-range ($$) specialist quotes sent directly to your WhatsApp"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "WHY CHOOSE US",
                    title = "Six Reasons Owners Trust SMK"
                )
                reasons.forEach { reason ->
                    SmkCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(SmkRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = SmkWhite, modifier = Modifier.size(14.dp))
                            }
                            Text(reason, style = MaterialTheme.typography.bodyMedium, color = SmkBlack)
                        }
                    }
                }
            }
        }

        // StatsBand
        item {
            StatsBandSection(stats = data.site.stats)
        }

        // Team Cards (with Sample badge when tagged)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "SPECIALIST CREW",
                    title = "Workshop Team"
                )
                data.team.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { member ->
                            SmkCard(elevation = 10.dp, modifier = Modifier.weight(1f)) {
                                Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                                    SmkStockImage(
                                        imageSlotOrPath = member.photo,
                                        contentDescription = member.name,
                                        duotoneTint = true,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (member.isSample) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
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
                                }
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        member.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                        color = SmkBlack
                                    )
                                    Text(
                                        member.role,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SmkRed
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Models we service (shadowed chips)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SmkBlack04)
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "CHASSIS & MODEL COVERAGE",
                    title = "Subaru Models We Service",
                    intro = "Highlighting Impreza (GC8, GG2, GH2, 22B), Forester (SF, SG, SH), Legacy & Outback (BP5, BP9, BS9) & more."
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    data.about.models.forEach { model ->
                        SmkChip(
                            label = model,
                            selected = false,
                            onClick = { onNavigate(AppPage.PARTS) }
                        )
                    }
                }
            }
        }

        item {
            SmkCtaBanner(
                site = data.site,
                onWhatsAppClick = {
                    SmkUtils.openWhatsApp(context, data.site.whatsapp, "${data.site.greeting}, I'd like to talk to your team.")
                },
                onBookClick = { onNavigate(AppPage.CONTACT) }
            )
        }

        item {
            SmkFooter(site = data.site, onNavigate = onNavigate, onOpenCredits = onOpenCredits)
        }
    }
}
