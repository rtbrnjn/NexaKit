package com.mediaforge.studio.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.mediaforge.studio.core.BitmapUtils
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDDocumentInformation
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import java.io.ByteArrayInputStream
import java.io.File
import java.io.OutputStream
import kotlin.math.max
import kotlin.math.min

data class PdfMetadataInfo(
    val title: String = "",
    val author: String = "",
    val subject: String = "",
    val keywords: String = "",
    val creator: String = "",
    val producer: String = ""
)

enum class DiffLineKind { UNCHANGED, ADDED, REMOVED }

data class PdfDiffLine(val kind: DiffLineKind, val text: String)

data class PdfDiffSummary(
    val addedCount: Int,
    val removedCount: Int,
    val unchangedCount: Int,
    val lines: List<PdfDiffLine>
)

/**
 * Offline PDF power utilities:
 * 1. Page Reorder + Rotate + Delete (`organizePages`)
 * 2. Margin Cropping (`cropMargins`)
 * 3. Grayscale / Ink-Saver Print Conversion (`convertToGrayscale`)
 * 4. Text Diff Comparison between 2 PDFs (`comparePdfs` / `diffLines`)
 * 5. Metadata Inspector, Editor & Privacy Stripper (`readMetadata` / `writeMetadata`)
 */
object PdfPowerTools {

    /** Rebuilds a PDF using [orderedOriginalIndices] (0-based) with optional clockwise [rotations]. */
    fun organizePages(
        source: File,
        orderedOriginalIndices: List<Int>,
        rotations: Map<Int, Int>,
        out: OutputStream
    ) {
        if (orderedOriginalIndices.isEmpty()) throw PdfException("Minimal satu halaman harus dipertahankan.")
        PDDocument.load(source).use { doc ->
            if (doc.isEncrypted) doc.isAllSecurityToBeRemoved = true
            val selected = orderedOriginalIndices
                .filter { it in 0 until doc.numberOfPages }
                .map { origIdx -> doc.getPage(origIdx) to (rotations[origIdx] ?: 0) }
            if (selected.isEmpty()) throw PdfException("Tidak ada halaman valid untuk disimpan.")

            for (i in doc.numberOfPages - 1 downTo 0) {
                doc.removePage(i)
            }
            selected.forEach { (page, extra) ->
                if (extra != 0) {
                    page.rotation = ((page.rotation + extra) % 360 + 360) % 360
                }
                doc.addPage(page)
            }
            doc.save(out)
        }
    }

    /**
     * Crops visual margins (`0f..0.40f` each side) across selected [pageRange] (`"all"` or `"1-3, 5"`),
     * properly mapping upright visual margins onto unrotated PDFBox `cropBox` & `mediaBox`.
     */
    fun cropMargins(
        source: File,
        leftFrac: Float,
        topFrac: Float,
        rightFrac: Float,
        bottomFrac: Float,
        pageRange: String = "all",
        out: OutputStream
    ) {
        val l = leftFrac.coerceIn(0f, 0.42f)
        val t = topFrac.coerceIn(0f, 0.42f)
        val r = rightFrac.coerceIn(0f, 0.42f)
        val b = bottomFrac.coerceIn(0f, 0.42f)
        if (l + r >= 0.85f || t + b >= 0.85f) {
            throw PdfException("Margin potong terlalu besar — sisakan minimal 15% area halaman.")
        }
        PDDocument.load(source).use { doc ->
            if (doc.isEncrypted) doc.isAllSecurityToBeRemoved = true
            val indices = PdfEngine.parseRanges(pageRange.ifBlank { "all" }, doc.numberOfPages)
            indices.forEach { idx ->
                val page = doc.getPage(idx)
                val box = page.cropBox ?: page.mediaBox
                val rot = ((page.rotation % 360) + 360) % 360
                val (p1x, p1y) = visualToPdfPoint(l, t, box, rot)
                val (p2x, p2y) = visualToPdfPoint(1f - r, 1f - b, box, rot)
                val newBox = PDRectangle(
                    min(p1x, p2x),
                    min(p1y, p2y),
                    kotlin.math.abs(p2x - p1x).coerceAtLeast(36f),
                    kotlin.math.abs(p2y - p1y).coerceAtLeast(36f)
                )
                page.cropBox = newBox
                page.mediaBox = newBox
            }
            doc.save(out)
        }
    }

