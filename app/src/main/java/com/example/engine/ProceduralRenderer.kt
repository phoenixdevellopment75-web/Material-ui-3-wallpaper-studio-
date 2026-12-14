package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Master dispatcher for the curated procedural Material 3 wallpaper generators.
 */
object ProceduralRenderer {

    /**
     * Renders wallpaper onto a newly allocated Bitmap offscreen in background coroutine.
     */
    suspend fun renderToBitmap(
        width: Int,
        height: Int,
        params: WallpaperParams
    ): Bitmap = withContext(Dispatchers.Default) {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        renderIntoBitmap(bitmap, params)
        bitmap
    }

    /**
     * Renders wallpaper directly into an existing Bitmap.
     */
    fun renderIntoBitmap(
        bitmap: Bitmap,
        params: WallpaperParams
    ) {
        when (params.patternType) {
            WallpaperPatternType.MOUNTAINS -> MountainRenderer.render(bitmap, params)
            WallpaperPatternType.WAVES -> HarmonicWaveRenderer.render(bitmap, params)
            WallpaperPatternType.SILK_MESH -> ExpressiveNewEngines.SilkMeshRenderer.render(bitmap, params)
            WallpaperPatternType.EXPRESSIVE_BLOOMS -> ExpressiveNewEngines.ExpressiveBloomsRenderer.render(bitmap, params)
            WallpaperPatternType.TONAL_MOSAIC -> ExpressiveNewEngines.TonalMosaicRenderer.render(bitmap, params)
            WallpaperPatternType.STACKED_PILLS -> StackedPillsRenderer.render(bitmap, params)
            WallpaperPatternType.DOT_GRID -> DotGridRenderer.render(bitmap, params)
            WallpaperPatternType.CONTOURS -> TopographicRenderer.render(bitmap, params)
            WallpaperPatternType.BAUHAUS_SEMICIRCLE -> BauhausSemicircleRenderer.render(bitmap, params)
            WallpaperPatternType.MODULAR_BAUHAUS -> ModularBauhausRenderer.render(bitmap, params)
            WallpaperPatternType.FLUTED_ARCHES -> FlutedArchesRenderer.render(bitmap, params)
            WallpaperPatternType.POLAR_LABYRINTH -> PolarLabyrinthRenderer.render(bitmap, params)
            WallpaperPatternType.LAVA_BLOB -> LavaBlobRenderer.render(bitmap, params)
            WallpaperPatternType.STUDIO -> ProceduralM3Assembler.renderCustomShapes(bitmap, params)
            WallpaperPatternType.GRIDS -> GridsRenderer.render(bitmap, params)
            WallpaperPatternType.SLICES -> SlicesRenderer.render(bitmap, params)
            WallpaperPatternType.CROSS_CURVES -> CrossCurvesRenderer.render(bitmap, params)
            WallpaperPatternType.PAPER_RIDGES -> PaperRidgesRenderer.render(bitmap, params)
        }

        // Apply optional contrast / brightness color grading when adjusted
        if (kotlin.math.abs(params.contrast - 1.0f) > 0.01f || kotlin.math.abs(params.brightness) > 0.01f) {
            applyToneAdjustment(bitmap, params.contrast, params.brightness)
        }

        // Apply hardware/pixel procedural film grain overlay
        if (params.filmGrain > 0.005f) {
            FilmGrainEngine.applyFilmGrainToBitmap(bitmap, params.filmGrain, params.seed)
        }
    }

    private fun applyToneAdjustment(bitmap: Bitmap, contrast: Float, brightness: Float) {
        val c = contrast.coerceIn(0.5f, 2.0f)
        val b = brightness.coerceIn(-0.5f, 0.5f) * 255f
        val translate = (1f - c) * 127.5f + b
        val cm = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, translate,
                0f, c, 0f, 0f, translate,
                0f, 0f, c, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val copy = bitmap.copy(Bitmap.Config.ARGB_8888, false)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }
        canvas.drawBitmap(copy, 0f, 0f, paint)
        copy.recycle()
    }
}
