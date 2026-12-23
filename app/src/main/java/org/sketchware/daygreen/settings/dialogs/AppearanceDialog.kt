package org.sketchware.daygreen.settings.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sketchware.daygreen.main.dialogs.ApplyBottomSheetNavScrim
import org.sketchware.daygreen.settings.isAppDarkTheme
import pro.sketchware.R
import pro.sketchware.utility.theme.ThemeManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceDialog(
    onDismiss: () -> Unit,
) {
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

    var currentTheme by remember { mutableIntStateOf(ThemeManager.getCurrentTheme(context)) }
    val isSystemTheme = currentTheme == ThemeManager.THEME_SYSTEM

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.settings_appearance_theme),
                color = colors.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cardColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val nextTheme = if (isSystemTheme) {
                                ThemeManager.getSystemAppliedTheme(context)
                            } else {
                                ThemeManager.THEME_SYSTEM
                            }
                            currentTheme = nextTheme
                            ThemeManager.applyTheme(context, nextTheme)
                        }
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BrightnessAuto,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.settings_appearance_theme_system),
                        color = colors.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = isSystemTheme,
                        onCheckedChange = { checked ->
                            val nextTheme = if (checked) {
                                ThemeManager.THEME_SYSTEM
                            } else {
                                ThemeManager.getSystemAppliedTheme(context)
                            }
                            currentTheme = nextTheme
                            ThemeManager.applyTheme(context, nextTheme)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ThemeOptionCard(
                    title = stringResource(R.string.settings_appearance_theme_light),
                    icon = Icons.Rounded.LightMode,
                    selected = !isSystemTheme && currentTheme == ThemeManager.THEME_LIGHT,
                    enabled = !isSystemTheme,
                    cardColor = cardColor,
                    onClick = {
                        currentTheme = ThemeManager.THEME_LIGHT
                        ThemeManager.applyTheme(context, ThemeManager.THEME_LIGHT)
                    },
                    modifier = Modifier.weight(1f),
                )
                ThemeOptionCard(
                    title = stringResource(R.string.settings_appearance_theme_dark),
                    icon = Icons.Rounded.DarkMode,
                    selected = !isSystemTheme && currentTheme == ThemeManager.THEME_DARK,
                    enabled = !isSystemTheme,
                    cardColor = cardColor,
                    onClick = {
                        currentTheme = ThemeManager.THEME_DARK
                        ThemeManager.applyTheme(context, ThemeManager.THEME_DARK)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    cardColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val borderColor = if (selected) colors.primary else colors.outline.copy(alpha = 0.2f)
    val borderWidth = if (selected) 2.dp else 1.dp

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) colors.primaryContainer.copy(alpha = 0.35f) else cardColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .height(112.dp)
            .alpha(if (enabled) 1f else 0.5f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) colors.primary else colors.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                color = colors.onSurface,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
