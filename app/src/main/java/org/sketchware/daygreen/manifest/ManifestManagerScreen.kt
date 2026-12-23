package org.sketchware.daygreen.manifest

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Input
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sketchware.daygreen.settings.isAppDarkTheme
import org.sketchware.daygreen.settings.sketchwareColorScheme
import pro.sketchware.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManifestManagerScreen(
    manualEditEnabled: Boolean,
    activities: List<String>,
    currentLauncherActivity: String,
    defaultActivityName: String,
    onBack: () -> Unit,
    onShowSource: () -> Unit,
    onToggleManualEdit: (Boolean) -> Unit,
    onOpenXmlEditor: () -> Unit,
    onOpenApplication: () -> Unit,
    onOpenPermissions: () -> Unit,
    onSaveLauncherActivity: (String) -> Unit,
    onOpenAllActivities: () -> Unit,
    onOpenAppComponents: () -> Unit,
    onOpenActivityAttributes: (String) -> Unit,
    onAddActivity: (String) -> Unit,
    onDeleteActivity: (String) -> Unit,
) {
    MaterialTheme(colorScheme = sketchwareColorScheme()) {
        val colors = MaterialTheme.colorScheme
        val dark = isAppDarkTheme()
        val cardColor = colorResource(
            if (dark) {
                R.color.md_theme_dark_surface_container
            } else {
                R.color.md_theme_light_surface_container
            }
        )
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

        var showLauncherDialog by remember { mutableStateOf(false) }
        var showAddActivityDialog by remember { mutableStateOf(false) }
        var activityToDelete by remember { mutableStateOf<String?>(null) }

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = colors.background,
            topBar = {
                LargeTopAppBar(
                    title = { Text("AndroidManifest Manager") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onShowSource) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = "Show Manifest Source",
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = colors.background,
                        scrolledContainerColor = cardColor,
                        titleContentColor = colors.onBackground,
                        navigationIconContentColor = colors.onBackground,
                        actionIconContentColor = colors.onBackground,
                    ),
                )
            },
            bottomBar = {
                Surface(
                    color = colors.background,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Button(
                            onClick = { showAddActivityDialog = true },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Text(
                                text = "Add Activity",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardColor,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleManualEdit(!manualEditEnabled) }
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Enable Editor Manifest",
                                    color = colors.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Enable it so you can edit the manifest in full mode.",
                                    color = colors.onSurfaceVariant,
                                    fontSize = 12.sp,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = manualEditEnabled,
                                onCheckedChange = onToggleManualEdit,
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (manualEditEnabled) 1f else 0.6f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                        ) {
                            Text(
                                text = "Edit Manifest XML",
                                color = colors.onSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Edit AndroidManifest.xml directly in the code editor",
                                color = colors.onSurfaceVariant,
                                fontSize = 13.sp,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onOpenXmlEditor,
                                enabled = manualEditEnabled,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                            ) {
                                Text("Open Xml Editor")
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardColor,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ManifestMenuRow(
                                icon = Icons.Rounded.SettingsApplications,
                                title = "Application",
                                subtitle = "Default properties for the app",
                                enabled = true,
                                onClick = onOpenApplication,
                            )
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            ManifestMenuRow(
                                icon = Icons.Rounded.VerifiedUser,
                                title = "Permissions",
                                subtitle = "Add custom Permissions to the app",
                                enabled = true,
                                onClick = onOpenPermissions,
                            )
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            ManifestMenuRow(
                                icon = Icons.Rounded.Input,
                                title = "Launcher Activity",
                                subtitle = "Change the default Launcher Activity",
                                enabled = true,
                                onClick = { showLauncherDialog = true },
                            )
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            ManifestMenuRow(
                                icon = Icons.Rounded.Fullscreen,
                                title = "All Activities",
                                subtitle = "Add attributes for all Activities",
                                enabled = true,
                                onClick = onOpenAllActivities,
                            )
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            ManifestMenuRow(
                                icon = Icons.Rounded.Extension,
                                title = "App Components",
                                subtitle = "Add extra components",
                                enabled = true,
                                onClick = onOpenAppComponents,
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Activities",
                        color = colors.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 6.dp, top = 4.dp),
                    )
                }

                if (activities.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cardColor,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No custom activity attributes yet",
                                color = colors.onSurfaceVariant,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(activities, key = { it }) { activityName ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cardColor,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onOpenActivityAttributes(activityName)
                                    }
                                    .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = activityName,
                                    color = colors.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { activityToDelete = activityName },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = colors.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showLauncherDialog) {
            ActivityNameInputDialog(
                title = "Change Launcher Activity",
                initialValue = currentLauncherActivity,
                onDismiss = { showLauncherDialog = false },
                onSave = { name ->
                    showLauncherDialog = false
                    onSaveLauncherActivity(name)
                },
            )
        }

        if (showAddActivityDialog) {
            ActivityNameInputDialog(
                title = "Add Activity",
                initialValue = defaultActivityName,
                onDismiss = { showAddActivityDialog = false },
                onSave = { name ->
                    showAddActivityDialog = false
                    onAddActivity(name)
                },
            )
        }

        val deletingName = activityToDelete
        if (deletingName != null) {
            AlertDialog(
                onDismissRequest = { activityToDelete = null },
                containerColor = cardColor,
                titleContentColor = colors.onSurface,
                textContentColor = colors.onSurfaceVariant,
                shape = RoundedCornerShape(28.dp),
                title = {
                    Text(
                        text = "Delete Activity",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                text = { Text("Do you want to remove attributes for \"$deletingName\"?") },
                confirmButton = {
                    Button(
                        onClick = {
                            activityToDelete = null
                            onDeleteActivity(deletingName)
                        },
                        shape = RoundedCornerShape(50),
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    FilledTonalButton(
                        onClick = { activityToDelete = null },
                        shape = RoundedCornerShape(50),
                    ) {
                        Text("Cancel")
                    }
                },
            )
        }
    }
}

@Composable
private fun ManifestMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = colors.onSurfaceVariant,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun ActivityNameInputDialog(
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var value by remember(initialValue) { mutableStateOf(initialValue) }
    var error by remember { mutableStateOf<String?>(null) }

    val colors = MaterialTheme.colorScheme
    val dark = isAppDarkTheme()
    val dialogContainer = colorResource(
        if (dark) {
            R.color.md_theme_dark_surface_container
        } else {
            R.color.md_theme_light_surface_container
        }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogContainer,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurfaceVariant,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = title,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = value,
                    onValueChange = {
                        value = it
                        error = null
                    },
                    label = { Text("Activity name") },
                    singleLine = true,
                    isError = error != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = error!!,
                        color = colors.error,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = value.trim()
                    if (trimmed.isEmpty()) {
                        error = "Enter activity name"
                    } else {
                        onSave(trimmed)
                    }
                },
                shape = RoundedCornerShape(50),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            FilledTonalButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
            ) {
                Text("Cancel")
            }
        },
    )
}
