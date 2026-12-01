package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Shadow-only elevation modifier (zero borders, zero outlines).
 * On dark surfaces uses white/red glow so cards remain visibly lifted.
 */
fun Modifier.smkShadow(
    elevation: Dp = 12.dp,
    shape: Shape = RoundedCornerShape(4.dp),
    isDarkSurface: Boolean = false,
    isRedAccent: Boolean = false
): Modifier {
    val ambient = when {
        isRedAccent -> SmkRed40
        isDarkSurface -> SmkWhite20
        else -> SmkBlack24
    }
    val spot = when {
        isRedAccent -> SmkRed85
        isDarkSurface -> SmkRed28
        else -> SmkBlack35
    }
    return this.shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = ambient,
        spotColor = spot
    )
}

/**
 * Angled automotive clip-path shape matching the Car Shire / SMK aesthetic.
 */
val AngledCornerShape: Shape = GenericShape { size, _ ->
    val cut = size.height * 0.24f
    moveTo(cut, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - cut, size.height)
    lineTo(0f, size.height)
    close()
}

val AngledBottomBannerShape: Shape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height * 0.88f)
    lineTo(0f, size.height)
    close()
}

enum class SmkButtonVariant { PRIMARY_RED, DARK_BLACK, LIGHT_WHITE }

@Composable
fun SmkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: SmkButtonVariant = SmkButtonVariant.PRIMARY_RED,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "btnScale")

    val bg = when (variant) {
        SmkButtonVariant.PRIMARY_RED -> SmkRed
        SmkButtonVariant.DARK_BLACK -> SmkBlack
        SmkButtonVariant.LIGHT_WHITE -> SmkWhite
    }
    val fg = when (variant) {
        SmkButtonVariant.PRIMARY_RED -> SmkWhite
        SmkButtonVariant.DARK_BLACK -> SmkWhite
        SmkButtonVariant.LIGHT_WHITE -> SmkBlack
    }

    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = if (compact) 44.dp else 48.dp)
            .smkShadow(
                elevation = if (pressed) 3.dp else 12.dp,
                shape = shape,
                isRedAccent = variant == SmkButtonVariant.PRIMARY_RED
            )
            .clip(shape)
            .background(if (enabled) bg else SmkBlack24)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = fg),
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = if (compact) 16.dp else 22.dp, vertical = if (compact) 10.dp else 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (compact) 13.sp else 14.sp
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SmkCard(
    modifier: Modifier = Modifier,
    isDark: Boolean = false,
    elevation: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(4.dp)
    val bg = if (isDark) SmkBlack else SmkWhite
    val baseModifier = modifier
        .smkShadow(elevation = elevation, shape = shape, isDarkSurface = isDark)
        .clip(shape)
        .background(bg)
        .let { mod ->
            if (onClick != null) mod.clickable(onClick = onClick) else mod
        }
    Column(modifier = baseModifier, content = content)
}

@Composable
fun SmkSectionHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    intro: String = "",
    onDarkBackground: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = SmkRed
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.headlineLarge,
            color = if (onDarkBackground) SmkWhite else SmkBlack
        )
        Spacer(Modifier.height(10.dp))
        // 60x5dp filled red block (never a line)
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(5.dp)
                .background(SmkRed)
        )
        if (intro.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = intro,
                style = MaterialTheme.typography.bodyLarge,
                color = if (onDarkBackground) SmkWhite75 else SmkBlack70
            )
        }
    }
}

@Composable
fun SmkChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDark: Boolean = false
) {
    val shape = RoundedCornerShape(4.dp)
    val bg = when {
        selected -> SmkRed
        onDark -> SmkBlack
        else -> SmkWhite
    }
    val fg = when {
        selected -> SmkWhite
        onDark -> SmkWhite
        else -> SmkBlack
    }
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .smkShadow(
                elevation = if (selected) 10.dp else 6.dp,
                shape = shape,
                isDarkSurface = onDark && !selected,
                isRedAccent = selected
            )
            .clip(shape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SmkCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val boxShape = RoundedCornerShape(3.dp)
        Box(
            modifier = Modifier
                .size(22.dp)
                .smkShadow(
                    elevation = if (checked) 8.dp else 4.dp,
                    shape = boxShape,
                    isRedAccent = checked
                )
                .clip(boxShape)
                .background(if (checked) SmkRed else SmkWhite),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = SmkWhite,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = SmkBlack
        )
    }
}

/**
 * Shadow-only TextField (no borders, no outlines).
 * Focus state and error state use neutral box-shadows without red glow.
 */
@Composable
fun SmkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLength: Int? = null,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(4.dp)
    val shadowColor = when {
        error != null -> SmkBlack35
        focused -> SmkBlack35
        else -> SmkBlack24
    }
    val shadowElev = if (focused || error != null) 14.dp else 6.dp

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = if (error != null) SmkRed else SmkBlack
            )
            if (maxLength != null) {
                Text(
                    text = "${value.length}/$maxLength",
                    style = MaterialTheme.typography.bodySmall,
                    color = SmkBlack55
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (singleLine) 48.dp else 96.dp)
                .shadow(
                    elevation = shadowElev,
                    shape = shape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                )
                .clip(shape)
                .background(SmkWhite)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmkBlack35
                )
            }
            BasicTextField(
                value = value,
                onValueChange = { next ->
                    if (maxLength == null || next.length <= maxLength) {
                        onValueChange(next)
                    }
                },
                singleLine = singleLine,
                minLines = minLines,
                textStyle = TextStyle(
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    color = SmkBlack
                ),
                cursorBrush = SolidColor(SmkBlack),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = keyboardOptions,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
            )
        }
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = SmkRed
            )
        }
    }
}

/**
 * Renders *word* in red inside hero headlines.
 */
