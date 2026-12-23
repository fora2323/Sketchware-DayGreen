package org.sketchware.daygreen.main.dialogs

import a.a.a.wq
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import org.sketchware.daygreen.colorpicker.ComposeColorPickerSheet
import org.sketchware.daygreen.settings.isAppDarkTheme
import pro.sketchware.R
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

data class IconCreatorResult(
    val previewBitmap: Bitmap,
    val isAdaptive: Boolean,
)

private val ICON_BG_COLORS = listOf(
    0xFF25A778.toInt(),
    0xFF0B6E4F.toInt(),
    0xFF1976D2.toInt(),
    0xFF00ACC1.toInt(),
    0xFF6200EE.toInt(),
    0xFFAB47BC.toInt(),
    0xFFD32F2F.toInt(),
    0xFFF57C00.toInt(),
    0xFFFFB300.toInt(),
    0xFFC2185B.toInt(),
    0xFF263238.toInt(),
    0xFF121212.toInt(),
)

private val ICON_FG_COLORS = listOf(
    0xFFFFFFFF.toInt(),
    0xFF121212.toInt(),
    0xFFB9F6CA.toInt(),
    0xFFFFE082.toInt(),
    0xFF80D8FF.toInt(),
    0xFFF48FB1.toInt(),
)

private val ICON_GLYPHS = listOf(
    R.drawable.ic_mtrl_android,
    R.drawable.ic_mtrl_code,
    R.drawable.ic_mtrl_settings,
    R.drawable.ic_mtrl_folder,
    R.drawable.ic_mtrl_add,
    R.drawable.ic_mtrl_version_control,
    R.drawable.ic_sketchware_24,
)

private val GRADIENT_DIRECTIONS = listOf(
    "Vertical",
    "Horizontal",
    "Diagonal",
    "Reverse",
)

private val MIPMAP_SIZES = listOf(
    "mipmap-mdpi" to 48,
    "mipmap-hdpi" to 72,
    "mipmap-xhdpi" to 96,
    "mipmap-xxhdpi" to 144,
    "mipmap-xxxhdpi" to 192,
)

