package com.shilapi.xcertplay.session.video

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.sin
import kotlin.random.Random

/**
 * 等待连接页的科技感动态背景：
 * 深蓝黑渐变 + 漂浮的发光粒子 + 中心缓慢呼吸的冷色光晕。
 * 纯 Canvas 绘制，轻量，适合车机。
 */
class TechBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private class Particle(
        val x: Float,      // 基准横向位置 0..1
        val y0: Float,     // 起始纵向 0..1
        val size: Float,   // 半径（相对短边）
        val speed: Float,  // 每周期上移的相对高度
        val drift: Float,  // 横向摆动幅度
        val phase: Float,  // 初始相位 0..1
        val alpha: Float,  // 基础透明度
    )

    private val random = Random(20261201)
    private val particles: List<Particle> = List(46) {
        Particle(
            x = random.nextFloat(),
            y0 = random.nextFloat(),
            size = 0.0035f + random.nextFloat() * 0.009f,
            speed = 0.18f + random.nextFloat() * 0.5f,
            drift = 0.008f + random.nextFloat() * 0.03f,
            phase = random.nextFloat(),
            alpha = 0.2f + random.nextFloat() * 0.55f,
        )
    }

    private var phase = 0f

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 18000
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

        // 深蓝黑渐变底
        bgPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(10, 16, 30), Color.rgb(5, 8, 16), Color.rgb(9, 14, 26)),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // 中心呼吸光晕
        val breathe = 0.5f + 0.5f * sin(phase * TWO_PI)
        val cx = w / 2f
        val cy = h * 0.42f
        val glowR = minOf(w, h) * (0.52f + 0.08f * breathe)
        glowPaint.shader = RadialGradient(
            cx, cy, glowR,
            intArrayOf(
                Color.argb((34 + 26 * breathe).toInt().coerceIn(0, 255), 60, 140, 220),
                Color.argb(0, 60, 140, 220),
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(cx, cy, glowR, glowPaint)

        // 漂浮光点
        val s = minOf(w, h)
        for (p in particles) {
            val y = ((p.y0 - phase * p.speed) % 1f + 1f) % 1f
            val sway = sin((phase + p.phase) * TWO_PI)
            val x = ((p.x + sway * p.drift) % 1f + 1f) % 1f
            val flicker = 0.55f + 0.45f * sin((phase + p.phase) * TWO_PI)
            val a = (p.alpha * flicker * 255f).toInt().coerceIn(0, 255)
            val px = x * w
            val py = y * h
            val r = s * p.size

            dotPaint.color = Color.argb((a * 0.22f).toInt().coerceIn(0, 255), 120, 205, 255)
            canvas.drawCircle(px, py, r * 2.6f, dotPaint)
            dotPaint.color = Color.argb(a, 150, 220, 255)
            canvas.drawCircle(px, py, r, dotPaint)
        }
    }

    private companion object {
        const val TWO_PI = 6.2831855f
    }
}
