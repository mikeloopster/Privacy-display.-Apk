package com.example.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.view.View
import com.example.data.PrivacyFilterMode
import kotlin.math.roundToInt

/**
 * Custom hardware-accelerated overlay View that renders a Samsung Galaxy S26-inspired
 * micro-louver optical privacy shield across the entire display.
 */
class PrivacyOverlayView(context: Context) : View(context) {

    private var strength: Float = 0f
    private var maxDimIntensity: Float = 0.78f
    private var rollDirection: Float = 0f
    private var filterMode: PrivacyFilterMode = PrivacyFilterMode.S26_FLEX_LOUVER

    private val baseVeilPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val directionalPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val louverPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var cachedWidth = 0
    private var cachedHeight = 0
    private var cachedMode: PrivacyFilterMode? = null
    private var louverShader: BitmapShader? = null

    init {
        isClickable = false
        isFocusable = false
        visibility = GONE
    }

    fun updateEffect(
        privacyStrength: Float,
        maxIntensity: Float,
        mode: PrivacyFilterMode,
        rollDeltaDegrees: Float
    ) {
        val clampedStrength = privacyStrength.coerceIn(0f, 1f)
        val clampedIntensity = maxIntensity.coerceIn(0.30f, 0.92f)

        val changed = clampedStrength != strength ||
            clampedIntensity != maxDimIntensity ||
            mode != filterMode ||
            (rollDeltaDegrees - rollDirection).let { kotlin.math.abs(it) > 1.5f }

        strength = clampedStrength
        maxDimIntensity = clampedIntensity
        filterMode = mode
        rollDirection = rollDeltaDegrees

        if (strength <= 0.01f) {
            if (visibility != GONE) {
                visibility = GONE
            }
            return
        }

        if (visibility != VISIBLE) {
            visibility = VISIBLE
        }

        if (cachedMode != filterMode) {
            rebuildLouverShader()
        }
        if (changed) {
            invalidate()
        }
    }

    private fun rebuildLouverShader() {
        cachedMode = filterMode
        val tileSize = when (filterMode) {
            PrivacyFilterMode.S26_FLEX_LOUVER -> 8
            PrivacyFilterMode.FROSTED_POLARIZER -> 12
            PrivacyFilterMode.DEEP_STEALTH -> 6
        }
        val bitmap = Bitmap.createBitmap(tileSize, tileSize, Bitmap.Config.ARGB_8888)
        val tileCanvas = Canvas(bitmap)
        val p = Paint()

        when (filterMode) {
            PrivacyFilterMode.S26_FLEX_LOUVER -> {
                // Fine vertical + sub-pixel micro-louver optical grating
                p.color = Color.argb(170, 5, 12, 24)
                tileCanvas.drawRect(0f, 0f, tileSize * 0.5f, tileSize.toFloat(), p)
                p.color = Color.argb(40, 14, 34, 62)
                tileCanvas.drawRect(tileSize * 0.5f, 0f, tileSize.toFloat(), tileSize.toFloat(), p)
            }
            PrivacyFilterMode.FROSTED_POLARIZER -> {
                // Diagonal crystalline light-blue / deep-slate polarizer weave
                p.color = Color.argb(95, 10, 38, 71)
                p.strokeWidth = 3f
                tileCanvas.drawLine(0f, tileSize.toFloat(), tileSize.toFloat(), 0f, p)
                p.color = Color.argb(45, 56, 189, 248)
                p.strokeWidth = 1.5f
                tileCanvas.drawLine(0f, 0f, tileSize.toFloat(), tileSize.toFloat(), p)
            }
            PrivacyFilterMode.DEEP_STEALTH -> {
                p.color = Color.argb(110, 0, 0, 0)
                tileCanvas.drawRect(0f, 0f, tileSize.toFloat(), tileSize.toFloat(), p)
            }
        }

        louverShader = BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        louverPaint.shader = louverShader
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cachedWidth = w
        cachedHeight = h
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (strength <= 0.01f || width <= 0 || height <= 0) return

        val effectiveAlpha = (strength * maxDimIntensity * 255f).roundToInt().coerceIn(0, 238)

        // 1. Primary polarizing blackout / frost base layer
        baseVeilPaint.color = when (filterMode) {
            PrivacyFilterMode.S26_FLEX_LOUVER -> Color.argb(effectiveAlpha, 6, 11, 20)
            PrivacyFilterMode.FROSTED_POLARIZER -> Color.argb(effectiveAlpha, 12, 34, 64)
            PrivacyFilterMode.DEEP_STEALTH -> Color.argb(effectiveAlpha, 2, 4, 8)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), baseVeilPaint)

        // 2. Micro-louver optical slat grating (breaks up text legibility from off-axis angles)
        if (louverShader == null) {
            rebuildLouverShader()
        }
        louverPaint.alpha = (strength * 215f).roundToInt().coerceIn(0, 220)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), louverPaint)

        // 3. Directional viewing-angle shadow sweep (simulates S26 Flex Magic Pixel falloff)
        val dirAlpha = (strength * 130f).roundToInt().coerceIn(0, 140)
        val gradient = if (rollDirection >= 0f) {
            LinearGradient(
                0f, 0f, width.toFloat(), 0f,
                intArrayOf(
                    Color.argb(dirAlpha, 2, 8, 18),
                    Color.argb((dirAlpha * 0.25f).roundToInt(), 2, 8, 18),
                    Color.argb((dirAlpha * 0.85f).roundToInt(), 2, 8, 18)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        } else {
            LinearGradient(
                width.toFloat(), 0f, 0f, 0f,
                intArrayOf(
                    Color.argb(dirAlpha, 2, 8, 18),
                    Color.argb((dirAlpha * 0.25f).roundToInt(), 2, 8, 18),
                    Color.argb((dirAlpha * 0.85f).roundToInt(), 2, 8, 18)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        directionalPaint.shader = gradient
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), directionalPaint)
    }
}
