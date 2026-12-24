package org.sketchware.daygreen.libraries.dialogs

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import dev.aldi.sayuti.editor.manage.LocalLibrariesUtil
import mod.hey.studios.build.BuildSettings
import mod.hey.studios.util.Helper
import mod.jbk.build.BuiltInLibraries
import mod.pranav.dependency.resolver.DependencyResolver
import org.cosmic.ide.dependency.resolver.api.Artifact
import org.sketchware.daygreen.FileCheckUtils
import org.sketchware.daygreen.main.dialogs.ApplyBottomSheetNavScrim
import org.sketchware.daygreen.settings.activities.SdkManagerActivity
import org.sketchware.daygreen.settings.isAppDarkTheme
import pro.sketchware.R
import pro.sketchware.utility.FileUtil
import pro.sketchware.utility.SketchwareUtil
import java.util.concurrent.Executors
import java.util.regex.Pattern

private val MIN_API_OPTIONS = (21..34).map { it.toString() }

private enum class ArtifactDownloadStage {
    PENDING,
    RESOLVING,
    DOWNLOADING,
    UNZIPPING,
    DEXING,
    COMPLETED,
    ERROR,
}

private data class ArtifactDownloadRow(
    val id: String,
    val displayName: String,
    val stage: ArtifactDownloadStage,
    val statusText: String,
    val artifact: Artifact,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryDownloaderDialog(
    notAssociatedWithProject: Boolean,
    buildSettings: BuildSettings?,
    localLibFilePath: String,
    autoCoordinate: String? = null,
    replaceLibName: String? = null,
    onDismiss: () -> Unit,
    onDownloaded: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val dark = isAppDarkTheme()
    val sheetColor = colorResource(
        if (dark) R.color.md_theme_dark_surface_container_low
        else R.color.md_theme_light_surface_container_low
    )
    val cardColor = colorResource(
        if (dark) R.color.md_theme_dark_surface_container
        else R.color.md_theme_light_surface_container
    )
    var isDownloading by remember { mutableStateOf(false) }
    val isDownloadingState by rememberUpdatedState(isDownloading)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target ->
            if (isDownloadingState && target == SheetValue.Hidden) false else true
        },
    )
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val gson = remember { Gson() }

    var dependencyText by remember(autoCoordinate) { mutableStateOf(autoCoordinate ?: "") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var minApi by remember { mutableStateOf("21") }
    var apiMenuExpanded by remember { mutableStateOf(false) }
    var skipSubDependencies by remember { mutableStateOf(false) }
    var isIndeterminate by remember { mutableStateOf(true) }
    var overallProgress by remember { mutableFloatStateOf(0f) }
    var isOnline by remember { mutableStateOf(checkNetworkAvailable(context)) }
    var confirmCoords by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var showSdkMissingDialog by remember { mutableStateOf(false) }
    var errorDialogMessage by remember { mutableStateOf<String?>(null) }

    val downloadRows = remember { mutableStateListOf<ArtifactDownloadRow>() }
    val downloadedArtifacts = remember { mutableListOf<Artifact>() }

    DisposableEffect(context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                mainHandler.post { isOnline = true }
            }

            override fun onLost(network: Network) {
                mainHandler.post { isOnline = false }
            }
        }
        try {
            cm?.registerDefaultNetworkCallback(callback)
        } catch (_: Exception) {
        }
        onDispose {
            try {
                cm?.unregisterNetworkCallback(callback)
            } catch (_: Exception) {
            }
            executor.shutdownNow()
        }
    }

    fun upsertRow(artifact: Artifact, stage: ArtifactDownloadStage, customMessage: String? = null) {
        val id = artifact.toString()
        val display = "${artifact.artifactId}-${artifact.version}"
        val status = customMessage ?: when (stage) {
            ArtifactDownloadStage.PENDING -> "Pending..."
            ArtifactDownloadStage.RESOLVING -> "Resolving dependency..."
            ArtifactDownloadStage.DOWNLOADING -> "Downloading..."
            ArtifactDownloadStage.UNZIPPING -> "Unzipping..."
            ArtifactDownloadStage.DEXING -> "Processing (DEX)..."
            ArtifactDownloadStage.COMPLETED -> "Completed"
            ArtifactDownloadStage.ERROR -> "Error"
        }
        val row = ArtifactDownloadRow(id, display, stage, status, artifact)
        val idx = downloadRows.indexOfFirst { it.id == id }
        if (idx >= 0) {
            downloadRows[idx] = row
        } else {
            downloadRows.add(row)
        }
    }

    fun refreshOverallProgress() {
        if (downloadRows.isEmpty()) return
        val done = downloadRows.count { it.stage == ArtifactDownloadStage.COMPLETED }
        isIndeterminate = false
        overallProgress = done.toFloat() / downloadRows.size.toFloat()
    }

    fun coordinateFor(name: String): String? {
        for (a in downloadedArtifacts) {
            if (name == "${a.artifactId}-v${a.version}") {
                return "${a.groupId}:${a.artifactId}:${a.version}"
            }
        }
        return null
    }

    fun removeOldLibrary(oldName: String) {
        if (!notAssociatedWithProject) {
            val mapListType = object : com.google.gson.reflect.TypeToken<ArrayList<HashMap<String, Any>>>() {}.type
            val existing: MutableList<HashMap<String, Any>> = gson.fromJson(
                FileUtil.readFile(localLibFilePath),
                mapListType,
            ) ?: mutableListOf()
            existing.removeIf { oldName == it["name"]?.toString() }
            FileUtil.writeFile(localLibFilePath, gson.toJson(existing))
        }
        LocalLibrariesUtil.deleteLocalLibrary(oldName)
    }

    fun startDownload(group: String, artifact: String, version: String) {
        if (!FileCheckUtils.isSdkDownloaded(context)) {
            showSdkMissingDialog = true
            return
        }
        inputError = null
        isDownloading = true
        isIndeterminate = true
        overallProgress = 0f
        downloadRows.clear()
        downloadedArtifacts.clear()

        val parsedMinApi = minApi.toIntOrNull() ?: 21
        val resolvedBuildSettings = buildSettings ?: BuildSettings("system")
        val resolver = DependencyResolver(
            group,
            artifact,
            version,
            skipSubDependencies,
            resolvedBuildSettings,
            parsedMinApi,
        )

        executor.execute {
            BuiltInLibraries.maybeExtractCoreLambdaStubsJar()
            resolver.resolveDependency(object : DependencyResolver.DependencyResolverCallback() {
                override fun onResolving(artifact: Artifact, dependency: Artifact) {
                    mainHandler.post { upsertRow(dependency, ArtifactDownloadStage.RESOLVING) }
                }

                override fun onResolutionComplete(dep: Artifact) {
                    mainHandler.post { upsertRow(dep, ArtifactDownloadStage.COMPLETED) }
                }

                override fun onArtifactNotFound(dep: Artifact) {
                    mainHandler.post {
                        isDownloading = false
                        downloadRows.clear()
                        errorDialogMessage = "Dependency '$dep' not found"
                    }
                }

                override fun onSkippingResolution(dep: Artifact) {
                    mainHandler.post { upsertRow(dep, ArtifactDownloadStage.COMPLETED) }
                }

                override fun onVersionNotFound(dep: Artifact) {
                    mainHandler.post {
                        upsertRow(dep, ArtifactDownloadStage.ERROR, "Version not available")
                    }
                }

                override fun onDependenciesNotFound(dep: Artifact) {
                    mainHandler.post {
                        upsertRow(dep, ArtifactDownloadStage.ERROR, "Dependencies not found")
                    }
                }

                override fun onInvalidScope(dep: Artifact, scope: String) {
                    mainHandler.post { upsertRow(dep, ArtifactDownloadStage.COMPLETED) }
                }

                override fun invalidPackaging(dep: Artifact) {
                    mainHandler.post {
                        upsertRow(dep, ArtifactDownloadStage.ERROR, "Invalid packaging")
                    }
                }

                override fun onDownloadStart(dep: Artifact) {
                    mainHandler.post {
                        isDownloading = true
                        upsertRow(dep, ArtifactDownloadStage.DOWNLOADING)
                        refreshOverallProgress()
                    }
                }

                override fun onDownloadEnd(dep: Artifact) {
                    mainHandler.post {
                        downloadedArtifacts.add(dep)
                        upsertRow(dep, ArtifactDownloadStage.COMPLETED)
                        refreshOverallProgress()
                    }
                }

                override fun onDownloadError(dep: Artifact, e: Throwable) {
                    mainHandler.post {
                        upsertRow(dep, ArtifactDownloadStage.ERROR, e.message ?: "Download failed")
                        isDownloading = false
                        errorDialogMessage = "Downloading dependency '$dep' failed:\n${Log.getStackTraceString(e)}"
                    }
                }

                override fun unzipping(artifact: Artifact) {
                    mainHandler.post { upsertRow(artifact, ArtifactDownloadStage.UNZIPPING) }
                }

                override fun dexing(dep: Artifact) {
                    mainHandler.post { upsertRow(dep, ArtifactDownloadStage.DEXING) }
                }

                override fun dexingFailed(dependency: Artifact, e: Exception) {
                    mainHandler.post {
                        upsertRow(dependency, ArtifactDownloadStage.ERROR, "Dexing failed: ${e.message}")
                        isDownloading = false
                        errorDialogMessage = "Dexing dependency '$dependency' failed:\n${Log.getStackTraceString(e)}"
                    }
                }

                override fun onTaskCompleted(artifacts: List<String>) {
                    mainHandler.post {
                        SketchwareUtil.toast("Library downloaded successfully")
                        if (!notAssociatedWithProject) {
                            val fileContent = FileUtil.readFile(localLibFilePath)
                            val mapListType = object : com.google.gson.reflect.TypeToken<ArrayList<HashMap<String, Any>>>() {}.type
                            val enabledLibs: MutableList<HashMap<String, Any>> = gson.fromJson(
                                fileContent,
                                mapListType,
                            ) ?: mutableListOf()
                            artifacts.forEach { name ->
                                enabledLibs.add(LocalLibrariesUtil.createLibraryMap(name, coordinateFor(name)))
                            }
                            FileUtil.writeFile(localLibFilePath, gson.toJson(enabledLibs))
                        }
                        artifacts.forEach { name ->
                            val coord = coordinateFor(name)
                            if (coord != null) {
                                LocalLibrariesUtil.saveCoordinate(name, coord)
                            }
                        }
                        if (replaceLibName != null) {
                            removeOldLibrary(replaceLibName)
                        }
                        isDownloading = false
                        onDownloaded()
                    }
                }
            })
        }
    }

    LaunchedEffect(autoCoordinate) {
        if (!autoCoordinate.isNullOrBlank()) {
            val parts = parseDependencyCoordinate(autoCoordinate)
            if (parts != null) {
                dependencyText = "${parts.first}:${parts.second}:${parts.third}"
                startDownload(parts.first, parts.second, parts.third)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        sheetState = sheetState,
        sheetMaxWidth = Dp.Unspecified,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = !isDownloading),
        containerColor = sheetColor,
        contentColor = colors.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = if (isDownloading) {
            { Spacer(modifier = Modifier.height(22.dp)) }
        } else {
            { BottomSheetDefaults.DragHandle(color = colors.outlineVariant) }
        },
    ) {
        ApplyBottomSheetNavScrim()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryContainer,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryAdd,
                            contentDescription = null,
                            tint = colors.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (replaceLibName != null) "Update library" else "Download a dependency",
                        color = colors.onSurface,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (replaceLibName != null) "Replacing $replaceLibName" else "Maven coordinate or Gradle syntax",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = dependencyText,
                onValueChange = {
                    dependencyText = it
                    inputError = null
                },
                label = { Text("Enter a dependency") },
                placeholder = { Text("e.g. com.google.code.gson:gson:2.11.0") },
                singleLine = true,
                enabled = !isDownloading,
                isError = inputError != null,
                supportingText = inputError?.let { msg -> { Text(msg) } },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            ExposedDropdownMenuBox(
                expanded = apiMenuExpanded,
                onExpandedChange = { if (!isDownloading) apiMenuExpanded = !apiMenuExpanded },
            ) {
                OutlinedTextField(
                    value = minApi,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !isDownloading,
                    label = { Text("Minimum API version") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = apiMenuExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                )
                ExposedDropdownMenu(
                    expanded = apiMenuExpanded,
                    onDismissRequest = { apiMenuExpanded = false },
                    shape = RoundedCornerShape(16.dp),
                ) {
                    MIN_API_OPTIONS.forEach { api ->
                        DropdownMenuItem(
                            text = { Text("API $api") },
                            onClick = {
                                minApi = api
                                apiMenuExpanded = false
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                onClick = { if (!isDownloading) skipSubDependencies = !skipSubDependencies },
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Skip downloading sub-dependencies",
                            color = colors.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "Download only the requested artifact",
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = skipSubDependencies,
                        onCheckedChange = { if (!isDownloading) skipSubDependencies = it },
                        enabled = !isDownloading,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isDownloading) {
                if (isIndeterminate) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { overallProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(downloadRows, key = { it.id }) { row ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = cardColor,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                when (row.stage) {
                                    ArtifactDownloadStage.COMPLETED -> Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    ArtifactDownloadStage.ERROR -> Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = colors.error,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    else -> CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.displayName,
                                        color = colors.onSurface,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = row.statusText,
                                        color = if (row.stage == ArtifactDownloadStage.ERROR) colors.error else colors.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cardColor.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.local_library_manager_dependency_info),
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }

                if (!isOnline) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.errorContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = colors.onErrorContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "No internet connection",
                                color = colors.onErrorContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val trimmed = dependencyText.trim()
                        if (trimmed.isEmpty()) {
                            inputError = "Please enter a dependency"
                            return@Button
                        }
                        val parts = parseDependencyCoordinate(trimmed)
                        if (parts == null) {
                            inputError = "Invalid format. Example: groupId:artifactId:version"
                            return@Button
                        }
                        confirmCoords = parts
                    },
                    enabled = isOnline,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (replaceLibName != null) "Update" else "Download",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }

    confirmCoords?.let { (group, artifact, version) ->
        val fullName = "$group:$artifact:$version"
        AlertDialog(
            onDismissRequest = { confirmCoords = null },
            title = { Text("Confirm Download") },
            text = {
                Text(
                    if (skipSubDependencies) {
                        "Are you sure you want to download $fullName?"
                    } else {
                        "Are you sure you want to download $fullName and its sub-dependencies?"
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    confirmCoords = null
                    startDownload(group, artifact, version)
                }) {
                    Text("Download")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmCoords = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showSdkMissingDialog) {
        AlertDialog(
            onDismissRequest = { showSdkMissingDialog = false },
            title = { Text("Android SDK Missing") },
            text = {
                Text("Android SDK platform JAR is missing.\n\nPlease open Tools > SDK Manager to download an Android SDK (e.g. API 33 or 34) before downloading dependencies.")
            },
            confirmButton = {
                Button(onClick = {
                    showSdkMissingDialog = false
                    context.startActivity(Intent(context, SdkManagerActivity::class.java))
                }) {
                    Text("Open SDK Manager")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSdkMissingDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    errorDialogMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { errorDialogMessage = null },
            title = { Text("Download Failed") },
            text = {
                Column(modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = message,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { errorDialogMessage = null }) {
                    Text("OK")
                }
            },
        )
    }
}

private fun checkNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
}

private fun parseDependencyCoordinate(input: String): Triple<String, String, String>? {
    var cleaned = input.trim()
    if (cleaned.endsWith(";")) {
        cleaned = cleaned.dropLast(1).trim()
    }
    if (cleaned.contains("group:") && cleaned.contains("name:") && cleaned.contains("version:")) {
        val g = Pattern.compile("group\\s*[:=]\\s*['\"]([^'\"]+)['\"]").matcher(cleaned)
        val n = Pattern.compile("name\\s*[:=]\\s*['\"]([^'\"]+)['\"]").matcher(cleaned)
        val v = Pattern.compile("version\\s*[:=]\\s*['\"]([^'\"]+)['\"]").matcher(cleaned)
        if (g.find() && n.find() && v.find()) {
            val group = g.group(1)?.trim() ?: return null
            val name = n.group(1)?.trim() ?: return null
            val version = v.group(1)?.trim() ?: return null
            return Triple(group, name, version)
        }
    }
    cleaned = cleaned.replace(
        Regex("(?i)^(implementation|api|compile|compileOnly|runtimeOnly|runtime|classpath|annotationProcessor|kapt|ksp|testImplementation|androidTestImplementation)\\s*\\(?\\s*"),
        "",
    )
    cleaned = cleaned.replace(Regex("^[(\"']+|[)\"']+$"), "").trim()
    cleaned = cleaned.replace("'", "").replace("\"", "").trim()
    if (cleaned.endsWith("@aar") || cleaned.endsWith("@jar")) {
        cleaned = cleaned.substringBeforeLast("@").trim()
    }
    val parts = cleaned.split(":")
    if (parts.size >= 3) {
        val group = parts[0].trim()
        val artifact = parts[1].trim()
        val version = parts[2].trim()
        if (group.isNotEmpty() && artifact.isNotEmpty() && version.isNotEmpty()) {
            return Triple(group, artifact, version)
        }
    }
    return null
}
