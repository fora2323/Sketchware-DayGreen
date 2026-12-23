package org.sketchware.daygreen.main.dialogs

import a.a.a.lC
import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import extensions.anbui.daydream.file.FilesTools
import mod.hey.studios.project.backup.BackupFactory
import org.eclipse.jgit.lib.ProgressMonitor
import org.sketchware.daygreen.git.GitManager
import pro.sketchware.utility.SketchwareUtil
import kotlin.concurrent.thread

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitCloneDialog(
    activity: Activity,
    sheetColor: Color,
    onDismiss: () -> Unit,
    onCloned: (scId: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var repoUrl by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("main") }
    var isCloning by remember { mutableStateOf(false) }
    var isCancelled by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Cloning repository...") }
    var progress by remember { mutableFloatStateOf(-1f) }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = { if (!isCloning) onDismiss() },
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "Clone Git Repository",
                color = colors.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isCloning) statusText else "Import a project from a Git repository URL",
                color = colors.onSurfaceVariant,
                fontSize = 13.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isCloning) {
                if (progress in 0f..1f) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                OutlinedButton(
                    onClick = {
                        isCancelled = true
                        statusText = "Cancelling clone..."
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Cancel")
                }
            } else {
                OutlinedTextField(
                    value = repoUrl,
                    onValueChange = {
                        repoUrl = it
                        errorText = null
                    },
                    label = { Text("Repository URL") },
                    placeholder = { Text("https://github.com/user/repo.git") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = branch,
                    onValueChange = { branch = it },
                    label = { Text("Branch") },
                    placeholder = { Text("main") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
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
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val trimmedUrl = repoUrl.trim()
                            val trimmedBranch = branch.trim().ifBlank { "main" }
                            if (trimmedUrl.isEmpty()) {
                                errorText = "Please enter a repository URL"
                                return@Button
                            }
                            errorText = null
                            isCancelled = false
                            isCloning = true
                            progress = -1f
                            statusText = "Cloning repository..."

                            thread {
                                val scId = BackupFactory.getNewScId()
                                val targetGitDir = GitManager.getGitDir(scId)

                                val monitor = object : ProgressMonitor {
                                    private var currentTask = "Cloning repository..."
                                    private var totalWork = 0

                                    override fun start(totalTasks: Int) {}

                                    override fun beginTask(title: String, totalWork: Int) {
                                        currentTask = title
                                        this.totalWork = totalWork
                                        activity.runOnUiThread {
                                            statusText = if (totalWork > 0) "$title (0/$totalWork)" else title
                                            progress = if (totalWork > 0) 0f else -1f
                                        }
                                    }

                                    override fun update(completed: Int) {
                                        activity.runOnUiThread {
                                            if (totalWork > 0) {
                                                statusText = "$currentTask ($completed/$totalWork)"
                                                progress = (completed.toFloat() / totalWork.toFloat()).coerceIn(0f, 1f)
                                            } else {
                                                statusText = currentTask
                                                progress = -1f
                                            }
                                        }
                                    }

                                    override fun endTask() {}

                                    override fun isCancelled(): Boolean = isCancelled
                                }

                                try {
                                    GitManager.cloneRepo(activity, trimmedUrl, trimmedBranch, targetGitDir, monitor)
                                    if (isCancelled) {
                                        try {
                                            FilesTools.deleteFileOrDirectory(targetGitDir.toPath())
                                        } catch (_: Exception) {
                                        }
                                        activity.runOnUiThread {
                                            isCloning = false
                                            SketchwareUtil.toast("Clone cancelled")
                                        }
                                        return@thread
                                    }

                                    val restored = GitManager.restoreProjectFromGitDir(scId)
                                    activity.runOnUiThread {
                                        statusText = "Checking project..."
                                        progress = -1f
                                    }
                                    Thread.sleep(600)
                                    val exists = restored && lC.b(scId) != null

                                    activity.runOnUiThread {
                                        isCloning = false
                                        if (exists) {
                                            SketchwareUtil.toast("Project cloned successfully! ID: $scId")
                                            onCloned(scId)
                                        } else {
                                            errorText = "Project is not registered after clone (ID: $scId)"
                                        }
                                    }
                                } catch (e: Exception) {
                                    try {
                                        FilesTools.deleteFileOrDirectory(targetGitDir.toPath())
                                    } catch (_: Exception) {
                                    }
                                    activity.runOnUiThread {
                                        isCloning = false
                                        errorText = "Clone failed: ${e.message}"
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Clone")
                    }
                }
            }
        }
    }
}
