package org.sketchware.daygreen.editor.view.item

import a.a.a.wB
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import com.besome.sketch.beans.ViewBean
import com.besome.sketch.editor.view.ItemView
import com.google.android.material.slider.Slider

class ItemMaterialSlider @JvmOverloads constructor(
    context: Context,
    private val isExpressive: Boolean = false
) : Slider(context), ItemView {

    private val dip = wB.a(context, 1.0f)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x9599d5d0.toInt()
    }
    private val rect = Rect()
    private var viewBean: ViewBean? = null
    private var hasSelection = false
    private var hasFixed = false

    init {
        valueFrom = 0f
        valueTo = 100f
        value = 0f
        applyThemeStyle(isExpressive)
    }

    fun applyThemeStyle(expressive: Boolean) {
        if (expressive) {
            trackHeight = (16f * dip).toInt()
            thumbHeight = (44f * dip).toInt()
            thumbWidth = (4f * dip).toInt()
            thumbTrackGapSize = (6f * dip).toInt()
            trackStopIndicatorSize = (4f * dip).toInt()
        } else {
            trackHeight = (4f * dip).toInt()
            thumbHeight = (20f * dip).toInt()
            thumbWidth = (20f * dip).toInt()
            thumbTrackGapSize = (0f * dip).toInt()
            trackStopIndicatorSize = (0f * dip).toInt()
        }
        invalidate()
    }

    override fun getBean(): ViewBean? = viewBean

    override fun setBean(viewBean: ViewBean) {
        this.viewBean = viewBean
    }

    override fun getFixed(): Boolean = hasFixed

    override fun setFixed(z: Boolean) {
        hasFixed = z
    }

    fun getSelection(): Boolean = hasSelection

    override fun setSelection(z: Boolean) {
        hasSelection = z
        invalidate()
    }

    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
        super.setPadding(
            (left * dip).toInt(),
            (top * dip).toInt(),
            (right * dip).toInt(),
            (bottom * dip).toInt()
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (hasSelection) {
            rect.set(0, 0, measuredWidth, measuredHeight)
            canvas.drawRect(rect, paint)
        }
        super.onDraw(canvas)
    }
}
