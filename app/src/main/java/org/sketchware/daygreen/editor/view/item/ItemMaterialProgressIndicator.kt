package org.sketchware.daygreen.editor.view.item

import a.a.a.wB
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.view.Gravity
import android.view.MotionEvent
import android.widget.LinearLayout
import com.besome.sketch.beans.ViewBean
import com.besome.sketch.editor.view.ItemView
import com.google.android.material.progressindicator.BaseProgressIndicator
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.progressindicator.LinearProgressIndicator

class ItemMaterialProgressIndicator @JvmOverloads constructor(
    context: Context,
    val isCircular: Boolean = false,
    private val isExpressive: Boolean = false
) : LinearLayout(context), ItemView {

    private val dip = wB.a(context, 1.0f)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x9599d5d0.toInt()
    }
    private val rect = Rect()
    private var viewBean: ViewBean? = null
    private var hasSelection = false
    private var hasFixed = false

    val indicator: BaseProgressIndicator<*> = if (isCircular) {
        CircularProgressIndicator(context)
    } else {
        LinearProgressIndicator(context)
    }

    init {
        isFocusable = false
        isFocusableInTouchMode = false
        gravity = Gravity.CENTER
        val lp = if (isCircular) {
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        } else {
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }
        indicator.layoutParams = lp
        indicator.isFocusable = false
        indicator.isClickable = false
        indicator.max = 100
        indicator.progress = 50
        indicator.isIndeterminate = false
        addView(indicator)
        applyThemeStyle(isExpressive)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean = false

    override fun onTouchEvent(event: MotionEvent): Boolean = false

    fun applyThemeStyle(expressive: Boolean) {
        if (expressive) {
            indicator.trackThickness = (6f * dip).toInt()
            indicator.trackCornerRadius = (3f * dip).toInt()
            indicator.indicatorTrackGapSize = (4f * dip).toInt()
            if (indicator is LinearProgressIndicator) {
                indicator.trackStopIndicatorSize = (4f * dip).toInt()
            } else if (indicator is CircularProgressIndicator) {
                indicator.indicatorSize = (48f * dip).toInt()
            }
        } else {
            indicator.trackThickness = (4f * dip).toInt()
            indicator.trackCornerRadius = (2f * dip).toInt()
            indicator.indicatorTrackGapSize = 0
            if (indicator is LinearProgressIndicator) {
                indicator.trackStopIndicatorSize = 0
            } else if (indicator is CircularProgressIndicator) {
                indicator.indicatorSize = (40f * dip).toInt()
            }
        }
        invalidate()
    }

    fun applyProgressState(maxVal: Int, progressVal: Int, indeterminate: Boolean) {
        val safeMax = maxVal.coerceAtLeast(1)
        indicator.isIndeterminate = indeterminate
        indicator.max = safeMax
        if (!indeterminate) {
            indicator.progress = progressVal.coerceIn(0, safeMax)
        }
        invalidate()
    }

    fun applyColorTint(indicatorColor: Int? = null, trackColor: Int? = null) {
        if (indicatorColor != null) indicator.setIndicatorColor(indicatorColor)
        if (trackColor != null) indicator.trackColor = trackColor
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