private val ADAPTIVE_SIZES = listOf(
    "mipmap-mdpi" to 108,
    "mipmap-hdpi" to 162,
    "mipmap-xhdpi" to 216,
    "mipmap-xxhdpi" to 324,
    "mipmap-xxxhdpi" to 432,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconCreatorDialog(
    scId: String,
    initialAdaptive: Boolean,
    sheetColor: Color,
    onDismiss: () -> Unit,
    onApply: (IconCreatorResult) -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val dark = isAppDarkTheme()
    val cardColor = colorResource(
        if (dark) {
            R.color.md_theme_dark_surface_container
        } else {
            R.color.md_theme_light_surface_container
        }
    )
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var bgMode by remember { mutableIntStateOf(1) }
    var bgStartColor by remember { mutableIntStateOf(ICON_BG_COLORS[0]) }
    var bgEndColor by remember { mutableIntStateOf(ICON_BG_COLORS[1]) }
    var gradientDir by remember { mutableIntStateOf(2) }
    var gradientAngle by remember { mutableFloatStateOf(45f) }
    var gradientStartStop by remember { mutableFloatStateOf(0f) }
    var gradientEndStop by remember { mutableFloatStateOf(1f) }

    var fgMode by remember { mutableIntStateOf(0) }
    var selectedGlyph by remember { mutableIntStateOf(ICON_GLYPHS[0]) }
    var fgTintColor by remember { mutableIntStateOf(ICON_FG_COLORS[0]) }
    var iconText by remember { mutableStateOf("SW") }
    var selectedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var shapeMode by remember { mutableIntStateOf(0) }
    var cornerRadiusRatio by remember { mutableFloatStateOf(0.22f) }
    var iconScale by remember { mutableFloatStateOf(0.58f) }
    var iconRotation by remember { mutableFloatStateOf(0f) }
    var isAdaptive by remember { mutableStateOf(initialAdaptive) }
    var isGenerating by remember { mutableStateOf(false) }

    var pickingTarget by remember { mutableIntStateOf(0) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    selectedImageBitmap = BitmapFactory.decodeStream(stream)
                    fgMode = 2
                }
            } catch (_: Exception) {
            }
        }
    }

    val previewBitmap = remember(
        bgMode,
        bgStartColor,
        bgEndColor,
        gradientAngle,
        gradientStartStop,
        gradientEndStop,
        fgMode,
        selectedGlyph,
        fgTintColor,
        iconText,
        selectedImageBitmap,
        shapeMode,
        cornerRadiusRatio,
        iconScale,
        iconRotation,
    ) {
        renderLauncherBitmap(
            context = context,
            sizePx = 224,
            bgMode = bgMode,
            bgStartColor = bgStartColor,
            bgEndColor = bgEndColor,
            gradientAngle = gradientAngle,
            gradientStartStop = gradientStartStop,
            gradientEndStop = gradientEndStop,
            fgMode = fgMode,
            glyphRes = selectedGlyph,
            fgTintColor = fgTintColor,
            textValue = iconText,
            customImage = selectedImageBitmap,
            shapeMode = shapeMode,
            cornerRadiusRatio = cornerRadiusRatio,
            iconScale = iconScale,
            iconRotation = iconRotation,
        )
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isGenerating) onDismiss() },
        sheetState = sheetState,
        containerColor = sheetColor,
        contentColor = colors.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        ApplyBottomSheetNavScrim()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = "Icon Creator",
                    color = colors.onSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Customize launcher icon and adaptive mipmaps",
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(90.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = sheetColor,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(76.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { imagePicker.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (selectedImageBitmap == null) "Pick image" else "Change image")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = fgMode == 0,
                                onClick = { fgMode = 0 },
                                label = { Text("Glyph", fontSize = 12.sp) },
                            )
                            FilterChip(
                                selected = fgMode == 1,
                                onClick = { fgMode = 1 },
                                label = { Text("Text", fontSize = 12.sp) },
                            )
                            if (selectedImageBitmap != null) {
                                FilterChip(
                                    selected = fgMode == 2,
                                    onClick = { fgMode = 2 },
                                    label = { Text("Img", fontSize = 12.sp) },
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Background",
                        color = colors.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = bgMode == 0,
                            onClick = { bgMode = 0 },
                            label = { Text("Solid") },
                        )
                        FilterChip(
                            selected = bgMode == 1,
                            onClick = { bgMode = 1 },
                            label = { Text("Linear") },
                        )
                        FilterChip(
                            selected = bgMode == 2,
                            onClick = { bgMode = 2 },
                            label = { Text("Radial") },
                        )
                    }
                    Text(
                        text = if (bgMode == 0) "Color" else "Start color",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    ColorSwatchRowWithPicker(
                        colorsList = ICON_BG_COLORS,
                        selectedColor = bgStartColor,
                        onSelect = { bgStartColor = it },
                        onOpenPicker = { pickingTarget = 1 },
                    )
                    if (bgMode != 0) {
                        Text(
                            text = "End color",
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        ColorSwatchRowWithPicker(
                            colorsList = ICON_BG_COLORS,
                            selectedColor = bgEndColor,
                            onSelect = { bgEndColor = it },
                            onOpenPicker = { pickingTarget = 2 },
                        )
                        if (bgMode == 1) {
                            Text(
                                text = "Direction",
                                color = colors.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                GRADIENT_DIRECTIONS.forEachIndexed { index, label ->
                                    FilterChip(
                                        selected = gradientDir == index,
                                        onClick = {
                                            gradientDir = index
                                            gradientAngle = when (index) {
                                                0 -> 90f
                                                1 -> 0f
                                                3 -> 135f
                                                else -> 45f
                                            }
                                        },
                                        label = { Text(label) },
                                    )
                                }
                            }
                            Text(
                                text = "Angle (${gradientAngle.toInt()}°)",
                                color = colors.onSurfaceVariant,
                                fontSize = 12.sp,
                            )
                            Slider(
                                value = gradientAngle,
                                onValueChange = {
                                    gradientAngle = it
                                    gradientDir = -1
                                },
                                valueRange = 0f..360f,
                            )
                        }
                        Text(
                            text = "Start position (${(gradientStartStop * 100).toInt()}%)",
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        )
                        Slider(
                            value = gradientStartStop,
                            onValueChange = {
                                gradientStartStop = it.coerceAtMost(gradientEndStop - 0.05f)
                            },
                            valueRange = 0f..0.95f,
                        )
                        Text(
                            text = "End position (${(gradientEndStop * 100).toInt()}%)",
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        )
                        Slider(
                            value = gradientEndStop,
                            onValueChange = {
                                gradientEndStop = it.coerceAtLeast(gradientStartStop + 0.05f)
                            },
                            valueRange = 0.05f..1f,
                        )
                    }
                }
            }

            if (fgMode != 2) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardColor,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Foreground",
                            color = colors.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (fgMode == 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ICON_GLYPHS.forEach { glyph ->
                                    val selected = selectedGlyph == glyph
                                    Surface(
                                        onClick = { selectedGlyph = glyph },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) colors.primaryContainer else sheetColor,
                                        border = if (selected) BorderStroke(1.5.dp, colors.primary) else null,
                                        modifier = Modifier.size(44.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(glyph),
                                                contentDescription = null,
                                                tint = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = iconText,
                                onValueChange = { if (it.length <= 3) iconText = it.uppercase() },
                                label = { Text("Icon text (max 3 chars)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Text(
                            text = "Tint color",
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        ColorSwatchRowWithPicker(
                            colorsList = ICON_FG_COLORS,
                            selectedColor = fgTintColor,
                            onSelect = { fgTintColor = it },
                            onOpenPicker = { pickingTarget = 3 },
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Shape & Transform",
                        color = colors.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = shapeMode == 0,
                            onClick = { shapeMode = 0 },
                            label = { Text("Rounded") },
                        )
                        FilterChip(
                            selected = shapeMode == 1,
                            onClick = { shapeMode = 1 },
                            label = { Text("Circle") },
                        )
                        FilterChip(
                            selected = shapeMode == 2,
                            onClick = { shapeMode = 2 },
                            label = { Text("Square") },
                        )
                    }
                    if (shapeMode == 0) {
                        Text(
                            text = "Corner radius (${(cornerRadiusRatio * 100).toInt()}%)",
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        )
                        Slider(
                            value = cornerRadiusRatio,
                            onValueChange = { cornerRadiusRatio = it },
                            valueRange = 0.05f..0.45f,
                        )
                    }
                    Text(
                        text = "Foreground scale (${(iconScale * 100).toInt()}%)",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    )
                    Slider(
                        value = iconScale,
                        onValueChange = { iconScale = it },
                        valueRange = 0.3f..0.95f,
                    )
                    Text(
                        text = "Rotation (${iconRotation.toInt()}°)",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    )
                    Slider(
                        value = iconRotation,
                        onValueChange = { iconRotation = it },
                        valueRange = -180f..180f,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isAdaptive = !isAdaptive }
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Adaptive icon",
                                color = colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "Generate foreground, background, and monochrome mipmaps",
                                color = colors.onSurfaceVariant,
                                fontSize = 12.sp,
                            )
                        }
                        Switch(
                            checked = isAdaptive,
                            onCheckedChange = { isAdaptive = it },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { if (!isGenerating) onDismiss() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Cancel")
                }
                Button(
                    enabled = !isGenerating,
                    onClick = {
                        isGenerating = true
                        val savedBgMode = bgMode
                        val savedBgStart = bgStartColor
                        val savedBgEnd = bgEndColor
                        val savedAngle = gradientAngle
                        val savedStartStop = gradientStartStop
                        val savedEndStop = gradientEndStop
                        val savedFgMode = fgMode
                        val savedGlyph = selectedGlyph
                        val savedFgTint = fgTintColor
                        val savedText = iconText
                        val savedImg = selectedImageBitmap
                        val savedShape = shapeMode
                        val savedCorner = cornerRadiusRatio
                        val savedScale = iconScale
                        val savedRotation = iconRotation
                        val savedAdaptive = isAdaptive
                        Executors.newSingleThreadExecutor().execute {
                            val resultBitmap = generateAndSaveTempIcons(
                                context = context,
                                scId = scId,
                                bgMode = savedBgMode,
                                bgStartColor = savedBgStart,
                                bgEndColor = savedBgEnd,
                                gradientAngle = savedAngle,
                                gradientStartStop = savedStartStop,
                                gradientEndStop = savedEndStop,
                                fgMode = savedFgMode,
                                glyphRes = savedGlyph,
                                fgTintColor = savedFgTint,
                                textValue = savedText,
                                customImage = savedImg,
                                shapeMode = savedShape,
                                cornerRadiusRatio = savedCorner,
                                iconScale = savedScale,
                                iconRotation = savedRotation,
                                isAdaptive = savedAdaptive,
                            )
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                isGenerating = false
                                onApply(IconCreatorResult(resultBitmap, savedAdaptive))
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary,
                        )
                    } else {
                        Text("Apply")
                    }
                }
            }
        }
    }

    if (pickingTarget != 0) {
        val currentPick = when (pickingTarget) {
            1 -> bgStartColor
            2 -> bgEndColor
            else -> fgTintColor
        }
        ComposeColorPickerSheet(
            initialColor = currentPick,
            onDismiss = { pickingTarget = 0 },
            onColorSelected = { colorInt, _ ->
                when (pickingTarget) {
                    1 -> bgStartColor = colorInt
                    2 -> bgEndColor = colorInt
                    3 -> fgTintColor = colorInt
                }
                pickingTarget = 0
            },
        )
    }
}

