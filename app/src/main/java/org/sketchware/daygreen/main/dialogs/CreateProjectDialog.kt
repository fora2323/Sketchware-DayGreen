package org.sketchware.daygreen.main.dialogs

import a.a.a.GB
import a.a.a.lC
import a.a.a.nB
import a.a.a.oB
import a.a.a.wq
import a.a.a.yB
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.besome.sketch.projects.ThemeManager
import extensions.anbui.daydream.project.ProjectApplication
import extensions.anbui.daydream.project.ProjectData
import mod.hey.studios.project.ProjectSettings
import mod.hey.studios.util.ProjectFile
import org.sketchware.daygreen.Config
import org.sketchware.daygreen.FileCheckUtils
import org.sketchware.daygreen.settings.isAppDarkTheme
import pro.sketchware.R
import pro.sketchware.utility.FileUtil
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

private val THEME_COLOR_KEYS = arrayOf(
    "color_accent",
    "color_primary",
    "color_primary_dark",
    "color_control_highlight",
    "color_control_normal",
)

private val THEME_COLOR_LABELS = arrayOf(
    "colorAccent",
    "colorPrimary",
    "colorPrimaryDark",
    "colorControlHighlight",
    "colorControlNormal",
)

private val SDK_OPTIONS = listOf(
    "21", "22", "23", "24", "25", "26", "27", "28", "29",
    "30", "31", "32", "33", "34", "35", "36", "37",
)

private val SDK_LABELS = mapOf(
    "21" to "21 (Android 5.0)",
    "22" to "22 (Android 5.1)",
    "23" to "23 (Android 6.0)",
    "24" to "24 (Android 7.0)",
    "25" to "25 (Android 7.1)",
    "26" to "26 (Android 8.0)",
    "27" to "27 (Android 8.1)",
    "28" to "28 (Android 9.0)",
    "29" to "29 (Android 10)",
    "30" to "30 (Android 11)",
    "31" to "31 (Android 12)",
    "32" to "32 (Android 12L)",
    "33" to "33 (Android 13)",
    "34" to "34 (Android 14)",
    "35" to "35 (Android 15)",
    "36" to "36 (Android 16)",
    "37" to "37 (Android 17)",
)

