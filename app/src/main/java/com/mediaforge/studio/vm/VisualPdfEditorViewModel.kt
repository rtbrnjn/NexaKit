package com.mediaforge.studio.vm

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.util.LruCache
import androidx.lifecycle.viewModelScope
import com.mediaforge.studio.AppCoordinator
import com.mediaforge.studio.core.FileUtils
import com.mediaforge.studio.pdf.LocalOcrEngine
import com.mediaforge.studio.pdf.NormalizedPoint
import com.mediaforge.studio.pdf.PdfBoxEdit
import com.mediaforge.studio.pdf.PdfDetectedTextBlock
import com.mediaforge.studio.pdf.PdfEditAnnotation
import com.mediaforge.studio.pdf.PdfEditorTool
import com.mediaforge.studio.pdf.PdfFontFamily
import com.mediaforge.studio.pdf.PdfPageRenderer
import com.mediaforge.studio.pdf.PdfStrokeEdit
import com.mediaforge.studio.pdf.PdfTextEdit
import com.mediaforge.studio.pdf.PdfVisualEditorEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min

/** Ink palette for pen/signature/text/highlight editing inside the visual PDF editor. */
enum class EditorInkColor(val label: String, val argb: Int) {
    BLACK("Hitam", 0xFF111827.toInt()),
    BLUE("Biru", 0xFF1D4ED8.toInt()),
    RED("Merah", 0xFFDC2626.toInt()),
    GREEN("Hijau", 0xFF047857.toInt()),
    SLATE("Abu", 0xFF475569.toInt()),
    WHITE("Putih", 0xFFFFFFFF.toInt())
}

