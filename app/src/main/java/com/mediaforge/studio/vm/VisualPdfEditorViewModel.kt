package com.mediaforge.studio.vm

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.LruCache
import androidx.lifecycle.viewModelScope
import com.mediaforge.studio.AppCoordinator
import com.mediaforge.studio.core.FileUtils
import com.mediaforge.studio.pdf.NormalizedPoint
import com.mediaforge.studio.pdf.PdfBoxEdit
import com.mediaforge.studio.pdf.PdfEditAnnotation
import com.mediaforge.studio.pdf.PdfEditorTool
import com.mediaforge.studio.pdf.PdfPageRenderer
import com.mediaforge.studio.pdf.PdfStrokeEdit
import com.mediaforge.studio.pdf.PdfTextEdit
import com.mediaforge.studio.pdf.PdfVisualEditorEngine
import com.mediaforge.studio.pdf.StrokeSizePreset
import com.mediaforge.studio.pdf.TextSizePreset
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Ink palette for pen/signature/text/highlight editing inside the visual PDF editor. */
enum class EditorInkColor(val label: String, val argb: Int) {
    BLACK("Hitam", 0xFF111827.toInt()),
    BLUE("Biru", 0xFF1D4ED8.toInt()),
    RED("Merah", 0xFFDC2626.toInt()),
    GREEN("Hijau", 0xFF047857.toInt())
}

@HiltViewModel
class VisualPdfEditorViewModel @Inject constructor(
    app: Application,
    coordinator: AppCoordinator
) : ToolViewModel(app, coordinator) {

    private val _source = MutableStateFlow<PdfSource?>(null)
    val source: StateFlow<PdfSource?> = _source

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage

    private val _pageBitmap = MutableStateFlow<Bitmap?>(null)
    val pageBitmap: StateFlow<Bitmap?> = _pageBitmap

    private val _pageAspectRatio = MutableStateFlow(0.707f)
    val pageAspectRatio: StateFlow<Float> = _pageAspectRatio

    private val _annotations = MutableStateFlow<List<PdfEditAnnotation>>(emptyList())
    val annotations: StateFlow<List<PdfEditAnnotation>> = _annotations

    private val _redoStack = MutableStateFlow<List<PdfEditAnnotation>>(emptyList())
    val canRedo: StateFlow<Boolean> = MutableStateFlow(false).also { flag ->
        viewModelScope.launch {
            _redoStack.collect { flag.value = it.isNotEmpty() }
        }
    }

    private val _activeTool = MutableStateFlow(PdfEditorTool.PEN)
    val activeTool: StateFlow<PdfEditorTool> = _activeTool

    private val _inkColor = MutableStateFlow(EditorInkColor.BLACK)
    val inkColor: StateFlow<EditorInkColor> = _inkColor

    private val _strokeSize = MutableStateFlow(StrokeSizePreset.MEDIUM)
    val strokeSize: StateFlow<StrokeSizePreset> = _strokeSize

    private val _textSize = MutableStateFlow(TextSizePreset.MEDIUM)
    val textSize: StateFlow<TextSizePreset> = _textSize

    private var renderer: PdfPageRenderer? = null
    private val bitmapCache = object : LruCache<Int, Bitmap>(6) {}

    fun pick(uri: Uri) {
        runTask("Membuka dokumen PDF…") {
            val loaded = PdfInputs.load(getApplication(), uri)
            closeRenderer()
            renderer = PdfPageRenderer(loaded.file)
            _source.value = loaded
            _annotations.value = emptyList()
            _redoStack.value = emptyList()
            _currentPage.value = 0
            renderPageInternal(0)
        }
    }

    fun selectTool(tool: PdfEditorTool) { _activeTool.value = tool }
    fun selectInkColor(color: EditorInkColor) { _inkColor.value = color }
    fun selectStrokeSize(size: StrokeSizePreset) { _strokeSize.value = size }
    fun selectTextSize(size: TextSizePreset) { _textSize.value = size }

    fun goToPage(index: Int) {
        val total = _source.value?.pageCount ?: return
        val clamped = index.coerceIn(0, (total - 1).coerceAtLeast(0))
        if (clamped == _currentPage.value && _pageBitmap.value != null) return
        _currentPage.value = clamped
        viewModelScope.launch(Dispatchers.Default) { renderPageInternal(clamped) }
    }

    fun prevPage() = goToPage(_currentPage.value - 1)
    fun nextPage() = goToPage(_currentPage.value + 1)

    fun addStroke(points: List<NormalizedPoint>) {
        if (points.isEmpty()) return
        val tool = _activeTool.value
        val isHighlight = tool == PdfEditorTool.HIGHLIGHT
        val edit = PdfStrokeEdit(
            pageIndex = _currentPage.value,
            points = points,
            colorArgb = if (isHighlight) 0xFFFACC15.toInt() else _inkColor.value.argb,
            widthFraction = if (isHighlight) 0.032f else _strokeSize.value.widthFraction,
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

    fun addText(text: String, nx: Float, ny: Float) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val edit = PdfTextEdit(
            pageIndex = _currentPage.value,
            x = nx.coerceIn(0.02f, 0.90f),
            y = ny.coerceIn(0.02f, 0.94f),
            text = trimmed,
            colorArgb = _inkColor.value.argb,
            heightFraction = _textSize.value.heightFraction,
            bold = true
        )
        pushAnnotation(edit)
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
            showError("Belum ada coretan, teks, atau sensor yang ditambahkan ke halaman PDF.")
            return
        }
        runTask("Menyimpan hasil edit PDF…", write = true) {
            val stem = "${FileUtils.baseName(src.name)}_edited"
            stagePdfOutput(
                defaultStem = stem,
                toolName = "Edit PDF",
                onSaved = { saved -> showInfo("Berhasil menyimpan ${saved.name} (${edits.size} anotasi permanen).") }
            ) { out ->
                PdfVisualEditorEngine.applyEdits(src.file, edits, out) { frac ->
                    setProgress("Menerapkan anotasi PDF…", frac)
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
}
