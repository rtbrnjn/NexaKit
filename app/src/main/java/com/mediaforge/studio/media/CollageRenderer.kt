package com.mediaforge.studio.media

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.max
import kotlin.math.min

enum class CollageStyle(val label: String) {
    GRID("Grid"),
    SIDE_BY_SIDE("Sejajar"),
    STACKED("Susun"),
    FEATURE("1 Besar"),
    MOSAIC("Mosaik"),
    POLAROID("Polaroid"),
    FILMSTRIP("Film 35mm"),
    DIAGONAL("Diagonal"),
    MAGAZINE("Majalah"),
    SCRAPBOOK("Scrapbook")
}

/** Studio ColorMatrix photo filters applied globally or overridden per cell. */
enum class CollageFilter(val label: String) {
    ORIGINAL("Asli"),
    VIVID("Cerah"),
    WARM_FILM("Film Hangat"),
    COOL_MIST("Sejuk"),
    NOIR_BW("Noir B&W"),
    VINTAGE("Retro"),
    FADE_MATTE("Matte")
}

/** Designer gradient canvas presets (beyond flat solid colors). */
enum class CollageGradientPreset(val label: String, val startArgb: Int, val endArgb: Int) {
    NONE("Warna Polos", 0xFF0B0E13.toInt(), 0xFF0B0E13.toInt()),
    MIDNIGHT_AURORA("Aurora", 0xFF0A1428.toInt(), 0xFF1E1B4B.toInt()),
    SUNSET_SILK("Sunset", 0xFFFFE4E6.toInt(), 0xFFFDE68A.toInt()),
    OCEAN_MIST("Ocean", 0xFFE0F2FE.toInt(), 0xFFCCFBF1.toInt()),
    WARM_SAND("Sand", 0xFFF5EFE6.toInt(), 0xFFE6D5C3.toInt()),
    BLUSH_PEACH("Peach", 0xFFFFF1F2.toInt(), 0xFFFED7AA.toInt()),
    SLATE_NOIR("Obsidian", 0xFF0F172A.toInt(), 0xFF1E293B.toInt())
}

enum class CollageCaptionStyle(val label: String) {
    CLEAN_SANS("Modern"),
    EDITORIAL_SERIF("Majalah"),
    MONO_STAMP("Mesin Tik")
}

enum class CollageRatioCategory(val label: String) {
    SQUARE("Square"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape")
}

enum class CollageAspect(
    val label: String,
    val category: CollageRatioCategory,
    val w: Int,
    val h: Int,
    val description: String
) {
    SQUARE("1:1", CollageRatioCategory.SQUARE, 1, 1, "Standar feed persegi (1:1)"),
    PORTRAIT_4_5("4:5", CollageRatioCategory.PORTRAIT, 4, 5, "Optimal untuk Instagram Feed portrait (4:5)"),
    PORTRAIT_9_16("9:16", CollageRatioCategory.PORTRAIT, 9, 16, "Optimal untuk TikTok, Reels & Shopee Video (9:16)"),
    LANDSCAPE_16_9("16:9", CollageRatioCategory.LANDSCAPE, 16, 9, "Optimal untuk thumbnail YouTube & banner lebar (16:9)"),
    LANDSCAPE_4_3("4:3", CollageRatioCategory.LANDSCAPE, 4, 3, "Optimal untuk presentasi & dokumen klasik (4:3)")
}

enum class CollagePhotoMode(val label: String, val description: String) {
    FILL("Fill (Penuh)", "Penuhi sel grid · cubit & geser foto bebas di preview"),
    FIT("Fit (Utuh)", "Tampilkan seluruh foto utuh · tetap bisa zoom & geser")
}

/** Per-cell interactive zoom, pan (fraction of cell size), 90° rotation, horizontal flip, and optional filter override. */
data class CollageCellTransform(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val rotationDeg: Float = 0f,
    val flipH: Boolean = false,
    val filterOverride: CollageFilter? = null
) {
    fun clamped(): CollageCellTransform = copy(
        scale = scale.coerceIn(1f, 4f),
        offsetX = offsetX.coerceIn(-1.5f, 1.5f),
        offsetY = offsetY.coerceIn(-1.5f, 1.5f),
        rotationDeg = ((rotationDeg % 360f) + 360f) % 360f
    )
}

val COLLAGE_BACKGROUNDS = listOf(
    0xFF0B0E13.toInt(),
    0xFFFFFFFF.toInt(),
    0xFF1E293B.toInt(),
    0xFF334155.toInt(),
    0xFFFFD1DC.toInt(),
    0xFFF5F0E6.toInt(),
    0xFFDCE8E1.toInt(),
    0xFFE0E7FF.toInt(),
    0xFFFEF3C7.toInt(),
    0xFF132A2E.toInt()
)

data class CollageParams(
    val style: CollageStyle = CollageStyle.GRID,
    val aspect: CollageAspect = CollageAspect.SQUARE,
    val photoMode: CollagePhotoMode = CollagePhotoMode.FILL,
    /** Inner gutter spacing on a 1080-wide canvas. */
    val spacing: Float = 16f,
    /** Outer canvas margin on a 1080-wide canvas. */
    val outerMargin: Float = 16f,
    val cornerRadius: Float = 24f,
    val background: Int = 0xFF0B0E13.toInt(),
    val gradientPreset: CollageGradientPreset = CollageGradientPreset.NONE,
    val canvasDots: Boolean = false,
    val globalFilter: CollageFilter = CollageFilter.ORIGINAL,
    /** Optional crisp inner printed border width around each photo cell (0..14 px at 1080w). */
    val cellBorderWidth: Float = 0f,
    /** Optional realistic drop shadow strength behind each photo cell (0..1). */
    val cellShadow: Float = 0f,
    val caption: String = "",
    val captionStyle: CollageCaptionStyle = CollageCaptionStyle.CLEAN_SANS,
    /** Optional corner stamp sticker badge (e.g. "✦ 2026", "MEMORIES"). */
    val stampTag: String = "",
    val cellTransforms: Map<Int, CollageCellTransform> = emptyMap()
)

object CollageRenderer {

