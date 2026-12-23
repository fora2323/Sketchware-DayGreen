package org.sketchware.daygreen.main.dialogs

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sketchware.daygreen.settings.isAppDarkTheme
import pro.sketchware.R

data class ProjectTemplateOption(
    val title: String,
    @DrawableRes val iconRes: Int,
    val templateId: Int,
    val enableNative: Boolean = false,
)

private val PROJECT_TEMPLATES = listOf(
    ProjectTemplateOption(
        title = "No AndroidX",
        iconRes = R.drawable.template_no_androidx,
        templateId = 0,
    ),
    ProjectTemplateOption(
        title = "Basic Activity",
        iconRes = R.drawable.template_basic_activity,
        templateId = 2,
    ),
    ProjectTemplateOption(
        title = "Empty Activity",
        iconRes = R.drawable.template_empty_activity,
        templateId = 1,
    ),
    ProjectTemplateOption(
        title = "Bottom Navigation",
        iconRes = R.drawable.template_bottom_navigation,
        templateId = 1,
    ),
    ProjectTemplateOption(
        title = "Navigation drawer",
        iconRes = R.drawable.template_navigation_drawer,
        templateId = 3,
    ),
    ProjectTemplateOption(
        title = "Native C++",
        iconRes = R.drawable.template_native_cpp,
        templateId = 1,
        enableNative = true,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseTemplateDialog(
    sheetColor: Color,
    onDismiss: () -> Unit,
    onTemplateSelected: (ProjectTemplateOption) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = isAppDarkTheme()
    val cardColor = colorResource(
        if (dark) {
            R.color.md_theme_dark_surface_container
        } else {
            R.color.md_theme_light_surface_container
        }
    )
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Choose Template",
                color = colors.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(PROJECT_TEMPLATES, key = { it.title }) { template ->
                    Surface(
                        onClick = { onTemplateSelected(template) },
                        shape = RoundedCornerShape(20.dp),
                        color = cardColor,
                        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = template.title,
                                color = colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(template.iconRes),
                                    contentDescription = template.title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(112.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
