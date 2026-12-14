package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import com.example.math.MathUtils
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Material 3 Expressive & Pinterest-inspired Procedural Wallpaper Engines (v2.7.0):
 * 1. ExpressiveBloomsRenderer: Editorial poster compositions of M3 Expressive tokens
 *    (Clovers, Cookies, Sunny badges, Puffy Diamonds, Arches) with golden-ratio balance.
 * 2. SilkMeshRenderer: Velvety multi-lobe radial & harmonic gradient silk folds with zero banding.
 * 3. TonalMosaicRenderer: Tactile M3 shape-token mosaic grid with diagonal tonal sweep.
 */
object ExpressiveNewEngines {

    /**
     * 1. Expressive M3 Blooms Poster Engine.
     */
    object ExpressiveBloomsRenderer : WallpaperRenderer {

        override fun render(bitmap: Bitmap, params: WallpaperParams) {
            val width = bitmap.width.toFloat()
            val height = bitmap.height.toFloat()
            val canvas = Canvas(bitmap)
            val baseDim = min(width, height)

            val colors = params.palette.colors.map { it.toArgb() }
            val bgTop = params.palette.getColorAt(0.95f).toArgb()
            val bgBottom = params.palette.getColorAt(0.84f).toArgb()

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, width * 0.25f, height, bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width, height, bgPaint)

            val rng = MathUtils.FastRandom(params.seed)
            val tokens = when (params.subTypeIndex % 5) {
                0 -> listOf(
                    CustomShapeType.CLOVER_4,
                    CustomShapeType.COOKIE_12,
                    CustomShapeType.SUNNY_BADGE,
                    CustomShapeType.PUFFY_DIAMOND,
                    CustomShapeType.M3_ARCH,
                    CustomShapeType.FLOWER
                )
                1 -> listOf(CustomShapeType.CLOVER_4, CustomShapeType.CLOVER_8, CustomShapeType.PEBBLE)
                2 -> listOf(CustomShapeType.VERY_SUNNY, CustomShapeType.SUNNY_BADGE, CustomShapeType.CIRCLE)
                3 -> listOf(CustomShapeType.GEM, CustomShapeType.M3_ARCH, CustomShapeType.DIAMOND, CustomShapeType.SLANTED_SQUIRCLE)
                else -> listOf(CustomShapeType.FLOWER, CustomShapeType.COOKIE_6, CustomShapeType.BUN, CustomShapeType.HEART)
            }

