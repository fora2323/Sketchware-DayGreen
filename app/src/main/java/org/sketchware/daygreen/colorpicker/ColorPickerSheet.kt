package org.sketchware.daygreen.colorpicker

import a.a.a.wq
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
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
    val nightValue: Int? = null,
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
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        val initHsv = remember(initialColor) {
            FloatArray(3).also { AndroidColor.colorToHSV(initialColor, it) }
        }
        var hue by remember(initialColor) { mutableFloatStateOf(initHsv[0]) }
        var saturation by remember(initialColor) { mutableFloatStateOf(initHsv[1]) }
        var value by remember(initialColor) { mutableFloatStateOf(initHsv[2]) }
        var alpha by remember(initialColor) { mutableFloatStateOf(AndroidColor.alpha(initialColor) / 255f) }
        var selectedTab by remember { mutableIntStateOf(0) }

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
        val isMaterial3Enabled = remember(scId) {
            if (scId.isNullOrBlank()) {
                false
            } else {
                try {
                    Material3LibraryManager(scId).isMaterial3Enabled
                } catch (_: Exception) {
                    false
                }
            }
        }
        val themeAttrs = remember(isMaterial3Enabled) {
            if (isMaterial3Enabled) buildMaterial3Attrs() else emptyList()
        }
        val hasColorsTab = !scId.isNullOrBlank()
        val hasThemesTab = !scId.isNullOrBlank() && isMaterial3Enabled && onAttrSelected != null
        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            sheetMaxWidth = Dp.Unspecified,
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
                    .padding(horizontal = if (isLandscape) 16.dp else 20.dp)
                    .padding(bottom = if (isLandscape) 12.dp else 24.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Color Picker",
                        color = colors.onSurface,
                        fontSize = if (isLandscape) 18.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (isLandscape) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                label = { Text("Picker") },
                            )
                            FilterChip(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                label = { Text("Presets") },
                            )
                            if (hasColorsTab) {
                                FilterChip(
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 },
                                    label = { Text("Colors") },
                                )
                            }
                            if (hasThemesTab) {
                                FilterChip(
                                    selected = selectedTab == 3,
                                    onClick = { selectedTab = 3 },
                                    label = { Text("Themes") },
                                )
                            }
                        }
                    }
                }

                if (!isLandscape) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Picker") },
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Presets") },
                    )
                    if (hasColorsTab) {
                        FilterChip(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            label = { Text("Colors") },
                        )
                    }
                    if (hasThemesTab) {
                        FilterChip(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            label = { Text("Themes") },
                        )
                    }
                    }
                }

                Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 12.dp))

                when (selectedTab) {
                    0 -> {
                        val pickerControls: @Composable () -> Unit = {
                            HueBar(
                                hue = hue,
                                onHueChange = { hue = it },
                            )

                            Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 12.dp))

                            Text(
                                text = "Opacity (${(alpha * 100).toInt()}%)",
                                color = colors.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Slider(
                                value = alpha,
                                onValueChange = { alpha = it },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(currentColorInt),
                                    activeTrackColor = Color(currentColorInt).copy(alpha = 0.8f),
                                ),
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(52.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(currentColorInt),
                                    border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.4f)),
                                ) {}
                                OutlinedTextField(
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
                                    label = { Text("Hex color") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = {
                                        if (!savedColors.contains(currentColorInt)) {
                                            val updated = listOf(currentColorInt) + savedColors
                                            saveCustomColorsList(updated)
                                            savedColors = updated
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BookmarkAdd,
                                        contentDescription = "Save color",
                                        tint = colors.primary,
                                    )
                                }
                            }

                            if (allowTransparent || allowNone) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (allowTransparent) {
                                        OutlinedButton(
                                            onClick = {
                                                if (onTransparentSelected != null) {
                                                    onTransparentSelected()
                                                } else {
                                                    onColorSelected(AndroidColor.TRANSPARENT, "TRANSPARENT")
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                        ) {
                                            Text("Transparent")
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
                                            shape = RoundedCornerShape(12.dp),
                                        ) {
                                            Text("None")
                                        }
                                    }
                                }
                            }

                            if (savedColors.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Saved colors",
                                        color = colors.onSurface,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = {
                                            CustomColorManager.clearAll()
                                            savedColors = emptyList()
                                        },
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Clear saved",
                                            tint = colors.error,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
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
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(saved),
                                            border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.4f)),
                                            modifier = Modifier.size(34.dp),
                                        ) {}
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
                                        panelHeight = 160.dp,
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
                                    panelHeight = 200.dp,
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
                                    else Modifier.height(300.dp)
                                ),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(PRESET_COLORS) { preset ->
                                val selected = preset == currentColorInt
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
                                    color = Color(preset),
                                    border = if (selected) {
                                        BorderStroke(3.dp, colors.onSurface)
                                    } else {
                                        BorderStroke(1.dp, colors.outline.copy(alpha = 0.25f))
                                    },
                                    modifier = Modifier.size(40.dp),
                                ) {}
                            }
                        }
                    }

                    2 -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isLandscape) Modifier.heightIn(max = 172.dp)
                                    else Modifier.height(300.dp)
                                ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (projectColors.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 40.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "No colors found in colors.xml",
                                            color = colors.onSurfaceVariant,
                                            fontSize = 14.sp,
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
                                        shape = RoundedCornerShape(14.dp),
                                        color = cardColor,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            DualColorSwatch(
                                                lightColor = Color(entry.value),
                                                darkColor = entry.nightValue?.let { Color(it) },
                                                borderColor = colors.outline.copy(alpha = 0.3f),
                                                dividerColor = cardColor,
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = entry.name,
                                                color = colors.onSurface,
                                                fontSize = 14.sp,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Text(
                                                text = if (entry.nightValue != null) {
                                                    "${formatHexColor(entry.value)} / ${formatHexColor(entry.nightValue)}"
                                                } else {
                                                    formatHexColor(entry.value)
                                                },
                                                color = colors.onSurfaceVariant,
                                                fontSize = 11.sp,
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
                                    else Modifier.height(300.dp)
                                ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(themeAttrs, key = { "attr_${it.name}" }) { entry ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    if (entry.section != null) {
                                        Text(
                                            text = entry.section,
                                            color = colors.primary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 4.dp),
                                        )
                                    }
                                    val attrPair = remember(entry.name, scId, context) {
                                        resolveAttrPreviewColors(context, scId, entry.name)
                                    }
                                    val lightColor = attrPair.first
                                    val darkColor = attrPair.second
                                    val selectedPreview = if (dark) darkColor ?: lightColor else lightColor ?: darkColor
                                    Surface(
                                        onClick = { onAttrSelected?.invoke(entry.name, selectedPreview ?: currentColorInt) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = cardColor,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            DualColorSwatch(
                                                lightColor = Color(lightColor ?: currentColorInt),
                                                darkColor = darkColor?.let { Color(it) },
                                                borderColor = colors.outline.copy(alpha = 0.3f),
                                                dividerColor = cardColor,
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = "?attr/${entry.name}",
                                                color = colors.onSurface,
                                                fontSize = 14.sp,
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isLandscape) 42.dp else 48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { onColorSelected(currentColorInt, currentHex) },
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isLandscape) 42.dp else 48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Select")
                    }
                }
            }
        }
    }
}