@Composable
private fun ColorSwatchRowWithPicker(
    colorsList: List<Int>,
    selectedColor: Int,
    onSelect: (Int) -> Unit,
    onOpenPicker: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onOpenPicker,
            shape = RoundedCornerShape(8.dp),
            color = colors.primaryContainer,
            border = BorderStroke(1.dp, colors.primary),
            modifier = Modifier.size(34.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Colorize,
                    contentDescription = "Custom color",
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        colorsList.forEach { colorInt ->
            val selected = selectedColor == colorInt
            Surface(
                onClick = { onSelect(colorInt) },
                shape = RoundedCornerShape(6.dp),
                color = Color(colorInt),
                border = if (selected) {
                    BorderStroke(3.dp, colors.onSurface)
                } else {
                    BorderStroke(1.dp, colors.onSurface.copy(alpha = 0.2f))
                },
                modifier = Modifier.size(34.dp),
            ) {}
        }
    }
}

private fun createBackgroundPaint(
    sizePx: Int,
    bgMode: Int,
    bgStartColor: Int,
    bgEndColor: Int,
    gradientAngle: Float,
    gradientStartStop: Float,
    gradientEndStop: Float,
): Paint {
    val s = sizePx.toFloat()
    val rad = Math.toRadians(gradientAngle.toDouble())
    val dx = Math.cos(rad).toFloat()
    val dy = Math.sin(rad).toFloat()
    val cx = s / 2f
    val cy = s / 2f
    val halfSpan = s / 2f
    val startX = cx - dx * halfSpan
    val startY = cy - dy * halfSpan
    val endX = cx + dx * halfSpan
    val endY = cy + dy * halfSpan
    val stops = floatArrayOf(gradientStartStop.coerceIn(0f, 0.95f), gradientEndStop.coerceIn(0.05f, 1f))
    val gradColors = intArrayOf(bgStartColor, bgEndColor)

    return Paint(Paint.ANTI_ALIAS_FLAG).apply {
        when (bgMode) {
            1 -> {
                shader = LinearGradient(
                    startX,
                    startY,
                    endX,
                    endY,
                    gradColors,
                    stops,
                    Shader.TileMode.CLAMP,
                )
            }
            2 -> {
                shader = RadialGradient(
                    cx,
                    cy,
                    s * 0.72f,
                    gradColors,
                    stops,
                    Shader.TileMode.CLAMP,
                )
            }
            else -> color = bgStartColor
        }
    }
}

