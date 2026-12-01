package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.utils.SmkUtils
import com.example.viewmodel.CloudStreamState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactBookingScreen(
    data: SiteData,
    preselectedService: String?,
    userBookingsState: CloudStreamState<List<BookingRecord>>,
    listState: LazyListState,
    onSaveBooking: (BookingRecord) -> Unit,
    onClearPreselectedService: () -> Unit,
    onNavigate: (AppPage) -> Unit,
    onOpenCredits: () -> Unit
) {
    val context = LocalContext.current
    val serviceOptions = remember(data.services) {
        data.services.filter { it.published }.map { it.title }.ifEmpty { listOf("Full Service") }
    }
    val modelOptions = remember(data.about.models) {
        (data.about.models + "Other").distinct()
    }
    val yearOptions = remember { (2026 downTo 1995).map { it.toString() } }

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf(modelOptions.firstOrNull() ?: "Forester") }
    var customModel by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf("2016") }
    var plate by remember { mutableStateOf("") }
    var selectedService by remember(preselectedService) {
        mutableStateOf(preselectedService ?: serviceOptions.first())
    }
    LaunchedEffect(preselectedService) {
        if (preselectedService != null) {
            selectedService = preselectedService
            onClearPreselectedService()
        }
    }

    var preferredDateMillis by remember { mutableStateOf<Long?>(null) }
    var preferredDateText by remember { mutableStateOf("") }
    var timeSlot by remember { mutableStateOf("Morning (8:00 AM – 12:00 PM)") }
    var notes by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    // Errors
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var customModelError by remember { mutableStateOf<String?>(null) }

    // Confirmation Summary
    var lastBookedMessage by remember { mutableStateOf<String?>(null) }

    val todayDayName = remember {
        SimpleDateFormat("EEEE", Locale.ENGLISH).format(Date())
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(SmkWhite)
    ) {
        item {
            SmkPageBanner(
                title = "Contact & Service Booking",
                breadcrumb = "Contact",
                subtitle = "Book your Subaru inspection or repair slot in under 60 seconds.",
                imageSlot = "slot://hero_service"
            )
        }

        // Booking Form
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "BOOK A BAY",
                    title = "Service Booking Form",
                    intro = "Submit to preview your summary and open WhatsApp (${data.site.phone}) directly."
                )

                SmkCard(elevation = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SmkTextField(
                            value = fullName,
                            onValueChange = { fullName = it; nameError = null },
                            label = "Full Name *",
                            placeholder = "Your full name",
                            error = nameError
                        )

                        SmkTextField(
                            value = phone,
                            onValueChange = { phone = it; phoneError = null },
                            label = "Phone Number (Kenyan) *",
                            placeholder = "07XX XXX XXX or +254...",
                            error = phoneError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )

                        // Car Model + Year
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SmkDropdownField(
                                label = "Subaru Model *",
                                selected = selectedModel,
                                options = modelOptions,
                                onSelect = { selectedModel = it },
                                modifier = Modifier.weight(1.3f)
                            )
                            SmkDropdownField(
                                label = "Year *",
                                selected = selectedYear,
                                options = yearOptions,
                                onSelect = { selectedYear = it },
                                modifier = Modifier.weight(0.7f)
                            )
                        }

                        if (selectedModel == "Other") {
                            SmkTextField(
                                value = customModel,
                                onValueChange = { customModel = it; customModelError = null },
                                label = "Specify Subaru Model *",
                                placeholder = "e.g. Exiga / Forester SJ",
                                error = customModelError
                            )
                        }

                        SmkTextField(
                            value = plate,
                            onValueChange = { plate = it.uppercase() },
                            label = "Number Plate (Optional)",
                            placeholder = "e.g. KDK 123A"
                        )

                        SmkDropdownField(
                            label = "Service Required *",
                            selected = selectedService,
                            options = serviceOptions,
                            onSelect = { selectedService = it },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Preferred Date Selector
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "PREFERRED DATE *" + if (!data.site.allowSundayBooking) " (MON–SAT)" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (dateError != null) SmkRed else SmkBlack
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .smkShadow(
                                        elevation = if (dateError != null) 12.dp else 6.dp,
                                        isRedAccent = dateError != null
                                    )
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SmkWhite)
                                    .clickable { showDatePicker = true }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = preferredDateText.ifBlank { "Tap to choose date" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (preferredDateText.isBlank()) SmkBlack35 else SmkBlack
                                    )
                                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = SmkRed, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (dateError != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(dateError!!, style = MaterialTheme.typography.bodySmall, color = SmkRed)
                            }
                        }

                        // Time Slot Chips
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("TIME SLOT", style = MaterialTheme.typography.labelMedium, color = SmkBlack)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val slots = listOf(
                                    "Morning (8:00 AM – 12:00 PM)",
                                    "Afternoon (1:00 PM – 5:00 PM)"
                                )
                                slots.forEach { slot ->
                                    SmkChip(
                                        label = if (slot.startsWith("Morning")) "Morning" else "Afternoon",
                                        selected = timeSlot == slot,
                                        onClick = { timeSlot = slot },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        SmkTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = "Symptoms / Notes (Optional)",
                            placeholder = "Dashboard warning lights, noises, or parts needed...",
                            singleLine = false,
                            minLines = 3,
                            maxLength = 500
                        )

                        SmkButton(
                            text = "Confirm & Open WhatsApp",
                            onClick = {
                                val normPhone = SmkUtils.normalizeKenyanPhone(phone)
                                var valid = true
                                if (fullName.trim().length < 2) {
                                    nameError = "Enter your full name"
                                    valid = false
                                }
                                if (normPhone == null) {
                                    phoneError = "Enter a valid Kenyan number (07XX, 01XX, or +254...)"
                                    valid = false
                                }
                                if (selectedModel == "Other" && customModel.isBlank()) {
                                    customModelError = "Enter your Subaru model"
                                    valid = false
                                }
                                if (preferredDateText.isBlank()) {
                                    dateError = "Choose a preferred workshop date"
                                    valid = false
                                }
                                if (valid && normPhone != null) {
                                    val finalModel = if (selectedModel == "Other") customModel.trim() else selectedModel
                                    onSaveBooking(
                                        BookingRecord(
                                            fullName = fullName.trim(),
                                            phone = "+$normPhone",
                                            carModel = finalModel,
                                            carYear = selectedYear,
                                            plate = plate.trim(),
                                            service = selectedService,
                                            preferredDate = preferredDateText,
                                            timeSlot = timeSlot,
                                            notes = notes.trim()
                                        )
                                    )
                                    val msg = SmkUtils.buildBookingWhatsAppMessage(
                                        name = fullName.trim(),
                                        phoneNormalized = normPhone,
                                        model = finalModel,
                                        year = selectedYear,
                                        plate = plate.trim(),
                                        service = selectedService,
                                        date = preferredDateText,
                                        slot = timeSlot,
                                        notes = notes.trim()
                                    )
                                    lastBookedMessage = msg
                                    SmkUtils.openWhatsApp(context, data.site.whatsapp, msg)
                                }
                            },
                            variant = SmkButtonVariant.PRIMARY_RED,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Booking Confirmation + Copy Fallback
                if (lastBookedMessage != null) {
                    SmkCard(isDark = true, elevation = 16.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("BOOKING READY", style = MaterialTheme.typography.labelLarge, color = SmkRed)
                            Text(lastBookedMessage!!, style = MaterialTheme.typography.bodyMedium, color = SmkWhite)
                            SmkButton(
                                text = "Copy Booking Details",
                                onClick = {
                                    SmkUtils.copyToClipboard(context, "Booking details", lastBookedMessage!!)
                                },
                                variant = SmkButtonVariant.LIGHT_WHITE,
                                icon = Icons.Filled.ContentCopy,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                // Customer's Saved Cloud Bookings
                when (userBookingsState) {
                    is CloudStreamState.Success -> {
                        val bookings = userBookingsState.data
                        if (bookings.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "YOUR SAVED BOOKINGS (${bookings.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SmkBlack
                                )
                                bookings.forEach { b ->
                                    SmkCard(elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = b.service.uppercase(),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SmkRed
                                            )
                                            Text(
                                                text = "${b.carModel} (${b.carYear}) ${if (b.plate.isNotBlank()) "• ${b.plate}" else ""}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SmkBlack
                                            )
                                            Text(
                                                text = "${b.preferredDate} • ${b.timeSlot}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SmkBlack70
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    is CloudStreamState.Error -> {
                        Text(
                            text = "Could not load saved booking history: ${userBookingsState.message}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SmkRed
                        )
                    }
                    CloudStreamState.Loading -> Unit
                }
            }
        }

        // Right Column Equivalent: Workshop Details, Hours (Today highlighted Red), Map Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SmkBlack04)
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmkSectionHeader(
                    eyebrow = "VISIT OR CALL",
                    title = "Workshop Info & Hours"
                )

                SmkCard(elevation = 10.dp, onClick = { SmkUtils.dialPhone(context, data.site.phone) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(4.dp)).background(SmkRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = SmkWhite)
                        }
                        Column {
                            Text("PHONE & WHATSAPP", style = MaterialTheme.typography.labelSmall, color = SmkRed)
                            Text("${data.site.phone} / ${data.site.localPhone}", style = MaterialTheme.typography.titleMedium, color = SmkBlack)
                            Text(data.site.email, style = MaterialTheme.typography.bodySmall, color = SmkBlack70)
                        }
                    }
                }

                SmkCard(
                    elevation = 10.dp,
                    onClick = {
                        SmkUtils.openDirectWhatsAppLink(
                            context,
                            data.site.directWhatsappUrl,
                            data.site.whatsapp,
                            ""
                        )
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(4.dp)).background(SmkRed),
                            contentAlignment = Alignment.Center
                        ) {
                            WhatsAppVectorIcon(tint = SmkWhite, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("DIRECT WHATSAPP DESK", style = MaterialTheme.typography.labelSmall, color = SmkRed)
                            Text("Chat on Official WhatsApp Business", style = MaterialTheme.typography.titleMedium, color = SmkBlack)
                            Text("Price Tier: ${data.site.priceTier}", style = MaterialTheme.typography.bodySmall, color = SmkBlack70)
                        }
                    }
                }

                SmkCard(elevation = 10.dp, onClick = {
                    if (data.site.mapEmbed.startsWith("https://")) {
                        SmkUtils.openExternalUrl(context, data.site.mapEmbed)
                    }
                }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(4.dp)).background(SmkBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SmkWhite)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LOCATION & PLUS CODE", style = MaterialTheme.typography.labelSmall, color = SmkRed)
                            Text(data.site.location, style = MaterialTheme.typography.titleMedium, color = SmkBlack)
                            Text("Plus Code: ${data.site.plusCode} • Tap for Maps", style = MaterialTheme.typography.bodySmall, color = SmkBlack70)
                        }
                    }
                }

                SmkCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("FOLLOW US ONLINE", style = MaterialTheme.typography.labelSmall, color = SmkRed)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (data.site.social.facebook.isNotBlank()) {
                                SmkButton(
                                    text = "Facebook",
                                    onClick = { SmkUtils.openExternalUrl(context, data.site.social.facebook) },
                                    variant = SmkButtonVariant.DARK_BLACK,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (data.site.social.instagram.isNotBlank()) {
                                SmkButton(
                                    text = "Instagram",
                                    onClick = { SmkUtils.openExternalUrl(context, data.site.social.instagram) },
                                    variant = SmkButtonVariant.PRIMARY_RED,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Text(
                            text = "FB: ${data.site.social.facebookHandle}  •  IG: ${data.site.social.instagramHandle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SmkBlack70
                        )
                    }
                }

                // Opening Hours Table (shadow-only rows, today highlighted in filled red)
                SmkCard(elevation = 12.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("OPENING HOURS", style = MaterialTheme.typography.titleMedium, color = SmkBlack)
                        data.site.hours.forEach { h ->
                            val isToday = h.day.equals(todayDayName, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isToday) SmkRed else SmkBlack04)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isToday) "${h.day} (Today)" else h.day,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isToday) SmkWhite else SmkBlack
                                )
                                Text(
                                    text = if (h.closed) "Closed" else "${h.open} – ${h.close}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isToday) SmkWhite else SmkBlack70
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SmkFooter(site = data.site, onNavigate = onNavigate, onOpenCredits = onOpenCredits)
        }
    }

    if (showDatePicker) {
        val todayStartMillis = remember {
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = preferredDateMillis ?: todayStartMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    if (utcTimeMillis < todayStartMillis) return false
                    if (!data.site.allowSundayBooking) {
                        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = utcTimeMillis
                        }
                        if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) return false
                    }
                    return true
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = datePickerState.selectedDateMillis
                        if (picked != null) {
                            preferredDateMillis = picked
                            preferredDateText = SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH).format(Date(picked))
                            dateError = null
                        }
                        showDatePicker = false
                    }
                ) { Text("SELECT", color = SmkRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("CANCEL", color = SmkBlack) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun SmkDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = SmkBlack)
        Spacer(Modifier.height(6.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .smkShadow(elevation = 6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SmkWhite)
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmkBlack,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = SmkRed)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = SmkWhite
            ) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt, color = if (opt == selected) SmkRed else SmkBlack) },
                        onClick = {
                            onSelect(opt)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