@Composable
private fun SaturationValuePanel(
    hue: Float,
    saturation: Float,
    value: Float,
    panelHeight: Dp = 200.dp,
    onChange: (saturation: Float, value: Float) -> Unit,
) {
    val hueColor = Color.hsv(hue, 1f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(panelHeight)
            .clip(RoundedCornerShape(18.dp))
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
            val cx = saturation * size.width
            val cy = (1f - value) * size.height
            drawCircle(
                color = Color.White,
                radius = 10.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 3.dp.toPx()),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = 11.5.dp.toPx(),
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(13.dp))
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
            val cx = (hue / 360f).coerceIn(0f, 1f) * size.width
            drawCircle(
                color = Color.White,
                radius = 11.dp.toPx(),
                center = Offset(cx, size.height / 2f),
                style = Stroke(width = 3.dp.toPx()),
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

@Composable
private fun DualColorSwatch(
    lightColor: Color,
    darkColor: Color?,
    borderColor: Color,
    dividerColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.size(28.dp),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, borderColor),
        color = if (darkColor == null) lightColor else dividerColor,
    ) {
        if (darkColor != null) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .background(lightColor),
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(28.dp)
                        .background(dividerColor),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .background(darkColor),
                )
            }
        }
    }
}

private fun loadProjectColors(context: Context, scId: String): List<ProjectColorEntry> {
    return try {
        val manager = ColorsEditorManager(scId)
        val colorsPath = wq.b(scId) + "/files/resource/values/colors.xml"
        val xmlContent = FileUtil.readFileIfExist(colorsPath)
        if (xmlContent.isNullOrBlank()) return emptyList()
        val nightPath = wq.b(scId) + "/files/resource/values-night/colors.xml"
        val nightXml = FileUtil.readFileIfExist(nightPath)
        val nightMap = HashMap<String, Int>()
        if (!nightXml.isNullOrBlank()) {
            val nightList = ArrayList<ColorModel>()
            manager.parseColorsXML(nightList, nightXml)
            nightList.forEach { model ->
                val name = model.colorName ?: return@forEach
                val rawNight = manager.getColorValue(context.applicationContext, model.colorValue, 3, true)
                val parsedNight = try {
                    PropertiesUtil.parseColor(rawNight)
                } catch (_: Exception) {
                    null
                }
                if (parsedNight != null) {
                    nightMap[name] = parsedNight
                }
            }
        }
        val list = ArrayList<ColorModel>()
        manager.parseColorsXML(list, xmlContent)
        list.mapNotNull { model ->
            val name = model.colorName ?: return@mapNotNull null
            val rawValue = manager.getColorValue(context.applicationContext, model.colorValue, 3, false)
            val parsed = try {
                PropertiesUtil.parseColor(rawValue)
            } catch (_: Exception) {
                return@mapNotNull null
            }
            ProjectColorEntry(name = name, value = parsed, nightValue = nightMap[name])
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun resolveAttrPreviewColors(context: Context, scId: String?, attrName: String): Pair<Int?, Int?> {
    return try {
        val manager = if (scId.isNullOrBlank()) ColorsEditorManager() else ColorsEditorManager(scId)
        val lightHex = manager.getColorValue(context, "?attr/$attrName", 3, false)
        val darkHex = manager.getColorValue(context, "?attr/$attrName", 3, true)
        val light = try {
            PropertiesUtil.parseColor(lightHex)
        } catch (_: Exception) {
            null
        }
        val dark = try {
            PropertiesUtil.parseColor(darkHex)
        } catch (_: Exception) {
            null
        }
        Pair(light, dark)
    } catch (_: Exception) {
        Pair(null, null)
    }
}
