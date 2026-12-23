package org.sketchware.daygreen.manifest.activities

import a.a.a.jC
import a.a.a.yq
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.besome.sketch.lib.base.BaseAppCompatActivity
import mod.hey.studios.code.SrcCodeEditor
import mod.hey.studios.project.ProjectSettings
import mod.hey.studios.util.Helper
import mod.hilal.saif.activities.android_manifest.AndroidManifestInjectionDetails
import mod.hilal.saif.android_manifest.AndroidManifestInjector
import org.sketchware.daygreen.manifest.ManifestManagerScreen
import pro.sketchware.activities.editor.view.CodeViewerActivity
import pro.sketchware.utility.FileUtil
import pro.sketchware.utility.GsonUtils.getGson
import pro.sketchware.utility.SketchwareUtil
import java.io.File

class ManifestManagerActivity : BaseAppCompatActivity() {

    private var scId: String = ""
    private var currentActivityName: String = ""
    private lateinit var projectSettings: ProjectSettings

    private var manualEditEnabled by mutableStateOf(false)
    private var activities by mutableStateOf<List<String>>(emptyList())
    private var launcherActivity by mutableStateOf("")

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
            SystemBarStyle.dark(Color.argb(0x80, 0x1b, 0x1b, 0x1b))
        } else {
            SystemBarStyle.light(
                Color.argb(0xe6, 0xff, 0xff, 0xff),
                Color.argb(0x80, 0x1b, 0x1b, 0x1b)
            )
        }
        enableEdgeToEdge(statusBarStyle, navigationBarStyle)

        if (intent.hasExtra("sc_id") && intent.hasExtra("file_name")) {
            scId = intent.getStringExtra("sc_id") ?: ""
            currentActivityName = intent.getStringExtra("file_name")?.replace(".java", "") ?: ""
        }

        projectSettings = ProjectSettings(scId)
        manualEditEnabled = isManualEditEnabled()
        launcherActivity = AndroidManifestInjector.getLauncherActivity(scId) ?: ""
        checkAttrs()
        refreshList()

        setContent {
            ManifestManagerScreen(
                manualEditEnabled = manualEditEnabled,
                activities = activities,
                currentLauncherActivity = launcherActivity,
                defaultActivityName = currentActivityName,
                onBack = { finish() },
                onShowSource = { showQuickManifestSource() },
                onToggleManualEdit = { enabled ->
                    manualEditEnabled = enabled
                    projectSettings.setValue(
                        ProjectSettings.SETTING_MANIFEST_MANUAL_EDIT_ENABLED,
                        if (enabled) "true" else "false",
                    )
                    refreshList()
                },
                onOpenXmlEditor = { openManifestXmlEditor() },
                onOpenApplication = { openDetails(currentActivityName, "application") },
                onOpenPermissions = { openDetails(currentActivityName, "permission") },
                onSaveLauncherActivity = { name ->
                    AndroidManifestInjector.setLauncherActivity(scId, name)
                    launcherActivity = name
                    SketchwareUtil.toast("Saved")
                },
                onOpenAllActivities = { openDetails(currentActivityName, "all") },
                onOpenAppComponents = { openAppComponentsEditor() },
                onOpenActivityAttributes = { name -> openDetails(name, "activity") },
                onAddActivity = { name ->
                    addNewActivity(name)
                    SketchwareUtil.toast("New Activity added")
                },
                onDeleteActivity = { name -> deleteActivity(name) },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        manualEditEnabled = isManualEditEnabled()
        launcherActivity = AndroidManifestInjector.getLauncherActivity(scId) ?: ""
        checkAttrs()
        refreshList()
    }

    private fun isManualEditEnabled(): Boolean {
        return projectSettings.getValue(
            ProjectSettings.SETTING_MANIFEST_MANUAL_EDIT_ENABLED,
            ProjectSettings.SETTING_MANIFEST_MANUAL_EDIT_ENABLED_DEFAULT,
        ) == "true"
    }

    private fun openDetails(fileName: String, type: String) {
        val intent = Intent(applicationContext, AndroidManifestInjectionDetails::class.java).apply {
            putExtra("sc_id", scId)
            putExtra("file_name", fileName)
            putExtra("type", type)
        }
        startActivity(intent)
    }

    private fun openAppComponentsEditor() {
        val path = "${FileUtil.getExternalStorageDir()}/.sketchware/data/$scId/Injection/androidmanifest/app_components.txt"
        if (!FileUtil.isExistFile(path)) FileUtil.writeFile(path, "")
        val intent = Intent(applicationContext, SrcCodeEditor::class.java).apply {
            putExtra("content", path)
            putExtra("xml", "")
            putExtra("sc_id", scId)
            putExtra("disableHeader", "")
            putExtra("title", "App Components")
        }
        startActivity(intent)
    }

    private fun ensureXmlHeader(xmlContent: String): String {
        val trimmed = xmlContent.trim()
        return if (!trimmed.startsWith("<?xml")) {
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n$trimmed"
        } else {
            trimmed
        }
    }

    private fun openManifestXmlEditor() {
        val manualManifestPath = "${FileUtil.getExternalStorageDir()}/.sketchware/data/$scId/Injection/androidmanifest/manual_manifest.xml"
        val manualDir = File(manualManifestPath).parentFile
        if (manualDir != null && !manualDir.exists()) manualDir.mkdirs()

        if (!FileUtil.isExistFile(manualManifestPath)) {
            val generatedManifest = yq(applicationContext, scId).getFileSrc(
                "AndroidManifest.xml",
                jC.b(scId),
                jC.a(scId),
                jC.c(scId),
            )
            FileUtil.writeFile(manualManifestPath, ensureXmlHeader(generatedManifest))
        } else {
            val content = FileUtil.readFile(manualManifestPath)
            FileUtil.writeFile(manualManifestPath, ensureXmlHeader(content))
        }

        val intent = Intent(this, SrcCodeEditor::class.java).apply {
            putExtra("content", manualManifestPath)
            putExtra("xml", "")
            putExtra("sc_id", scId)
            putExtra("title", "AndroidManifest.xml")
        }
        startActivity(intent)
    }

    private fun showQuickManifestSource() {
        k()
        Thread {
            val manualManifestPath = "${FileUtil.getExternalStorageDir()}/.sketchware/data/$scId/Injection/androidmanifest/manual_manifest.xml"
            val rawSource = if (isManualEditEnabled() && FileUtil.isExistFile(manualManifestPath)) {
                FileUtil.readFile(manualManifestPath)
            } else {
                yq(applicationContext, scId).getFileSrc(
                    "AndroidManifest.xml",
                    jC.b(scId),
                    jC.a(scId),
                    jC.c(scId),
                )
            }
            val withHeader = ensureXmlHeader(rawSource)
            val formatted = SrcCodeEditor.prettifyXml(withHeader, 4, null) ?: withHeader

            runOnUiThread {
                if (isFinishing) return@runOnUiThread
                h()
                val intent = Intent(this, CodeViewerActivity::class.java).apply {
                    putExtra("code", formatted.ifEmpty { "Failed to generate source." })
                    putExtra("sc_id", scId)
                    putExtra("scheme", CodeViewerActivity.SCHEME_XML)
                }
                startActivity(intent)
            }
        }.start()
    }

    private fun attributesPath(): String {
        return "${FileUtil.getExternalStorageDir()}/.sketchware/data/$scId/Injection/androidmanifest/attributes.json"
    }

    private fun checkAttrs() {
        val path = attributesPath()
        if (FileUtil.isExistFile(path)) {
            val data: ArrayList<HashMap<String, Any>> = getGson().fromJson(FileUtil.readFile(path), Helper.TYPE_MAP_LIST)
            for (entry in data) {
                val name = entry["name"] as? String
                if (name == "_application_attrs") {
                    val value = entry["value"] as? String
                    if (value != null && value.contains("android:theme")) {
                        return
                    }
                }
            }
            val item = HashMap<String, Any>()
            item["name"] = "_application_attrs"
            item["value"] = "android:theme=\"@style/AppTheme\""
            data.add(item)
            FileUtil.writeFile(path, getGson().toJson(data))
        }
    }

    private fun addNewActivity(componentName: String) {
        val path = attributesPath()
        var data = ArrayList<HashMap<String, Any>>()
        if (FileUtil.isExistFile(path)) {
            data = getGson().fromJson(FileUtil.readFile(path), Helper.TYPE_MAP_LIST)
        }

        val defaults = listOf(
            "android:configChanges=\"orientation|screenSize|keyboardHidden|smallestScreenSize|screenLayout\"",
            "android:supportsPictureInPicture=\"true\"",
            "android:screenOrientation=\"portrait\"",
            "android:theme=\"@style/AppTheme\"",
            "android:windowSoftInputMode=\"stateHidden\"",
        )
        for (value in defaults) {
            val item = HashMap<String, Any>()
            item["name"] = componentName
            item["value"] = value
            data.add(item)
        }

        FileUtil.writeFile(path, getGson().toJson(data))
        refreshList()
    }

    private fun refreshList() {
        val path = attributesPath()
        val temp = ArrayList<String>()
        if (FileUtil.isExistFile(path)) {
            val data: ArrayList<HashMap<String, Any>> = getGson().fromJson(FileUtil.readFile(path), Helper.TYPE_MAP_LIST)
            for (entry in data) {
                val name = entry["name"]?.toString() ?: ""
                if (name.isNotEmpty() && !temp.contains(name)) {
                    if (name != "_application_attrs" && name != "_apply_for_all_activities" && name != "_application_permissions") {
                        temp.add(name)
                    }
                }
            }
        }
        activities = temp
    }

    private fun deleteActivity(activityName: String) {
        val path = attributesPath()
        if (!FileUtil.isExistFile(path)) return
        val data: ArrayList<HashMap<String, Any>> = getGson().fromJson(FileUtil.readFile(path), Helper.TYPE_MAP_LIST)
        for (i in data.size - 1 downTo 0) {
            if (data[i]["name"] as? String == activityName) {
                data.removeAt(i)
            }
        }
        FileUtil.writeFile(path, getGson().toJson(data))
        refreshList()
        removeComponents(activityName)
        SketchwareUtil.toast("Activity removed")
    }

    private fun removeComponents(activityName: String) {
        val path = "${FileUtil.getExternalStorageDir()}/.sketchware/data/$scId/Injection/androidmanifest/activities_components.json"
        if (FileUtil.isExistFile(path)) {
            val data: ArrayList<HashMap<String, Any>> = getGson().fromJson(FileUtil.readFile(path), Helper.TYPE_MAP_LIST)
            for (i in data.size - 1 downTo 0) {
                if (data[i]["name"] as? String == activityName) {
                    data.removeAt(i)
                    break
                }
            }
            FileUtil.writeFile(path, getGson().toJson(data))
        }
    }
}