    fun outputSize(aspect: CollageAspect, outWidth: Int): Pair<Int, Int> =
        outWidth to (outWidth.toLong() * aspect.h / aspect.w).toInt()

    /** Computes an uncropped destination rectangle preserving source aspect ratio centered inside [dest]. */
    internal fun fitRect(srcW: Int, srcH: Int, dest: RectF): RectF {
        val scale = min(dest.width() / srcW.toFloat(), dest.height() / srcH.toFloat())
        val dw = srcW * scale
        val dh = srcH * scale
        return RectF(
            dest.centerX() - dw / 2f,
            dest.centerY() - dh / 2f,
            dest.centerX() + dw / 2f,
            dest.centerY() + dh / 2f
        )
    }

    /** Computes a center-filling rectangle preserving source aspect ratio covering [dest] completely. */
    internal fun fillRect(srcW: Int, srcH: Int, dest: RectF): RectF {
        val scale = max(dest.width() / srcW.toFloat(), dest.height() / srcH.toFloat())
        val dw = srcW * scale
        val dh = srcH * scale
        return RectF(
            dest.centerX() - dw / 2f,
            dest.centerY() - dh / 2f,
            dest.centerX() + dw / 2f,
            dest.centerY() + dh / 2f
        )
    }

    /** Unit-square cells (0..1) supporting `2..9` photos across 10 studio layouts. */
    fun cells(style: CollageStyle, n: Int): List<RectF> {
        val count = n.coerceIn(2, 9)
        fun row(c: Int) = List(c) { RectF(it / c.toFloat(), 0f, (it + 1) / c.toFloat(), 1f) }
        fun col(c: Int) = List(c) { RectF(0f, it / c.toFloat(), 1f, (it + 1) / c.toFloat()) }
        fun multiRowGrid(rowCounts: List<Int>): List<RectF> {
            val totalRows = rowCounts.size
            val out = ArrayList<RectF>()
            rowCounts.forEachIndexed { rIdx, colsInRow ->
                val top = rIdx / totalRows.toFloat()
                val bottom = (rIdx + 1) / totalRows.toFloat()
                for (cIdx in 0 until colsInRow) {
                    out += RectF(cIdx / colsInRow.toFloat(), top, (cIdx + 1) / colsInRow.toFloat(), bottom)
                }
            }
            return out
        }
        return when (style) {
            CollageStyle.SIDE_BY_SIDE -> row(count)
            CollageStyle.STACKED -> col(count)
            CollageStyle.FILMSTRIP -> col(count)
            CollageStyle.DIAGONAL -> when (count) {
                2 -> row(2)
                3 -> listOf(RectF(0f, 0f, .52f, 1f), RectF(.52f, 0f, 1f, .5f), RectF(.52f, .5f, 1f, 1f))
                4 -> multiRowGrid(listOf(2, 2))
                5 -> multiRowGrid(listOf(2, 3))
                6 -> multiRowGrid(listOf(3, 3))
                7 -> multiRowGrid(listOf(2, 3, 2))
                8 -> multiRowGrid(listOf(3, 2, 3))
                else -> multiRowGrid(listOf(3, 3, 3))
            }
            CollageStyle.MAGAZINE -> when (count) {
                2 -> listOf(RectF(0f, 0f, 1f, .64f), RectF(0f, .64f, 1f, 1f))
                3 -> listOf(RectF(0f, 0f, 1f, .60f), RectF(0f, .60f, .5f, 1f), RectF(.5f, .60f, 1f, 1f))
                4 -> listOf(
                    RectF(0f, 0f, 1f, .54f),
                    RectF(0f, .54f, 1f / 3f, 1f), RectF(1f / 3f, .54f, 2f / 3f, 1f), RectF(2f / 3f, .54f, 1f, 1f)
                )
                5 -> listOf(
                    RectF(0f, 0f, 1f, .48f),
                    RectF(0f, .48f, .5f, .74f), RectF(.5f, .48f, 1f, .74f),
                    RectF(0f, .74f, .5f, 1f), RectF(.5f, .74f, 1f, 1f)
                )
                else -> {
                    val bottomCount = count - 1
                    val topRow = (bottomCount + 1) / 2
                    val botRow = bottomCount - topRow
                    val hero = RectF(0f, 0f, 1f, .44f)
                    val out = ArrayList<RectF>(count).apply { add(hero) }
                    for (i in 0 until topRow) {
                        out += RectF(i / topRow.toFloat(), .44f, (i + 1) / topRow.toFloat(), .72f)
                    }
                    for (i in 0 until botRow) {
                        out += RectF(i / botRow.toFloat(), .72f, (i + 1) / botRow.toFloat(), 1f)
                    }
                    out
                }
            }
            CollageStyle.SCRAPBOOK -> when (count) {
                2 -> row(2)
                3 -> listOf(RectF(0f, 0f, .55f, .56f), RectF(.45f, 0f, 1f, .56f), RectF(.18f, .48f, .82f, 1f))
                4 -> multiRowGrid(listOf(2, 2))
                5 -> multiRowGrid(listOf(2, 3))
                6 -> multiRowGrid(listOf(3, 3))
                7 -> multiRowGrid(listOf(2, 3, 2))
                8 -> multiRowGrid(listOf(3, 2, 3))
                else -> multiRowGrid(listOf(3, 3, 3))
            }
            CollageStyle.GRID -> when (count) {
                2 -> row(2)
                3 -> listOf(RectF(0f, 0f, 1f, .5f), RectF(0f, .5f, .5f, 1f), RectF(.5f, .5f, 1f, 1f))
                4 -> multiRowGrid(listOf(2, 2))
                5 -> listOf(
                    RectF(0f, 0f, .5f, .52f), RectF(.5f, 0f, 1f, .52f),
                    RectF(0f, .52f, 1f / 3f, 1f), RectF(1f / 3f, .52f, 2f / 3f, 1f), RectF(2f / 3f, .52f, 1f, 1f)
                )
                6 -> multiRowGrid(listOf(3, 3))
                7 -> multiRowGrid(listOf(2, 3, 2))
                8 -> multiRowGrid(listOf(3, 2, 3))
                else -> multiRowGrid(listOf(3, 3, 3))
            }
            CollageStyle.FEATURE -> {
                val big = RectF(0f, 0f, .56f, 1f)
                val rest = count - 1
                if (rest <= 4) {
                    listOf(big) + List(rest) {
                        RectF(.56f, it / rest.toFloat(), 1f, (it + 1) / rest.toFloat())
                    }
                } else {
                    val colA = (rest + 1) / 2
                    val colB = rest - colA
                    val out = ArrayList<RectF>(count).apply { add(big) }
                    for (i in 0 until colA) out += RectF(.56f, i / colA.toFloat(), .78f, (i + 1) / colA.toFloat())
                    for (i in 0 until colB) out += RectF(.78f, i / colB.toFloat(), 1f, (i + 1) / colB.toFloat())
                    out
                }
            }
            CollageStyle.MOSAIC -> when (count) {
                2 -> listOf(RectF(0f, 0f, .65f, 1f), RectF(.65f, 0f, 1f, 1f))
                3 -> listOf(RectF(0f, 0f, .62f, .64f), RectF(.62f, 0f, 1f, .64f), RectF(0f, .64f, 1f, 1f))
                4 -> listOf(
                    RectF(0f, 0f, .62f, .58f), RectF(.62f, 0f, 1f, .42f),
                    RectF(0f, .58f, .42f, 1f), RectF(.42f, .42f, 1f, 1f)
                )
                5 -> listOf(
                    RectF(0f, 0f, .60f, .58f), RectF(.60f, 0f, 1f, .34f),
                    RectF(.60f, .34f, 1f, .66f), RectF(0f, .58f, .60f, 1f),
                    RectF(.60f, .66f, 1f, 1f)
                )
                6 -> listOf(
                    RectF(0f, 0f, .56f, .50f), RectF(.56f, 0f, 1f, .33f),
                    RectF(.56f, .33f, 1f, .66f), RectF(0f, .50f, .28f, 1f),
                    RectF(.28f, .50f, .56f, 1f), RectF(.56f, .66f, 1f, 1f)
                )
                7 -> multiRowGrid(listOf(3, 1, 3))
                8 -> multiRowGrid(listOf(2, 3, 3))
                else -> multiRowGrid(listOf(3, 3, 3))
            }
            CollageStyle.POLAROID -> when (count) {
                2 -> row(2)
                3 -> listOf(RectF(0f, 0f, .5f, .5f), RectF(.5f, 0f, 1f, .5f), RectF(0f, .5f, 1f, 1f))
                4 -> multiRowGrid(listOf(2, 2))
                5 -> multiRowGrid(listOf(3, 2))
                6 -> multiRowGrid(listOf(2, 2, 2))
                7 -> multiRowGrid(listOf(2, 3, 2))
                8 -> multiRowGrid(listOf(3, 2, 3))
                else -> multiRowGrid(listOf(3, 3, 3))
            }
        }
    }

