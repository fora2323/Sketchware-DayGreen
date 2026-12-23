package org.sketchware.daygreen.main.dialogs

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sketchware.daygreen.settings.isAppDarkTheme
import pro.sketchware.R
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectOptionsDialog(
    project: MainProjectItem,
    sheetColor: Color,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onBackup: () -> Unit,
    onClone: () -> Unit,
    onGit: () -> Unit,
    onExport: () -> Unit,
    onSettings: () -> Unit,
    onDelete: () -> Unit,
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
    val displayName = project.appName.ifBlank { project.wsName }
    val bitmap = remember(project.iconPath) {
        val path = project.iconPath
        if (!path.isNullOrEmpty() && File(path).exists()) {
            BitmapFactory.decodeFile(path)?.asImageBitmap()
        } else {
            null
        }
    }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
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
                        text = displayName,
                        color = colors.onSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = project.packageName,
                        color = colors.onSurfaceVariant,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProjectOptionCard(
                    painter = rememberVectorPainter(Icons.Rounded.PushPin),
                    title = if (project.isPinned) "Unpin project" else "Pin project",
                    subtitle = if (project.isPinned) {
                        "Remove pin from the top of the list"
                    } else {
                        "Keep project pinned at the top of the list"
                    },
                    cardColor = cardColor,
                    contentColor = colors.onSurface,
                    subtitleColor = colors.onSurfaceVariant,
                    onClick = {
                        onDismiss()
                        onTogglePin()
                    },
                )
                ProjectOptionCard(
                    painter = rememberVectorPainter(Icons.Rounded.CloudUpload),
                    title = "Backup",
                    subtitle = "Save a copy to backup directory",
                    cardColor = cardColor,
                    contentColor = colors.onSurface,
                    subtitleColor = colors.onSurfaceVariant,
                    onClick = {
                        onDismiss()
                        onBackup()
                    },
                )
                ProjectOptionCard(
                    painter = rememberVectorPainter(Icons.Rounded.FileCopy),
                    title = "Clone",
                    subtitle = "Duplicate project as ${project.wsName.ifBlank { displayName }}1",
                    cardColor = cardColor,
                    contentColor = colors.onSurface,
                    subtitleColor = colors.onSurfaceVariant,
                    onClick = {
                        onDismiss()
                        onClone()
                    },
                )
                ProjectOptionCard(
                    painter = painterResource(R.drawable.ic_mtrl_version_control),
                    title = "Git",
                    subtitle = "Open or initialize git repository",
                    cardColor = cardColor,
                    contentColor = colors.onSurface,
                    subtitleColor = colors.onSurfaceVariant,
                    onClick = {
                        onDismiss()
                        onGit()
                    },
                )
                ProjectOptionCard(
                    painter = rememberVectorPainter(Icons.Rounded.UploadFile),
                    title = "Export / Sign",
                    subtitle = "Export or sign your project APK",
                    cardColor = cardColor,
                    contentColor = colors.onSurface,
                    subtitleColor = colors.onSurfaceVariant,
                    onClick = {
                        onDismiss()
                        onExport()
                    },
                )
                ProjectOptionCard(
                    painter = rememberVectorPainter(Icons.Rounded.Settings),
                    title = "Project settings",
                    subtitle = "Edit name, package, SDK, and theme",
                    cardColor = cardColor,
                    contentColor = colors.onSurface,
                    subtitleColor = colors.onSurfaceVariant,
                    onClick = {
                        onDismiss()
                        onSettings()
                    },
                )
                ProjectOptionCard(
                    painter = rememberVectorPainter(Icons.Rounded.DeleteOutline),
                    title = "Delete",
                    subtitle = "Permanently remove project files",
                    cardColor = cardColor,
                    contentColor = colors.error,
                    subtitleColor = colors.onSurfaceVariant,
                    onClick = {
                        onDismiss()
                        onDelete()
                    },
                )
            }
        }
    }
}

@Composable
private fun ProjectOptionCard(
    painter: Painter,
    title: String,
    subtitle: String,
    cardColor: Color,
    contentColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = contentColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
