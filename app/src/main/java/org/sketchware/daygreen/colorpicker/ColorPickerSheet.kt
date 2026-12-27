package org.sketchware.daygreen.colorpicker

import a.a.a.wq
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.view.ContextThemeWrapper
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.besome.sketch.editor.manage.library.material3.Material3LibraryManager
import org.sketchware.daygreen.CustomColorManager
import org.sketchware.daygreen.main.dialogs.ApplyBottomSheetNavScrim
import org.sketchware.daygreen.settings.isAppDarkTheme
import org.sketchware.daygreen.settings.sketchwareColorScheme
import pro.sketchware.R
import pro.sketchware.activities.resourceseditor.components.models.ColorModel
import pro.sketchware.activities.resourceseditor.components.utils.ColorsEditorManager
import pro.sketchware.utility.FileUtil
import pro.sketchware.utility.PropertiesUtil
import pro.sketchware.utility.SketchwareUtil

private val PRESET_COLORS = listOf(
    0xFFF44336.toInt(), 0xFFE91E63.toInt(), 0xFF9C27B0.toInt(), 0xFF673AB7.toInt(),
    0xFF3F51B5.toInt(), 0xFF2196F3.toInt(), 0xFF03A9F4.toInt(), 0xFF00BCD4.toInt(),
    0xFF009688.toInt(), 0xFF4CAF50.toInt(), 0xFF8BC34A.toInt(), 0xFFCDDC39.toInt(),
    0xFFFFEB3B.toInt(), 0xFFFFC107.toInt(), 0xFFFF9800.toInt(), 0xFFFF5722.toInt(),
    0xFF795548.toInt(), 0xFF9E9E9E.toInt(), 0xFF607D8B.toInt(), 0xFF25A778.toInt(),
    0xFFD32F2F.toInt(), 0xFFC2185B.toInt(), 0xFF7B1FA2.toInt(), 0xFF512DA8.toInt(),
    0xFF303F9F.toInt(), 0xFF1976D2.toInt(), 0xFF0288D1.toInt(), 0xFF0097A7.toInt(),
    0xFF00796B.toInt(), 0xFF388E3C.toInt(), 0xFF689F38.toInt(), 0xFFAFB42B.toInt(),
    0xFFFBC02D.toInt(), 0xFFFFA000.toInt(), 0xFFF57C00.toInt(), 0xFFE64A19.toInt(),
    0xFF5D4037.toInt(), 0xFF616161.toInt(), 0xFF455A64.toInt(), 0xFF0B6E4F.toInt(),
    0xFF000000.toInt(), 0xFF212121.toInt(), 0xFF757575.toInt(), 0xFFBDBDBD.toInt(),
    0xFFE0E0E0.toInt(), 0xFFF5F5F5.toInt(), 0xFFFFFFFF.toInt(), 0xFF9C6B00.toInt(),
)

private data class ThemeAttrEntry(
    val name: String,
    val section: String?,
)

private data class ProjectColorEntry(
    val name: String,
    val value: Int,
)

private data class PickerTab(
    val index: Int,
    val label: String,
)

