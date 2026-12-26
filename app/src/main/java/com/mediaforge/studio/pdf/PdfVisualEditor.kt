package com.mediaforge.studio.pdf

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDFont
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import com.tom_roush.pdfbox.util.Matrix
import java.io.File
import java.io.OutputStream
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Normalized point in upright visual page space: x in [0, 1] left->right, y in [0, 1] top->bottom. */
data class NormalizedPoint(val x: Float, val y: Float)

enum class PdfEditorTool(val label: String) {
    EDIT_TEXT("Edit Teks"),
    TEXT("Tambah Teks"),
    PEN("Coret / TTD"),
    HIGHLIGHT("Stabilo"),
    WHITEOUT("Tipe-X"),
    REDACT("Sensor")
}

/** Standard PDF Type-1 vector font families guaranteed to render crisply on every PDF viewer. */
enum class PdfFontFamily(val label: String, val shortLabel: String) {
    SANS("Sans (Helvetica)", "Sans"),
    SERIF("Serif (Times)", "Serif"),
    MONO("Mono (Courier)", "Mono");

    fun resolvePdfFont(bold: Boolean, italic: Boolean): PDFont = when (this) {
        SANS -> when {
            bold && italic -> PDType1Font.HELVETICA_BOLD_OBLIQUE
            bold -> PDType1Font.HELVETICA_BOLD
            italic -> PDType1Font.HELVETICA_OBLIQUE
            else -> PDType1Font.HELVETICA
        }
        SERIF -> when {
            bold && italic -> PDType1Font.TIMES_BOLD_ITALIC
            bold -> PDType1Font.TIMES_BOLD
            italic -> PDType1Font.TIMES_ITALIC
            else -> PDType1Font.TIMES_ROMAN
        }
        MONO -> when {
            bold && italic -> PDType1Font.COURIER_BOLD_OBLIQUE
            bold -> PDType1Font.COURIER_BOLD
            italic -> PDType1Font.COURIER_OBLIQUE
            else -> PDType1Font.COURIER
        }
    }
}

enum class StrokeSizePreset(val label: String, val widthFraction: Float, val defaultPt: Float) {
    THIN("Tipis", 0.0042f, 2.5f),
    MEDIUM("Sedang", 0.0078f, 4.5f),
    THICK("Tebal", 0.0135f, 8.0f)
}

enum class TextSizePreset(val label: String, val heightFraction: Float, val defaultPt: Float) {
    SMALL("Kecil", 0.015f, 12f),
    MEDIUM("Sedang", 0.021f, 16f),
    LARGE("Besar", 0.030f, 24f)
}

/**
 * An existing text line/span detected on a PDF page (from PDFBox embedded text positions or
 * offline ML Kit OCR fallback on scanned pages) in upright normalized `[0..1]` visual coordinates.
 */
data class PdfDetectedTextBlock(
    val id: String,
    val pageIndex: Int,
    val text: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val fontSizePt: Float,
    val fontFamily: PdfFontFamily = PdfFontFamily.SANS,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val fromOcr: Boolean = false
)

sealed interface PdfEditAnnotation {
    val id: Long
    val pageIndex: Int
}

data class PdfStrokeEdit(
    override val id: Long = System.nanoTime(),
    override val pageIndex: Int,
    val points: List<NormalizedPoint>,
    val colorArgb: Int,
    val widthFraction: Float,
    val alpha: Float = 1f,
    val isHighlight: Boolean = false
) : PdfEditAnnotation

/**
 * Supports BOTH brand-new free text overlays (`coverBgArgb == null`) AND real in-place edits of
 * existing PDF text (`coverBgArgb != null` with `coverLeft..coverBottom` seamlessly masking the
 * original glyphs in the page's sampled paper color before printing the updated vector text).
 */
