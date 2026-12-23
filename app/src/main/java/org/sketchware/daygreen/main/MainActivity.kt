package org.sketchware.daygreen.main

import a.a.a.DB
import a.a.a.GB
import a.a.a.lC
import a.a.a.wq
import a.a.a.yB
import android.Manifest
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.besome.sketch.design.DesignActivity
import com.besome.sketch.editor.manage.library.ProjectComparator
import com.besome.sketch.export.ExportProjectActivity
import com.besome.sketch.lib.base.BasePermissionAppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.analytics.FirebaseAnalytics
import extensions.anbui.daydream.activity.project.DayDreamBackupTool
import extensions.anbui.daydream.configs.Configs
import extensions.anbui.daydream.settings.DRSettings
import extensions.anbui.daydream.setup.DRSetup
import extensions.anbui.daydream.tools.project.DayDreamCloneTool
import extensions.anbui.daydream.tools.project.RemoveCore
import mod.hey.studios.project.ProjectTracker
import mod.hey.studios.project.backup.BackupFactory
import mod.hey.studios.project.backup.BackupRestoreManager
import mod.hey.studios.util.Helper
import mod.tyron.backup.SingleCopyTask
import org.sketchware.daygreen.git.GitCloneDialogManager
import org.sketchware.daygreen.git.GitManager
import org.sketchware.daygreen.main.dialogs.MainProjectItem
import org.sketchware.daygreen.settings.activities.AppSettingsActivity
import pro.sketchware.R
import pro.sketchware.utility.DataResetter
import pro.sketchware.utility.FileUtil
import pro.sketchware.utility.SketchwareUtil
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors

class MainActivity : BasePermissionAppCompatActivity() {

    private lateinit var u: DB
    private lateinit var projectPreference: DB
    private var storageAccessDenied: Snackbar? = null
    private var backupRestoreManager: BackupRestoreManager? = null
    private val executorService = Executors.newSingleThreadExecutor()

    private var projects by mutableStateOf<List<MainProjectItem>>(emptyList())
    private var showProjectsSheet by mutableStateOf(false)
    private var showTemplateSheet by mutableStateOf(false)
    private var showCreateProjectSheet by mutableStateOf(false)
    private var showGitCloneSheet by mutableStateOf(false)
    private var editingProjectScId by mutableStateOf<String?>(null)
    private var selectedTemplateId by mutableIntStateOf(1)
    private var selectedEnableNative by mutableStateOf(false)

