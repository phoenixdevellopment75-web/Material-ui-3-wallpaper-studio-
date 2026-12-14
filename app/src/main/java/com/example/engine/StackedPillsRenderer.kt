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

/**
 * Stacked Horizon Pills Wallpaper Engine (Reference Image 1000053776)
 *
 * Renders:
 * - A centered, vertical stack of 8 to 10 horizontal stadium pills with smooth rounded end caps.
 * - Monotonic tonal gradient ramp stepping cleanly down the screen over a warm cream/sand canvas.
 * - Subtle 4dp ambient elevation shadows cast between overlapping horizontal pill rungs.
 */
object StackedPillsRenderer : WallpaperRenderer {

    override fun render(bitmap: Bitmap, params: WallpaperParams) {
        val width = bitmap.width.toFloat()
        val height = bitmap.height.toFloat()
        val canvas = Canvas(bitmap)

        val palette = params.palette
        val rng = MathUtils.FastRandom(params.seed)

        // 1. Warm cream / neutral backdrop from palette
        val bgTop = palette.getColorAt(0.96f).toArgb()
        val bgBottom = palette.getColorAt(0.88f).toArgb()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height,
                bgTop, bgBottom,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // 2. Determine number of pills: 6 to 11 rungs scaled by complexity
        val pillCount = (6 + (params.complexity * 2.5f).toInt()).coerceIn(6, 11)

        // Sizing & Spacing from user-configurable tune parameters
        val basePillWidth = width * params.pillWidth.coerceIn(0.4f, 1.0f) * params.scale.coerceIn(0.6f, 1.4f)
        val pillHeight = height * params.pillHeight.coerceIn(0.02f, 0.15f)
        val verticalSpacing = height * params.pillSpacing.coerceIn(0.0f, 0.08f)
        val stepY = pillHeight + verticalSpacing

        val totalStackHeight = pillHeight + (pillCount - 1) * stepY
        val startY = (height - totalStackHeight) / 2f
        val centerX = width / 2f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = AndroidColor.TRANSPARENT
            setShadowLayer(16f, 0f, 8f, AndroidColor.argb(55, 10, 10, 20))
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = params.lineWidth * (width / 500f)
        }
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            color = AndroidColor.argb(50, 255, 255, 255)
        }
        val pillRect = RectF()
        val pillPath = Path()

        canvas.save()
        if (params.rotationDegrees != 0f) {
            canvas.rotate(params.rotationDegrees, width / 2f, height / 2f)
        }

        // 3. Render pills from top to bottom (subTypeIndex varies rhythm)
        for (i in 0 until pillCount) {
            val progress = i.toFloat() / (pillCount - 1).coerceAtLeast(1)
            val colorT = (0.15f + progress * 0.75f * params.colorCycleFreq).coerceIn(0.05f, 0.95f)
            val pillColor = palette.getColorAt(colorT).toArgb()
            val pillColorEnd = palette.getColorAt((colorT + 0.08f).coerceAtMost(0.98f)).toArgb()

            val widthFactor = when (params.subTypeIndex % 5) {
                1 -> 1.0f - (kotlin.math.abs(progress - 0.5f) * 0.45f) // Diamond / Lens taper
                2 -> if (i % 2 == 0) 1.0f else 0.78f // Editorial alternating rhythm
                3 -> 0.55f + progress * 0.45f // Pyramid cascade
                else -> 1.0f
            }
            val xShift = when (params.subTypeIndex % 5) {
                2 -> (if (i % 2 == 0) -1f else 1f) * width * 0.04f
                4 -> kotlin.math.sin(progress * Math.PI * 2.0 + rng.nextFloat() * 0.1).toFloat() * width * 0.05f * params.distortion
                else -> 0f
            }

            val curWidth = basePillWidth * widthFactor
            val maxCap = minOf(curWidth / 2f, pillHeight / 2f)
            val cornerRadius = maxCap * params.pillCurvature.coerceIn(0.1f, 1.0f)

            val currentY = startY + i * stepY
            val left = centerX + xShift - curWidth / 2f
            val top = currentY
            val right = centerX + xShift + curWidth / 2f
            val bottom = currentY + pillHeight

            pillRect.set(left, top, right, bottom)
            pillPath.reset()
            pillPath.addRoundRect(pillRect, cornerRadius, cornerRadius, Path.Direction.CW)

            if (!params.isWireframe) {
                canvas.drawPath(pillPath, shadowPaint)
                fillPaint.style = Paint.Style.FILL
                fillPaint.shader = LinearGradient(
                    left, top, right, bottom,
                    pillColor, pillColorEnd,
                    Shader.TileMode.CLAMP
                )
                canvas.drawPath(pillPath, fillPaint)
                canvas.drawPath(pillPath, rimPaint)
            } else {
                fillPaint.shader = null
                fillPaint.style = Paint.Style.STROKE
                fillPaint.color = pillColor
                canvas.drawPath(pillPath, fillPaint)
            }
        }
        canvas.restore()
    }
}
