package org.sketchware.daygreen.proguard

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sketchware.daygreen.settings.isAppDarkTheme
import org.sketchware.daygreen.settings.sketchwareColorScheme
import pro.sketchware.R

data class ProguardLibraryChoice(
    val name: String,
    val checked: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProguardManagerScreen(
    allowR8: Boolean,
    shrinkingEnabled: Boolean,
    r8Enabled: Boolean,
    shrinkResourcesEnabled: Boolean,
    debugFilesEnabled: Boolean,
    showFullModeDialog: Boolean,
    fullModeLibraries: List<ProguardLibraryChoice>,
    onBack: () -> Unit,
    onToggleShrinking: (Boolean) -> Unit,
    onToggleR8: (Boolean) -> Unit,
    onOpenRulesEditor: () -> Unit,
    onOpenFullModeDialog: () -> Unit,
    onDismissFullModeDialog: () -> Unit,
    onSaveFullModeLibraries: (List<String>) -> Unit,
    onToggleShrinkResources: (Boolean) -> Unit,
    onToggleDebugFiles: (Boolean) -> Unit,
) {
    MaterialTheme(colorScheme = sketchwareColorScheme()) {
        val colors = MaterialTheme.colorScheme
        val dark = isAppDarkTheme()
        val cardColor = colorResource(
            if (dark) R.color.md_theme_dark_surface_container
            else R.color.md_theme_light_surface_container
        )
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

        val masterBg by animateColorAsState(
            targetValue = if (shrinkingEnabled) colors.primaryContainer else colors.surfaceContainerHigh,
            label = "masterBg",
        )
        val masterFg by animateColorAsState(
            targetValue = if (shrinkingEnabled) colors.onPrimaryContainer else colors.onSurface,
            label = "masterFg",
        )

        val optionsEnabled = shrinkingEnabled && allowR8
        val optionsAlpha = if (optionsEnabled) 1f else 0.45f

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = colors.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                LargeTopAppBar(
                    title = {
                        Text(
                            text = "Code Shrinking Manager",
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = colors.background,
                        scrolledContainerColor = cardColor,
                    ),
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { innerPadding ->
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 28.dp + navBarBottom,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Surface(
                        onClick = { if (allowR8) onToggleShrinking(!shrinkingEnabled) },
                        enabled = allowR8,
                        shape = RoundedCornerShape(22.dp),
                        color = masterBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (allowR8) 1f else 0.5f),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Use Code Shrinking",
                                    color = masterFg,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (shrinkingEnabled) "Enabled for this project" else "Tap to enable R8 / ProGuard",
                                    color = masterFg.copy(alpha = 0.78f),
                                    fontSize = 12.sp,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = shrinkingEnabled,
                                onCheckedChange = onToggleShrinking,
                                enabled = allowR8,
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.errorContainer.copy(alpha = if (dark) 0.25f else 0.4f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = colors.error,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp),
                            )
                            Text(
                                text = "Using R8/ProGuard might be risky to some extent. Make sure to provide a proper rules configuration file in order not to break your project.",
                                color = colors.onSurface,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }

                item {
                    SectionLabel("Configuration")
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(optionsAlpha),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ToggleSettingRow(
                                title = "Use R8",
                                description = "Activating R8/ProGuard will minimize and obfuscate your project by renaming existing classes and methods at compilation time.",
                                checked = r8Enabled,
                                enabled = optionsEnabled,
                                onCheckedChange = onToggleR8,
                            )
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            ActionSettingRow(
                                title = "Code Shrinker Rules",
                                description = "Configure R8/ProGuard by editing the rules file so ProGuard does not break your project.",
                                enabled = optionsEnabled,
                                onClick = onOpenRulesEditor,
                            )
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            ActionSettingRow(
                                title = "Full Mode",
                                description = "Include specific local libs in R8/ProGuard processing. Selected libs will be compiled to dex instead of reusing prebuilt DEX files.",
                                enabled = optionsEnabled,
                                onClick = onOpenFullModeDialog,
                            )
                        }
                    }
                }

                item {
                    SectionLabel("Optimization & Output")
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(optionsAlpha),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ToggleSettingRow(
                                title = "Shrink Resources",
                                description = "Remove unused resources from the final APK to reduce app size. Requires Code Shrinking to be enabled.",
                                checked = shrinkResourcesEnabled,
                                enabled = optionsEnabled,
                                onCheckedChange = onToggleShrinkResources,
                            )
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            ToggleSettingRow(
                                title = "Generate debug files",
                                description = "Generate additional debug files such as mapping, seeds, and usage logs during shrinking.",
                                checked = debugFilesEnabled,
                                enabled = optionsEnabled,
                                onCheckedChange = onToggleDebugFiles,
                            )
                        }
                    }
                }
            }
        }

        if (showFullModeDialog) {
            FullModeLibrariesDialog(
                libraries = fullModeLibraries,
                onDismiss = onDismissFullModeDialog,
                onSave = onSaveFullModeLibraries,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = MaterialTheme.colorScheme.primary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
    )
}

@Composable
private fun ToggleSettingRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                color = colors.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun ActionSettingRow(
    title: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                color = colors.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.surfaceContainerHighest,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = title,
                tint = colors.primary,
                modifier = Modifier.padding(8.dp),
            )
        }
    }
}

@Composable
private fun FullModeLibrariesDialog(
    libraries: List<ProguardLibraryChoice>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit,
) {
    val checkedStates = remember(libraries) {
        mutableStateListOf<Boolean>().apply {
            libraries.forEach { add(it.checked) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Local libraries") },
        text = {
            if (libraries.isEmpty()) {
                Text("No local libraries added to this project.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(libraries.indices.toList()) { index ->
                        val lib = libraries[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { checkedStates[index] = !checkedStates[index] }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checkedStates[index],
                                onCheckedChange = { checkedStates[index] = it },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lib.name,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val selected = libraries.filterIndexed { index, _ -> checkedStates[index] }.map { it.name }
                onSave(selected)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
