package org.sketchware.daygreen.editor.view.item

import a.a.a.wB
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.MotionEvent
import android.widget.ImageView
import android.widget.LinearLayout
import com.besome.sketch.beans.ViewBean
import com.besome.sketch.editor.view.ItemView
import com.google.android.material.loadingindicator.LoadingIndicator
import extensions.anbui.daydream.configs.Configs
import extensions.anbui.daydream.project.GetProjectInfo
import pro.sketchware.R

class ItemLoadingIndicator(context: Context) : LinearLayout(context), ItemView {

    private var viewBean: ViewBean? = null
    private var isSelected = false
    private var isFixed = false
    private val dip = wB.a(context, 1.0f)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x9599d5d0.toInt()
    }
    var loadingIndicator: LoadingIndicator? = null
        private set
    private var fallbackImageView: ImageView? = null

    init {
        isFocusable = false
        isFocusableInTouchMode = false
        setDrawingCacheEnabled(true)
        gravity = Gravity.CENTER
        try {
            val indicator = LoadingIndicator(context).apply {
                layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
                isFocusable = false
                isClickable = false
            }
            loadingIndicator = indicator
            addView(indicator)
        } catch (_: Exception) {
            val imageView = ImageView(context).apply {
                layoutParams = LayoutParams((40f * dip).toInt(), (40f * dip).toInt())
                setImageResource(R.drawable.eraser_size_5_24px)
                scaleType = ImageView.ScaleType.FIT_CENTER
                try {
                    setColorFilter(GetProjectInfo.getAccentHexColor(Configs.currentProjectID))
                } catch (_: Exception) {
                }
            }
            fallbackImageView = imageView
            addView(imageView)
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean = false

    override fun onTouchEvent(event: MotionEvent): Boolean = false

    fun applyIndicatorStyle(
        indicatorColor: Int? = null,
        containerColor: Int? = null,
        indicatorSizePx: Int? = null,
        containerWidthPx: Int? = null,
        containerHeightPx: Int? = null
    ) {
        val indicator = loadingIndicator
        if (indicator != null) {
            if (indicatorColor != null) indicator.setIndicatorColor(indicatorColor)
            if (containerColor != null) indicator.containerColor = containerColor
            if (indicatorSizePx != null && indicatorSizePx > 0) indicator.indicatorSize = indicatorSizePx
            if (containerWidthPx != null && containerWidthPx > 0) indicator.containerWidth = containerWidthPx
            if (containerHeightPx != null && containerHeightPx > 0) indicator.containerHeight = containerHeightPx
        } else if (fallbackImageView != null && indicatorColor != null) {
            fallbackImageView?.setColorFilter(indicatorColor)
        }
        invalidate()
    }

    override fun getBean(): ViewBean? = viewBean

    override fun setBean(viewBean: ViewBean?) {
        this.viewBean = viewBean
    }

    override fun getFixed(): Boolean = isFixed

    override fun setFixed(isFixed: Boolean) {
        this.isFixed = isFixed
    }

    fun getSelection(): Boolean = isSelected

    override fun setSelection(selection: Boolean) {
        isSelected = selection
        invalidate()
    }

    public override fun onDraw(canvas: Canvas) {
        if (isSelected) {
            canvas.drawRect(0f, 0f, measuredWidth.toFloat(), measuredHeight.toFloat(), paint)
        }
        super.onDraw(canvas)
    }

    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
        super.setPadding(
            (left * dip).toInt(),
            (top * dip).toInt(),
            (right * dip).toInt(),
            (bottom * dip).toInt()
        )
    }
}