private fun renderLauncherBitmap(
    context: Context,
    sizePx: Int,
    bgMode: Int,
    bgStartColor: Int,
    bgEndColor: Int,
    gradientAngle: Float,
    gradientStartStop: Float,
    gradientEndStop: Float,
    fgMode: Int,
    @DrawableRes glyphRes: Int,
    fgTintColor: Int,
    textValue: String,
    customImage: Bitmap?,
    shapeMode: Int,
    cornerRadiusRatio: Float,
    iconScale: Float,
    iconRotation: Float,
): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = createBackgroundPaint(sizePx, bgMode, bgStartColor, bgEndColor, gradientAngle, gradientStartStop, gradientEndStop)
    val rect = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat())
    when (shapeMode) {
        1 -> canvas.drawOval(rect, paint)
        2 -> canvas.drawRect(rect, paint)
        else -> {
            val radius = sizePx * cornerRadiusRatio
            canvas.drawRoundRect(rect, radius, radius, paint)
        }
    }
    drawForeground(canvas, context, sizePx, fgMode, glyphRes, fgTintColor, textValue, customImage, iconScale, iconRotation, monochrome = false)
    return bitmap
}

private fun renderAdaptiveForeground(
    context: Context,
    sizePx: Int,
    fgMode: Int,
    @DrawableRes glyphRes: Int,
    fgTintColor: Int,
    textValue: String,
    customImage: Bitmap?,
    iconScale: Float,
    iconRotation: Float,
    monochrome: Boolean,
): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawForeground(canvas, context, sizePx, fgMode, glyphRes, fgTintColor, textValue, customImage, iconScale * 0.66f, iconRotation, monochrome)
    return bitmap
}

private fun renderAdaptiveBackground(
    sizePx: Int,
    bgMode: Int,
    bgStartColor: Int,
    bgEndColor: Int,
    gradientAngle: Float,
    gradientStartStop: Float,
    gradientEndStop: Float,
): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = createBackgroundPaint(sizePx, bgMode, bgStartColor, bgEndColor, gradientAngle, gradientStartStop, gradientEndStop)
    canvas.drawRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), paint)
    return bitmap
}

