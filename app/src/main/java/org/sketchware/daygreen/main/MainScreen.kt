package org.sketchware.daygreen.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.app.Activity
import android.os.Build
import androidx.compose.runtime.remember
import org.sketchware.daygreen.main.dialogs.ChooseTemplateDialog
import org.sketchware.daygreen.main.dialogs.CreateProjectDialog
import org.sketchware.daygreen.main.dialogs.GitCloneDialog
import org.sketchware.daygreen.main.dialogs.MainProjectItem
import org.sketchware.daygreen.main.dialogs.OpenProjectDialog
import org.sketchware.daygreen.main.dialogs.ProjectTemplateOption
import org.sketchware.daygreen.settings.isAppDarkTheme
import org.sketchware.daygreen.settings.sketchwareColorScheme
import pro.sketchware.R

@Composable
fun MainGetStartedScreen(
    activity: Activity,
    projects: List<MainProjectItem>,
    showProjectsSheet: Boolean,
    showTemplateSheet: Boolean,
    showCreateProjectSheet: Boolean,
    showGitCloneSheet: Boolean,
    editingProjectScId: String?,
    selectedTemplateId: Int,
    selectedEnableNative: Boolean,
    onCreateProject: () -> Unit,
    onDismissTemplateSheet: () -> Unit,
    onTemplateSelected: (ProjectTemplateOption) -> Unit,
    onRestoreProject: () -> Unit,
    onDismissCreateProjectSheet: () -> Unit,
    onProjectSaved: (scId: String, isNew: Boolean) -> Unit,
    onOpenProjectsSheet: () -> Unit,
    onDismissProjectsSheet: () -> Unit,
    onCloneGitRepository: () -> Unit,
    onDismissGitCloneSheet: () -> Unit,
    onGitCloned: (scId: String) -> Unit,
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
            val abiText = remember {
                Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 32.dp, end = 32.dp, top = 36.dp, bottom = 56.dp),
                    contentAlignment = Alignment.TopCenter,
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
                                Image(
                                    painter = painterResource(R.drawable.sketchware_daygreen_icon),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(56.dp),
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
                            text = "A powerful Android IDE right in your pocket",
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
                                painter = rememberVectorPainter(Icons.Rounded.Restore),
                                label = "Restore project",
                                containerColor = containerColor,
                                contentColor = colors.onSurface,
                                onClick = onRestoreProject,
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

                Text(
                    text = abiText,
                    color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp),
                )
            }
        }

        if (showProjectsSheet) {
            OpenProjectDialog(
                projects = projects,
                sheetColor = sheetColor,
                onDismiss = onDismissProjectsSheet,
                onOpenProjectItem = onOpenProjectItem,
                onTogglePinProject = onTogglePinProject,
                onCloneProject = onCloneProject,
                onGitProject = onGitProject,
                onBackupProject = onBackupProject,
                onExportProject = onExportProject,
                onProjectSettings = onProjectSettings,
                onDeleteProject = onDeleteProject,
            )
        }

        if (showTemplateSheet) {
            ChooseTemplateDialog(
                sheetColor = sheetColor,
                onDismiss = onDismissTemplateSheet,
                onTemplateSelected = onTemplateSelected,
            )
        }

        if (showCreateProjectSheet) {
            CreateProjectDialog(
                editingScId = editingProjectScId,
                sheetColor = sheetColor,
                initialTemplate = selectedTemplateId,
                initialEnableNative = selectedEnableNative,
                onDismiss = onDismissCreateProjectSheet,
                onSaved = onProjectSaved,
            )
        }

        if (showGitCloneSheet) {
            GitCloneDialog(
                activity = activity,
                sheetColor = sheetColor,
                onDismiss = onDismissGitCloneSheet,
                onCloned = onGitCloned,
            )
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
