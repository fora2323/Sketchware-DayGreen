package org.sketchware.daygreen.libraries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mod.hey.studios.build.BuildSettings
import org.sketchware.daygreen.libraries.dialogs.LibraryDownloaderDialog
import org.sketchware.daygreen.settings.isAppDarkTheme
import org.sketchware.daygreen.settings.sketchwareColorScheme
import pro.sketchware.R

data class LocalLibraryUiItem(
    val name: String,
    val size: String,
    val isEnabled: Boolean,
    val isSelected: Boolean,
    val updateVersion: String? = null,
)

@Composable
fun LocalLibraryScreen(
    items: List<LocalLibraryUiItem>,
    isLoading: Boolean,
    isCheckingUpdates: Boolean,
    isSelectionMode: Boolean,
    notAssociatedWithProject: Boolean,
    searchQuery: String,
    showDownloaderSheet: Boolean,
    autoUpdateCoordinate: String?,
    replaceLibName: String?,
    buildSettings: BuildSettings?,
    localLibFilePath: String,
    onBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleEnabled: (LocalLibraryUiItem) -> Unit,
    onToggleSelected: (LocalLibraryUiItem) -> Unit,
    onStartSelection: (LocalLibraryUiItem) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelected: () -> Unit,
    onOpenDownloader: () -> Unit,
    onStartUpdate: (LocalLibraryUiItem) -> Unit,
    onDismissDownloader: () -> Unit,
    onLibraryDownloaded: () -> Unit,
) {
    MaterialTheme(colorScheme = sketchwareColorScheme()) {
        val colors = MaterialTheme.colorScheme
        val dark = isAppDarkTheme()
        val cardColor = colorResource(
            if (dark) R.color.md_theme_dark_surface_container
            else R.color.md_theme_light_surface_container
        )
        val searchColor = colorResource(
            if (dark) R.color.md_theme_dark_surface_container_high
            else R.color.md_theme_light_surface_container_high
        )
        val selectedCount = items.count { it.isSelected }
        val filteredItems = remember(items, searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) items else items.filter { it.name.contains(q, ignoreCase = true) }
        }
        val updatesCount = remember(items) { items.count { it.updateVersion != null } }
        var warningUsedLib by remember { mutableStateOf<LocalLibraryUiItem?>(null) }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.background,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (isSelectionMode) {
                        Surface(
                            color = colors.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(28.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = onClearSelection) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close selection",
                                        tint = colors.onSurface,
                                    )
                                }
                                Text(
                                    text = "$selectedCount selected",
                                    color = colors.onSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = onSelectAll) {
                                    Icon(
                                        imageVector = Icons.Rounded.SelectAll,
                                        contentDescription = "Select all",
                                        tint = colors.onSurface,
                                    )
                                }
                                IconButton(onClick = onDeleteSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete selected",
                                        tint = colors.error,
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = searchColor,
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = onBack) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = colors.onSurface,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search for libraries",
                                            color = colors.onSurfaceVariant,
                                            fontSize = 15.sp,
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = onSearchQueryChange,
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = colors.onSurface,
                                            fontSize = 15.sp,
                                        ),
                                        cursorBrush = SolidColor(colors.primary),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear",
                                            tint = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isLoading && items.isNotEmpty() && (updatesCount > 0 || isCheckingUpdates)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (isCheckingUpdates) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                )
                                Text(
                                    text = "Checking for updates...",
                                    color = colors.onSurfaceVariant,
                                    fontSize = 12.sp,
                                )
                            } else if (updatesCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.primaryContainer.copy(alpha = 0.7f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SystemUpdateAlt,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "$updatesCount update${if (updatesCount > 1) "s" else ""} available",
                                            color = colors.onPrimaryContainer,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when {
                        isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        filteredItems.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f)
                                    .padding(horizontal = 32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = cardColor,
                                        modifier = Modifier.size(68.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Inventory2,
                                                contentDescription = null,
                                                tint = colors.onSurfaceVariant,
                                                modifier = Modifier.size(32.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (searchQuery.isBlank()) {
                                            "No Local libraries available"
                                        } else {
                                            "No matching libraries"
                                        },
                                        color = colors.onSurface,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = if (searchQuery.isBlank()) {
                                            "You don't have any Local libraries yet, try downloading one."
                                        } else {
                                            "Try searching with a different keyword."
                                        },
                                        color = colors.onSurfaceVariant,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 19.sp,
                                    )
                                }
                            }
                        }

                        else -> {
                            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 6.dp,
                                    bottom = 96.dp + navBarBottom,
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(filteredItems, key = { it.name }) { item ->
                                    LocalLibraryCard(
                                        item = item,
                                        cardColor = cardColor,
                                        isSelectionMode = isSelectionMode,
                                        notAssociatedWithProject = notAssociatedWithProject,
                                        onClick = {
                                            if (isSelectionMode) {
                                                if (!item.isSelected && item.isEnabled) {
                                                    warningUsedLib = item
                                                }
                                                onToggleSelected(item)
                                            } else if (item.updateVersion != null) {
                                                onStartUpdate(item)
                                            } else if (!notAssociatedWithProject) {
                                                onToggleEnabled(item)
                                            }
                                        },
                                        onLongClick = {
                                            if (!isSelectionMode) {
                                                if (item.isEnabled) {
                                                    warningUsedLib = item
                                                }
                                                onStartSelection(item)
                                            }
                                        },
                                        onToggleSwitch = { onToggleEnabled(item) },
                                        onUpdateClick = { onStartUpdate(item) },
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isSelectionMode) {
                    ExtendedFloatingActionButton(
                        onClick = onOpenDownloader,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                            )
                        },
                        text = {
                            Text(
                                text = "Download a library",
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .align(if (items.isEmpty()) Alignment.BottomCenter else Alignment.BottomEnd)
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                            .navigationBarsPadding(),
                    )
                }
            }
        }

        if (showDownloaderSheet) {
            LibraryDownloaderDialog(
                notAssociatedWithProject = notAssociatedWithProject,
                buildSettings = buildSettings,
                localLibFilePath = localLibFilePath,
                autoCoordinate = autoUpdateCoordinate,
                replaceLibName = replaceLibName,
                onDismiss = onDismissDownloader,
                onDownloaded = onLibraryDownloaded,
            )
        }

        warningUsedLib?.let { lib ->
            AlertDialog(
                onDismissRequest = { warningUsedLib = null },
                title = { Text("Warning") },
                text = {
                    Text("This library \"${lib.name}\" is already used in your project. Removing it may break your project. Do you want to continue?")
                },
                confirmButton = {
                    Button(onClick = { warningUsedLib = null }) {
                        Text("Yes")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        onToggleSelected(lib)
                        warningUsedLib = null
                    }) {
                        Text("Cancel")
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LocalLibraryCard(
    item: LocalLibraryUiItem,
    cardColor: androidx.compose.ui.graphics.Color,
    isSelectionMode: Boolean,
    notAssociatedWithProject: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleSwitch: () -> Unit,
    onUpdateClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val hasUpdate = item.updateVersion != null
    val shape = RoundedCornerShape(18.dp)
    val bgColor = when {
        item.isSelected -> colors.primaryContainer.copy(alpha = 0.45f)
        hasUpdate -> colors.primaryContainer.copy(alpha = 0.22f)
        else -> cardColor
    }
    val border = when {
        item.isSelected -> BorderStroke(1.5.dp, colors.primary)
        hasUpdate -> BorderStroke(1.dp, colors.primary.copy(alpha = 0.5f))
        else -> BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.28f))
    }

    Surface(
        shape = shape,
        color = bgColor,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        item.isSelected -> colors.primary
                        hasUpdate -> colors.primary.copy(alpha = 0.18f)
                        item.isEnabled -> colors.primaryContainer
                        else -> colors.surfaceContainerHighest
                    },
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                item.isSelected -> Icons.Rounded.CheckCircle
                                hasUpdate -> Icons.Rounded.SystemUpdateAlt
                                else -> Icons.Rounded.LibraryBooks
                            },
                            contentDescription = null,
                            tint = when {
                                item.isSelected -> colors.onPrimary
                                hasUpdate -> colors.primary
                                item.isEnabled -> colors.onPrimaryContainer
                                else -> colors.onSurfaceVariant
                            },
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        color = colors.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = item.size,
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        )
                        if (hasUpdate) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.primary.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = "Update v${item.updateVersion}",
                                    color = colors.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        } else if (item.isEnabled && !notAssociatedWithProject) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.primaryContainer.copy(alpha = 0.7f),
                            ) {
                                Text(
                                    text = "Active",
                                    color = colors.onPrimaryContainer,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }

                if (!isSelectionMode) {
                    Switch(
                        checked = item.isEnabled,
                        onCheckedChange = { onToggleSwitch() },
                        enabled = !notAssociatedWithProject,
                    )
                }
            }

            if (hasUpdate && !isSelectionMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "New version ${item.updateVersion} is available",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = onUpdateClick,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdateAlt,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Update",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
