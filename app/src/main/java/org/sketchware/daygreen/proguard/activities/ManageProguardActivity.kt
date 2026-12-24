package org.sketchware.daygreen.proguard.activities

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import extensions.anbui.daydream.library.DRFeatureManager
import mod.agus.jcoderz.editor.manage.library.locallibrary.ManageLocalLibrary
import mod.hey.studios.code.SrcCodeEditor
import mod.hey.studios.project.proguard.ProguardHandler
import org.sketchware.daygreen.proguard.ProguardLibraryChoice
import org.sketchware.daygreen.proguard.ProguardManagerScreen
import pro.sketchware.utility.SketchwareUtil

class ManageProguardActivity : AppCompatActivity() {

    private lateinit var pg: ProguardHandler
    private var scId: String = ""

    private var shrinkingEnabled by mutableStateOf(false)
    private var r8Enabled by mutableStateOf(false)
    private var shrinkResourcesEnabled by mutableStateOf(false)
    private var debugFilesEnabled by mutableStateOf(false)
    private var showFullModeDialog by mutableStateOf(false)
    private var fullModeLibraries by mutableStateOf<List<ProguardLibraryChoice>>(emptyList())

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

        scId = intent.getStringExtra("sc_id") ?: ""
        pg = ProguardHandler(scId)

        shrinkingEnabled = pg.isShrinkingEnabled
        r8Enabled = pg.isR8Enabled
        shrinkResourcesEnabled = pg.isShrinkResourcesEnabled
        debugFilesEnabled = pg.isDebugFilesEnabled

        val allowR8 = DRFeatureManager.isAllowR8

        setContent {
            ProguardManagerScreen(
                allowR8 = allowR8,
                shrinkingEnabled = shrinkingEnabled,
                r8Enabled = r8Enabled,
                shrinkResourcesEnabled = shrinkResourcesEnabled,
                debugFilesEnabled = debugFilesEnabled,
                showFullModeDialog = showFullModeDialog,
                fullModeLibraries = fullModeLibraries,
                onBack = { finish() },
                onToggleShrinking = { enabled ->
                    shrinkingEnabled = enabled
                    pg.setProguardEnabled(enabled)
                },
                onToggleR8 = { enabled ->
                    r8Enabled = enabled
                    pg.setR8Enabled(enabled)
                },
                onOpenRulesEditor = {
                    val editorIntent = Intent(this, SrcCodeEditor::class.java).apply {
                        putExtra("title", "proguard-rules.pro")
                        putExtra("content", pg.customProguardRules)
                        putExtra("sc_id", scId)
                    }
                    startActivity(editorIntent)
                },
                onOpenFullModeDialog = {
                    val mll = ManageLocalLibrary(scId)
                    fullModeLibraries = mll.list.map { item ->
                        val rawName = item["name"]
                        if (rawName is String) {
                            ProguardLibraryChoice(rawName, pg.libIsProguardFMEnabled(rawName))
                        } else {
                            ProguardLibraryChoice("(broken library configuration)", false)
                        }
                    }
                    showFullModeDialog = true
                },
                onDismissFullModeDialog = { showFullModeDialog = false },
                onSaveFullModeLibraries = { selected ->
                    pg.setProguardFMLibs(ArrayList(selected))
                    showFullModeDialog = false
                },
                onToggleShrinkResources = { enabled ->
                    shrinkResourcesEnabled = enabled
                    pg.setShrinkResourcesEnabled(enabled)
                    if (enabled) {
                        SketchwareUtil.toast("Info: Buat keep_resources.txt di folder project untuk melestarikan resource yang dipanggil via getIdentifier.")
                    }
                },
                onToggleDebugFiles = { enabled ->
                    debugFilesEnabled = enabled
                    pg.setDebugEnabled(enabled)
                },
            )
        }
    }
}