    /** Normalized `[0..1]` visual cell rects inside the rendered canvas (for interactive touch hit-testing). */
    fun normalizedCellBounds(p: CollageParams, photoCount: Int, outWidth: Int = 1080): List<RectF> {
        val (w, h) = outputSize(p.aspect, outWidth)
        return computePixelCells(p, photoCount, w, h).map { r ->
            RectF(r.left / w, r.top / h, r.right / w, r.bottom / h)
        }
    }

    private fun computePixelCells(p: CollageParams, photoCount: Int, w: Int, h: Int): List<RectF> {
        val s = w / 1080f
        val gap = p.spacing * s
        val margin = p.outerMargin * s
        val filmRail = if (p.style == CollageStyle.FILMSTRIP) max(58f * s, w * 0.088f) else 0f
        val polaroidExtraBottom = if (p.style == CollageStyle.POLAROID) h * 0.08f else 0f
        val captionExtraBottom = if (p.caption.isNotBlank()) max(58f * s, h * 0.072f) else 0f
        val bottomPad = margin + max(polaroidExtraBottom, captionExtraBottom)
        val inner = RectF(
            margin + filmRail,
            margin,
            (w - margin - filmRail).coerceAtLeast(margin + filmRail + 32f),
            (h - bottomPad).coerceAtLeast(margin + 32f)
        )
        return cells(p.style, photoCount).map { u ->
            val base = RectF(
                inner.left + u.left * inner.width() + if (u.left > 0f) gap / 2f else 0f,
                inner.top + u.top * inner.height() + if (u.top > 0f) gap / 2f else 0f,
                inner.left + u.right * inner.width() - if (u.right < 1f) gap / 2f else 0f,
                inner.top + u.bottom * inner.height() - if (u.bottom < 1f) gap / 2f else 0f
            )
            if (p.style == CollageStyle.SCRAPBOOK) {
                val inset = min(base.width(), base.height()) * 0.075f
                RectF(base).apply { inset(inset, inset) }
            } else base
        }
    }

