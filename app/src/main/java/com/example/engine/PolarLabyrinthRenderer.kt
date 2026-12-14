package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import com.example.math.MathUtils
import kotlin.math.cos
import kotlin.math.sin

/**
 * Polar Concentric Labyrinth & Segmented Arc Renderer.
 *
 * Implements concentric circular labyrinth tracks, segmented geometric arcs,
 * rhythmic maze gaps, and tactile elevation shadows.
 */
object PolarLabyrinthRenderer : WallpaperRenderer {

    override fun render(bitmap: Bitmap, params: WallpaperParams) {
        val width = bitmap.width.toFloat()
        val height = bitmap.height.toFloat()
        val canvas = Canvas(bitmap)
        val rng = MathUtils.FastRandom(params.seed)

        val palette = params.palette
        val bgArgb = palette.colors.firstOrNull()?.toArgb() ?: 0xFF141218.toInt()
        val bgSecond = palette.colors.getOrNull(1)?.toArgb() ?: bgArgb

        // Background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height,
                bgArgb, bgSecond,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // Center origin based on subTypeIndex
        val (originX, originY) = when (params.subTypeIndex % 5) {
            0 -> Pair(width * 0.85f, height * 0.25f) // Top-Right Corner
            1 -> Pair(width * 0.15f, height * 0.80f) // Bottom-Left Corner
            2 -> Pair(width * 0.50f, height * 0.45f) // Center Vortex
            3 -> Pair(width * 0.90f, height * 0.70f) // Bottom-Right Nexus
            else -> Pair(width * 0.30f, height * 0.20f) // Top-Left Orbit
        }

        val colors = palette.colors.map { it.toArgb() }
        val ringCount = (6 + (params.complexity * 5).toInt()).coerceIn(4, 14)
        val maxRadius = maxOf(width, height) * 1.1f * params.scale
        val ringThickness = (maxRadius / (ringCount * 2.2f)).coerceIn(12f, 75f)
        val ringGap = ringThickness * 0.45f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.TRANSPARENT
            setShadowLayer(24f, 0f, 10f, AndroidColor.argb(72, 0, 0, 0))
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            if (params.isWireframe) {
                style = Paint.Style.STROKE
                strokeWidth = (params.lineWidth * (width / 500f)).coerceAtLeast(2f)
                strokeCap = Paint.Cap.ROUND
            } else {
                style = Paint.Style.FILL
            }
        }
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            color = AndroidColor.argb(38, 255, 255, 255)
        }
        val reusablePath = Path()
        val outerRect = RectF()
        val innerRect = RectF()

        var currentRadius = ringThickness * 1.2f

        for (i in 0 until ringCount) {
            val color = colors[(i + 1) % colors.size]
            val ringOuterR = currentRadius + ringThickness
            val ringInnerR = currentRadius

            // Generate 2-4 segmented arcs per ring
            val segmentCount = (2 + (rng.nextFloat() * 3).toInt()).coerceIn(1, 4)
            val angleStep = 360f / segmentCount
            val gapAngle = 18f + (rng.nextFloat() * 24f * params.distortion)

            for (s in 0 until segmentCount) {
                val startAngle = s * angleStep + (i * 22f) + (rng.nextFloat() * 10f) + params.rotationDegrees
                val sweepAngle = (angleStep - gapAngle).coerceAtLeast(15f)

                outerRect.set(originX - ringOuterR, originY - ringOuterR, originX + ringOuterR, originY + ringOuterR)
                innerRect.set(originX - ringInnerR, originY - ringInnerR, originX + ringInnerR, originY + ringInnerR)
                reusablePath.reset()
                reusablePath.arcTo(outerRect, startAngle, sweepAngle)
                reusablePath.arcTo(innerRect, startAngle + sweepAngle, -sweepAngle)
                reusablePath.close()

                if (!params.isWireframe) {
                    canvas.drawPath(reusablePath, shadowPaint)
                }

                fillPaint.color = color
                canvas.drawPath(reusablePath, fillPaint)

                if (!params.isWireframe) {
                    canvas.drawPath(reusablePath, rimPaint)
                }
            }

            currentRadius += ringThickness + ringGap
        }
    }
}