            val count = (5 + (params.complexity * 3f).toInt()).coerceIn(4, 12)
            val reusablePath = Path()
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = AndroidColor.TRANSPARENT
            }
            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (baseDim * 0.0028f).coerceAtLeast(1.2f)
                color = AndroidColor.argb(55, 255, 255, 255)
            }

            // Golden-ratio spiral / editorial poster anchors
            val goldenAngle = 2.3999632f // ~137.5 deg
            val baseAngleOffset = rng.nextFloat() * 2f * PI.toFloat()

            canvas.save()
            if (params.rotationDegrees != 0f) {
                canvas.rotate(params.rotationDegrees, width / 2f, height / 2f)
            }

            for (i in 0 until count) {
                val t = i.toFloat() / (count - 1).coerceAtLeast(1)
                val angle = baseAngleOffset + i * goldenAngle
                val radialSpread = (0.12f + 0.34f * kotlin.math.sqrt(t)) * (0.85f + params.distortion * 0.35f)
                val cx = width * 0.5f + cos(angle) * width * radialSpread
                val cy = height * 0.5f + sin(angle) * height * radialSpread * 0.92f

                val shapeType = tokens[(i + rng.nextInt(tokens.size)) % tokens.size]
                val sizeFrac = (0.44f - t * 0.22f) * params.scale.coerceIn(0.6f, 1.6f)
                val w = baseDim * sizeFrac
                val h = if (shapeType.isProportional1to1) w else w * (0.78f + rng.nextFloat() * 0.38f)

                val colorT = (0.12f + ((i * params.colorCycleFreq) / count.toFloat()) * 0.72f) % 1.0f
                val fillCol = params.palette.getColorAt(colorT.coerceIn(0.05f, 0.90f)).toArgb()
                val gradEndCol = params.palette.getColorAt((colorT + 0.14f).coerceIn(0.08f, 0.96f)).toArgb()
                val rot = (rng.nextInt(8) * 15f) + (params.distortion * 20f * (i % 3 - 1))

                Material3ShapeLibrary.transformPath(
                    token = shapeType.m3Token,
                    cx = cx,
                    cy = cy,
                    w = w,
                    h = h,
                    dstPath = reusablePath
                )

                canvas.save()
                canvas.rotate(rot, cx, cy)

                if (!params.isWireframe) {
                    shadowPaint.setShadowLayer(
                        (baseDim * 0.032f).coerceIn(8f, 36f),
                        0f,
                        (baseDim * 0.014f).coerceIn(4f, 18f),
                        AndroidColor.argb(48, 12, 14, 18)
                    )
                    canvas.drawPath(reusablePath, shadowPaint)

                    fillPaint.style = Paint.Style.FILL
                    fillPaint.shader = LinearGradient(
                        cx - w / 2f, cy - h / 2f,
                        cx + w / 2f, cy + h / 2f,
                        fillCol, gradEndCol,
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawPath(reusablePath, fillPaint)
                    canvas.drawPath(reusablePath, rimPaint)
                } else {
                    fillPaint.shader = null
                    fillPaint.style = Paint.Style.STROKE
                    fillPaint.strokeWidth = (params.lineWidth * (baseDim / 420f)).coerceAtLeast(2f)
                    fillPaint.color = fillCol
                    canvas.drawPath(reusablePath, fillPaint)
                }

                canvas.restore()
            }

            canvas.restore()
        }
    }

    /**
     * 2. Silk Mesh Aurora Engine.
     * Smooth, layered radial & folded silk gradients inspired by Material You / Pixel editorial backdrops.
     */
    object SilkMeshRenderer : WallpaperRenderer {

        override fun render(bitmap: Bitmap, params: WallpaperParams) {
            val width = bitmap.width.toFloat()
            val height = bitmap.height.toFloat()
            val canvas = Canvas(bitmap)
            val baseDim = min(width, height)

            val rng = MathUtils.FastRandom(params.seed)
            val bgStart = params.palette.getColorAt(0.06f).toArgb()
            val bgEnd = params.palette.getColorAt(0.24f).toArgb()

            val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, width, height, bgStart, bgEnd, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width, height, basePaint)

            val lobeCount = (4 + (params.complexity * 2.5f).toInt()).coerceIn(4, 9)
            val lobePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
            }

            // Soft layered silk gradient blooms
            for (i in 0 until lobeCount) {
                val t = (i + 1).toFloat() / (lobeCount + 1)
                val cx = width * (0.15f + rng.nextFloat() * 0.70f)
                val cy = height * (0.12f + rng.nextFloat() * 0.76f)
                val radius = baseDim * (0.55f + rng.nextFloat() * 0.55f) * params.scale.coerceIn(0.6f, 1.5f)

                val col = params.palette.getCyclicColorAt(t, params.colorCycleFreq).toArgb()
                val alphaCenter = if (params.isWireframe) 65 else 185
                val cCenter = AndroidColor.argb(
                    alphaCenter,
                    AndroidColor.red(col),
                    AndroidColor.green(col),
                    AndroidColor.blue(col)
                )
                val cEdge = AndroidColor.argb(
                    0,
                    AndroidColor.red(col),
                    AndroidColor.green(col),
                    AndroidColor.blue(col)
                )

                lobePaint.shader = RadialGradient(
                    cx, cy, radius.coerceAtLeast(10f),
                    intArrayOf(cCenter, cEdge),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, radius, lobePaint)
            }

            // Diagonal folded silk light ribbons for crisp visual structure
            val foldCount = when (params.subTypeIndex % 5) {
                1 -> 6
                2 -> 3
                else -> 4
            }
            val foldPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val foldPath = Path()
            val rotRad = (params.rotationDegrees * PI / 180.0).toFloat()
            val warpAmp = height * (0.06f + params.distortion * 0.08f)

            canvas.save()
            if (params.rotationDegrees != 0f) {
                canvas.rotate(params.rotationDegrees, width / 2f, height / 2f)
            }

            for (f in 0 until foldCount) {
                val frac = (f + 0.5f) / foldCount
                val yBase = height * (0.18f + frac * 0.68f)
                val phase = rng.nextFloat() * 2f * PI.toFloat() + rotRad
                val c1 = params.palette.getColorAt((0.35f + frac * 0.55f).coerceIn(0f, 1f)).toArgb()
                val c2 = AndroidColor.argb(
                    0,
                    AndroidColor.red(c1),
                    AndroidColor.green(c1),
                    AndroidColor.blue(c1)
                )
                val cFill = AndroidColor.argb(
                    if (params.isWireframe) 0 else 110,
                    AndroidColor.red(c1),
                    AndroidColor.green(c1),
                    AndroidColor.blue(c1)
                )

                foldPath.reset()
                foldPath.moveTo(-width * 0.1f, yBase + sin(phase) * warpAmp)
                foldPath.cubicTo(
                    width * 0.30f, yBase - warpAmp,
                    width * 0.70f, yBase + warpAmp,
                    width * 1.1f, yBase - cos(phase) * warpAmp
                )

                if (!params.isWireframe) {
                    foldPath.lineTo(width * 1.1f, height * 1.1f)
                    foldPath.lineTo(-width * 0.1f, height * 1.1f)
                    foldPath.close()

                    foldPaint.style = Paint.Style.FILL
                    foldPaint.shader = LinearGradient(
                        0f, yBase - warpAmp,
                        0f, (yBase + height * 0.32f).coerceAtMost(height),
                        cFill, c2,
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawPath(foldPath, foldPaint)
                } else {
                    foldPaint.shader = null
                    foldPaint.style = Paint.Style.STROKE
                    foldPaint.strokeWidth = (params.lineWidth * (baseDim / 450f)).coerceAtLeast(2f)
                    foldPaint.color = c1
                    canvas.drawPath(foldPath, foldPaint)
                }

                // Silk edge highlight
                val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = (baseDim * 0.0025f).coerceAtLeast(1.2f)
                    color = AndroidColor.argb(42, 255, 255, 255)
                }
                val crestPath = Path().apply {
                    moveTo(-width * 0.1f, yBase + sin(phase) * warpAmp)
                    cubicTo(
                        width * 0.30f, yBase - warpAmp,
                        width * 0.70f, yBase + warpAmp,
                        width * 1.1f, yBase - cos(phase) * warpAmp
                    )
                }
                canvas.drawPath(crestPath, edgePaint)
            }

            canvas.restore()
        }
    }

    /**
     * 3. Tonal M3 Mosaic Engine.
     * Playful grid of M3 Expressive tokens (Squircle, Pill, Circle, Clover, Sunny) with diagonal tonal sweep.
     */
    object TonalMosaicRenderer : WallpaperRenderer {

        override fun render(bitmap: Bitmap, params: WallpaperParams) {
            val width = bitmap.width.toFloat()
            val height = bitmap.height.toFloat()
            val canvas = Canvas(bitmap)
            val baseDim = min(width, height)

            val bgTop = params.palette.getColorAt(0.96f).toArgb()
            val bgBottom = params.palette.getColorAt(0.88f).toArgb()
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, height, bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width, height, bgPaint)

            val cols = (3 + (params.complexity * 2f).toInt()).coerceIn(3, 6)
            val cellSize = (width * 0.86f) / cols
            val rows = ((height * 0.86f) / cellSize).toInt().coerceIn(4, 12)
            val gridW = cols * cellSize
            val gridH = rows * cellSize
            val startX = (width - gridW) / 2f
            val startY = (height - gridH) / 2f

            val rng = MathUtils.FastRandom(params.seed)
            val tokenPool = when (params.subTypeIndex % 5) {
                0 -> listOf(M3ShapeToken.SQUARE, M3ShapeToken.CIRCLE, M3ShapeToken.CLOVER_4, M3ShapeToken.COOKIE_6)
                1 -> listOf(M3ShapeToken.SQUARE, M3ShapeToken.CIRCLE)
                2 -> listOf(M3ShapeToken.CLOVER_4, M3ShapeToken.CLOVER_8, M3ShapeToken.FLOWER)
                3 -> listOf(M3ShapeToken.PILL, M3ShapeToken.OVAL, M3ShapeToken.BUN)
                else -> listOf(M3ShapeToken.COOKIE_12, M3ShapeToken.SUNNY, M3ShapeToken.PUFFY_DIAMOND, M3ShapeToken.GEM)
            }

            val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = if (params.isWireframe) Paint.Style.STROKE else Paint.Style.FILL
                strokeWidth = (params.lineWidth * (baseDim / 480f)).coerceAtLeast(2f)
            }
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = AndroidColor.TRANSPARENT
            }
            val reusablePath = Path()
            val inset = cellSize * (0.14f + (1f - params.scale.coerceIn(0.5f, 1.5f)) * 0.08f).coerceIn(0.06f, 0.28f)
            val tokenDim = (cellSize - inset * 2f).coerceAtLeast(8f)

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val cx = startX + (c + 0.5f) * cellSize
                    val cy = startY + (r + 0.5f) * cellSize
                    val diagProgress = ((r.toFloat() / (rows - 1).coerceAtLeast(1)) * 0.65f +
                        (c.toFloat() / (cols - 1).coerceAtLeast(1)) * 0.35f)

                    val colorT = (0.12f + diagProgress * 0.72f * params.colorCycleFreq) % 1.0f
                    val fillColor = params.palette.getColorAt(colorT.coerceIn(0.05f, 0.90f)).toArgb()
                    shapePaint.color = fillColor

                    val token = tokenPool[rng.nextInt(tokenPool.size)]
                    val rot = (rng.nextInt(4) * 45f * params.distortion) + params.rotationDegrees
                    val tokenW = tokenDim
                    val tokenH = if (token.isProportional1to1) tokenDim else tokenDim * 0.72f

                    Material3ShapeLibrary.transformPath(
                        token = token,
                        cx = cx,
                        cy = cy,
                        w = tokenW,
                        h = tokenH,
                        dstPath = reusablePath
                    )

                    canvas.save()
                    if (rot != 0f) {
                        canvas.rotate(rot, cx, cy)
                    }

                    if (!params.isWireframe) {
                        shadowPaint.setShadowLayer(
                            (cellSize * 0.08f).coerceIn(3f, 14f),
                            0f,
                            (cellSize * 0.04f).coerceIn(2f, 8f),
                            AndroidColor.argb(36, 0, 0, 0)
                        )
                        canvas.drawPath(reusablePath, shadowPaint)
                    }
                    canvas.drawPath(reusablePath, shapePaint)
                    canvas.restore()
                }
            }
        }
    }
}
