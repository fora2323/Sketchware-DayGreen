package org.sketchware.daygreen.editor.view.item

import a.a.a.wB
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.MotionEvent
import android.widget.LinearLayout
import com.besome.sketch.beans.ViewBean
import com.besome.sketch.editor.view.ItemView
import com.google.android.material.bottomsheet.BottomSheetDragHandleView

class ItemBottomSheetDragHandleView(context: Context) : LinearLayout(context), ItemView {
    private var viewBean: ViewBean? = null
    private var isSelected = false
    private var isFixed = false
    private val dip = wB.a(context, 1.0f)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x9599d5d0.toInt()
    }
    val dragHandleView = BottomSheetDragHandleView(context)

    init {
        isFocusable = false
        isFocusableInTouchMode = false
        setDrawingCacheEnabled(true)
        dragHandleView.layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        )
        dragHandleView.setPadding(0, 0, 0, 0)
        addView(dragHandleView)
        gravity = Gravity.CENTER
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean = false

    override fun onTouchEvent(event: MotionEvent): Boolean = false

    fun applyTint(color: Int?) {
        if (color != null) {
            dragHandleView.imageTintList = ColorStateList.valueOf(color)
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