data class PdfTextEdit(
    override val id: Long = System.nanoTime(),
    override val pageIndex: Int,
    val x: Float,
    val y: Float,
    val text: String,
    val colorArgb: Int,
    val heightFraction: Float = 0.021f,
    val fontSizePt: Float? = null,
    val fontFamily: PdfFontFamily = PdfFontFamily.SANS,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val sourceBlockId: String? = null,
    val coverLeft: Float? = null,
    val coverTop: Float? = null,
    val coverRight: Float? = null,
    val coverBottom: Float? = null,
    val coverBgArgb: Int? = null
) : PdfEditAnnotation {
    val hasCoverPatch: Boolean
        get() = coverBgArgb != null && coverLeft != null && coverTop != null &&
            coverRight != null && coverBottom != null

    fun resolvedFontSizePt(visualPageHeightPt: Float): Float =
        (fontSizePt ?: (heightFraction * visualPageHeightPt)).coerceIn(7f, 64f)
}

data class PdfBoxEdit(
    override val id: Long = System.nanoTime(),
    override val pageIndex: Int,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val colorArgb: Int
) : PdfEditAnnotation

/**
 * Maps upright normalized visual coordinates `(nx, ny)` (origin top-left) into PDFBox
 * un-rotated page coordinate space `(pdfX, pdfY)` honoring `/Rotate` (0, 90, 180, 270).
 */
fun visualToPdfPoint(
    nx: Float,
    ny: Float,
    box: PDRectangle,
    rotationDegrees: Int
): Pair<Float, Float> {
    val x0 = box.lowerLeftX
    val y0 = box.lowerLeftY
    val pw = box.width
    val ph = box.height
    val cx = nx.coerceIn(0f, 1f)
    val cy = ny.coerceIn(0f, 1f)
    return when (((rotationDegrees % 360) + 360) % 360) {
        90 -> (x0 + cy * pw) to (y0 + cx * ph)
        180 -> (x0 + (1f - cx) * pw) to (y0 + cy * ph)
        270 -> (x0 + (1f - cy) * pw) to (y0 + (1f - cx) * ph)
        else -> (x0 + cx * pw) to (y0 + (1f - cy) * ph)
    }
}

/**
 * Pure offline PDFBox engine for:
 * 1. Extracting existing selectable/editable PDF text lines with exact bounding boxes, font size,
 *    font family, bold, and italic metadata (`extractEditableTextBlocks`).
 * 2. Permanently burning in-place text edits (cover patch + replacement text), new text overlays,
 *    whiteout/redact boxes, translucent highlights, and pen/signature strokes (`applyEdits`).
 */
object PdfVisualEditorEngine {

