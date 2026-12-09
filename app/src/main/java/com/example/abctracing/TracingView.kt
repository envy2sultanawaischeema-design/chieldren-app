package com.example.abctracing

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.OvershootInterpolator
import kotlin.math.min

class TracingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var letter = "A"
    private val glyphPath = Path()
    private val userPath = Path()
    private val bounds = RectF()

    // Light gray dashed outline, like the hand-drawn "A" in the sketch
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = 0xFF9E9E9E.toInt()
        pathEffect = DashPathEffect(floatArrayOf(18f, 12f), 0f)
    }

    // Thick brush the user fills the letter with
    private val brushPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 70f
        color = 0xFFFF7043.toInt()
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    fun setLetter(newLetter: String) {
        letter = newLetter
        userPath.reset()
        buildGlyph()
        invalidate()
    }

    fun clearDrawing() {
        userPath.reset()
        invalidate()
    }

    // Small bounce + wiggle animation
    fun animateLetter() {
        val scale = ObjectAnimator.ofPropertyValuesHolder(
            this,
            android.animation.PropertyValuesHolder.ofFloat(SCALE_X, 1f, 1.15f, 1f),
            android.animation.PropertyValuesHolder.ofFloat(SCALE_Y, 1f, 1.15f, 1f)
        ).apply {
            duration = 600
            interpolator = OvershootInterpolator()
        }
        val wiggle = ObjectAnimator.ofFloat(this, ROTATION, 0f, -5f, 5f, -3f, 3f, 0f).apply {
            duration = 600
        }
        AnimatorSet().apply {
            playTogether(scale, wiggle)
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        buildGlyph()
    }

    private fun buildGlyph() {
        if (width == 0 || height == 0) return
        textPaint.textSize = min(width, height) * 0.9f
        glyphPath.reset()
        textPaint.getTextPath(letter, 0, letter.length, 0f, 0f, glyphPath)
        glyphPath.computeBounds(bounds, true)
        glyphPath.offset(
            width / 2f - bounds.centerX(),
            height / 2f - bounds.centerY()
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // User strokes are clipped to the letter so they fill only inside it
        canvas.save()
        canvas.clipPath(glyphPath)
        canvas.drawPath(userPath, brushPaint)
        canvas.restore()

        canvas.drawPath(glyphPath, outlinePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                parent.requestDisallowInterceptTouchEvent(true)
                userPath.moveTo(x, y)
                userPath.lineTo(x + 0.1f, y + 0.1f) // makes a dot on a simple tap
            }
            MotionEvent.ACTION_MOVE -> userPath.lineTo(x, y)
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> performClick()
        }
        invalidate()
        return true
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }
}
