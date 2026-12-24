package org.sketchware.daygreen.libraries.activities

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.Gson
import dev.aldi.sayuti.editor.manage.LibraryUpdateChecker
import dev.aldi.sayuti.editor.manage.LocalLibrariesUtil
import dev.aldi.sayuti.editor.manage.LocalLibrary
import mod.hey.studios.build.BuildSettings
import org.sketchware.daygreen.libraries.LocalLibraryScreen
import org.sketchware.daygreen.libraries.LocalLibraryUiItem
import pro.sketchware.utility.SketchwareUtil
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

class ManageLocalLibraryActivity : AppCompatActivity() {

    private val executor = Executors.newSingleThreadExecutor()
    private val updateExecutor = Executors.newSingleThreadExecutor()
    private val gson = Gson()
    private val updateAvailable = ConcurrentHashMap<String, String>()

    private var scId: String = "system"
    private var notAssociatedWithProject: Boolean = true
    private var buildSettings: BuildSettings? = null
    private var projectUsedLibs = ArrayList<HashMap<String, Any>>()
    private var rawLibraries = mutableListOf<LocalLibrary>()

    private var items by mutableStateOf<List<LocalLibraryUiItem>>(emptyList())
    private var isLoading by mutableStateOf(true)
    private var isCheckingUpdates by mutableStateOf(false)
    private var isSelectionMode by mutableStateOf(false)
    private var searchQuery by mutableStateOf("")
    private var showDownloaderSheet by mutableStateOf(false)
    private var autoUpdateCoordinate by mutableStateOf<String?>(null)
    private var replaceLibName by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val statusBarStyle = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }

        val navigationBarStyle = if (isDark) {
            SystemBarStyle.dark(scrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b))
        } else {
            SystemBarStyle.light(
                scrim = Color.argb(0xe6, 0xff, 0xff, 0xff),
                darkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b),
            )
        }

        enableEdgeToEdge(
            statusBarStyle = statusBarStyle,
            navigationBarStyle = navigationBarStyle,
        )

        if (intent.hasExtra("sc_id")) {
            scId = intent.getStringExtra("sc_id") ?: "system"
            buildSettings = BuildSettings(scId)
            notAssociatedWithProject = scId == "system"
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    isSelectionMode -> clearSelection()
                    searchQuery.isNotEmpty() -> searchQuery = ""
                    else -> finish()
                }
            }
        })

        setContent {
            LocalLibraryScreen(
                items = items,
                isLoading = isLoading,
                isCheckingUpdates = isCheckingUpdates,
                isSelectionMode = isSelectionMode,
                notAssociatedWithProject = notAssociatedWithProject,
                searchQuery = searchQuery,
                showDownloaderSheet = showDownloaderSheet,
                autoUpdateCoordinate = autoUpdateCoordinate,
                replaceLibName = replaceLibName,
                buildSettings = buildSettings,
                localLibFilePath = LocalLibrariesUtil.getLocalLibFile(scId).absolutePath,
                onBack = { onBackPressedDispatcher.onBackPressed() },
                onSearchQueryChange = { searchQuery = it },
                onToggleEnabled = { toggleLibraryEnabled(it.name) },
                onToggleSelected = { toggleLibrarySelected(it.name) },
                onStartSelection = { startSelection(it.name) },
                onSelectAll = { selectAll() },
                onClearSelection = { clearSelection() },
                onDeleteSelected = { deleteSelected() },
                onOpenDownloader = {
                    autoUpdateCoordinate = null
                    replaceLibName = null
                    showDownloaderSheet = true
                },
                onStartUpdate = { startLibraryUpdate(it.name, it.updateVersion) },
                onDismissDownloader = {
                    showDownloaderSheet = false
                    autoUpdateCoordinate = null
                    replaceLibName = null
                },
                onLibraryDownloaded = {
                    replaceLibName?.let { updateAvailable.remove(it) }
                    showDownloaderSheet = false
                    autoUpdateCoordinate = null
                    replaceLibName = null
                    loadLibrariesAsync()
                },
            )
        }

        loadLibrariesAsync()
    }

    override fun onDestroy() {
        executor.shutdownNow()
        updateExecutor.shutdownNow()
        super.onDestroy()
    }

    private fun loadLibrariesAsync() {
        isLoading = true
        executor.execute {
            val loaded = LocalLibrariesUtil.getAllLocalLibraries().toMutableList()
            val used = if (!notAssociatedWithProject) {
                LocalLibrariesUtil.getLocalLibraries(scId)
            } else {
                ArrayList()
            }
            loaded.sortWith { lib1, lib2 ->
                val e1 = used.any { lib1.name == it["name"]?.toString() }
                val e2 = used.any { lib2.name == it["name"]?.toString() }
                e2.compareTo(e1)
            }
            runOnUiThread {
                rawLibraries = loaded
                projectUsedLibs = used
                rebuildUiItems()
                isLoading = false
            }
            checkUpdatesAsync(loaded)
        }
    }

    private fun checkUpdatesAsync(libraries: List<LocalLibrary>) {
        if (libraries.isEmpty()) {
            runOnUiThread { isCheckingUpdates = false }
            return
        }
        runOnUiThread { isCheckingUpdates = true }
        updateExecutor.execute {
            updateAvailable.clear()
            for (library in libraries) {
                val latest = try {
                    LibraryUpdateChecker.findUpdate(library.name)
                } catch (_: Exception) {
                    null
                }
                if (latest != null) {
                    updateAvailable[library.name] = latest
                }
            }
            runOnUiThread {
                isCheckingUpdates = false
                rebuildUiItems()
            }
        }
    }

    private fun rebuildUiItems() {
        items = rawLibraries.map { lib ->
            LocalLibraryUiItem(
                name = lib.name,
                size = lib.size,
                isEnabled = isUsedLibrary(lib.name),
                isSelected = lib.isSelected,
                updateVersion = updateAvailable[lib.name],
            )
        }
    }

    private fun isUsedLibrary(name: String): Boolean {
        if (notAssociatedWithProject) return false
        return projectUsedLibs.any { name == it["name"]?.toString() }
    }

    private fun toggleLibraryEnabled(name: String) {
        if (notAssociatedWithProject) return
        val idx = projectUsedLibs.indexOfFirst { name == it["name"]?.toString() }
        if (idx >= 0) {
            projectUsedLibs.removeAt(idx)
        } else {
            val dep = projectUsedLibs.firstOrNull { name == it["name"]?.toString() }?.get("dependency") as? String
            projectUsedLibs.add(LocalLibrariesUtil.createLibraryMap(name, dep))
        }
        LocalLibrariesUtil.rewriteLocalLibFile(scId, gson.toJson(projectUsedLibs))
        rebuildUiItems()
    }

    private fun startSelection(name: String) {
        isSelectionMode = true
        rawLibraries.firstOrNull { it.name == name }?.isSelected = true
        rebuildUiItems()
    }

    private fun toggleLibrarySelected(name: String) {
        val target = rawLibraries.firstOrNull { it.name == name } ?: return
        target.isSelected = !target.isSelected
        if (rawLibraries.none { it.isSelected }) {
            isSelectionMode = false
        }
        rebuildUiItems()
    }

    private fun selectAll() {
        rawLibraries.forEach { it.isSelected = true }
        rebuildUiItems()
    }

    private fun clearSelection() {
        rawLibraries.forEach { it.isSelected = false }
        isSelectionMode = false
        rebuildUiItems()
    }

    private fun deleteSelected() {
        val selectedNames = rawLibraries.filter { it.isSelected }.map { it.name }.toSet()
        if (selectedNames.isEmpty()) return
        isLoading = true
        executor.execute {
            LocalLibrariesUtil.deleteSelectedLocalLibraries(scId, rawLibraries, projectUsedLibs)
            runOnUiThread {
                selectedNames.forEach { updateAvailable.remove(it) }
                isSelectionMode = false
                SketchwareUtil.toast("Deleted successfully")
                rebuildUiItems()
                isLoading = false
            }
        }
    }

    private fun startLibraryUpdate(oldName: String, latestVersion: String?) {
        if (latestVersion == null) return
        val coord = LibraryUpdateChecker.resolveCoordinate(oldName)
        if (coord == null) {
            SketchwareUtil.toast("Update not supported for this library")
            return
        }
        autoUpdateCoordinate = "${coord[0]}:${coord[1]}:$latestVersion"
        replaceLibName = oldName
        showDownloaderSheet = true
    }
}
