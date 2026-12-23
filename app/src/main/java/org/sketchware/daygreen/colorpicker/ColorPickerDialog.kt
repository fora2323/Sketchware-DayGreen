package org.sketchware.daygreen.colorpicker

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.activity.ComponentDialog
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

class ColorPickerDialog : PopupWindow {

    interface b {
        fun a(var1: Int)
        fun a(var1: String?, var2: Int)
    }

    fun interface materialColorAttr {
        fun selectedMaterialColorAttr(attr: String, attrColor: Int)
    }

    private val activity: Activity?
    private val initialColor: Int
    private val allowTransparent: Boolean
    private val allowNone: Boolean
    private val scId: String?
    private var colorPickerCallback: b? = null
    private var materialColorAttrCallback: materialColorAttr? = null
    private var hostDialog: ComponentDialog? = null

    constructor(activity: Activity?, initialColor: Int, isTransparentColor: Boolean, isNoneColor: Boolean) : super(activity) {
        this.activity = activity
        this.initialColor = initialColor
        this.allowTransparent = isTransparentColor
        this.allowNone = isNoneColor
        this.scId = null
    }

    constructor(activity: Activity?, color: String?, isTransparentColor: Boolean, isNoneColor: Boolean, scId: String?) : super(activity) {
        this.activity = activity
        this.initialColor = parseInitialColor(color)
        this.allowTransparent = isTransparentColor
        this.allowNone = isNoneColor
        this.scId = scId
    }

    fun a(callback: b?) {
        colorPickerCallback = callback
    }

    fun materialColorAttr(callback: materialColorAttr?) {
        materialColorAttrCallback = callback
    }

    override fun showAtLocation(parent: View?, gravity: Int, x: Int, y: Int) {
        val hostActivity = activity ?: return
        if (hostActivity.isFinishing || hostActivity.isDestroyed) return

        val dialog = ComponentDialog(hostActivity, android.R.style.Theme_Translucent_NoTitleBar)
        dialog.window?.apply {
            addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION)
            statusBarColor = Color.TRANSPARENT
            navigationBarColor = Color.TRANSPARENT
            setDimAmount(0f)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            WindowCompat.setDecorFitsSystemWindows(this, false)
        }

        val composeView = ComposeView(hostActivity).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(dialog)
            setViewTreeSavedStateRegistryOwner(dialog)
            setContent {
                ComposeColorPickerSheet(
                    initialColor = initialColor,
                    allowTransparent = allowTransparent,
                    allowNone = allowNone,
                    scId = scId,
                    onDismiss = { dismiss() },
                    onColorSelected = { colorInt, _ ->
                        colorPickerCallback?.a(colorInt)
                        dismiss()
                    },
                    onResourceSelected = { name, colorInt ->
                        colorPickerCallback?.a(name, colorInt)
                        dismiss()
                    },
                    onAttrSelected = { attr, colorInt ->
                        materialColorAttrCallback?.selectedMaterialColorAttr(attr, colorInt)
                        dismiss()
                    },
                    onTransparentSelected = {
                        colorPickerCallback?.a(Color.TRANSPARENT)
                        dismiss()
                    },
                    onNoneSelected = {
                        colorPickerCallback?.a(0)
                        dismiss()
                    },
                )
            }
        }

        dialog.setContentView(composeView)
        dialog.setOnDismissListener { hostDialog = null }
        hostDialog = dialog
        dialog.show()
    }

    override fun dismiss() {
        hostDialog?.let {
            hostDialog = null
            if (it.isShowing) {
                it.dismiss()
            }
        }
        try {
            super.dismiss()
        } catch (_: Exception) {
        }
    }

    companion object {
        private fun parseInitialColor(raw: String?): Int {
            if (raw.isNullOrBlank()) return Color.BLACK
            val trimmed = raw.trim()
            if (trimmed.equals("TRANSPARENT", ignoreCase = true) || trimmed.equals("Color.TRANSPARENT", ignoreCase = true)) {
                return Color.TRANSPARENT
            }
            if (trimmed.equals("NONE", ignoreCase = true)) {
                return 0
            }
            return try {
                val normalized = when {
                    trimmed.startsWith("#") -> trimmed
                    trimmed.startsWith("0x", ignoreCase = true) -> "#" + trimmed.substring(2)
                    else -> "#$trimmed"
                }
                Color.parseColor(normalized)
            } catch (_: Exception) {
                Color.BLACK
            }
        }
    }
}