    private val pickSwbFileLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val fileName = getDisplayName(uri)
        if (!fileName.lowercase().endsWith(".swb")) {
            SketchwareUtil.toastError("Please select a .swb backup file")
            return@registerForActivityResult
        }
        handleRestoreBackupUri(uri)
    }

    override fun g(i: Int) {
        if (i == 9501) {
            allFilesAccessCheck()
            refreshProjectsList()
        }
    }

    override fun h(i: Int) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${applicationContext.packageName}")
        }
        startActivityForResult(intent, i)
    }

    override fun l() {}

    override fun m() {}

    fun n() {
        refreshProjectsList()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            when (requestCode) {
                105 -> DataResetter.a(this, data?.getBooleanExtra("onlyConfig", true) ?: true)
                111 -> invalidateOptionsMenu()
                113 -> {
                    if (data != null && data.getBooleanExtra("not_show_popup_anymore", false)) {
                        u.a("U1I2", false as Any)
                    }
                }
                212 -> {
                    val newId = data?.getStringExtra("save_as_new_id") ?: ""
                    if (newId.isNotEmpty() && isStoragePermissionGranted()) {
                        refreshProjectsList()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val statusBarStyle = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }

        val navigationBarStyle = if (isDark) {
            SystemBarStyle.dark(Color.argb(0x80, 0x1b, 0x1b, 0x1b))
        } else {
            SystemBarStyle.light(
                Color.argb(0xe6, 0xff, 0xff, 0xff),
                Color.argb(0x80, 0x1b, 0x1b, 0x1b)
            )
        }

        enableEdgeToEdge(statusBarStyle, navigationBarStyle)

        u = DB(applicationContext, "U1")
        projectPreference = DB(applicationContext, "project")

        val u1I0 = u.a("U1I0", -1)
        val u1I1 = u.e("U1I1")
        if (u1I1 <= 0) {
            u.a("U1I1", System.currentTimeMillis())
        }
        if (System.currentTimeMillis() - u1I1 > 1000L * 60L * 60L * 24L) {
            u.a("U1I0", u1I0 + 1)
        }

        if (savedInstanceState != null) {
            showProjectsSheet = savedInstanceState.getBoolean("show_projects_sheet", false)
            showTemplateSheet = savedInstanceState.getBoolean("show_template_sheet", false)
            showCreateProjectSheet = savedInstanceState.getBoolean("show_create_project_sheet", false)
            showGitCloneSheet = savedInstanceState.getBoolean("show_git_clone_sheet", false)
            editingProjectScId = savedInstanceState.getString("editing_project_sc_id")
            selectedTemplateId = savedInstanceState.getInt("selected_template_id", 1)
            selectedEnableNative = savedInstanceState.getBoolean("selected_enable_native", false)
        }

        backupRestoreManager = BackupRestoreManager(this, Runnable { refreshProjectsList() })

        setContent {
            MainGetStartedScreen(
                activity = this,
                projects = projects,
                showProjectsSheet = showProjectsSheet,
                showTemplateSheet = showTemplateSheet,
                showCreateProjectSheet = showCreateProjectSheet,
                showGitCloneSheet = showGitCloneSheet,
                editingProjectScId = editingProjectScId,
                selectedTemplateId = selectedTemplateId,
                selectedEnableNative = selectedEnableNative,
                onCreateProject = {
                    if (isStoragePermissionGranted()) {
                        editingProjectScId = null
                        showTemplateSheet = true
                    } else {
                        s()
                    }
                },
                onDismissTemplateSheet = {
                    showTemplateSheet = false
                },
                onTemplateSelected = { template ->
                    showTemplateSheet = false
                    editingProjectScId = null
                    selectedTemplateId = template.templateId
                    selectedEnableNative = template.enableNative
                    showCreateProjectSheet = true
                },
                onRestoreProject = {
                    if (isStoragePermissionGranted()) {
                        pickSwbFileLauncher.launch(arrayOf("*/*"))
                    } else {
                        s()
                    }
                },
                onDismissCreateProjectSheet = {
                    showCreateProjectSheet = false
                    editingProjectScId = null
                },
                onProjectSaved = { scId, isNew ->
                    showCreateProjectSheet = false
                    editingProjectScId = null
                    refreshProjectsList()
                    if (isNew) {
                        toDesignActivity(scId)
                    }
                },
                onOpenProjectsSheet = {
                    if (isStoragePermissionGranted()) {
                        refreshProjectsList()
                        showProjectsSheet = true
                    } else {
                        s()
                    }
                },
                onDismissProjectsSheet = { showProjectsSheet = false },
                onCloneGitRepository = {
                    if (isStoragePermissionGranted()) {
                        showGitCloneSheet = true
                    } else {
                        s()
                    }
                },
                onDismissGitCloneSheet = { showGitCloneSheet = false },
                onGitCloned = { scId ->
                    showGitCloneSheet = false
                    refreshProjectsList()
                    toDesignActivity(scId)
                },
                onPreferences = {
                    startActivity(Intent(this, AppSettingsActivity::class.java))
                },
                onOpenProjectItem = { item ->
                    showProjectsSheet = false
                    toDesignActivity(item.scId)
                },
                onTogglePinProject = { item -> togglePinProject(item.scId) },
                onCloneProject = { item -> DayDreamCloneTool.showDialogNow(this, item.scId) },
                onGitProject = { item ->
                    if (GitManager.hasGitRepo(item.scId)) {
                        showProjectsSheet = false
                        toDesignActivity(item.scId)
                    } else {
                        GitCloneDialogManager.showInitGitDialog(this, item.scId)
                    }
                },
                onBackupProject = { item -> backupProject(item) },
                onExportProject = { item ->
                    val intent = Intent(this, ExportProjectActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra("sc_id", item.scId)
                    }
                    startActivity(intent)
                },
                onProjectSettings = { item ->
                    editingProjectScId = item.scId
                    showCreateProjectSheet = true
                },
                onDeleteProject = { item -> RemoveCore.showDialogNow(this, item.scId) },
            )
        }

        val hasStorageAccess = isStoragePermissionGranted()
        if (!hasStorageAccess) {
            showNoticeNeedStorageAccess()
        } else {
            allFilesAccessCheck()
            refreshProjectsList()
        }

        if (Intent.ACTION_VIEW == intent.action) {
            val data = intent.data
            if (data != null) {
                handleRestoreBackupUri(data)
                intent.data = null
            }
        }

        Configs.mainActivity = this
        DRSetup.startNow(this)
    }

    private fun getDisplayName(uri: Uri): String {
        try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {
        }
        return uri.lastPathSegment ?: ""
    }

    private fun handleRestoreBackupUri(uri: Uri) {
        SingleCopyTask(this, object : SingleCopyTask.CallBackTask {
            override fun onCopyPreExecute() {}

            override fun onCopyProgressUpdate(progress: Int) {}

            override fun onCopyPostExecute(path: String, wasSuccessful: Boolean, reason: String) {
                if (wasSuccessful) {
                    val manager = BackupRestoreManager(this@MainActivity, Runnable { refreshProjectsList() })
                    if (BackupFactory.zipContainsFile(path, "local_libs")) {
                        MaterialAlertDialogBuilder(this@MainActivity)
                            .setTitle("Warning")
                            .setMessage(BackupRestoreManager.getRestoreIntegratedLocalLibrariesMessage(false, -1, -1, null))
                            .setPositiveButton("Copy") { _, _ -> manager.doRestore(path, true) }
                            .setNegativeButton("Don't copy") { _, _ -> manager.doRestore(path, false) }
                            .setNeutralButton(R.string.common_word_cancel, null)
                            .show()
                    } else {
                        manager.doRestore(path, true)
                    }
                } else {
                    SketchwareUtil.toastError("Failed to copy backup file to temporary location: $reason", Toast.LENGTH_LONG)
                }
            }
        }).copyFile(uri)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("show_projects_sheet", showProjectsSheet)
        outState.putBoolean("show_template_sheet", showTemplateSheet)
        outState.putBoolean("show_create_project_sheet", showCreateProjectSheet)
        outState.putBoolean("show_git_clone_sheet", showGitCloneSheet)
        outState.putString("editing_project_sc_id", editingProjectScId)
        outState.putInt("selected_template_id", selectedTemplateId)
        outState.putBoolean("selected_enable_native", selectedEnableNative)
    }

    override fun onResume() {
        super.onResume()

        val freeMegabytes = GB.c()
        if (freeMegabytes in 1..99) {
            showNoticeNotEnoughFreeStorageSpace()
        }

        if (isStoragePermissionGranted() && storageAccessDenied?.isShown == true) {
            storageAccessDenied?.dismiss()
        }

        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, "MainActivity")
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
        }
        mAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)

        if (needRefreshProjectList && isStoragePermissionGranted()) {
            refreshProjectsList()
            needRefreshProjectList = false
        }
    }

    override fun onDestroy() {
        executorService.shutdownNow()
        super.onDestroy()
    }

    fun refreshProjectsList() {
        if (!isStoragePermissionGranted()) {
            return
        }

        executorService.execute {
            val loaded = lC.a()
            val pinnedId = projectPreference.a("pinnedProject", "-1")
            loaded.sortWith(ProjectComparator(projectPreference.d("sortBy"), pinnedId))

            val items = loaded.map { projectMap ->
                val scId = yB.c(projectMap, "sc_id")
                val customIcon = yB.a(projectMap, "custom_icon")
                val iconPath = if (customIcon) {
                    val iconFile = File(wq.e() + File.separator + scId, "icon.png")
                    if (iconFile.exists()) iconFile.absolutePath else null
                } else {
                    null
                }
                MainProjectItem(
                    scId = scId,
                    appName = yB.c(projectMap, "my_app_name"),
                    wsName = yB.c(projectMap, "my_ws_name"),
                    packageName = yB.c(projectMap, "my_sc_pkg_name"),
                    iconPath = iconPath,
                    isPinned = scId == pinnedId,
                )
            }

            runOnUiThread {
                projects = items
            }
        }
    }

    private fun toDesignActivity(scId: String) {
        val intent = Intent(this, DesignActivity::class.java).apply {
            ProjectTracker.setScId(scId)
            putExtra("sc_id", scId)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
    }

    private fun togglePinProject(scId: String) {
        val currentPinned = projectPreference.a("pinnedProject", "-1")
        if (currentPinned == scId) {
            projectPreference.a("pinnedProject", "-1", true)
        } else {
            projectPreference.a("pinnedProject", scId, true)
        }
        refreshProjectsList()
    }

    private fun backupProject(item: MainProjectItem) {
        DRSettings.getUseBackupTool(this) { isUse ->
            if (isUse) {
                val intent = Intent(this, DayDreamBackupTool::class.java).apply {
                    putExtra("sc_id", item.scId)
                }
                startActivity(intent)
            } else {
                (backupRestoreManager ?: BackupRestoreManager(this, Runnable { refreshProjectsList() }))
                    .backup(item.scId, item.wsName)
            }
        }
    }

    private fun allFilesAccessCheck() {
        if (Build.VERSION.SDK_INT > 29) {
            val optOutFile = File(filesDir, ".skip_all_files_access_notice")
            val granted = Environment.isExternalStorageManager()

            if (!optOutFile.exists() && !granted) {
                MaterialAlertDialogBuilder(this)
                    .setIcon(R.drawable.ic_mtrl_warning)
                    .setTitle("Android 11 storage access")
                    .setMessage(
                        "Starting with Android 11, Sketchware Pro needs a new permission to avoid taking ages to build projects. Don't worry, we can't do more to storage than with current granted permissions."
                    )
                    .setPositiveButton(Helper.getResString(R.string.common_word_settings)) { dialog, _ ->
                        FileUtil.requestAllFilesAccessPermission(this)
                        dialog.dismiss()
                    }
                    .setNegativeButton("Skip", null)
                    .setNeutralButton("Don't show anymore") { dialog, _ ->
                        try {
                            if (!optOutFile.createNewFile()) {
                                throw IOException("Failed to create file $optOutFile")
                            }
                        } catch (e: IOException) {
                            Log.e("MainActivity", "Error while trying to create dialog file: ${e.message}", e)
                        }
                        dialog.dismiss()
                    }
                    .show()
            }
        }
    }

    private fun showNoticeNeedStorageAccess() {
        MaterialAlertDialogBuilder(this)
            .setTitle(Helper.getResString(R.string.common_message_permission_title_storage))
            .setIcon(R.drawable.ic_mtrl_folder)
            .setMessage(Helper.getResString(R.string.common_message_permission_need_load_project))
            .setPositiveButton(Helper.getResString(R.string.common_word_ok)) { dialog, _ ->
                dialog.dismiss()
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ),
                    9501
                )
            }
            .show()
    }

    private fun showNoticeNotEnoughFreeStorageSpace() {
        MaterialAlertDialogBuilder(this)
            .setTitle(Helper.getResString(R.string.common_message_insufficient_storage_space_title))
            .setIcon(R.drawable.disc_full_24px)
            .setMessage(Helper.getResString(R.string.common_message_insufficient_storage_space))
            .setPositiveButton(Helper.getResString(R.string.common_word_ok), null)
            .show()
    }

    fun s() {
        if (storageAccessDenied == null || storageAccessDenied?.isShown != true) {
            storageAccessDenied = Snackbar.make(
                findViewById(android.R.id.content),
                Helper.getResString(R.string.common_message_permission_denied),
                Snackbar.LENGTH_INDEFINITE
            ).apply {
                setAction(Helper.getResString(R.string.common_word_settings)) {
                    dismiss()
                    ActivityCompat.requestPermissions(
                        this@MainActivity,
                        arrayOf(
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.READ_EXTERNAL_STORAGE
                        ),
                        9501
                    )
                }
                setActionTextColor(Color.YELLOW)
                show()
            }
        }
    }

    companion object {
        @JvmField
        var needRefreshProjectList: Boolean = false
    }
}
