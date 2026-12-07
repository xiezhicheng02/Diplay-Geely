package com.shilapi.xcertplay.session.video

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.sin

/**
 * 等待连接页中央的科技感循环动画：
 * 旋转的弧段 + 呼吸核心 + 环绕光点。
 */
class TechConnectingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private var phase = 0f

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.argb(46, 110, 200, 255)
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(220, 130, 215, 255)
    }
    private val coreGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(225, 175, 232, 255) }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(220, 140, 220, 255) }

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 2800
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            phase = it.animatedValue as Float
            invalidate()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        animator.start()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.40f

        // 静态轨道
        trackPaint.strokeWidth = r * 0.055f
        canvas.drawCircle(cx, cy, r, trackPaint)

        // 旋转弧段（两段对称）
        arcPaint.strokeWidth = r * 0.07f
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)
        val start = phase * 360f
        canvas.drawArc(rect, start, 110f, false, arcPaint)
        canvas.drawArc(rect, start + 180f, 110f, false, arcPaint)

        // 呼吸核心
        val pulse = 0.72f + 0.28f * sin(phase * TWO_PI)
        coreGlowPaint.color = Color.argb((48 * pulse).toInt().coerceIn(0, 255), 120, 210, 255)
        canvas.drawCircle(cx, cy, r * 0.42f * (0.9f + 0.15f * pulse), coreGlowPaint)
        corePaint.alpha = (200 + 55 * pulse).toInt().coerceIn(0, 255)
        canvas.drawCircle(cx, cy, r * 0.24f, corePaint)

        // 环绕光点
        for (i in 0 until 3) {
            val a = (phase + i / 3f) * TWO_PI
            val dx = cx + cos(a) * r * 0.78f
            val dy = cy + sin(a) * r * 0.78f
            canvas.drawCircle(dx, dy, r * 0.05f, dotPaint)
        }
    }

    private companion object {
        const val TWO_PI = 6.2831855f
    }
}