    /**
     * Inspects embedded PDF text on [pageIndex] via `PDFTextStripper` + `TextPosition` so the user
     * can tap and edit existing PDF text directly in place. Returns empty list for pure image/scanned pages.
     */
    fun extractEditableTextBlocks(source: File, pageIndex: Int): List<PdfDetectedTextBlock> = runCatching {
        PDDocument.load(source).use { doc ->
            if (doc.isEncrypted) doc.isAllSecurityToBeRemoved = true
            if (pageIndex !in 0 until doc.numberOfPages) return@use emptyList()
            val page = doc.getPage(pageIndex)
            val box = page.cropBox ?: page.mediaBox
            val rot = ((page.rotation % 360) + 360) % 360
            val visualW = (if (rot == 90 || rot == 270) box.height else box.width).coerceAtLeast(1f)
            val visualH = (if (rot == 90 || rot == 270) box.width else box.height).coerceAtLeast(1f)

            val rawSpans = ArrayList<PdfDetectedTextBlock>()
            val stripper = object : PDFTextStripper() {
                init {
                    sortByPosition = true
                    suppressDuplicateOverlappingText = false
                    startPage = pageIndex + 1
                    endPage = pageIndex + 1
                }

                override fun writeString(text: String?, textPositions: MutableList<TextPosition>?) {
                    val cleaned = text?.trim().orEmpty()
                    if (cleaned.isEmpty() || textPositions.isNullOrEmpty()) return
                    val valid = textPositions.filter { !it.unicode.isNullOrBlank() }
                    if (valid.isEmpty()) return

                    var minX = Float.MAX_VALUE
                    var maxX = Float.MIN_VALUE
                    var minY = Float.MAX_VALUE
                    var maxY = Float.MIN_VALUE
                    var fontSum = 0f

                    valid.forEach { tp ->
                        val x = tp.xDirAdj
                        val w = tp.widthDirAdj.coerceAtLeast(1f)
                        val baseY = tp.yDirAdj
                        val h = tp.heightDir.coerceAtLeast(tp.fontSizeInPt * 0.72f).coerceAtLeast(4f)
                        minX = min(minX, x)
                        maxX = max(maxX, x + w)
                        minY = min(minY, baseY - h * 1.12f)
                        maxY = max(maxY, baseY + h * 0.28f)
                        fontSum += tp.fontSizeInPt.takeIf { it in 4f..96f } ?: (h * 1.2f)
                    }

                    val firstFontName = valid.firstOrNull()?.font?.name.orEmpty()
                    val (family, bold, italic) = inferFontStyle(firstFontName)
                    val avgPt = (fontSum / valid.size).coerceIn(8f, 48f)

                    val nl = (minX / visualW).coerceIn(0f, 0.98f)
                    val nr = (maxX / visualW).coerceIn(nl + 0.01f, 1f)
                    val nt = (minY / visualH).coerceIn(0f, 0.98f)
                    val nb = (maxY / visualH).coerceIn(nt + 0.008f, 1f)

                    rawSpans += PdfDetectedTextBlock(
                        id = "pdf_${pageIndex}_${rawSpans.size}",
                        pageIndex = pageIndex,
                        text = cleaned,
                        left = nl,
                        top = nt,
                        right = nr,
                        bottom = nb,
                        fontSizePt = avgPt,
                        fontFamily = family,
                        bold = bold,
                        italic = italic,
                        fromOcr = false
                    )
                }
            }
            stripper.getText(doc)
            mergeAdjacentLineSpans(rawSpans, pageIndex)
        }
    }.getOrDefault(emptyList())

    internal fun inferFontStyle(pdfFontName: String): Triple<PdfFontFamily, Boolean, Boolean> {
        val lower = pdfFontName.lowercase()
        val family = when {
            lower.contains("courier") || lower.contains("mono") || lower.contains("consol") || lower.contains("code") -> PdfFontFamily.MONO
            lower.contains("times") || lower.contains("serif") || lower.contains("georgia") || lower.contains("garamond") || lower.contains("cambria") -> PdfFontFamily.SERIF
            else -> PdfFontFamily.SANS
        }
        val bold = lower.contains("bold") || lower.contains("black") || lower.contains("heavy") ||
            lower.contains("demi") || lower.contains("semibold") || lower.contains("extrabold")
        val italic = lower.contains("italic") || lower.contains("oblique") || lower.contains("slant")
        return Triple(family, bold, italic)
    }

    internal fun mergeAdjacentLineSpans(
        spans: List<PdfDetectedTextBlock>,
        pageIndex: Int
    ): List<PdfDetectedTextBlock> {
        if (spans.size <= 1) return spans
        val sorted = spans.sortedWith(compareBy<PdfDetectedTextBlock> { it.top }.thenBy { it.left })
        val merged = ArrayList<PdfDetectedTextBlock>(sorted.size)
        for (item in sorted) {
            val prev = merged.lastOrNull()
            val sameRow = prev != null &&
                abs(prev.top - item.top) <= max(prev.bottom - prev.top, item.bottom - item.top) * 0.55f &&
                item.left >= prev.right - 0.015f &&
                (item.left - prev.right) <= 0.032f &&
                prev.fontFamily == item.fontFamily &&
                prev.bold == item.bold &&
                prev.italic == item.italic &&
                abs(prev.fontSizePt - item.fontSizePt) <= 2.5f
            if (sameRow) {
                val sep = if (prev.text.endsWith(" ") || item.text.startsWith(" ")) "" else " "
                merged[merged.lastIndex] = prev.copy(
                    text = prev.text + sep + item.text,
                    left = min(prev.left, item.left),
                    top = min(prev.top, item.top),
                    right = max(prev.right, item.right),
                    bottom = max(prev.bottom, item.bottom)
                )
            } else {
                merged += item
            }
        }
        return merged.mapIndexed { i, b -> b.copy(id = "pdf_${pageIndex}_$i") }
    }