    /**
     * Converts every page of [source] to crisp grayscale (with optional [highContrastInkSaver]
     * boost that cleans gray scan backgrounds to pure white to save printer ink).
     */
    fun convertToGrayscale(
        source: File,
        dpi: Int = 150,
        highContrastInkSaver: Boolean = true,
        out: OutputStream,
        onProgress: (Float) -> Unit = {}
    ) {
        PdfPageRenderer(source).use { renderer ->
            val total = renderer.pageCount.coerceAtLeast(1)
            PDDocument().use { dst ->
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    val sat = ColorMatrix().apply { setSaturation(0f) }
                    if (highContrastInkSaver) {
                        val c = 1.32f
                        val shift = (-0.5f * c + 0.5f) * 255f + 16f
                        val boost = ColorMatrix(
                            floatArrayOf(
                                c, 0f, 0f, 0f, shift,
                                0f, c, 0f, 0f, shift,
                                0f, 0f, c, 0f, shift,
                                0f, 0f, 0f, 1f, 0f
                            )
                        )
                        sat.postConcat(boost)
                    }
                    colorFilter = ColorMatrixColorFilter(sat)
                }

                for (i in 0 until renderer.pageCount) {
                    val (wPt, hPt) = renderer.pageSize(i)
                    val colorBmp = renderer.renderAtDpi(i, dpi, maxSide = 2200)
                    val grayBmp = Bitmap.createBitmap(colorBmp.width, colorBmp.height, Bitmap.Config.ARGB_8888)
                    try {
                        Canvas(grayBmp).drawBitmap(colorBmp, 0f, 0f, paint)
                        colorBmp.recycle()

                        val jpegBytes = BitmapUtils.jpegBytes(grayBmp, 82)
                        val page = PDPage(PDRectangle(wPt.toFloat(), hPt.toFloat()))
                        dst.addPage(page)
                        val img = JPEGFactory.createFromStream(dst, ByteArrayInputStream(jpegBytes))
                        PDPageContentStream(dst, page).use { cs ->
                            cs.drawImage(img, 0f, 0f, wPt.toFloat(), hPt.toFloat())
                        }
                    } finally {
                        if (!colorBmp.isRecycled) colorBmp.recycle()
                        if (!grayBmp.isRecycled) grayBmp.recycle()
                    }
                    onProgress((i + 1f) / total)
                }
                dst.save(out)
            }
        }
    }

    /** Extracts text from two PDFs and computes a clean line-by-line diff offline. */
    fun comparePdfs(fileA: File, fileB: File): PdfDiffSummary {
        val textA = PdfEngine.extractText(fileA, "all", maxChars = 40_000).text
        val textB = PdfEngine.extractText(fileB, "all", maxChars = 40_000).text
        val linesA = normalizeForDiff(textA)
        val linesB = normalizeForDiff(textB)
        return diffLines(linesA, linesB)
    }

    private fun normalizeForDiff(text: String): List<String> =
        text.replace("\r\n", "\n")
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    /** Pure LCS line diff algorithm bounded cleanly for instant mobile execution. */
    fun diffLines(linesA: List<String>, linesB: List<String>, maxLinesPerSide: Int = 350): PdfDiffSummary {
        val a = linesA.take(maxLinesPerSide)
        val b = linesB.take(maxLinesPerSide)
        val n = a.size
        val m = b.size
        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) {
            for (j in m - 1 downTo 0) {
                dp[i][j] = if (a[i] == b[j]) {
                    dp[i + 1][j + 1] + 1
                } else {
                    max(dp[i + 1][j], dp[i][j + 1])
                }
            }
        }
        val out = ArrayList<PdfDiffLine>(n + m)
        var i = 0
        var j = 0
        var added = 0
        var removed = 0
        var unchanged = 0
        while (i < n && j < m) {
            when {
                a[i] == b[j] -> {
                    out += PdfDiffLine(DiffLineKind.UNCHANGED, a[i])
                    unchanged++
                    i++; j++
                }
                dp[i + 1][j] >= dp[i][j + 1] -> {
                    out += PdfDiffLine(DiffLineKind.REMOVED, a[i])
                    removed++
                    i++
                }
                else -> {
                    out += PdfDiffLine(DiffLineKind.ADDED, b[j])
                    added++
                    j++
                }
            }
        }
        while (i < n) {
            out += PdfDiffLine(DiffLineKind.REMOVED, a[i++])
            removed++
        }
        while (j < m) {
            out += PdfDiffLine(DiffLineKind.ADDED, b[j++])
            added++
        }
        return PdfDiffSummary(added, removed, unchanged, out)
    }

    /** Reads identifying metadata fields from a PDF document. */
    fun readMetadata(source: File): PdfMetadataInfo = PDDocument.load(source).use { doc ->
        if (doc.isEncrypted) doc.isAllSecurityToBeRemoved = true
        val info = doc.documentInformation
        PdfMetadataInfo(
            title = info?.title.orEmpty(),
            author = info?.author.orEmpty(),
            subject = info?.subject.orEmpty(),
            keywords = info?.keywords.orEmpty(),
            creator = info?.creator.orEmpty(),
            producer = info?.producer.orEmpty()
        )
    }

    /** Updates PDF metadata fields or strips ALL metadata & XMP XML when [clearAll] is `true`. */
    fun writeMetadata(
        source: File,
        meta: PdfMetadataInfo,
        clearAll: Boolean,
        out: OutputStream
    ) {
        PDDocument.load(source).use { doc ->
            if (doc.isEncrypted) doc.isAllSecurityToBeRemoved = true
            val info = PDDocumentInformation()
            if (clearAll) {
                info.title = null
                info.author = null
                info.subject = null
                info.keywords = null
                info.creator = null
                info.producer = null
                info.creationDate = null
                info.modificationDate = null
                doc.documentCatalog.metadata = null
            } else {
                info.title = meta.title.trim().ifEmpty { null }
                info.author = meta.author.trim().ifEmpty { null }
                info.subject = meta.subject.trim().ifEmpty { null }
                info.keywords = meta.keywords.trim().ifEmpty { null }
                info.creator = meta.creator.trim().ifEmpty { null }
                info.producer = meta.producer.trim().ifEmpty { null }
            }
            doc.documentInformation = info
            doc.save(out)
        }
    }
}
