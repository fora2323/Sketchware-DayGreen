package org.sketchware.daygreen.editor.view

import android.content.Context
import android.view.ContextThemeWrapper
import com.besome.sketch.beans.ViewBean
import com.besome.sketch.editor.manage.library.material3.Material3LibraryManager
import extensions.anbui.daydream.configs.Configs
import extensions.anbui.daydream.settings.DayDreamProjectSettings
import pro.sketchware.R

object SeekBarSliderHelper {

    @JvmStatic
    fun isSliderConvert(convert: String?): Boolean {
        if (convert.isNullOrBlank()) return false
        val trimmed = convert.trim()
        return trimmed == "Slider" ||
            trimmed.endsWith(".Slider") ||
            trimmed == "com.google.android.material.slider.Slider"
    }

    @JvmStatic
    fun isProgressIndicatorConvert(convert: String?): Boolean {
        if (convert.isNullOrBlank()) return false
        val trimmed = convert.trim()
        return trimmed == "LinearProgressIndicator" ||
            trimmed.endsWith(".LinearProgressIndicator") ||
            trimmed == "CircularProgressIndicator" ||
            trimmed.endsWith(".CircularProgressIndicator")
    }

    @JvmStatic
    fun isCircularProgressIndicator(convert: String?): Boolean {
        if (convert.isNullOrBlank()) return false
        val trimmed = convert.trim()
        return trimmed == "CircularProgressIndicator" ||
            trimmed.endsWith(".CircularProgressIndicator")
    }

    @JvmStatic
    fun isLoadingIndicatorConvert(convert: String?): Boolean {
        if (convert.isNullOrBlank()) return false
        val trimmed = convert.trim()
        return trimmed == "LoadingIndicator" ||
            trimmed.endsWith(".LoadingIndicator") ||
            trimmed == "com.google.android.material.loadingindicator.LoadingIndicator"
    }

    @JvmStatic
    fun isMaterialSwitchConvert(convert: String?): Boolean {
        if (convert.isNullOrBlank()) return false
        val trimmed = convert.trim()
        return trimmed == "MaterialSwitch" ||
            trimmed.endsWith(".MaterialSwitch") ||
            trimmed == "com.google.android.material.materialswitch.MaterialSwitch"
    }

    @JvmStatic
    fun isMaterial3Enabled(scId: String?): Boolean {
        if (scId.isNullOrBlank()) return false
        return try {
            Material3LibraryManager(scId).isMaterial3Enabled
        } catch (_: Exception) {
            false
        }
    }

    @JvmStatic
    fun isExpressiveTheme(scId: String?): Boolean {
        if (scId.isNullOrBlank()) return false
        return try {
            DayDreamProjectSettings.getTheme(scId) == Configs.material3ExpressiveTheme
        } catch (_: Exception) {
            false
        }
    }

    @JvmStatic
    fun createThemedContext(context: Context, scId: String?): Context {
        if (scId.isNullOrBlank()) return context
        return try {
            val manager = Material3LibraryManager(context, scId)
            val overlay = manager.viewEditorThemeOverlay
            if (overlay != 0) ContextThemeWrapper(context, overlay) else context
        } catch (_: Exception) {
            context
        }
    }

    @JvmStatic
    fun isSeekBarOrSliderBean(bean: ViewBean?): Boolean {
        return bean != null && bean.type == ViewBean.VIEW_TYPE_WIDGET_SEEKBAR
    }

    @JvmStatic
    fun generateSliderListenerCode(
        componentName: String,
        onProgressChangedLogic: String?,
        onStartTrackingLogic: String?,
        onStopTrackingLogic: String?
    ): String {
        val sb = StringBuilder()

        if (!onProgressChangedLogic.isNullOrBlank()) {
            sb.append(componentName)
                .append(".addOnChangeListener(new Slider.OnChangeListener() {\r\n")
                .append("@Override\r\n")
                .append("public void onValueChange(Slider _param1, float _param2, boolean _param3) {\r\n")
                .append("final int _progressValue = (int) _param2;\r\n")
                .append(onProgressChangedLogic.trim())
                .append("\r\n}\r\n});")
        }

        val hasStart = !onStartTrackingLogic.isNullOrBlank()
        val hasStop = !onStopTrackingLogic.isNullOrBlank()
        if (hasStart || hasStop) {
            if (sb.isNotEmpty()) {
                sb.append("\r\n\r\n")
            }
            sb.append(componentName)
                .append(".addOnSliderTouchListener(new Slider.OnSliderTouchListener() {\r\n")
                .append("@Override\r\n")
                .append("public void onStartTrackingTouch(Slider _param1) {\r\n")
            if (hasStart) {
                sb.append(onStartTrackingLogic!!.trim()).append("\r\n")
            }
            sb.append("}\r\n\r\n")
                .append("@Override\r\n")
                .append("public void onStopTrackingTouch(Slider _param2) {\r\n")
            if (hasStop) {
                sb.append(onStopTrackingLogic!!.trim()).append("\r\n")
            }
            sb.append("}\r\n});")
        }

        return sb.toString()
    }
}