    fun applyEdits(
        source: File,
        annotations: List<PdfEditAnnotation>,
        out: OutputStream,
        onProgress: (Float) -> Unit = {}
    ) {
        if (annotations.isEmpty()) throw PdfException("Tambahkan minimal satu edit teks, coretan, atau sensor terlebih dahulu.")
        val doc = try {
            PDDocument.load(source)
        } catch (e: Exception) {
            throw PdfException("Gagal membuka file PDF untuk diedit.", e)
        }
        doc.use { pd ->
            if (pd.isEncrypted) pd.isAllSecurityToBeRemoved = true
            val byPage = annotations.groupBy { it.pageIndex }
            val totalPagesToEdit = byPage.size.coerceAtLeast(1)
            var processed = 0

            byPage.forEach { (pageIdx, pageEdits) ->
                if (pageIdx in 0 until pd.numberOfPages) {
                    burnPageEdits(pd, pd.getPage(pageIdx), pageEdits)
                }
                processed++
                onProgress(processed.toFloat() / totalPagesToEdit)
            }
            pd.save(out)
        }
    }

    private fun burnPageEdits(doc: PDDocument, page: PDPage, edits: List<PdfEditAnnotation>) {
        val box = page.cropBox ?: page.mediaBox
        val rot = ((page.rotation % 360) + 360) % 360
        val visualWidth = if (rot == 90 || rot == 270) box.height else box.width
        val visualHeight = if (rot == 90 || rot == 270) box.width else box.height

        // Painter's order: 1) Whiteout/Redact & Text-replacement paper patches -> 2) Highlights -> 3) Pen -> 4) Text
        val boxes = edits.filterIsInstance<PdfBoxEdit>()
        val highlights = edits.filterIsInstance<PdfStrokeEdit>().filter { it.isHighlight }
        val strokes = edits.filterIsInstance<PdfStrokeEdit>().filter { !it.isHighlight }
        val texts = edits.filterIsInstance<PdfTextEdit>()

        PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
            // 1a. Whiteout / Redact solid boxes
            boxes.forEach { b ->
                fillVisualRect(cs, b.left, b.top, b.right, b.bottom, b.colorArgb, box, rot, padPt = 0f, visualWidth, visualHeight)
            }

            // 1b. Paper-matched cover patches for edited existing PDF text
            texts.filter { it.hasCoverPatch }.forEach { t ->
                fillVisualRect(
                    cs = cs,
                    left = t.coverLeft!!,
                    top = t.coverTop!!,
                    right = t.coverRight!!,
                    bottom = t.coverBottom!!,
                    colorArgb = t.coverBgArgb!!,
                    box = box,
                    rot = rot,
                    padPt = 2.0f,
                    visualWidth = visualWidth,
                    visualHeight = visualHeight
                )
            }

            // 2 & 3. Highlights & Freehand Pen / Signature strokes
            (highlights + strokes).forEach { s ->
                if (s.points.isEmpty()) return@forEach
                cs.saveGraphicsState()
                if (s.alpha < 0.99f) {
                    val gs = PDExtendedGraphicsState().apply {
                        setStrokingAlphaConstant(s.alpha.coerceIn(0.08f, 1f))
                        setNonStrokingAlphaConstant(s.alpha.coerceIn(0.08f, 1f))
                    }
                    cs.setGraphicsStateParameters(gs)
                }
                val lineWidth = (s.widthFraction * visualWidth).coerceIn(0.8f, 54f)
                setStrokeColor(cs, s.colorArgb)
                cs.setLineWidth(lineWidth)
                cs.setLineCapStyle(1) // Round cap
                cs.setLineJoinStyle(1) // Round join

                val first = visualToPdfPoint(s.points.first().x, s.points.first().y, box, rot)
                cs.moveTo(first.first, first.second)
                if (s.points.size == 1) {
                    cs.lineTo(first.first + 0.25f, first.second + 0.25f)
                } else {
                    for (i in 1 until s.points.size) {
                        val pt = visualToPdfPoint(s.points[i].x, s.points[i].y, box, rot)
                        cs.lineTo(pt.first, pt.second)
                    }
                }
                cs.stroke()
                cs.restoreGraphicsState()
            }

            // 4. Vector Text Overlays & Replaced Existing Text
            texts.forEach { t ->
                val cleanLines = t.text
                    .replace("\r\n", "\n")
                    .split('\n')
                    .map(::sanitizePdfText)
                    .filter { it.isNotEmpty() }
                if (cleanLines.isEmpty()) return@forEach

                val font = t.fontFamily.resolvePdfFont(bold = t.bold, italic = t.italic)
                val fontSize = t.resolvedFontSizePt(visualHeight)
                val lineStepNorm = (fontSize * 1.24f) / visualHeight.coerceAtLeast(1f)
                val angleRad = Math.toRadians(rot.toDouble())

                cs.saveGraphicsState()
                setFillColor(cs, t.colorArgb)
                cleanLines.forEachIndexed { lineIdx, line ->
                    val baselineNormY = (t.y + (fontSize * 0.84f) / visualHeight + lineIdx * lineStepNorm)
                        .coerceIn(0.01f, 0.99f)
                    val (pdfX, pdfY) = visualToPdfPoint(t.x, baselineNormY, box, rot)
                    cs.beginText()
                    cs.setFont(font, fontSize)
                    cs.setTextMatrix(Matrix.getRotateInstance(angleRad, pdfX, pdfY))
                    cs.showText(line)
                    cs.endText()
                }
                cs.restoreGraphicsState()
            }
        }
    }

    private fun fillVisualRect(
        cs: PDPageContentStream,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        colorArgb: Int,
        box: PDRectangle,
        rot: Int,
        padPt: Float,
        visualWidth: Float,
        visualHeight: Float
    ) {
        val padX = padPt / visualWidth.coerceAtLeast(1f)
        val padY = padPt / visualHeight.coerceAtLeast(1f)
        val l = (min(left, right) - padX).coerceIn(0f, 1f)
        val r = (max(left, right) + padX).coerceIn(0f, 1f)
        val t = (min(top, bottom) - padY).coerceIn(0f, 1f)
        val bt = (max(top, bottom) + padY).coerceIn(0f, 1f)
        val (p1x, p1y) = visualToPdfPoint(l, t, box, rot)
        val (p2x, p2y) = visualToPdfPoint(r, bt, box, rot)
        val rx = min(p1x, p2x)
        val ry = min(p1y, p2y)
        val rw = abs(p2x - p1x)
        val rh = abs(p2y - p1y)
        if (rw > 0.5f && rh > 0.5f) {
            cs.saveGraphicsState()
            setFillColor(cs, colorArgb)
            cs.addRect(rx, ry, rw, rh)
            cs.fill()
            cs.restoreGraphicsState()
        }
    }

    private fun setFillColor(cs: PDPageContentStream, argb: Int) {
        cs.setNonStrokingColor(
            ((argb ushr 16) and 0xFF) / 255f,
            ((argb ushr 8) and 0xFF) / 255f,
            (argb and 0xFF) / 255f
        )
    }

    private fun setStrokeColor(cs: PDPageContentStream, argb: Int) {
        cs.setStrokingColor(
            ((argb ushr 16) and 0xFF) / 255f,
            ((argb ushr 8) and 0xFF) / 255f,
            (argb and 0xFF) / 255f
        )
    }

    fun sanitizePdfText(raw: String): String =
        raw.map { ch -> if (ch.code in 32..126 || ch.code in 160..255) ch else ' ' }
            .joinToString("")
            .trimEnd()
}
