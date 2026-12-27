package org.sketchware.daygreen.block

import a.a.a.jC
import com.besome.sketch.beans.ViewBean
import com.besome.sketch.editor.LogicEditorActivity
import org.sketchware.daygreen.editor.view.SeekBarSliderHelper

object MaterialViewBlocks {

    @JvmStatic
    fun registerBlocks(arrayList: ArrayList<HashMap<String, Any>>) {
        arrayList.add(block("sliderSetValue", " ", "", "%1\$s.setValue((float)(%2\$s));", "#4a6cd4", "%m.seekbar setValue %d"))
        arrayList.add(block("sliderGetValue", "d", "", "(int)%1\$s.getValue()", "#4a6cd4", "%m.seekbar getValue"))
        arrayList.add(block("sliderSetValueFrom", " ", "", "%1\$s.setValueFrom((float)(%2\$s));", "#4a6cd4", "%m.seekbar setValueFrom %d"))
        arrayList.add(block("sliderSetValueTo", " ", "", "%1\$s.setValueTo((float)(%2\$s));", "#4a6cd4", "%m.seekbar setValueTo %d"))
        arrayList.add(block("sliderSetStepSize", " ", "", "%1\$s.setStepSize((float)(%2\$s));", "#4a6cd4", "%m.seekbar setStepSize %d"))
        arrayList.add(block("sliderSetTrackActiveColor", " ", "", "%1\$s.setTrackActiveTintList(android.content.res.ColorStateList.valueOf(%2\$s));", "#4a6cd4", "%m.seekbar setActiveTrackColor %m.color"))
        arrayList.add(block("sliderSetTrackInactiveColor", " ", "", "%1\$s.setTrackInactiveTintList(android.content.res.ColorStateList.valueOf(%2\$s));", "#4a6cd4", "%m.seekbar setInactiveTrackColor %m.color"))
        arrayList.add(block("sliderSetThumbColor", " ", "", "%1\$s.setThumbTintList(android.content.res.ColorStateList.valueOf(%2\$s));", "#4a6cd4", "%m.seekbar setThumbColor %m.color"))

        arrayList.add(block("indicatorSetColor", " ", "", "%1\$s.setIndicatorColor(%2\$s);", "#4a6cd4", "%m.progressbar setIndicatorColor %m.color"))
        arrayList.add(block("indicatorSetTrackColor", " ", "", "%1\$s.setTrackColor(%2\$s);", "#4a6cd4", "%m.progressbar setTrackColor %m.color"))
        arrayList.add(block("indicatorSetProgress", " ", "", "%1\$s.setProgressCompat((int)(%2\$s), %3\$s);", "#4a6cd4", "%m.progressbar setProgressCompat %d animated %b"))
        arrayList.add(block("indicatorSetMax", " ", "", "%1\$s.setMax((int)(%2\$s));", "#4a6cd4", "%m.progressbar setMax %d"))
        arrayList.add(block("indicatorSetTrackThickness", " ", "", "%1\$s.setTrackThickness((int)(%2\$s));", "#4a6cd4", "%m.progressbar setTrackThickness %d"))

        arrayList.add(block("loadingSetIndicatorColor", " ", "", "%1\$s.setIndicatorColor(%2\$s);", "#4a6cd4", "%m.progressbar setLoadingIndicatorColor %m.color"))
        arrayList.add(block("loadingSetContainerColor", " ", "", "%1\$s.setContainerColor(%2\$s);", "#4a6cd4", "%m.progressbar setContainerColor %m.color"))

        arrayList.add(block("materialSwitchSetThumbTint", " ", "", "%1\$s.setThumbTintList(android.content.res.ColorStateList.valueOf(%2\$s));", "#4a6cd4", "%m.switch setThumbTint %m.color"))
        arrayList.add(block("materialSwitchSetTrackTint", " ", "", "%1\$s.setTrackTintList(android.content.res.ColorStateList.valueOf(%2\$s));", "#4a6cd4", "%m.switch setTrackTint %m.color"))
    }

    @JvmStatic
    fun addPaletteBlocks(
        logicEditor: LogicEditorActivity,
        scId: String?,
        xmlName: String?,
        titleColor: Int
    ) {
        if (scId.isNullOrBlank() || xmlName.isNullOrBlank()) return
        if (!SeekBarSliderHelper.isMaterial3Enabled(scId)) return

        val views: List<ViewBean> = try {
            jC.a(scId).d(xmlName)
        } catch (_: Exception) {
            return
        }

        val hasSlider = views.any {
            it.type == ViewBean.VIEW_TYPE_WIDGET_SEEKBAR && SeekBarSliderHelper.isSliderConvert(it.convert)
        }
        val hasProgressIndicator = views.any {
            it.type == ViewBean.VIEW_TYPE_WIDGET_PROGRESSBAR && SeekBarSliderHelper.isProgressIndicatorConvert(it.convert)
        }
        val hasLoadingIndicator = SeekBarSliderHelper.isExpressiveTheme(scId) && views.any {
            it.type == ViewBean.VIEW_TYPE_WIDGET_PROGRESSBAR && SeekBarSliderHelper.isLoadingIndicatorConvert(it.convert)
        }
        val hasMaterialSwitch = views.any {
            it.type == ViewBean.VIEW_TYPE_WIDGET_SWITCH && SeekBarSliderHelper.isMaterialSwitchConvert(it.convert)
        }

        if (!hasSlider && !hasProgressIndicator && !hasLoadingIndicator && !hasMaterialSwitch) {
            return
        }

        logicEditor.a("Material 3", titleColor)

        if (hasSlider) {
            logicEditor.a(" ", "sliderSetValue")
            logicEditor.a("d", "sliderGetValue")
            logicEditor.a(" ", "sliderSetValueFrom")
            logicEditor.a(" ", "sliderSetValueTo")
            logicEditor.a(" ", "sliderSetStepSize")
            logicEditor.a(" ", "sliderSetTrackActiveColor")
            logicEditor.a(" ", "sliderSetTrackInactiveColor")
            logicEditor.a(" ", "sliderSetThumbColor")
        }

        if (hasProgressIndicator) {
            logicEditor.a(" ", "indicatorSetColor")
            logicEditor.a(" ", "indicatorSetTrackColor")
            logicEditor.a(" ", "indicatorSetProgress")
            logicEditor.a(" ", "indicatorSetMax")
            logicEditor.a(" ", "indicatorSetTrackThickness")
        }

        if (hasLoadingIndicator) {
            logicEditor.a(" ", "loadingSetIndicatorColor")
            logicEditor.a(" ", "loadingSetContainerColor")
        }

        if (hasMaterialSwitch) {
            logicEditor.a(" ", "materialSwitchSetThumbTint")
            logicEditor.a(" ", "materialSwitchSetTrackTint")
        }
    }

    private fun block(
        name: String,
        type: String,
        typeName: String,
        code: String,
        color: String,
        spec: String
    ): HashMap<String, Any> {
        return hashMapOf(
            "name" to name,
            "type" to type,
            "typeName" to typeName,
            "code" to code,
            "color" to color,
            "palette" to "-1",
            "spec" to spec
        )
    }
}