private fun drawForeground(
    canvas: Canvas,
    context: Context,
    sizePx: Int,
    fgMode: Int,
    @DrawableRes glyphRes: Int,
    fgTintColor: Int,
    textValue: String,
    customImage: Bitmap?,
    scale: Float,
    rotation: Float,
    monochrome: Boolean,
) {
    val center = sizePx / 2f
    val drawSize = (sizePx * scale).toInt().coerceAtLeast(1)
    val left = (sizePx - drawSize) / 2
    val top = (sizePx - drawSize) / 2

    canvas.save()
    canvas.rotate(rotation, center, center)
    when {
        fgMode == 2 && customImage != null -> {
            val dest = RectF(left.toFloat(), top.toFloat(), (left + drawSize).toFloat(), (top + drawSize).toFloat())
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            if (monochrome) {
                paint.colorFilter = PorterDuffColorFilter(android.graphics.Color.WHITE, PorterDuff.Mode.SRC_IN)
            }
            canvas.drawBitmap(customImage, null, dest, paint)
        }
        fgMode == 1 -> {
            val label = textValue.ifBlank { "A" }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (monochrome) android.graphics.Color.WHITE else fgTintColor
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = when (label.length) {
                    1 -> drawSize * 0.85f
                    2 -> drawSize * 0.62f
                    else -> drawSize * 0.46f
                }
            }
            val baseline = center - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(label, center, baseline, textPaint)
        }
        else -> {
            val drawable: Drawable = ContextCompat.getDrawable(context, glyphRes) ?: run {
                canvas.restore()
                return
            }
            val mutated = drawable.mutate()
            mutated.setTint(if (monochrome) android.graphics.Color.WHITE else fgTintColor)
            mutated.setBounds(left, top, left + drawSize, top + drawSize)
            mutated.draw(canvas)
        }
    }
    canvas.restore()
}

private fun generateAndSaveTempIcons(
    context: Context,
    scId: String,
    bgMode: Int,
    bgStartColor: Int,
    bgEndColor: Int,
    gradientAngle: Float,
    gradientStartStop: Float,
    gradientEndStop: Float,
    fgMode: Int,
    @DrawableRes glyphRes: Int,
    fgTintColor: Int,
    textValue: String,
    customImage: Bitmap?,
    shapeMode: Int,
    cornerRadiusRatio: Float,
    iconScale: Float,
    iconRotation: Float,
    isAdaptive: Boolean,
): Bitmap {
    val tempRoot = File(wq.e() + File.separator + scId + File.separator + "temp_icons")
    if (tempRoot.exists()) {
        tempRoot.deleteRecursively()
    }
    tempRoot.mkdirs()

    for ((folder, size) in MIPMAP_SIZES) {
        val dir = File(tempRoot, folder)
        dir.mkdirs()
        val launcher = renderLauncherBitmap(
            context, size, bgMode, bgStartColor, bgEndColor,
            gradientAngle, gradientStartStop, gradientEndStop,
            fgMode, glyphRes, fgTintColor, textValue, customImage,
            shapeMode, cornerRadiusRatio, iconScale, iconRotation,
        )
        savePng(launcher, File(dir, "ic_launcher.png"))
    }

    if (isAdaptive) {
        for ((folder, size) in ADAPTIVE_SIZES) {
            val dir = File(tempRoot, folder)
            dir.mkdirs()
            val fg = renderAdaptiveForeground(
                context, size, fgMode, glyphRes, fgTintColor, textValue, customImage,
                iconScale, iconRotation, monochrome = false,
            )
            val mono = renderAdaptiveForeground(
                context, size, fgMode, glyphRes, fgTintColor, textValue, customImage,
                iconScale, iconRotation, monochrome = true,
            )
            val bg = renderAdaptiveBackground(
                size, bgMode, bgStartColor, bgEndColor,
                gradientAngle, gradientStartStop, gradientEndStop,
            )
            savePng(fg, File(dir, "ic_launcher_foreground.png"))
            savePng(mono, File(dir, "ic_launcher_monochrome.png"))
            savePng(bg, File(dir, "ic_launcher_background.png"))
        }
    }

    return renderLauncherBitmap(
        context, 224, bgMode, bgStartColor, bgEndColor,
        gradientAngle, gradientStartStop, gradientEndStop,
        fgMode, glyphRes, fgTintColor, textValue, customImage,
        shapeMode, cornerRadiusRatio, iconScale, iconRotation,
    )
}

private fun savePng(bitmap: Bitmap, file: File) {
    try {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
        }
    } catch (_: Exception) {
    }
}