private val TEMPLATE_LABELS = listOf(
    "Non-AndroidX",
    "AndroidX",
    "Toolbar + FAB",
    "Drawer + FAB",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectDialog(
    editingScId: String?,
    sheetColor: Color,
    onDismiss: () -> Unit,
    onSaved: (scId: String, isNew: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val dark = isAppDarkTheme()
    val cardColor = androidx.compose.ui.res.colorResource(
        if (dark) {
            R.color.md_theme_dark_surface_container
        } else {
            R.color.md_theme_light_surface_container
        }
    )
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val isEditing = !editingScId.isNullOrEmpty()
    val presets = remember { ThemeManager.getThemePresets() }
    val installedSdks = remember(context) { FileCheckUtils.getInstalledSdks(context) }
    val compileOptions = remember(installedSdks) {
        if (installedSdks.isEmpty()) listOf("") else installedSdks.map { it.toString() }
    }

    var scId by remember(editingScId) { mutableStateOf(editingScId ?: "") }
    var appName by remember(editingScId) { mutableStateOf("") }
    var wsName by remember(editingScId) { mutableStateOf("") }
    var packageName by remember(editingScId) { mutableStateOf("") }
    var versionCode by remember(editingScId) { mutableStateOf("1") }
    var versionName by remember(editingScId) { mutableStateOf("1.0") }
    var selectedPresetIndex by remember(editingScId) { mutableIntStateOf(0) }
    var selectedTemplate by remember(editingScId) { mutableIntStateOf(1) }
    var customIcon by remember(editingScId) { mutableStateOf(false) }
    var isIconAdaptive by remember(editingScId) { mutableStateOf(false) }
    var compileSdk by remember(editingScId) {
        mutableStateOf(if (installedSdks.isEmpty()) "" else installedSdks.last().toString())
    }
    var minSdk by remember(editingScId) { mutableStateOf(Config.VAR_DEFAULT_MIN_SDK_VERSION.toString()) }
    var targetSdk by remember(editingScId) { mutableStateOf(Config.VAR_DEFAULT_TARGET_SDK_VERSION.toString()) }
    var appClassName by remember(editingScId) { mutableStateOf(".SketchApplication") }
    var enableViewBinding by remember(editingScId) { mutableStateOf(false) }
    var disableOldMethods by remember(editingScId) { mutableStateOf(true) }
    var enableBridgelessThemes by remember(editingScId) { mutableStateOf(false) }
    var enableNative by remember(editingScId) { mutableStateOf(false) }
    var themeColors by remember(editingScId) {
        mutableStateOf(
            intArrayOf(
                ProjectFile.getDefaultColor(ProjectFile.COLOR_ACCENT),
                ProjectFile.getDefaultColor(ProjectFile.COLOR_PRIMARY),
                ProjectFile.getDefaultColor(ProjectFile.COLOR_PRIMARY_DARK),
                ProjectFile.getDefaultColor(ProjectFile.COLOR_CONTROL_HIGHLIGHT),
                ProjectFile.getDefaultColor(ProjectFile.COLOR_CONTROL_NORMAL),
            )
        )
    }
    var showAdvanced by remember { mutableStateOf(false) }
    var showIconCreator by remember { mutableStateOf(false) }
    var selectedIconBitmap by remember(editingScId) { mutableStateOf<Bitmap?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(editingScId) {
        if (isEditing) {
            val targetId = editingScId!!
            val metadata = lC.b(targetId)
            scId = targetId
            packageName = yB.c(metadata, "my_sc_pkg_name")
            wsName = yB.c(metadata, "my_ws_name")
            appName = yB.c(metadata, "my_app_name")
            versionCode = yB.c(metadata, "sc_ver_code").ifBlank { "1" }
            versionName = yB.c(metadata, "sc_ver_name").ifBlank { "1.0" }
            customIcon = yB.a(metadata, "custom_icon")
            isIconAdaptive = yB.a(metadata, "isIconAdaptive")
            if (customIcon) {
                val iconFile = File(wq.e() + File.separator + targetId, "icon.png")
                if (iconFile.exists()) {
                    selectedIconBitmap = BitmapFactory.decodeFile(iconFile.absolutePath)
                }
            }
            val loadedColors = themeColors.copyOf()
            for (i in THEME_COLOR_KEYS.indices) {
                loadedColors[i] = yB.a(metadata, THEME_COLOR_KEYS[i], loadedColors[i])
            }
            themeColors = loadedColors
            selectedPresetIndex = -1

            val settings = ProjectSettings(targetId)
            compileSdk = settings.getValue(
                ProjectSettings.SETTING_COMPILE_SDK_VERSION,
                if (installedSdks.isEmpty()) "" else installedSdks.last().toString()
            )
            minSdk = settings.getValue(
                ProjectSettings.SETTING_MINIMUM_SDK_VERSION,
                Config.VAR_DEFAULT_MIN_SDK_VERSION.toString()
            )
            targetSdk = settings.getValue(
                ProjectSettings.SETTING_TARGET_SDK_VERSION,
                Config.VAR_DEFAULT_TARGET_SDK_VERSION.toString()
            )
            appClassName = settings.getValue(ProjectSettings.SETTING_APPLICATION_CLASS, ".SketchApplication")
            enableViewBinding = settings.getValue(ProjectSettings.SETTING_ENABLE_VIEWBINDING, "false") == "true"
            disableOldMethods = settings.getValue(ProjectSettings.SETTING_DISABLE_OLD_METHODS, "true") == "true"
            enableBridgelessThemes = settings.getValue(ProjectSettings.SETTING_ENABLE_BRIDGELESS_THEMES, "false") == "true"
            enableNative = settings.getValue(ProjectSettings.SETTING_ENABLE_NATIVE, "false") == "true"
            selectedTemplate = settings.getValue(ProjectSettings.SETTING_PROJECT_TEMPLATE, "1").toIntOrNull() ?: 1
        } else {
            val newId = lC.b()
            val defaultName = lC.c()
            scId = newId
            wsName = defaultName
            packageName = "com.my.${defaultName.lowercase()}"
            appName = defaultName
            versionCode = "1"
            versionName = "1.0"
            if (presets.isNotEmpty()) {
                val preset = presets[0]
                themeColors = intArrayOf(
                    preset.colorAccent,
                    preset.colorPrimary,
                    preset.colorPrimaryDark,
                    preset.colorControlHighlight,
                    preset.colorControlNormal,
                )
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = if (isEditing) "Project Settings" else "Create Project",
                color = colors.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isEditing) {
                    "Update project metadata and build options"
                } else {
                    "Configure your new Android project"
                },
                color = colors.onSurfaceVariant,
                fontSize = 13.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                onClick = { if (scId.isNotEmpty()) showIconCreator = true },
                shape = RoundedCornerShape(16.dp),
                color = cardColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selectedIconBitmap != null) {
                        Image(
                            bitmap = selectedIconBitmap!!.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF9C6B00)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Android,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Project icon",
                            color = colors.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when {
                                !customIcon -> "Default icon · Tap to customize"
                                isIconAdaptive -> "Adaptive icon (mipmap)"
                                else -> "Standard icon (mipmap)"
                            },
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        )
                    }
                    if (customIcon) {
                        OutlinedButton(
                            onClick = {
                                customIcon = false
                                isIconAdaptive = false
                                selectedIconBitmap = null
                            },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("Reset", fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = appName,
                onValueChange = {
                    appName = it
                    errorText = null
                },
                label = { Text("Application name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = packageName,
                onValueChange = {
                    packageName = it
                    errorText = null
                },
                label = { Text("Package name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = wsName,
                onValueChange = {
                    wsName = it
                    errorText = null
                },
                label = { Text("Project name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = versionCode,
                    onValueChange = {
                        versionCode = it.filter { ch -> ch.isDigit() }
                        errorText = null
                    },
                    label = { Text("Version code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = versionName,
                    onValueChange = {
                        versionName = it
                        errorText = null
                    },
                    label = { Text("Version name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
            }

            if (!isEditing) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Template",
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TEMPLATE_LABELS.forEachIndexed { index, label ->
                        val selected = selectedTemplate == index
                        Surface(
                            onClick = { selectedTemplate = index },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) colors.primaryContainer else cardColor,
                            border = if (selected) BorderStroke(1.dp, colors.primary) else null,
                        ) {
                            Text(
                                text = label,
                                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Theme preset",
                color = colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                presets.forEachIndexed { index, preset ->
                    val selected = selectedPresetIndex == index
                    Surface(
                        onClick = {
                            selectedPresetIndex = index
                            themeColors = intArrayOf(
                                preset.colorAccent,
                                preset.colorPrimary,
                                preset.colorPrimaryDark,
                                preset.colorControlHighlight,
                                preset.colorControlNormal,
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = cardColor,
                        border = if (selected) BorderStroke(2.dp, colors.primary) else null,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.colorPrimary))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = preset.name,
                                color = colors.onSurface,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                onClick = { showAdvanced = !showAdvanced },
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Advanced settings",
                        color = colors.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                    )
                }
            }

            if (showAdvanced) {
                Spacer(modifier = Modifier.height(10.dp))
                SdkPickerField(
                    label = "Compile SDK version",
                    selected = compileSdk.ifBlank { "None" },
                    options = compileOptions.map { it.ifBlank { "None" } },
                    onSelect = { compileSdk = if (it == "None") "" else it },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                SdkPickerField(
                    label = "Minimum SDK version",
                    selected = minSdk,
                    options = SDK_OPTIONS,
                    onSelect = { minSdk = it },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                SdkPickerField(
                    label = "Target SDK version",
                    selected = targetSdk,
                    options = SDK_OPTIONS,
                    onSelect = { targetSdk = it },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = appClassName,
                    onValueChange = { appClassName = it },
                    label = { Text("Application class") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(8.dp))

                ToggleSettingRow("ViewBinding", enableViewBinding) { enableViewBinding = it }
                ToggleSettingRow("Disable old methods", disableOldMethods) { disableOldMethods = it }
                ToggleSettingRow("Bridgeless Material theme", enableBridgelessThemes) { enableBridgelessThemes = it }
                ToggleSettingRow("Native libraries", enableNative) { enableNative = it }
            }

            if (errorText != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorText!!,
                    color = colors.error,
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { if (!isSaving) onDismiss() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Cancel")
                }
                Button(
                    enabled = !isSaving,
                    onClick = {
                        val trimmedApp = appName.trim()
                        val trimmedPkg = packageName.trim()
                        val trimmedWs = wsName.trim()
                        val trimmedCode = versionCode.trim().ifBlank { "1" }
                        val trimmedVer = versionName.trim().ifBlank { "1.0" }
                        val pkgRegex = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

                        when {
                            trimmedApp.isEmpty() -> errorText = "Application name cannot be empty"
                            !pkgRegex.matches(trimmedPkg) -> errorText = "Invalid package name"
                            trimmedWs.isEmpty() -> errorText = "Project name cannot be empty"
                            scId.isEmpty() -> errorText = "Project ID is not ready"
                            else -> {
                                isSaving = true
                                val finalColors = themeColors.copyOf()
                                val targetId = scId
                                val finalAppClass = appClassName.trim().ifBlank { ".SketchApplication" }
                                Executors.newSingleThreadExecutor().execute {
                                    saveProjectData(
                                        context = context,
                                        scId = targetId,
                                        isEditing = isEditing,
                                        appName = trimmedApp,
                                        wsName = trimmedWs,
                                        packageName = trimmedPkg,
                                        versionCode = trimmedCode,
                                        versionName = trimmedVer,
                                        customIcon = customIcon,
                                        isIconAdaptive = isIconAdaptive,
                                        iconBitmap = selectedIconBitmap,
                                        themeColors = finalColors,
                                        compileSdk = compileSdk,
                                        minSdk = minSdk,
                                        targetSdk = targetSdk,
                                        appClassName = finalAppClass,
                                        enableViewBinding = enableViewBinding,
                                        disableOldMethods = disableOldMethods,
                                        enableBridgelessThemes = enableBridgelessThemes,
                                        enableNative = enableNative,
                                        selectedTemplate = selectedTemplate,
                                    )
                                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                                        isSaving = false
                                        onSaved(targetId, !isEditing)
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary,
                        )
                    } else {
                        Text(if (isEditing) "Save changes" else "Create")
                    }
                }
            }
        }
    }

    if (showIconCreator && scId.isNotEmpty()) {
        IconCreatorDialog(
            scId = scId,
            initialAdaptive = isIconAdaptive,
            sheetColor = sheetColor,
            onDismiss = { showIconCreator = false },
            onApply = { result ->
                selectedIconBitmap = result.previewBitmap
                isIconAdaptive = result.isAdaptive
                customIcon = true
                showIconCreator = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SdkPickerField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val displayText = SDK_LABELS[selected] ?: selected
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(16.dp),
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(SDK_LABELS[option] ?: option) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun saveProjectData(
    context: Context,
    scId: String,
    isEditing: Boolean,
    appName: String,
    wsName: String,
    packageName: String,
    versionCode: String,
    versionName: String,
    customIcon: Boolean,
    isIconAdaptive: Boolean,
    iconBitmap: Bitmap?,
    themeColors: IntArray,
    compileSdk: String,
    minSdk: String,
    targetSdk: String,
    appClassName: String,
    enableViewBinding: Boolean,
    disableOldMethods: Boolean,
    enableBridgelessThemes: Boolean,
    enableNative: Boolean,
    selectedTemplate: Int,
) {
    val data = HashMap<String, Any>()
    data["sc_id"] = scId
    data["my_sc_pkg_name"] = packageName
    data["my_ws_name"] = wsName
    data["my_app_name"] = appName
    data["custom_icon"] = customIcon
    data["isIconAdaptive"] = isIconAdaptive
    data["sc_ver_code"] = versionCode
    data["sc_ver_name"] = versionName
    data["sketchware_ver"] = GB.d(context)
    for (i in THEME_COLOR_KEYS.indices) {
        data[THEME_COLOR_KEYS[i]] = themeColors[i]
    }

    if (isEditing) {
        lC.b(scId, data)
        updateProjectResources(scId, appName, themeColors)
    } else {
        data["my_sc_reg_dt"] = nB().a("yyyyMMddHHmmss")
        lC.a(scId, data)
        updateProjectResources(scId, appName, themeColors)
        wq.a(context, scId)
        oB().b(wq.b(scId))
    }

    val projectSettings = ProjectSettings(scId)
    projectSettings.setValue(ProjectSettings.SETTING_COMPILE_SDK_VERSION, compileSdk)
    projectSettings.setValue(ProjectSettings.SETTING_MINIMUM_SDK_VERSION, minSdk)
    projectSettings.setValue(ProjectSettings.SETTING_TARGET_SDK_VERSION, targetSdk)
    projectSettings.setValue(ProjectSettings.SETTING_APPLICATION_CLASS, appClassName)
    projectSettings.setValue(ProjectSettings.SETTING_ENABLE_VIEWBINDING, if (enableViewBinding) "true" else "false")
    projectSettings.setValue(ProjectSettings.SETTING_DISABLE_OLD_METHODS, if (disableOldMethods) "true" else "false")
    projectSettings.setValue(ProjectSettings.SETTING_ENABLE_BRIDGELESS_THEMES, if (enableBridgelessThemes) "true" else "false")
    projectSettings.setValue(ProjectSettings.SETTING_ENABLE_NATIVE, if (enableNative) "true" else "false")
    projectSettings.setValue(ProjectSettings.SETTING_NEW_XML_COMMAND, "true")
    projectSettings.setValue(ProjectSettings.SETTING_PROJECT_TEMPLATE, selectedTemplate.toString())

    ProjectApplication.createApplicationFile(scId, packageName, appClassName)

    if (!isEditing) {
        ProjectData.setDataForFirstTimeProjectCreation(scId, enableViewBinding, minSdk == "24", selectedTemplate)
    }

    val iconRoot = wq.e() + File.separator + scId
    val iconFile = File(iconRoot, "icon.png")
    val mipmapsDir = File(iconRoot, "mipmaps")
    val tempIconsDir = File(iconRoot, "temp_icons")

    if (customIcon) {
        if (iconBitmap != null) {
            try {
                File(iconRoot).mkdirs()
                FileOutputStream(iconFile).use { out ->
                    iconBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                }
            } catch (_: Exception) {
            }
        }
        if (tempIconsDir.exists()) {
            try {
                FileUtil.deleteFile(mipmapsDir.absolutePath + File.separator)
                FileUtil.copyDirectory(tempIconsDir, mipmapsDir)
                FileUtil.deleteFile(tempIconsDir.absolutePath + File.separator)
            } catch (_: Exception) {
            }
        }
    } else {
        try {
            if (iconFile.exists()) iconFile.delete()
            if (mipmapsDir.exists()) FileUtil.deleteFile(mipmapsDir.absolutePath + File.separator)
            if (tempIconsDir.exists()) FileUtil.deleteFile(tempIconsDir.absolutePath + File.separator)
        } catch (_: Exception) {
        }
    }
}

private fun updateProjectResources(scId: String, appName: String, themeColors: IntArray) {
    val baseDir = "${wq.b(scId)}/files/resource/values/"
    val stringsFilePath = "${baseDir}strings.xml"
    val colorsFilePath = "${baseDir}colors.xml"

    if (FileUtil.isExistFile(stringsFilePath)) {
        val xmlContent = FileUtil.readFile(stringsFilePath)
        val updated = xmlContent.replace(
            Regex("(<string\\s+name=\"app_name\">)(.*?)(</string>)"),
            "$1$appName$3"
        )
        FileUtil.writeFile(stringsFilePath, updated)
    }

    if (FileUtil.isExistFile(colorsFilePath)) {
        var xmlContent = FileUtil.readFile(colorsFilePath)
        for (i in THEME_COLOR_KEYS.indices) {
            val colorName = THEME_COLOR_LABELS[i]
            val newColor = String.format("#%06X", 0xFFFFFF and themeColors[i])
            xmlContent = xmlContent.replace(
                Regex("(<color\\s+name=\"$colorName\">)(.*?)(</color>)"),
                "$1$newColor$3"
            )
        }
        FileUtil.writeFile(colorsFilePath, xmlContent)
    }
}
