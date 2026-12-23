package org.sketchware.daygreen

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
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sketchware.daygreen.settings.isAppDarkTheme
import org.sketchware.daygreen.settings.sketchwareColorScheme
import pro.sketchware.R

object MainGetStartedBinder {
    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onCreateProject: Runnable,
        onOpenProject: Runnable,
        onCloneGitRepository: Runnable,
        onPreferences: Runnable,
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        composeView.setContent {
            MainGetStartedScreen(
                onCreateProject = { onCreateProject.run() },
                onOpenProject = { onOpenProject.run() },
                onCloneGitRepository = { onCloneGitRepository.run() },
                onPreferences = { onPreferences.run() },
            )
        }
    }
}

@Composable
fun MainGetStartedScreen(
    onCreateProject: () -> Unit,
    onOpenProject: () -> Unit,
    onCloneGitRepository: () -> Unit,
    onPreferences: () -> Unit,
) {
    MaterialTheme(colorScheme = sketchwareColorScheme()) {
        val colors = MaterialTheme.colorScheme
        val containerColor = colorResource(
            if (isAppDarkTheme()) {
                R.color.md_theme_dark_surface_container
            } else {
                R.color.md_theme_light_surface_container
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
                            onClick = onOpenProject,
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
