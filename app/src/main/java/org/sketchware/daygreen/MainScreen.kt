package org.sketchware.daygreen

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sketchware.daygreen.settings.isAppDarkTheme
import org.sketchware.daygreen.settings.sketchwareColorScheme
import pro.sketchware.R
import java.io.File

data class MainProjectItem(
    val scId: String,
    val appName: String,
    val wsName: String,
    val packageName: String,
    val iconPath: String?,
    val isPinned: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainGetStartedScreen(
    projects: List<MainProjectItem>,
    showProjectsSheet: Boolean,
    onCreateProject: () -> Unit,
    onOpenProjectsSheet: () -> Unit,
    onDismissProjectsSheet: () -> Unit,
    onCloneGitRepository: () -> Unit,
    onPreferences: () -> Unit,
    onOpenProjectItem: (MainProjectItem) -> Unit,
    onTogglePinProject: (MainProjectItem) -> Unit,
    onCloneProject: (MainProjectItem) -> Unit,
    onGitProject: (MainProjectItem) -> Unit,
    onBackupProject: (MainProjectItem) -> Unit,
    onExportProject: (MainProjectItem) -> Unit,
    onProjectSettings: (MainProjectItem) -> Unit,
    onDeleteProject: (MainProjectItem) -> Unit,
) {
    MaterialTheme(colorScheme = sketchwareColorScheme()) {
        val colors = MaterialTheme.colorScheme
        val dark = isAppDarkTheme()
        val containerColor = colorResource(
            if (dark) {
                R.color.md_theme_dark_surface_container
            } else {
                R.color.md_theme_light_surface_container
            }
        )
        val sheetColor = colorResource(
            if (dark) {
                R.color.md_theme_dark_surface_container_low
            } else {
                R.color.md_theme_light_surface_container_low
            }
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.background,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 360.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        modifier = Modifier.size(88.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = containerColor,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.splash_logo),
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(52.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Get Started",
                        color = colors.onBackground,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Start building your next great project!",
                        color = colors.onSurfaceVariant,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GetStartedActionCard(
                            painter = rememberVectorPainter(Icons.Rounded.Add),
                            label = "Create project",
                            containerColor = containerColor,
                            contentColor = colors.onSurface,
                            onClick = onCreateProject,
                        )
                        GetStartedActionCard(
                            painter = rememberVectorPainter(Icons.Rounded.Folder),
                            label = "Open project",
                            containerColor = containerColor,
                            contentColor = colors.onSurface,
                            onClick = onOpenProjectsSheet,
                        )
                        GetStartedActionCard(
                            painter = painterResource(R.drawable.ic_mtrl_version_control),
                            label = "Clone git repository",
                            containerColor = containerColor,
                            contentColor = colors.onSurface,
                            onClick = onCloneGitRepository,
                        )
                        GetStartedActionCard(
                            painter = rememberVectorPainter(Icons.Rounded.Settings),
                            label = "Preferences",
                            containerColor = containerColor,
                            contentColor = colors.onSurface,
                            onClick = onPreferences,
                        )
                    }
                }
            }
        }

        if (showProjectsSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
            var searchQuery by remember { mutableStateOf("") }
            val filteredProjects = remember(projects, searchQuery) {
                val query = searchQuery.trim().lowercase()
                if (query.isEmpty()) {
                    projects
                } else {
                    projects.filter {
                        it.appName.lowercase().contains(query) ||
                            it.wsName.lowercase().contains(query) ||
                            it.packageName.lowercase().contains(query) ||
                            it.scId.lowercase().contains(query)
                    }
                }
            }

            ModalBottomSheet(
                onDismissRequest = onDismissProjectsSheet,
                sheetState = sheetState,
                containerColor = sheetColor,
                contentColor = colors.onSurface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                dragHandle = { BottomSheetDefaults.DragHandle() },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .padding(horizontal = 20.dp),
                ) {
                    Text(
                        text = "Open Project",
                        color = colors.onSurface,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${filteredProjects.size} project(s) available",
                        color = colors.onSurfaceVariant,
                        fontSize = 13.sp,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search project name...",
                                        color = colors.onSurfaceVariant,
                                        fontSize = 15.sp,
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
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
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (filteredProjects.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (searchQuery.isBlank()) "No projects found" else "No matching projects",
                                color = colors.onSurfaceVariant,
                                fontSize = 14.sp,
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp),
                        ) {
                            items(filteredProjects, key = { it.scId }) { project ->
                                ProjectSheetCard(
                                    project = project,
                                    borderColor = colors.outline.copy(alpha = 0.35f),
                                    titleColor = colors.onSurface,
                                    subtitleColor = colors.onSurfaceVariant,
                                    onClick = { onOpenProjectItem(project) },
                                    onTogglePin = { onTogglePinProject(project) },
                                    onClone = { onCloneProject(project) },
                                    onGit = { onGitProject(project) },
                                    onBackup = { onBackupProject(project) },
                                    onExport = { onExportProject(project) },
                                    onSettings = { onProjectSettings(project) },
                                    onDelete = { onDeleteProject(project) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GetStartedActionCard(
    painter: Painter,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = label,
                color = contentColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun ProjectSheetCard(
    project: MainProjectItem,
    borderColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onClone: () -> Unit,
    onGit: () -> Unit,
    onBackup: () -> Unit,
    onExport: () -> Unit,
    onSettings: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val bitmap = remember(project.iconPath) {
        val path = project.iconPath
        if (!path.isNullOrEmpty() && File(path).exists()) {
            BitmapFactory.decodeFile(path)?.asImageBitmap()
        } else {
            null
        }
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF9C6B00)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Android,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = project.appName.ifBlank { project.wsName },
                        color = titleColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (project.isPinned) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = project.packageName,
                    color = subtitleColor,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Options",
                        tint = titleColor,
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(if (project.isPinned) "Unpin" else "Pin") },
                        onClick = {
                            menuExpanded = false
                            onTogglePin()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Clone") },
                        onClick = {
                            menuExpanded = false
                            onClone()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Git") },
                        onClick = {
                            menuExpanded = false
                            onGit()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Backup") },
                        onClick = {
                            menuExpanded = false
                            onBackup()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Export / Sign") },
                        onClick = {
                            menuExpanded = false
                            onExport()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Settings") },
                        onClick = {
                            menuExpanded = false
                            onSettings()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}
