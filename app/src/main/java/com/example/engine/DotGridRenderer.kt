package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import com.example.math.MathUtils

/**
 * Tonal Circle Matrix / Dot Grid Wallpaper Engine (Reference Image 1000053775)
 *
 * Renders:
 * - A minimalist 4x7 grid (4 columns, 7 rows = 28 dots) centered on the screen with balanced margins.
 * - Monotonic vertical lightness ramp: each horizontal row transitions smoothly from light sage/cream
 *   at the top row down to deep forest green at the bottom row.
 * - Subtle ambient elevation drop shadows for tactile depth.
 */
object DotGridRenderer : WallpaperRenderer {

    override fun render(bitmap: Bitmap, params: WallpaperParams) {
        val width = bitmap.width.toFloat()
        val height = bitmap.height.toFloat()
        val canvas = Canvas(bitmap)

        val palette = params.palette

        // 1. Clean backdrop from palette
        val bgTop = palette.getColorAt(0.96f).toArgb()
        val bgBottom = palette.getColorAt(0.90f).toArgb()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height,
                bgTop, bgBottom,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // 2. Grid Geometry: scales cleanly with complexity (default 1.0 -> 4x7)
        val cols = (2 + (params.complexity * 2f).toInt()).coerceIn(3, 6)
        val rows = (4 + (params.complexity * 3f).toInt()).coerceIn(5, 10)

        val baseDim = minOf(width, height)
        val baseDotRadius = (baseDim * (0.32f / cols) * params.scale).coerceIn(baseDim * 0.03f, baseDim * 0.12f)

        // Balanced margins: center the matrix
        val gridWidth = width * 0.74f
        val gridHeight = height * 0.70f

        val spacingX = gridWidth / (cols - 1).coerceAtLeast(1)
        val spacingY = gridHeight / (rows - 1).coerceAtLeast(1)

        val startX = (width - gridWidth) / 2f
        val startY = (height - gridHeight) / 2f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = AndroidColor.TRANSPARENT
            setShadowLayer(14f, 0f, 6f, AndroidColor.argb(40, 10, 20, 15))
        }
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = if (params.isWireframe) Paint.Style.STROKE else Paint.Style.FILL
            strokeWidth = params.lineWidth * (baseDim / 500f)
        }
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.0f
            color = AndroidColor.argb(35, 255, 255, 255)
        }

        canvas.save()
        if (params.rotationDegrees != 0f) {
            canvas.rotate(params.rotationDegrees, width / 2f, height / 2f)
        }

        // 3. Render circular dots row by row
        for (row in 0 until rows) {
            val progressY = row.toFloat() / (rows - 1).coerceAtLeast(1)

            val colorT = (0.85f - progressY * 0.75f * params.colorCycleFreq).coerceIn(0.06f, 0.94f)
            val dotColor = palette.getColorAt(colorT).toArgb()
            dotPaint.color = dotColor

            for (col in 0 until cols) {
                val cx = startX + col * spacingX
                val cy = startY + row * spacingY
                // Subtle harmonic size modulation when distortion > 0
                val waveMod = 1f + (params.distortion * 0.25f * kotlin.math.sin((row * 0.65f + col * 0.9f + params.seed % 100f).toDouble()).toFloat())
                val dotRadius = (baseDotRadius * waveMod).coerceAtLeast(4f)

                if (!params.isWireframe) {
                    canvas.drawCircle(cx, cy, dotRadius, shadowPaint)
                }

                canvas.drawCircle(cx, cy, dotRadius, dotPaint)

                if (!params.isWireframe) {
                    canvas.drawCircle(cx, cy, dotRadius, rimPaint)
                }
            }
        }
        canvas.restore()
    }
}