@Composable
fun HighlightedHeadline(
    rawHeadline: String,
    style: TextStyle,
    baseColor: Color = SmkWhite,
    modifier: Modifier = Modifier
) {
    val annotated = remember(rawHeadline, baseColor) {
        buildAnnotatedString {
            val regex = Regex("\\*([^*]+)\\*")
            var lastIdx = 0
            for (match in regex.findAll(rawHeadline)) {
                if (match.range.first > lastIdx) {
                    withStyle(SpanStyle(color = baseColor)) {
                        append(rawHeadline.substring(lastIdx, match.range.first))
                    }
                }
                withStyle(SpanStyle(color = SmkRed)) {
                    append(match.groupValues[1])
                }
                lastIdx = match.range.last + 1
            }
            if (lastIdx < rawHeadline.length) {
                withStyle(SpanStyle(color = baseColor)) {
                    append(rawHeadline.substring(lastIdx))
                }
            }
        }
    }
    Text(
        text = annotated,
        style = style,
        modifier = modifier
    )
}

/**
 * Renders bundled slot drawables, admin-picked local images, or a black-and-red fallback art block.
 */
@Composable
fun SmkStockImage(
    imageSlotOrPath: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    duotoneTint: Boolean = false,
    darkOverlayPercent: Int = 0
) {
    val drawableRes = remember(imageSlotOrPath) {
        when (imageSlotOrPath.trim()) {
            "slot://hero_service" -> R.drawable.img_hero_service
            "slot://hero_parts" -> R.drawable.img_hero_parts
            "slot://hero_engine" -> R.drawable.img_hero_engine
            "slot://workshop_bay" -> R.drawable.img_workshop_bay
            else -> null
        }
    }

    var localBitmap by remember(imageSlotOrPath) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(imageSlotOrPath) {
        val trimmed = imageSlotOrPath.trim()
        localBitmap = when {
            trimmed.startsWith("local://") -> withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(trimmed.removePrefix("local://"))
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
                }.getOrNull()
            }
            trimmed.startsWith("data:image/", ignoreCase = true) -> withContext(Dispatchers.IO) {
                runCatching {
                    val commaIdx = trimmed.indexOf(',')
                    if (commaIdx >= 0) {
                        val b64 = trimmed.substring(commaIdx + 1)
                        val bytes = Base64.decode(b64, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                    } else null
                }.getOrNull()
            }
            trimmed.startsWith("https://", ignoreCase = true) -> withContext(Dispatchers.IO) {
                runCatching {
                    val conn = (URL(trimmed).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 5000
                        readTimeout = 5000
                        instanceFollowRedirects = true
                    }
                    try {
                        if (conn.responseCode in 200..299) {
                            conn.inputStream.use { stream ->
                                val bytes = stream.readBytes()
                                if (bytes.size <= 3 * 1024 * 1024) {
                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                                } else null
                            }
                        } else null
                    } finally {
                        conn.disconnect()
                    }
                }.getOrNull()
            }
            else -> null
        }
    }

    val colorFilter = remember(duotoneTint) {
        if (duotoneTint) {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.25f) })
        } else null
    }

    Box(modifier = modifier.background(SmkBlack)) {
        when {
            drawableRes != null -> {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            localBitmap != null -> {
                Image(
                    bitmap = localBitmap!!,
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                // Clean geometric black & red placeholder (zero broken images)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics {
                            if (contentDescription != null) {
                                this.contentDescription = contentDescription
                            }
                        }
                ) {
                    drawRect(SmkBlack)
                    drawLine(
                        color = SmkRed,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, 0f),
                        strokeWidth = 6f
                    )
                    drawCircle(
                        color = SmkRed28,
                        radius = size.minDimension * 0.25f,
                        style = Stroke(width = 4f)
                    )
                }
            }
        }

        if (duotoneTint) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SmkRed.copy(alpha = 0.16f))
            )
        }

        if (darkOverlayPercent > 0) {
            val alpha = (darkOverlayPercent.coerceIn(0, 90) / 100f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SmkBlack.copy(alpha = (alpha * 0.7f).coerceIn(0f, 0.9f)),
                                SmkBlack.copy(alpha = alpha)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun StarRatingBar(
    rating: Int,
    modifier: Modifier = Modifier,
    interactive: Boolean = false,
    onRatingChanged: ((Int) -> Unit)? = null,
    starSize: Dp = 20.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        (1..5).forEach { idx ->
            val filled = idx <= rating
            val starModifier = if (interactive && onRatingChanged != null) {
                Modifier
                    .size(44.dp)
                    .clickable { onRatingChanged(idx) }
                    .padding(8.dp)
            } else {
                Modifier.size(starSize)
            }
            Box(modifier = starModifier, contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (interactive) "Rate $idx stars" else null,
                    tint = if (filled) SmkRed else SmkBlack35,
                    modifier = Modifier.size(starSize)
                )
            }
        }
    }
}

@Composable
fun CountUpStat(
    valueText: String,
    label: String,
    modifier: Modifier = Modifier,
    isSample: Boolean = false
) {
    val numericPart = remember(valueText) {
        valueText.filter { it.isDigit() }.toIntOrNull()
    }
    val suffix = remember(valueText) {
        valueText.filter { !it.isDigit() && it != ',' }
    }
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(valueText) { started = true }
    val animated by animateIntAsState(
        targetValue = if (started && numericPart != null) numericPart else 0,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "countUp"
    )
    val display = remember(animated, valueText) {
        if (numericPart != null) {
            val formatted = java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(animated)
            "$formatted$suffix"
        } else valueText
    }

    Column(
        modifier = modifier.padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = display,
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
            color = SmkRed
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = SmkWhite
        )
        if (isSample) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "SAMPLE",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = SmkWhite75
            )
        }
    }
}