    internal fun colorFilterFor(filter: CollageFilter): ColorMatrixColorFilter? = when (filter) {
        CollageFilter.ORIGINAL -> null
        CollageFilter.VIVID -> ColorMatrixColorFilter(ColorMatrix().apply {
            setSaturation(1.36f)
            postConcat(ColorMatrix(floatArrayOf(
                1.06f, 0f, 0f, 0f, -6f,
                0f, 1.06f, 0f, 0f, -6f,
                0f, 0f, 1.06f, 0f, -6f,
                0f, 0f, 0f, 1f, 0f
            )))
        })
        CollageFilter.WARM_FILM -> ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
            1.12f, 0.04f, 0f, 0f, 8f,
            0f, 1.03f, 0f, 0f, 4f,
            0f, 0f, 0.88f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        )))
        CollageFilter.COOL_MIST -> ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
            0.92f, 0f, 0f, 0f, -4f,
            0f, 1.00f, 0.04f, 0f, 4f,
            0f, 0.04f, 1.14f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        )))
        CollageFilter.NOIR_BW -> ColorMatrixColorFilter(ColorMatrix().apply {
            setSaturation(0f)
            postConcat(ColorMatrix(floatArrayOf(
                1.18f, 0f, 0f, 0f, -18f,
                0f, 1.18f, 0f, 0f, -18f,
                0f, 0f, 1.18f, 0f, -18f,
                0f, 0f, 0f, 1f, 0f
            )))
        })
        CollageFilter.VINTAGE -> ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
            0.90f, 0.28f, 0.10f, 0f, 12f,
            0.12f, 0.86f, 0.12f, 0f, 6f,
            0.06f, 0.18f, 0.66f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        )))
        CollageFilter.FADE_MATTE -> ColorMatrixColorFilter(ColorMatrix().apply {
            setSaturation(0.82f)
            postConcat(ColorMatrix(floatArrayOf(
                0.90f, 0f, 0f, 0f, 22f,
                0f, 0.90f, 0f, 0f, 22f,
                0f, 0f, 0.92f, 0f, 24f,
                0f, 0f, 0f, 1f, 0f
            )))
        })
    }

    fun render(photos: List<Bitmap>, p: CollageParams, outWidth: Int): Bitmap {
        require(photos.size in 2..9) { "Collage needs 2–9 photos" }
        val (w, h) = outputSize(p.aspect, outWidth)
        val s = outWidth / 1080f
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)

        // 1. Canvas Backdrop (Solid or Studio Gradient + Optional Dot Pattern)
        val effectiveBgColor = if (p.gradientPreset != CollageGradientPreset.NONE) {
            val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    p.gradientPreset.startArgb, p.gradientPreset.endArgb,
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), gradPaint)
            p.gradientPreset.startArgb
        } else if (p.style == CollageStyle.FILMSTRIP && p.background == 0xFFFFFFFF.toInt()) {
            c.drawColor(0xFF101216.toInt())
            0xFF101216.toInt()
        } else {
            c.drawColor(p.background)
            p.background
        }

        val bgLum = (0.299 * Color.red(effectiveBgColor) + 0.587 * Color.green(effectiveBgColor) + 0.114 * Color.blue(effectiveBgColor)) / 255.0

        if (p.canvasDots) {
            val dotStep = max(24f * s, min(w, h) * 0.032f)
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (bgLum > 0.6) Color.argb(26, 15, 23, 42) else Color.argb(32, 255, 255, 255)
            }
            var y = dotStep * 0.5f
            while (y < h) {
                var x = dotStep * 0.5f
                while (x < w) {
                    c.drawCircle(x, y, 2f * s, dotPaint)
                    x += dotStep
                }
                y += dotStep
            }
        }

        // 2. Authentic 35mm Filmstrip Sprocket Holes & Frame Markers
        if (p.style == CollageStyle.FILMSTRIP) {
            drawFilmstripSprockets(c, w, h, photos.size, bgLum, s)
        }

        val fitSlotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (bgLum > 0.6) Color.argb(14, 15, 23, 42) else Color.argb(18, 255, 255, 255)
        }
        val radius = p.cornerRadius * s
        val borderPx = if (p.style == CollageStyle.SCRAPBOOK) max(10f * s, p.cellBorderWidth * s) else p.cellBorderWidth * s
        val shadowStrength = if (p.style == CollageStyle.SCRAPBOOK) max(0.55f, p.cellShadow) else p.cellShadow
        val scrapbookAngles = floatArrayOf(-5.2f, 4.4f, -3.6f, 5.5f, -4.8f, 3.9f, -5.0f, 4.2f, -3.5f)

        val pixelCells = computePixelCells(p, photos.size, w, h)
        pixelCells.forEachIndexed { i, r ->
            if (r.width() < 2f || r.height() < 2f) return@forEachIndexed
            val bmp = photos[i]
            val tx = (p.cellTransforms[i] ?: CollageCellTransform()).clamped()
            val effectiveFilter = tx.filterOverride ?: p.globalFilter
            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = colorFilterFor(effectiveFilter)
            }

            c.save()
            // Scrapbook layout tilts each printed photo card dynamically
            if (p.style == CollageStyle.SCRAPBOOK) {
                c.rotate(scrapbookAngles[i % scrapbookAngles.size], r.centerX(), r.centerY())
            }

            val clipPath = if (p.style == CollageStyle.DIAGONAL && photos.size == 2) {
                val skew = r.width() * 0.14f
                Path().apply {
                    if (i == 0) {
                        moveTo(r.left, r.top)
                        lineTo(r.right + skew, r.top)
                        lineTo(r.right - skew, r.bottom)
                        lineTo(r.left, r.bottom)
                        close()
                    } else {
                        moveTo(r.left + skew, r.top)
                        lineTo(r.right, r.top)
                        lineTo(r.right, r.bottom)
                        lineTo(r.left - skew, r.bottom)
                        close()
                    }
                }
            } else {
                Path().apply { addRoundRect(r, radius, radius, Path.Direction.CW) }
            }

            // Optional printed photo drop shadow
            if (shadowStrength > 0.01f) {
                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((shadowStrength * 115).toInt().coerceIn(0, 255), 0, 0, 0)
                    maskFilter = BlurMaskFilter((14f + 22f * shadowStrength) * s, BlurMaskFilter.Blur.NORMAL)
                }
                c.save()
                c.translate(0f, 8f * s * shadowStrength)
                c.drawPath(clipPath, shadowPaint)
                c.restore()
            }

            // Optional printed matte photo paper frame behind photo
            if (borderPx > 0.5f) {
                val frameRect = RectF(r).apply { inset(-borderPx, -borderPx) }
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (bgLum > 0.72 && p.style != CollageStyle.SCRAPBOOK) Color.rgb(30, 41, 59) else Color.WHITE
                }
                val frameR = radius + borderPx * 0.55f
                c.drawRoundRect(frameRect, frameR, frameR, framePaint)
            }

            c.save()
            c.clipPath(clipPath)
            if (p.photoMode == CollagePhotoMode.FIT) {
                c.drawRect(r, fitSlotPaint)
            }

            // Apply per-cell manual pan, zoom, horizontal flip, and rotation around cell center
            val cx = r.centerX()
            val cy = r.centerY()
            c.translate(cx + tx.offsetX * r.width(), cy + tx.offsetY * r.height())
            if (tx.rotationDeg != 0f) c.rotate(tx.rotationDeg)
            val flipScaleX = if (tx.flipH) -tx.scale else tx.scale
            if (tx.scale != 1f || tx.flipH) c.scale(flipScaleX, tx.scale)
            c.translate(-cx, -cy)

            val isQuarterTurn = ((tx.rotationDeg.toInt() / 90) % 2) != 0
            val effW = if (isQuarterTurn) bmp.height else bmp.width
            val effH = if (isQuarterTurn) bmp.width else bmp.height
            val baseDest = if (p.photoMode == CollagePhotoMode.FIT) {
                fitRect(effW, effH, r)
            } else {
                fillRect(effW, effH, r)
            }
            val drawDest = if (isQuarterTurn) {
                val halfW = baseDest.height() / 2f
                val halfH = baseDest.width() / 2f
                RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH)
            } else {
                baseDest
            }
            c.drawBitmap(bmp, null, drawDest, bmpPaint)
            c.restore()

            // Translucent washi-tape accent at top center of Scrapbook cards
            if (p.style == CollageStyle.SCRAPBOOK) {
                val tapeW = min(r.width() * 0.34f, 92f * s)
                val tapeH = max(18f * s, 22f * s)
                val tapeRect = RectF(
                    r.centerX() - tapeW / 2f,
                    r.top - borderPx - tapeH * 0.45f,
                    r.centerX() + tapeW / 2f,
                    r.top - borderPx + tapeH * 0.55f
                )
                c.drawRoundRect(
                    tapeRect, 3f * s, 3f * s,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(150, 248, 250, 252) }
                )
            }
            c.restore()
        }

        // 3. Optional Corner Stamp Tag Sticker
        if (p.stampTag.isNotBlank()) {
            drawCollageStamp(c, p.stampTag.trim(), w, h, bgLum, s)
        }

        // 4. Optional Bottom Caption with Editorial Typography Style
        if (p.caption.isNotBlank()) {
            val typeface = when (p.captionStyle) {
                CollageCaptionStyle.CLEAN_SANS -> Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                CollageCaptionStyle.EDITORIAL_SERIF -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                CollageCaptionStyle.MONO_STAMP -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                this.typeface = typeface
                textSize = max(30f * s, min(w, h) * 0.034f)
                color = if (bgLum > 0.6) Color.argb(232, 15, 23, 42) else Color.argb(242, 248, 250, 252)
                letterSpacing = if (p.captionStyle == CollageCaptionStyle.MONO_STAMP) 0.10f else 0.04f
            }
            val captionY = h - max(22f * s, h * 0.028f)
            c.drawText(p.caption.trim(), w / 2f, captionY, tp)
        }

        return out
    }

    private fun drawFilmstripSprockets(c: Canvas, w: Int, h: Int, count: Int, bgLum: Double, s: Float) {
        val railW = max(58f * s, w * 0.088f)
        val holeW = railW * 0.44f
        val holeH = holeW * 0.72f
        val stepY = holeH * 2.15f
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (bgLum > 0.6) Color.argb(46, 15, 23, 42) else Color.argb(190, 241, 245, 249)
        }
        var y = stepY * 0.4f
        while (y + holeH < h) {
            val leftHole = RectF((railW - holeW) * 0.5f, y, (railW + holeW) * 0.5f, y + holeH)
            val rightHole = RectF(w - (railW + holeW) * 0.5f, y, w - (railW - holeW) * 0.5f, y + holeH)
            c.drawRoundRect(leftHole, 5f * s, 5f * s, holePaint)
            c.drawRoundRect(rightHole, 5f * s, 5f * s, holePaint)
            y += stepY
        }
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            textSize = max(14f * s, railW * 0.24f)
            color = Color.argb(195, 245, 158, 11)
            textAlign = Paint.Align.CENTER
        }
        for (idx in 0 until count) {
            val cy = (idx + 0.5f) / count * h
            c.drawText("${idx + 1}A", railW * 0.5f, cy, numPaint)
        }
    }

    private fun drawCollageStamp(c: Canvas, tag: String, w: Int, h: Int, bgLum: Double, s: Float) {
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = min(w, h) * 0.028f
            color = if (bgLum > 0.6) Color.WHITE else Color.rgb(15, 23, 42)
            letterSpacing = 0.08f
        }
        val textW = tp.measureText(tag)
        val padH = 22f * s
        val pillW = textW + padH * 2f
        val pillH = tp.textSize * 2.0f
        val margin = max(28f * s, min(w, h) * 0.032f)
        val rect = RectF(w - margin - pillW, margin, w - margin, margin + pillH)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (bgLum > 0.6) Color.argb(215, 15, 23, 42) else Color.argb(228, 248, 250, 252)
        }
        c.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, pillPaint)
        val fm = tp.fontMetrics
        val baseline = rect.centerY() - (fm.ascent + fm.descent) * 0.5f
        c.drawText(tag, rect.left + padH, baseline, tp)
    }
}