private fun buildMaterial3Attrs(): List<ThemeAttrEntry> {
    val list = ArrayList<ThemeAttrEntry>()
    list.add(ThemeAttrEntry("colorSurface", "Surface"))
    list.add(ThemeAttrEntry("colorOnSurface", null))
    list.add(ThemeAttrEntry("colorSurfaceVariant", null))
    list.add(ThemeAttrEntry("colorOnSurfaceVariant", null))
    list.add(ThemeAttrEntry("colorSurfaceInverse", null))
    list.add(ThemeAttrEntry("colorOnSurfaceInverse", null))
    list.add(ThemeAttrEntry("colorSurfaceDim", null))
    list.add(ThemeAttrEntry("colorSurfaceBright", null))
    list.add(ThemeAttrEntry("colorPrimary", "Primary"))
    list.add(ThemeAttrEntry("colorOnPrimary", null))
    list.add(ThemeAttrEntry("colorPrimaryContainer", null))
    list.add(ThemeAttrEntry("colorOnPrimaryContainer", null))
    list.add(ThemeAttrEntry("colorPrimaryInverse", null))
    list.add(ThemeAttrEntry("colorSecondary", "Secondary"))
    list.add(ThemeAttrEntry("colorOnSecondary", null))
    list.add(ThemeAttrEntry("colorSecondaryContainer", null))
    list.add(ThemeAttrEntry("colorOnSecondaryContainer", null))
    list.add(ThemeAttrEntry("colorTertiary", "Tertiary"))
    list.add(ThemeAttrEntry("colorOnTertiary", null))
    list.add(ThemeAttrEntry("colorTertiaryContainer", null))
    list.add(ThemeAttrEntry("colorOnTertiaryContainer", null))
    list.add(ThemeAttrEntry("colorError", "Error"))
    list.add(ThemeAttrEntry("colorOnError", null))
    list.add(ThemeAttrEntry("colorErrorContainer", null))
    list.add(ThemeAttrEntry("colorOnErrorContainer", null))
    list.add(ThemeAttrEntry("colorOutline", "Outline"))
    list.add(ThemeAttrEntry("colorOutlineVariant", null))
    list.add(ThemeAttrEntry("colorSurfaceContainerLowest", "Container"))
    list.add(ThemeAttrEntry("colorSurfaceContainerLow", null))
    list.add(ThemeAttrEntry("colorSurfaceContainer", null))
    list.add(ThemeAttrEntry("colorSurfaceContainerHigh", null))
    list.add(ThemeAttrEntry("colorSurfaceContainerHighest", null))

    val savedAttrs = CustomColorManager.getCustomAttrs()
    if (savedAttrs.isNotBlank()) {
        val tokens = savedAttrs.split(",").filter { it.isNotBlank() }
        tokens.forEachIndexed { index, attr ->
            list.add(ThemeAttrEntry(attr.trim(), if (index == 0) "Custom" else null))
        }
    }
    return list
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeColorPickerSheet(
    initialColor: Int,
    allowTransparent: Boolean = false,
    allowNone: Boolean = false,
    scId: String? = null,
    onDismiss: () -> Unit,
    onColorSelected: (color: Int, hex: String) -> Unit,
    onResourceSelected: ((name: String, color: Int) -> Unit)? = null,
    onAttrSelected: ((attr: String, color: Int) -> Unit)? = null,
    onTransparentSelected: (() -> Unit)? = null,
    onNoneSelected: (() -> Unit)? = null,
) {
    MaterialTheme(colorScheme = sketchwareColorScheme()) {
        val context = LocalContext.current
        val clipboardManager = LocalClipboardManager.current
        val colors = MaterialTheme.colorScheme
        val dark = isAppDarkTheme()
        val sheetColor = colorResource(
            if (dark) {
                R.color.md_theme_dark_surface_container_low
            } else {
                R.color.md_theme_light_surface_container_low
            }
        )
        val cardColor = colorResource(
            if (dark) {
                R.color.md_theme_dark_surface_container
            } else {
                R.color.md_theme_light_surface_container
            }
        )
        val elevatedColor = colorResource(
            if (dark) {
                R.color.md_theme_dark_surface_container_high
            } else {
                R.color.md_theme_light_surface_container_high
            }
        )
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        val initHsv = remember(initialColor) {
            FloatArray(3).also { AndroidColor.colorToHSV(initialColor, it) }
        }
        var hue by remember(initialColor) { mutableFloatStateOf(initHsv[0]) }
        var saturation by remember(initialColor) { mutableFloatStateOf(initHsv[1]) }
        var value by remember(initialColor) { mutableFloatStateOf(initHsv[2]) }
        var alpha by remember(initialColor) { mutableFloatStateOf(AndroidColor.alpha(initialColor) / 255f) }
        var selectedTab by remember { mutableIntStateOf(0) }

        val opaqueColorInt = AndroidColor.HSVToColor(255, floatArrayOf(hue, saturation, value))
        val currentColorInt = AndroidColor.HSVToColor(
            (alpha * 255f).toInt().coerceIn(0, 255),
            floatArrayOf(hue, saturation, value),
        )
        val currentHex = formatHexColor(currentColorInt)
        var hexInput by remember(currentColorInt) { mutableStateOf(currentHex) }

        var savedColors by remember { mutableStateOf(loadSavedColors()) }
        val projectColors = remember(scId) {
            if (scId.isNullOrBlank()) emptyList() else loadProjectColors(context, scId)
        }
        val m3Info = remember(scId, context) {
            if (scId.isNullOrBlank()) {
                Triple(false, false, "DayNight")
            } else {
                try {
                    val manager = Material3LibraryManager(context, scId)
                    val mode = manager.theme.takeIf { !it.isNullOrBlank() } ?: "DayNight"
                    Triple(manager.isMaterial3Enabled, manager.isDynamicColorsEnabled, mode)
                } catch (_: Exception) {
                    Triple(false, false, "DayNight")
                }
            }
        }
        val isMaterial3Enabled = m3Info.first
        val isDynamicColorsEnabled = m3Info.second
        val projectThemeMode = m3Info.third
        val lightPreviewContext = remember(context, isDynamicColorsEnabled) {
            ContextThemeWrapper(
                context,
                if (isDynamicColorsEnabled) {
                    R.style.ThemeOverlay_SketchwarePro_ViewEditor_Material3_Light
                } else {
                    R.style.ThemeOverlay_SketchwarePro_ViewEditor_Material3_NON_DYNAMIC_Light
                }
            )
        }
        val darkPreviewContext = remember(context, isDynamicColorsEnabled) {
            ContextThemeWrapper(
                context,
                if (isDynamicColorsEnabled) {
                    R.style.ThemeOverlay_SketchwarePro_ViewEditor_Material3_Dark
                } else {
                    R.style.ThemeOverlay_SketchwarePro_ViewEditor_Material3_NON_DYNAMIC_Dark
                }
            )
        }
        val themeAttrs = remember(isMaterial3Enabled) {
            if (isMaterial3Enabled) buildMaterial3Attrs() else emptyList()
        }
        val hasColorsTab = !scId.isNullOrBlank()
        val hasThemesTab = !scId.isNullOrBlank() && isMaterial3Enabled && onAttrSelected != null
        val tabs = remember(hasColorsTab, hasThemesTab) {
            buildList {
                add(PickerTab(0, "Picker"))
                add(PickerTab(1, "Presets"))
                if (hasColorsTab) add(PickerTab(2, "Colors"))
                if (hasThemesTab) add(PickerTab(3, "Themes"))
            }
        }
        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            sheetMaxWidth = Dp.Unspecified,
            containerColor = sheetColor,
            contentColor = colors.onSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = { BottomSheetDefaults.DragHandle(color = colors.outlineVariant) },
        ) {
            ApplyBottomSheetNavScrim()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = if (isLandscape) 18.dp else 20.dp)
                    .padding(bottom = if (isLandscape) 12.dp else 22.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Color Picker",
                        color = colors.onSurface,
                        fontSize = if (isLandscape) 18.sp else 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (isLandscape) {
                        SegmentedPickerTabs(
                            tabs = tabs,
                            selectedTab = selectedTab,
                            containerColor = cardColor,
                            selectedColor = elevatedColor,
                            onSelect = { selectedTab = it },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = cardColor,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 5.dp, end = 9.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CheckerColorSwatch(
                                color = currentColorInt,
                                size = 18.dp,
                                cornerRadius = 5.dp,
                            )
                            Text(
                                text = currentHex,
                                color = colors.onSurface,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                if (!isLandscape) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SegmentedPickerTabs(
                        tabs = tabs,
                        selectedTab = selectedTab,
                        containerColor = cardColor,
                        selectedColor = elevatedColor,
                        onSelect = { selectedTab = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(if (isLandscape) 10.dp else 14.dp))

                when (selectedTab) {
                    0 -> {
                        val pickerControls: @Composable () -> Unit = {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 8.dp else 12.dp),
                            ) {
                                HueBar(
                                    hue = hue,
                                    onHueChange = { hue = it },
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Opacity",
                                            color = colors.onSurfaceVariant,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        Text(
                                            text = "${(alpha * 100).toInt()}%",
                                            color = colors.onSurface,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                    AlphaBar(
                                        alpha = alpha,
                                        baseColor = opaqueColorInt,
                                        onAlphaChange = { alpha = it },
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = cardColor,
                                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        CheckerColorSwatch(
                                            color = currentColorInt,
                                            size = 34.dp,
                                            cornerRadius = 8.dp,
                                            borderColor = colors.outlineVariant.copy(alpha = 0.6f),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "HEX",
                                                color = colors.onSurfaceVariant,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                            )
                                            BasicTextField(
                                                value = hexInput,
                                                onValueChange = { raw ->
                                                    hexInput = raw
                                                    parseColorSafely(raw)?.let { parsed ->
                                                        val hsv = FloatArray(3)
                                                        AndroidColor.colorToHSV(parsed, hsv)
                                                        hue = hsv[0]
                                                        saturation = hsv[1]
                                                        value = hsv[2]
                                                        alpha = AndroidColor.alpha(parsed) / 255f
                                                    }
                                                },
                                                singleLine = true,
                                                textStyle = TextStyle(
                                                    color = colors.onSurface,
                                                    fontSize = 15.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                cursorBrush = SolidColor(colors.primary),
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(currentHex))
                                                SketchwareUtil.toast("Copied $currentHex")
                                            },
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = "Copy hex",
                                                tint = colors.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (!savedColors.contains(currentColorInt)) {
                                                    val updated = listOf(currentColorInt) + savedColors
                                                    saveCustomColorsList(updated)
                                                    savedColors = updated
                                                }
                                            },
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.BookmarkAdd,
                                                contentDescription = "Save color",
                                                tint = colors.primary,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                    }
                                }

                                if (allowTransparent || allowNone) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        if (allowTransparent) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (onTransparentSelected != null) {
                                                        onTransparentSelected()
                                                    } else {
                                                        onColorSelected(AndroidColor.TRANSPARENT, "TRANSPARENT")
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(38.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp),
                                            ) {
                                                Text("Transparent", fontSize = 12.sp)
                                            }
                                        }
                                        if (allowNone) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (onNoneSelected != null) {
                                                        onNoneSelected()
                                                    } else {
                                                        onColorSelected(0, "NONE")
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(38.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp),
                                            ) {
                                                Text("None", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }

                                if (savedColors.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Saved",
                                                color = colors.onSurfaceVariant,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.weight(1f),
                                            )
                                            IconButton(
                                                onClick = {
                                                    CustomColorManager.clearAll()
                                                    savedColors = emptyList()
                                                },
                                                modifier = Modifier.size(26.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Clear saved",
                                                    tint = colors.error,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            savedColors.forEach { saved ->
                                                Surface(
                                                    onClick = {
                                                        val hsv = FloatArray(3)
                                                        AndroidColor.colorToHSV(saved, hsv)
                                                        hue = hsv[0]
                                                        saturation = hsv[1]
                                                        value = hsv[2]
                                                        alpha = AndroidColor.alpha(saved) / 255f
                                                    },
                                                    shape = RoundedCornerShape(7.dp),
                                                    color = Color.Transparent,
                                                ) {
                                                    CheckerColorSwatch(
                                                        color = saved,
                                                        size = 30.dp,
                                                        cornerRadius = 7.dp,
                                                        borderColor = if (saved == currentColorInt) {
                                                            colors.primary
                                                        } else {
                                                            colors.outlineVariant.copy(alpha = 0.5f)
                                                        },
                                                        borderWidth = if (saved == currentColorInt) 2.dp else 1.dp,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isLandscape) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    SaturationValuePanel(
                                        hue = hue,
                                        saturation = saturation,
                                        value = value,
                                        panelHeight = 162.dp,
                                        onChange = { s, v ->
                                            saturation = s
                                            value = v
                                        },
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(max = 172.dp)
                                        .verticalScroll(rememberScrollState()),
                                ) {
                                    pickerControls()
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                SaturationValuePanel(
                                    hue = hue,
                                    saturation = saturation,
                                    value = value,
                                    panelHeight = 196.dp,
                                    onChange = { s, v ->
                                        saturation = s
                                        value = v
                                    },
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                pickerControls()
                            }
                        }
                    }

                    1 -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(if (isLandscape) 10 else 6),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isLandscape) Modifier.heightIn(max = 172.dp)
                                    else Modifier.height(296.dp)
                                ),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(PRESET_COLORS) { preset ->
                                val selected = preset == currentColorInt
                                val swatchColor = Color(preset)
                                val checkTint = if (swatchColor.luminance() > 0.5f) Color.Black else Color.White
                                Surface(
                                    onClick = {
                                        val hsv = FloatArray(3)
                                        AndroidColor.colorToHSV(preset, hsv)
                                        hue = hsv[0]
                                        saturation = hsv[1]
                                        value = hsv[2]
                                        alpha = AndroidColor.alpha(preset) / 255f
                                        selectedTab = 0
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = swatchColor,
                                    border = if (selected) {
                                        BorderStroke(2.dp, colors.onSurface)
                                    } else {
                                        BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f))
                                    },
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    if (selected) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = checkTint,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isLandscape) Modifier.heightIn(max = 172.dp)
                                    else Modifier.height(296.dp)
                                ),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (projectColors.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 44.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "No colors found in colors.xml",
                                            color = colors.onSurfaceVariant,
                                            fontSize = 13.sp,
                                        )
                                    }
                                }
                            } else {
                                items(projectColors, key = { "res_${it.name}" }) { entry ->
                                    Surface(
                                        onClick = {
                                            if (onResourceSelected != null) {
                                                onResourceSelected(entry.name, entry.value)
                                            } else {
                                                onColorSelected(entry.value, formatHexColor(entry.value))
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = cardColor,
                                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            CheckerColorSwatch(
                                                color = entry.value,
                                                size = 28.dp,
                                                cornerRadius = 7.dp,
                                                borderColor = colors.outlineVariant.copy(alpha = 0.45f),
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = entry.name,
                                                color = colors.onSurface,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = formatHexColor(entry.value),
                                                color = colors.onSurfaceVariant,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isLandscape) Modifier.heightIn(max = 172.dp)
                                    else Modifier.height(296.dp)
                                ),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(themeAttrs, key = { "attr_${it.name}" }) { entry ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    if (entry.section != null) {
                                        Text(
                                            text = entry.section.uppercase(),
                                            color = colors.primary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.6.sp,
                                            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp),
                                        )
                                    }
                                    val lightColor = remember(entry.name, lightPreviewContext) {
                                        resolveAttrPreviewColor(lightPreviewContext, entry.name)
                                    }
                                    val darkColor = remember(entry.name, darkPreviewContext) {
                                        resolveAttrPreviewColor(darkPreviewContext, entry.name)
                                    }
                                    val selectedColor = when (projectThemeMode) {
                                        "Dark" -> darkColor ?: lightColor ?: currentColorInt
                                        "Light" -> lightColor ?: darkColor ?: currentColorInt
                                        else -> (if (dark) darkColor else lightColor) ?: lightColor ?: darkColor ?: currentColorInt
                                    }
                                    Surface(
                                        onClick = { onAttrSelected?.invoke(entry.name, selectedColor) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = cardColor,
                                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (projectThemeMode == "DayNight" && lightColor != null && darkColor != null) {
                                                SplitColorSwatch(
                                                    lightColor = lightColor,
                                                    darkColor = darkColor,
                                                    size = 28.dp,
                                                    cornerRadius = 7.dp,
                                                    borderColor = colors.outlineVariant.copy(alpha = 0.45f),
                                                )
                                            } else {
                                                CheckerColorSwatch(
                                                    color = selectedColor,
                                                    size = 28.dp,
                                                    cornerRadius = 7.dp,
                                                    borderColor = colors.outlineVariant.copy(alpha = 0.45f),
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = "?attr/${entry.name}",
                                                color = colors.onSurface,
                                                fontSize = 13.sp,
                                                fontFamily = FontFamily.Monospace,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isLandscape) 10.dp else 16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isLandscape) 42.dp else 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = { onColorSelected(currentColorInt, currentHex) },
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isLandscape) 42.dp else 48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Select", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedPickerTabs(
    tabs: List<PickerTab>,
    selectedTab: Int,
    containerColor: Color,
    selectedColor: Color,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = selectedTab == tab.index
                    val bg by animateColorAsState(
                        targetValue = if (selected) selectedColor else Color.Transparent,
                        label = "tabBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) colors.onSurface else colors.onSurfaceVariant,
                        label = "tabFg",
                    )
                    Surface(
                        onClick = { onSelect(tab.index) },
                        shape = RoundedCornerShape(8.dp),
                        color = bg,
                        border = if (selected) BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.label,
                                color = fg,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SplitColorSwatch(
    lightColor: Int,
    darkColor: Int,
    size: Dp,
    cornerRadius: Dp,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 1.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .border(borderWidth, borderColor, shape),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            val lightPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(0f, h)
                close()
            }
            val darkPath = Path().apply {
                moveTo(w, 0f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = lightPath, color = Color(lightColor))
            drawPath(path = darkPath, color = Color(darkColor))
            drawLine(
                color = borderColor.copy(alpha = 0.8f),
                start = Offset(w, 0f),
                end = Offset(0f, h),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
}

@Composable
private fun CheckerColorSwatch(
    color: Int,
    size: Dp,
    cornerRadius: Dp,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 1.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .border(borderWidth, borderColor, shape),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cell = (this.size.minDimension / 4f).coerceAtLeast(3f)
            val cols = (this.size.width / cell).toInt() + 1
            val rows = (this.size.height / cell).toInt() + 1
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    drawRect(
                        color = if ((r + c) % 2 == 0) Color(0xFFD0D0D0) else Color(0xFFFFFFFF),
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell),
                    )
                }
            }
            drawRect(color = Color(color))
        }
    }
}

@Composable
private fun SaturationValuePanel(
    hue: Float,
    saturation: Float,
    value: Float,
    panelHeight: Dp = 196.dp,
    onChange: (saturation: Float, value: Float) -> Unit,
) {
    val hueColor = Color.hsv(hue, 1f, 1f)
    val selectedColor = Color.hsv(hue, saturation, value)
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(panelHeight)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, outline, RoundedCornerShape(16.dp))
            .pointerInput(hue) {
                detectTapGestures { offset ->
                    val s = (offset.x / size.width).coerceIn(0f, 1f)
                    val v = (1f - offset.y / size.height).coerceIn(0f, 1f)
                    onChange(s, v)
                }
            }
            .pointerInput(hue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width).coerceIn(0f, 1f)
                    val v = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                    onChange(s, v)
                }
            },
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(brush = Brush.horizontalGradient(listOf(Color.White, hueColor)))
            drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val cx = (saturation * size.width).coerceIn(10f, size.width - 10f)
            val cy = ((1f - value) * size.height).coerceIn(10f, size.height - 10f)
            drawCircle(
                color = selectedColor,
                radius = 9.dp.toPx(),
                center = Offset(cx, cy),
            )
            drawCircle(
                color = Color.White,
                radius = 9.5.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 2.5.dp.toPx()),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = 11.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

@Composable
private fun HueBar(
    hue: Float,
    onHueChange: (Float) -> Unit,
) {
    val hueGradient = remember {
        listOf(
            Color.hsv(0f, 1f, 1f),
            Color.hsv(60f, 1f, 1f),
            Color.hsv(120f, 1f, 1f),
            Color.hsv(180f, 1f, 1f),
            Color.hsv(240f, 1f, 1f),
            Color.hsv(300f, 1f, 1f),
            Color.hsv(360f, 1f, 1f),
        )
    }
    val thumbColor = Color.hsv(hue.coerceIn(0f, 360f), 1f, 1f)
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .clip(RoundedCornerShape(11.dp))
            .border(1.dp, outline, RoundedCornerShape(11.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val next = ((offset.x / size.width) * 360f).coerceIn(0f, 360f)
                    onHueChange(next)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val next = ((change.position.x / size.width) * 360f).coerceIn(0f, 360f)
                    onHueChange(next)
                }
            },
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(brush = Brush.horizontalGradient(hueGradient))
            val r = (size.height / 2f) - 2.dp.toPx()
            val cx = ((hue / 360f).coerceIn(0f, 1f) * (size.width - r * 2)) + r
            drawCircle(
                color = thumbColor,
                radius = r,
                center = Offset(cx, size.height / 2f),
            )
            drawCircle(
                color = Color.White,
                radius = r,
                center = Offset(cx, size.height / 2f),
                style = Stroke(width = 2.5.dp.toPx()),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.3f),
                radius = r + 1.2.dp.toPx(),
                center = Offset(cx, size.height / 2f),
                style = Stroke(width = 0.8.dp.toPx()),
            )
        }
    }
}

@Composable
private fun AlphaBar(
    alpha: Float,
    baseColor: Int,
    onAlphaChange: (Float) -> Unit,
) {
    val solid = Color(baseColor)
    val thumbFill = solid.copy(alpha = alpha.coerceIn(0f, 1f))
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .clip(RoundedCornerShape(11.dp))
            .border(1.dp, outline, RoundedCornerShape(11.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onAlphaChange((offset.x / size.width).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onAlphaChange((change.position.x / size.width).coerceIn(0f, 1f))
                }
            },
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cell = size.height / 2f
            val cols = (size.width / cell).toInt() + 1
            for (r in 0..1) {
                for (c in 0 until cols) {
                    drawRect(
                        color = if ((r + c) % 2 == 0) Color(0xFFD0D0D0) else Color(0xFFFFFFFF),
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell),
                    )
                }
            }
            drawRect(brush = Brush.horizontalGradient(listOf(Color.Transparent, solid)))
            val r = (size.height / 2f) - 2.dp.toPx()
            val cx = (alpha.coerceIn(0f, 1f) * (size.width - r * 2)) + r
            drawCircle(
                color = thumbFill,
                radius = r,
                center = Offset(cx, size.height / 2f),
            )
            drawCircle(
                color = Color.White,
                radius = r,
                center = Offset(cx, size.height / 2f),
                style = Stroke(width = 2.5.dp.toPx()),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.3f),
                radius = r + 1.2.dp.toPx(),
                center = Offset(cx, size.height / 2f),
                style = Stroke(width = 0.8.dp.toPx()),
            )
        }
    }
}

