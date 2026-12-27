package org.sketchware.daygreen.editor.property

import com.besome.sketch.beans.ViewBean
import extensions.anbui.daydream.viewbeans.beans.DayDreamViewBeans
import org.sketchware.daygreen.editor.view.SeekBarSliderHelper

object MaterialInjectPresets {

    @JvmStatic
    fun getPresetAttributes(bean: ViewBean?): List<String> {
        if (bean == null) return emptyList()
        return when {
            bean.type == ViewBean.VIEW_TYPE_WIDGET_SEEKBAR && SeekBarSliderHelper.isSliderConvert(bean.convert) -> listOf(
                "app:trackColorActive",
                "app:trackColorInactive",
                "app:thumbColor",
                "app:haloColor",
                "app:trackHeight",
                "app:thumbHeight",
                "app:thumbWidth",
                "app:thumbTrackGapSize",
                "app:trackStopIndicatorSize",
                "android:stepSize",
                "android:valueFrom",
                "android:valueTo",
                "android:value"
            )
            bean.type == ViewBean.VIEW_TYPE_WIDGET_PROGRESSBAR && SeekBarSliderHelper.isLoadingIndicatorConvert(bean.convert) -> listOf(
                "app:indicatorColor",
                "app:containerColor",
                "app:indicatorSize",
                "app:containerWidth",
                "app:containerHeight"
            )
            bean.type == ViewBean.VIEW_TYPE_WIDGET_PROGRESSBAR && SeekBarSliderHelper.isProgressIndicatorConvert(bean.convert) -> listOf(
                "app:indicatorColor",
                "app:trackColor",
                "app:trackThickness",
                "app:trackCornerRadius",
                "app:indicatorTrackGapSize",
                "app:trackStopIndicatorSize",
                "app:indicatorSize",
                "android:indeterminate"
            )
            bean.type == ViewBean.VIEW_TYPE_WIDGET_SWITCH && SeekBarSliderHelper.isMaterialSwitchConvert(bean.convert) -> listOf(
                "app:thumbTint",
                "app:trackTint"
            )
            bean.type == DayDreamViewBeans.VIEW_TYPE_WIDGET_MATERIALDIVIDER -> listOf(
                "app:dividerColor",
                "app:dividerThickness",
                "app:dividerInsetStart",
                "app:dividerInsetEnd"
            )
            bean.type == DayDreamViewBeans.VIEW_TYPE_WIDGET_BOTTOMSHEETDRAGHANDLEVIEW -> listOf(
                "app:tint"
            )
            else -> emptyList()
        }
    }
}
