package com.mediaforge.studio.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.max
import kotlin.math.min

enum class CollageStyle(val label: String) {
    GRID("Grid"),
    SIDE_BY_SIDE("Sejajar"),
    STACKED("Susun"),
    FEATURE("1 Besar"),
    MOSAIC("Mosaik"),
    POLAROID("Polaroid")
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

/** Per-cell interactive zoom, pan (fraction of cell size), and 90° rotation state. */
data class CollageCellTransform(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val rotationDeg: Float = 0f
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
    /** Outer canvas margin on a 1080-wide canvas (`null` uses `spacing`). */
    val outerMargin: Float = 16f,
    val cornerRadius: Float = 24f,
    val background: Int = 0xFF0B0E13.toInt(),
    val caption: String = "",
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

    /** Unit-square cells (0..1) supporting `2..6` photos across 6 distinct editorial layouts. */
    fun cells(style: CollageStyle, n: Int): List<RectF> {
        val count = n.coerceIn(2, 6)
        fun row(c: Int) = List(c) { RectF(it / c.toFloat(), 0f, (it + 1) / c.toFloat(), 1f) }
        fun col(c: Int) = List(c) { RectF(0f, it / c.toFloat(), 1f, (it + 1) / c.toFloat()) }
        return when (style) {
            CollageStyle.SIDE_BY_SIDE -> row(count)
            CollageStyle.STACKED -> col(count)
            CollageStyle.GRID -> when (count) {
                2 -> row(2)
                3 -> listOf(RectF(0f, 0f, 1f, .5f), RectF(0f, .5f, .5f, 1f), RectF(.5f, .5f, 1f, 1f))
                4 -> listOf(
                    RectF(0f, 0f, .5f, .5f), RectF(.5f, 0f, 1f, .5f),
                    RectF(0f, .5f, .5f, 1f), RectF(.5f, .5f, 1f, 1f)
                )
                5 -> listOf(
                    RectF(0f, 0f, .5f, .52f), RectF(.5f, 0f, 1f, .52f),
                    RectF(0f, .52f, 1f / 3f, 1f), RectF(1f / 3f, .52f, 2f / 3f, 1f), RectF(2f / 3f, .52f, 1f, 1f)
                )
                else -> listOf(
                    RectF(0f, 0f, 1f / 3f, .5f), RectF(1f / 3f, 0f, 2f / 3f, .5f), RectF(2f / 3f, 0f, 1f, .5f),
                    RectF(0f, .5f, 1f / 3f, 1f), RectF(1f / 3f, .5f, 2f / 3f, 1f), RectF(2f / 3f, .5f, 1f, 1f)
                )
            }
            CollageStyle.FEATURE -> {
                val big = RectF(0f, 0f, .58f, 1f)
                val rest = count - 1
                listOf(big) + List(rest) {
                    RectF(.58f, it / rest.toFloat(), 1f, (it + 1) / rest.toFloat())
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
                else -> listOf(
                    RectF(0f, 0f, .56f, .50f), RectF(.56f, 0f, 1f, .33f),
                    RectF(.56f, .33f, 1f, .66f), RectF(0f, .50f, .28f, 1f),
                    RectF(.28f, .50f, .56f, 1f), RectF(.56f, .66f, 1f, 1f)
                )
            }
            CollageStyle.POLAROID -> when (count) {
                2 -> row(2)
                3 -> listOf(RectF(0f, 0f, .5f, .5f), RectF(.5f, 0f, 1f, .5f), RectF(0f, .5f, 1f, 1f))
                4 -> listOf(
                    RectF(0f, 0f, .5f, .5f), RectF(.5f, 0f, 1f, .5f),
                    RectF(0f, .5f, .5f, 1f), RectF(.5f, .5f, 1f, 1f)
                )
                5 -> listOf(
                    RectF(0f, 0f, 1f / 3f, .5f), RectF(1f / 3f, 0f, 2f / 3f, .5f), RectF(2f / 3f, 0f, 1f, .5f),
                    RectF(0f, .5f, .5f, 1f), RectF(.5f, .5f, 1f, 1f)
                )
                else -> listOf(
                    RectF(0f, 0f, .5f, 1f / 3f), RectF(.5f, 0f, 1f, 1f / 3f),
                    RectF(0f, 1f / 3f, .5f, 2f / 3f), RectF(.5f, 1f / 3f, 1f, 2f / 3f),
                    RectF(0f, 2f / 3f, .5f, 1f), RectF(.5f, 2f / 3f, 1f, 1f)
                )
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
        val polaroidExtraBottom = if (p.style == CollageStyle.POLAROID) h * 0.08f else 0f
        val captionExtraBottom = if (p.caption.isNotBlank()) max(54f * s, h * 0.065f) else 0f
        val bottomPad = margin + max(polaroidExtraBottom, captionExtraBottom)
        val inner = RectF(margin, margin, w - margin, (h - bottomPad).coerceAtLeast(margin + 32f))
        return cells(p.style, photoCount).map { u ->
            RectF(
                inner.left + u.left * inner.width() + if (u.left > 0f) gap / 2f else 0f,
                inner.top + u.top * inner.height() + if (u.top > 0f) gap / 2f else 0f,
                inner.left + u.right * inner.width() - if (u.right < 1f) gap / 2f else 0f,
                inner.top + u.bottom * inner.height() - if (u.bottom < 1f) gap / 2f else 0f
            )
        }
    }

    fun render(photos: List<Bitmap>, p: CollageParams, outWidth: Int): Bitmap {
        require(photos.size in 2..6) { "Collage needs 2–6 photos" }
        val (w, h) = outputSize(p.aspect, outWidth)
        val s = outWidth / 1080f
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        c.drawColor(p.background)

        val bgLum = (0.299 * Color.red(p.background) + 0.587 * Color.green(p.background) + 0.114 * Color.blue(p.background)) / 255.0
        val fitSlotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (bgLum > 0.6) Color.argb(14, 15, 23, 42) else Color.argb(18, 255, 255, 255)
        }
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val radius = p.cornerRadius * s

        val pixelCells = computePixelCells(p, photos.size, w, h)
        pixelCells.forEachIndexed { i, r ->
            if (r.width() < 2f || r.height() < 2f) return@forEachIndexed
            val bmp = photos[i]
            val tx = (p.cellTransforms[i] ?: CollageCellTransform()).clamped()

            val clipPath = Path().apply { addRoundRect(r, radius, radius, Path.Direction.CW) }
            c.save()
            c.clipPath(clipPath)
            if (p.photoMode == CollagePhotoMode.FIT) {
                c.drawRect(r, fitSlotPaint)
            }

            // Apply per-cell manual pan, zoom, and rotation around cell center
            val cx = r.centerX()
            val cy = r.centerY()
            c.translate(cx + tx.offsetX * r.width(), cy + tx.offsetY * r.height())
            if (tx.rotationDeg != 0f) c.rotate(tx.rotationDeg)
            if (tx.scale != 1f) c.scale(tx.scale, tx.scale)
            c.translate(-cx, -cy)

            val isQuarterTurn = ((tx.rotationDeg.toInt() / 90) % 2) != 0
            val effW = if (isQuarterTurn) bmp.height else bmp.width
            val effH = if (isQuarterTurn) bmp.width else bmp.height
            val baseDest = if (p.photoMode == CollagePhotoMode.FIT) {
                fitRect(effW, effH, r)
            } else {
                fillRect(effW, effH, r)
            }
            // If rotated 90°/270°, swap draw destination box dimensions around cell center
            val drawDest = if (isQuarterTurn) {
                val halfW = baseDest.height() / 2f
                val halfH = baseDest.width() / 2f
                RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH)
            } else {
                baseDest
            }
            c.drawBitmap(bmp, null, drawDest, bmpPaint)
            c.restore()
        }

        if (p.caption.isNotBlank()) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = max(28f * s, min(w, h) * 0.032f)
                color = if (bgLum > 0.6) Color.argb(225, 15, 23, 42) else Color.argb(235, 245, 248, 255)
                letterSpacing = 0.04f
            }
            val captionY = h - max(22f * s, h * 0.028f)
            c.drawText(p.caption.trim(), w / 2f, captionY, tp)
        }

        return out
    }
}