private fun formatHexColor(color: Int): String {
    val alpha = AndroidColor.alpha(color)
    return if (alpha == 255) {
        String.format("#%06X", 0xFFFFFF and color)
    } else {
        String.format("#%08X", color)
    }
}

private fun parseColorSafely(input: String): Int? {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return null
    return try {
        val candidate = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
        if (candidate.length == 7 || candidate.length == 9) {
            AndroidColor.parseColor(candidate)
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

private fun loadSavedColors(): List<Int> {
    val raw = CustomColorManager.getCustomColors()
    if (raw.isBlank()) return emptyList()
    return raw.split(",")
        .mapNotNull { token -> parseColorSafely(token) }
        .distinct()
}

private fun saveCustomColorsList(colors: List<Int>) {
    val encoded = colors.joinToString(",") { formatHexColor(it) }
    CustomColorManager.saveCustomColors(encoded)
}

private fun loadProjectColors(context: Context, scId: String): List<ProjectColorEntry> {
    return try {
        val manager = ColorsEditorManager()
        val colorsPath = wq.b(scId) + "/files/resource/values/colors.xml"
        val xmlContent = FileUtil.readFileIfExist(colorsPath)
        if (xmlContent.isNullOrBlank()) return emptyList()
        val list = ArrayList<ColorModel>()
        manager.parseColorsXML(list, xmlContent)
        list.mapNotNull { model ->
            val name = model.colorName ?: return@mapNotNull null
            val rawValue = manager.getColorValue(context.applicationContext, model.colorValue, 3)
            val parsed = try {
                PropertiesUtil.parseColor(rawValue)
            } catch (_: Exception) {
                return@mapNotNull null
            }
            ProjectColorEntry(name = name, value = parsed)
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun resolveAttrPreviewColor(context: Context, attrName: String): Int? {
    return try {
        val hex = ColorsEditorManager().getColorValue(context, "?attr/$attrName", 3)
        PropertiesUtil.parseColor(hex)
    } catch (_: Exception) {
        null
    }
}