@HiltViewModel
class VisualPdfEditorViewModel @Inject constructor(
    app: Application,
    coordinator: AppCoordinator,
    private val ocr: LocalOcrEngine
) : ToolViewModel(app, coordinator) {

    private val _source = MutableStateFlow<PdfSource?>(null)
    val source: StateFlow<PdfSource?> = _source

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage

    private val _pageBitmap = MutableStateFlow<Bitmap?>(null)
    val pageBitmap: StateFlow<Bitmap?> = _pageBitmap

    private val _pageAspectRatio = MutableStateFlow(0.707f)
    val pageAspectRatio: StateFlow<Float> = _pageAspectRatio

    private val _pageDimensionsPt = MutableStateFlow(595f to 842f)
    val pageDimensionsPt: StateFlow<Pair<Float, Float>> = _pageDimensionsPt

    private val _detectedTextBlocks = MutableStateFlow<List<PdfDetectedTextBlock>>(emptyList())
    val detectedTextBlocks: StateFlow<List<PdfDetectedTextBlock>> = _detectedTextBlocks

    private val _detectingText = MutableStateFlow(false)
    val detectingText: StateFlow<Boolean> = _detectingText

    private val _annotations = MutableStateFlow<List<PdfEditAnnotation>>(emptyList())
    val annotations: StateFlow<List<PdfEditAnnotation>> = _annotations

    private val _redoStack = MutableStateFlow<List<PdfEditAnnotation>>(emptyList())
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo

    private val _activeTool = MutableStateFlow(PdfEditorTool.EDIT_TEXT)
    val activeTool: StateFlow<PdfEditorTool> = _activeTool

    private val _inkColor = MutableStateFlow(EditorInkColor.BLACK)
    val inkColor: StateFlow<EditorInkColor> = _inkColor

    /** Smooth pen thickness in PDF points (`1..24 pt`). */
    private val _penThicknessPt = MutableStateFlow(4.5f)
    val penThicknessPt: StateFlow<Float> = _penThicknessPt

    /** Smooth highlight thickness in PDF points (`8..36 pt`). */
    private val _highlightThicknessPt = MutableStateFlow(18f)
    val highlightThicknessPt: StateFlow<Float> = _highlightThicknessPt

    /** Default font family, size (pt), bold, italic for new text overlays. */
    private val _fontFamily = MutableStateFlow(PdfFontFamily.SANS)
    val fontFamily: StateFlow<PdfFontFamily> = _fontFamily

    private val _fontSizePt = MutableStateFlow(14f)
    val fontSizePt: StateFlow<Float> = _fontSizePt

    private val _textBold = MutableStateFlow(false)
    val textBold: StateFlow<Boolean> = _textBold

    private val _textItalic = MutableStateFlow(false)
    val textItalic: StateFlow<Boolean> = _textItalic

    /** Reusable saved signature strokes normalized in local `[0..1] x [0..1]` box. */
    private val _hasSavedSignature = MutableStateFlow(false)
    val hasSavedSignature: StateFlow<Boolean> = _hasSavedSignature
    private var savedSignatureStrokes: List<List<NormalizedPoint>> = emptyList()

    private var renderer: PdfPageRenderer? = null
    private val bitmapCache = object : LruCache<Int, Bitmap>(6) {}
    private val textBlockCache = HashMap<Int, List<PdfDetectedTextBlock>>()

    init {
        viewModelScope.launch {
            _redoStack.collect { _canRedo.value = it.isNotEmpty() }
        }
        viewModelScope.launch(Dispatchers.IO) {
            savedSignatureStrokes = loadSavedSignatureFromDisk()
            _hasSavedSignature.value = savedSignatureStrokes.isNotEmpty()
        }
    }

    fun pick(uri: Uri) {
        runTask("Membuka dokumen PDF…") {
            val loaded = PdfInputs.load(getApplication(), uri)
            closeRenderer()
            textBlockCache.clear()
            renderer = PdfPageRenderer(loaded.file)
            _source.value = loaded
            _annotations.value = emptyList()
            _redoStack.value = emptyList()
            _detectedTextBlocks.value = emptyList()
            _currentPage.value = 0
            renderPageInternal(0)
            detectTextBlocksForPage(loaded.file, 0)
        }
    }

    /** Unloads the currently selected PDF completely and resets back to the empty picker. */
    fun clearDocument() {
        closeRenderer()
        textBlockCache.clear()
        _source.value = null
        _annotations.value = emptyList()
        _redoStack.value = emptyList()
        _detectedTextBlocks.value = emptyList()
        _currentPage.value = 0
        dismissMessage()
    }

    fun selectTool(tool: PdfEditorTool) { _activeTool.value = tool }
    fun selectInkColor(color: EditorInkColor) { _inkColor.value = color }
    fun setPenThicknessPt(pt: Float) { _penThicknessPt.value = pt.coerceIn(1f, 24f) }
    fun setHighlightThicknessPt(pt: Float) { _highlightThicknessPt.value = pt.coerceIn(8f, 36f) }
    fun setFontFamily(family: PdfFontFamily) { _fontFamily.value = family }
    fun setFontSizePt(pt: Float) { _fontSizePt.value = pt.coerceIn(8f, 48f) }
    fun setTextBold(bold: Boolean) { _textBold.value = bold }
    fun setTextItalic(italic: Boolean) { _textItalic.value = italic }

    fun goToPage(index: Int) {
        val src = _source.value ?: return
        val clamped = index.coerceIn(0, (src.pageCount - 1).coerceAtLeast(0))
        if (clamped == _currentPage.value && _pageBitmap.value != null) return
        _currentPage.value = clamped
        viewModelScope.launch(Dispatchers.Default) {
            renderPageInternal(clamped)
            detectTextBlocksForPage(src.file, clamped)
        }
    }

    fun prevPage() = goToPage(_currentPage.value - 1)
    fun nextPage() = goToPage(_currentPage.value + 1)

    fun addStroke(points: List<NormalizedPoint>) {
        if (points.isEmpty()) return
        val tool = _activeTool.value
        val isHighlight = tool == PdfEditorTool.HIGHLIGHT
        val pageW = _pageDimensionsPt.value.first.coerceAtLeast(100f)
        val widthPt = if (isHighlight) _highlightThicknessPt.value else _penThicknessPt.value
        val edit = PdfStrokeEdit(
            pageIndex = _currentPage.value,
            points = points,
            colorArgb = if (isHighlight) 0xFFFACC15.toInt() else _inkColor.value.argb,
            widthFraction = (widthPt / pageW).coerceIn(0.0015f, 0.08f),
            alpha = if (isHighlight) 0.36f else 1f,
            isHighlight = isHighlight
        )
        pushAnnotation(edit)
    }

    fun addBox(left: Float, top: Float, right: Float, bottom: Float) {
        val isWhiteout = _activeTool.value == PdfEditorTool.WHITEOUT
        val edit = PdfBoxEdit(
            pageIndex = _currentPage.value,
            left = left.coerceIn(0f, 1f),
            top = top.coerceIn(0f, 1f),
            right = right.coerceIn(0f, 1f),
            bottom = bottom.coerceIn(0f, 1f),
            colorArgb = if (isWhiteout) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        )
        pushAnnotation(edit)
    }

    fun addText(
        text: String,
        nx: Float,
        ny: Float,
        fontFamily: PdfFontFamily = _fontFamily.value,
        fontSizePt: Float = _fontSizePt.value,
        bold: Boolean = _textBold.value,
        italic: Boolean = _textItalic.value,
        colorArgb: Int = _inkColor.value.argb
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val pageH = _pageDimensionsPt.value.second.coerceAtLeast(200f)
        val edit = PdfTextEdit(
            pageIndex = _currentPage.value,
            x = nx.coerceIn(0.01f, 0.90f),
            y = ny.coerceIn(0.01f, 0.94f),
            text = trimmed,
            colorArgb = colorArgb,
            heightFraction = (fontSizePt / pageH).coerceIn(0.01f, 0.08f),
            fontSizePt = fontSizePt.coerceIn(8f, 48f),
            fontFamily = fontFamily,
            bold = bold,
            italic = italic
        )
        pushAnnotation(edit)
    }

    /**
     * Replaces or erases an existing detected PDF text line in-place by sampling the surrounding
     * paper color from the rendered page bitmap and writing the styled replacement vector text on top.
     */
    fun applyExistingTextEdit(
        block: PdfDetectedTextBlock,
        newText: String,
        fontFamily: PdfFontFamily,
        fontSizePt: Float,
        bold: Boolean,
        italic: Boolean,
        colorArgb: Int
    ) {
        val pageH = _pageDimensionsPt.value.second.coerceAtLeast(200f)
        val coverBg = samplePaperColorAround(
            bitmap = _pageBitmap.value,
            left = block.left,
            top = block.top,
            right = block.right,
            bottom = block.bottom
        )
        val trimmed = newText.trim()
        val existingIdx = _annotations.value.indexOfLast {
            it is PdfTextEdit && it.pageIndex == block.pageIndex && it.sourceBlockId == block.id
        }
        val replacement = PdfTextEdit(
            id = if (existingIdx >= 0) _annotations.value[existingIdx].id else System.nanoTime(),
            pageIndex = block.pageIndex,
            x = block.left.coerceIn(0.01f, 0.92f),
            y = block.top.coerceIn(0.01f, 0.94f),
            text = trimmed,
            colorArgb = colorArgb,
            heightFraction = (fontSizePt / pageH).coerceIn(0.01f, 0.08f),
            fontSizePt = fontSizePt.coerceIn(8f, 48f),
            fontFamily = fontFamily,
            bold = bold,
            italic = italic,
            sourceBlockId = block.id,
            coverLeft = block.left,
            coverTop = block.top,
            coverRight = block.right,
            coverBottom = block.bottom,
            coverBgArgb = coverBg
        )
        if (existingIdx >= 0) {
            _annotations.update { list ->
                list.toMutableList().apply { set(existingIdx, replacement) }
            }
            _redoStack.value = emptyList()
        } else {
            pushAnnotation(replacement)
        }
    }

    /** Updates text content and typography styling of an existing placed or edited [PdfTextEdit]. */
    fun updateTextEdit(
        id: Long,
        newText: String,
        fontFamily: PdfFontFamily,
        fontSizePt: Float,
        bold: Boolean,
        italic: Boolean,
        colorArgb: Int
    ) {
        val pageH = _pageDimensionsPt.value.second.coerceAtLeast(200f)
        val trimmed = newText.trim()
        _annotations.update { list ->
            list.mapNotNull { item ->
                if (item is PdfTextEdit && item.id == id) {
                    if (trimmed.isEmpty() && !item.hasCoverPatch) {
                        null
                    } else {
                        item.copy(
                            text = trimmed,
                            fontFamily = fontFamily,
                            fontSizePt = fontSizePt.coerceIn(8f, 48f),
                            heightFraction = (fontSizePt / pageH).coerceIn(0.01f, 0.08f),
                            bold = bold,
                            italic = italic,
                            colorArgb = colorArgb
                        )
                    }
                } else item
            }
        }
    }

    fun moveText(id: Long, dxNorm: Float, dyNorm: Float) {
        _annotations.update { list ->
            list.map { item ->
                if (item is PdfTextEdit && item.id == id) {
                    item.copy(
                        x = (item.x + dxNorm).coerceIn(0.01f, 0.92f),
                        y = (item.y + dyNorm).coerceIn(0.01f, 0.95f)
                    )
                } else item
            }
        }
    }

    fun deleteAnnotation(id: Long) {
        _annotations.update { list -> list.filterNot { it.id == id } }
    }

    /** Saves the current page's pen strokes as a reusable offline vector signature (`TTD Tersimpan`). */
    fun saveCurrentPageStrokesAsSignature() {
        val page = _currentPage.value
        val penStrokes = _annotations.value
            .filterIsInstance<PdfStrokeEdit>()
            .filter { it.pageIndex == page && !it.isHighlight && it.points.isNotEmpty() }
        if (penStrokes.isEmpty()) {
            showError("Gambar tanda tangan dengan alat Coret / TTD terlebih dahulu sebelum disimpan.")
            return
        }
        val normalized = normalizeSignatureStrokes(penStrokes.map { it.points })
        savedSignatureStrokes = normalized
        _hasSavedSignature.value = normalized.isNotEmpty()
        viewModelScope.launch(Dispatchers.IO) {
            saveSignatureToDisk(normalized)
        }
        showInfo("Tanda tangan berhasil disimpan! Gunakan tombol \"Tempel TTD\" di dokumen mana saja.")
    }

    /** Stamps the saved reusable signature onto the current PDF page using active ink color & thickness. */
    fun stampSavedSignature(centerX: Float = 0.68f, centerY: Float = 0.78f, widthNorm: Float = 0.26f) {
        if (savedSignatureStrokes.isEmpty()) {
            showError("Belum ada TTD tersimpan. Coret tanda tangan lalu ketuk Simpan TTD.")
            return
        }
        val aspect = _pageAspectRatio.value.coerceIn(0.45f, 2f)
        val heightNorm = (widthNorm * 0.48f * aspect).coerceIn(0.05f, 0.20f)
        val left = (centerX - widthNorm * 0.5f).coerceIn(0.04f, 0.96f - widthNorm)
        val top = (centerY - heightNorm * 0.5f).coerceIn(0.04f, 0.96f - heightNorm)
        val pageW = _pageDimensionsPt.value.first.coerceAtLeast(100f)
        val widthFrac = (_penThicknessPt.value / pageW).coerceIn(0.002f, 0.03f)

        val stamped = savedSignatureStrokes.map { stroke ->
            PdfStrokeEdit(
                pageIndex = _currentPage.value,
                points = stroke.map { pt -> NormalizedPoint(left + pt.x * widthNorm, top + pt.y * heightNorm) },
                colorArgb = _inkColor.value.argb,
                widthFraction = widthFrac,
                alpha = 1f,
                isHighlight = false
            )
        }
        _annotations.update { it + stamped }
        _redoStack.value = emptyList()
        showInfo("TTD tersimpan ditempel di halaman ${_currentPage.value + 1}.")
    }

    fun clearSavedSignature() {
        savedSignatureStrokes = emptyList()
        _hasSavedSignature.value = false
        viewModelScope.launch(Dispatchers.IO) {
            signatureFile().delete()
        }
        showInfo("TTD tersimpan dihapus.")
    }

    fun undo() {
        val page = _currentPage.value
        val list = _annotations.value
        val idx = list.indexOfLast { it.pageIndex == page }
        if (idx < 0) return
        val removed = list[idx]
        _annotations.value = list.toMutableList().apply { removeAt(idx) }
        _redoStack.update { it + removed }
    }

    fun redo() {
        val stack = _redoStack.value
        if (stack.isEmpty()) return
        val restored = stack.last()
        _redoStack.value = stack.dropLast(1)
        _annotations.update { it + restored }
        if (restored.pageIndex != _currentPage.value) goToPage(restored.pageIndex)
    }

    fun clearCurrentPage() {
        val page = _currentPage.value
        _annotations.update { list -> list.filterNot { it.pageIndex == page } }
        _redoStack.update { list -> list.filterNot { it.pageIndex == page } }
    }

    fun saveEditedPdf() {
        val src = _source.value ?: return
        val edits = _annotations.value
        if (edits.isEmpty()) {
            showError("Belum ada edit teks, coretan, atau sensor yang ditambahkan ke halaman PDF.")
            return
        }
        runTask("Menyimpan hasil edit PDF…", write = true) {
            val stem = "${FileUtils.baseName(src.name)}_edited"
            stagePdfOutput(
                defaultStem = stem,
                toolName = "Edit PDF",
                onSaved = { saved -> showInfo("Berhasil menyimpan ${saved.name} (${edits.size} perubahan permanen).") }
            ) { out ->
                PdfVisualEditorEngine.applyEdits(src.file, edits, out) { frac ->
                    setProgress("Menerapkan perubahan PDF…", frac)
                }
            }
        }
    }

    private fun pushAnnotation(edit: PdfEditAnnotation) {
        _annotations.update { it + edit }
        _redoStack.value = emptyList()
    }

    private suspend fun renderPageInternal(index: Int) = withContext(Dispatchers.Default) {
        val r = renderer ?: return@withContext
        val (wPt, hPt) = runCatching { r.pageSize(index) }.getOrDefault(595 to 842)
        _pageDimensionsPt.value = wPt.toFloat() to hPt.toFloat()
        _pageAspectRatio.value = (wPt.toFloat() / hPt.coerceAtLeast(1).toFloat()).coerceIn(0.45f, 2.2f)
        val cached = bitmapCache.get(index)
        if (cached != null && !cached.isRecycled) {
            _pageBitmap.value = cached
            return@withContext
        }
        val rendered = runCatching { r.renderToWidthAdaptive(index, widthPx = 1080, maxHeightPx = 1920) }.getOrNull()
        if (rendered != null) {
            bitmapCache.put(index, rendered)
            _pageBitmap.value = rendered
        }
    }

    private suspend fun detectTextBlocksForPage(file: File, pageIndex: Int) {
        textBlockCache[pageIndex]?.let {
            if (_currentPage.value == pageIndex) _detectedTextBlocks.value = it
            return
        }
        _detectingText.value = true
        try {
            val pdfBlocks = withContext(Dispatchers.IO) {
                PdfVisualEditorEngine.extractEditableTextBlocks(file, pageIndex)
            }
            val resolved = if (pdfBlocks.isNotEmpty()) {
                pdfBlocks
            } else {
                val bmp = _pageBitmap.value
                if (bmp != null && !bmp.isRecycled) {
                    ocr.detectEditableLines(bmp, pageIndex, _pageDimensionsPt.value.second)
                } else emptyList()
            }
            textBlockCache[pageIndex] = resolved
            if (_currentPage.value == pageIndex) {
                _detectedTextBlocks.value = resolved
            }
        } finally {
            _detectingText.value = false
        }
    }

    private fun signatureFile(): File = File(getApplication<Application>().filesDir, "docpix_saved_signature.json")

    private fun saveSignatureToDisk(strokes: List<List<NormalizedPoint>>) {
        runCatching {
            val root = JSONArray()
            strokes.forEach { stroke ->
                val arr = JSONArray()
                stroke.forEach { pt ->
                    arr.put(JSONObject().put("x", pt.x.toDouble()).put("y", pt.y.toDouble()))
                }
                root.put(arr)
            }
            signatureFile().writeText(root.toString())
        }
    }

    private fun loadSavedSignatureFromDisk(): List<List<NormalizedPoint>> = runCatching {
        val f = signatureFile()
        if (!f.exists()) return@runCatching emptyList()
        val root = JSONArray(f.readText())
        buildList {
            for (i in 0 until root.length()) {
                val arr = root.getJSONArray(i)
                val pts = ArrayList<NormalizedPoint>(arr.length())
                for (j in 0 until arr.length()) {
                    val o = arr.getJSONObject(j)
                    pts += NormalizedPoint(o.getDouble("x").toFloat(), o.getDouble("y").toFloat())
                }
                if (pts.isNotEmpty()) add(pts)
            }
        }
    }.getOrDefault(emptyList())

    private fun closeRenderer() {
        bitmapCache.evictAll()
        _pageBitmap.value = null
        renderer?.close()
        renderer = null
    }

    override fun onCleared() {
        closeRenderer()
        super.onCleared()
    }

    companion object {
        /** Normalizes arbitrary multi-stroke coordinates into `[0..1] x [0..1]` for reusable signatures. */
        internal fun normalizeSignatureStrokes(strokes: List<List<NormalizedPoint>>): List<List<NormalizedPoint>> {
            val all = strokes.flatten()
            if (all.isEmpty()) return emptyList()
            val minX = all.minOf { it.x }
            val maxX = all.maxOf { it.x }
            val minY = all.minOf { it.y }
            val maxY = all.maxOf { it.y }
            val spanX = max(maxX - minX, 0.01f)
            val spanY = max(maxY - minY, 0.01f)
            return strokes.map { s ->
                s.map { p -> NormalizedPoint((p.x - minX) / spanX, (p.y - minY) / spanY) }
            }
        }

        /** Samples edge pixels around a text box so the cover patch seamlessly matches the PDF paper color. */
        internal fun samplePaperColorAround(
            bitmap: Bitmap?,
            left: Float,
            top: Float,
            right: Float,
            bottom: Float
        ): Int {
            if (bitmap == null || bitmap.isRecycled || bitmap.width < 8 || bitmap.height < 8) {
                return AndroidColor.WHITE
            }
            val w = bitmap.width
            val h = bitmap.height
            val lx = ((left * w).toInt() - 3).coerceIn(0, w - 1)
            val rx = ((right * w).toInt() + 3).coerceIn(0, w - 1)
            val ty = ((top * h).toInt() - 3).coerceIn(0, h - 1)
            val by = ((bottom * h).toInt() + 3).coerceIn(0, h - 1)
            val mx = ((lx + rx) / 2).coerceIn(0, w - 1)
            val my = ((ty + by) / 2).coerceIn(0, h - 1)

            val coords = listOf(
                lx to ty, mx to ty, rx to ty,
                lx to by, mx to by, rx to by,
                lx to my, rx to my
            )
            val rs = ArrayList<Int>(coords.size)
            val gs = ArrayList<Int>(coords.size)
            val bs = ArrayList<Int>(coords.size)
            coords.forEach { (px, py) ->
                val c = bitmap.getPixel(px, py)
                rs += AndroidColor.red(c)
                gs += AndroidColor.green(c)
                bs += AndroidColor.blue(c)
            }
            rs.sort(); gs.sort(); bs.sort()
            val mid = rs.size / 2
            return AndroidColor.rgb(rs[mid], gs[mid], bs[mid])
        }
    }
}
