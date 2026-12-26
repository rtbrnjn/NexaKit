package com.mediaforge.studio.pdf

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState
import com.tom_roush.pdfbox.util.Matrix
import java.io.File
import java.io.OutputStream
import kotlin.math.max
import kotlin.math.min

/** Normalized point in upright visual page space: x in [0, 1] left→right, y in [0, 1] top→bottom. */
data class NormalizedPoint(val x: Float, val y: Float)

enum class PdfEditorTool(val label: String) {
    PEN("Coret / TTD"),
    TEXT("Teks"),
    HIGHLIGHT("Stabilo"),
    WHITEOUT("Tipe-X"),
    REDACT("Sensor")
}

enum class StrokeSizePreset(val label: String, val widthFraction: Float) {
    THIN("Tipis", 0.0042f),
    MEDIUM("Sedang", 0.0078f),
    THICK("Tebal", 0.0135f)
}

enum class TextSizePreset(val label: String, val heightFraction: Float) {
    SMALL("Kecil", 0.017f),
    MEDIUM("Sedang", 0.024f),
    LARGE("Besar", 0.033f)
}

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

data class PdfTextEdit(
    override val id: Long = System.nanoTime(),
    override val pageIndex: Int,
    val x: Float,
    val y: Float,
    val text: String,
    val colorArgb: Int,
    val heightFraction: Float,
    val bold: Boolean = true
) : PdfEditAnnotation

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
 * Pure offline PDFBox burn-in engine for [PdfEditAnnotation] items (whiteout/redact boxes,
 * translucent highlight strokes, pen/signature paths, and movable text overlays).
 */
object PdfVisualEditorEngine {

    fun applyEdits(
        source: File,
        annotations: List<PdfEditAnnotation>,
        out: OutputStream,
        onProgress: (Float) -> Unit = {}
    ) {
        if (annotations.isEmpty()) throw PdfException("Tambahkan minimal satu coretan, teks, atau sensor terlebih dahulu.")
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

        // Painter's order: 1) Whiteout/Redact boxes -> 2) Highlights -> 3) Pen/Signatures -> 4) Text
        val boxes = edits.filterIsInstance<PdfBoxEdit>()
        val highlights = edits.filterIsInstance<PdfStrokeEdit>().filter { it.isHighlight }
        val strokes = edits.filterIsInstance<PdfStrokeEdit>().filter { !it.isHighlight }
        val texts = edits.filterIsInstance<PdfTextEdit>()

        PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
            // 1. Whiteout / Redact solid boxes
            boxes.forEach { b ->
                val l = min(b.left, b.right).coerceIn(0f, 1f)
                val r = max(b.left, b.right).coerceIn(0f, 1f)
                val t = min(b.top, b.bottom).coerceIn(0f, 1f)
                val bt = max(b.top, b.bottom).coerceIn(0f, 1f)
                val (p1x, p1y) = visualToPdfPoint(l, t, box, rot)
                val (p2x, p2y) = visualToPdfPoint(r, bt, box, rot)
                val rx = min(p1x, p2x)
                val ry = min(p1y, p2y)
                val rw = kotlin.math.abs(p2x - p1x)
                val rh = kotlin.math.abs(p2y - p1y)
                if (rw > 0.5f && rh > 0.5f) {
                    cs.saveGraphicsState()
                    setFillColor(cs, b.colorArgb)
                    cs.addRect(rx, ry, rw, rh)
                    cs.fill()
                    cs.restoreGraphicsState()
                }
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
                val lineWidth = (s.widthFraction * visualWidth).coerceIn(0.8f, 48f)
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

            // 4. Draggable Text overlays
            texts.forEach { t ->
                val cleanLines = t.text
                    .replace("\r\n", "\n")
                    .split('\n')
                    .map(::sanitizePdfText)
                    .filter { it.isNotEmpty() }
                if (cleanLines.isEmpty()) return@forEach

                val font = if (t.bold) PDType1Font.HELVETICA_BOLD else PDType1Font.HELVETICA
                val fontSize = (t.heightFraction * visualHeight).coerceIn(8f, 72f)
                val lineStepNorm = (fontSize * 1.28f) / visualHeight.coerceAtLeast(1f)
                val angleRad = Math.toRadians(rot.toDouble())

                cs.saveGraphicsState()
                setFillColor(cs, t.colorArgb)
                cleanLines.forEachIndexed { lineIdx, line ->
                    // Baseline sits ~0.82 * fontSize below visual top anchor
                    val baselineNormY = (t.y + (fontSize * 0.85f) / visualHeight + lineIdx * lineStepNorm)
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
