package com.mediaforge.studio.vm

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import com.mediaforge.studio.AppCoordinator
import com.mediaforge.studio.core.FileUtils
import com.mediaforge.studio.pdf.PdfDiffSummary
import com.mediaforge.studio.pdf.PdfMetadataInfo
import com.mediaforge.studio.pdf.PdfPageRenderer
import com.mediaforge.studio.pdf.PdfPowerTools
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject

// ============================================================ Crop Margins PDF

@HiltViewModel
class CropPdfViewModel @Inject constructor(
    app: Application,
    coordinator: AppCoordinator
) : ToolViewModel(app, coordinator) {

    private val _source = MutableStateFlow<PdfSource?>(null)
    val source: StateFlow<PdfSource?> = _source

    private val _preview = MutableStateFlow<Bitmap?>(null)
    val preview: StateFlow<Bitmap?> = _preview

    private val _left = MutableStateFlow(0.06f)
    val left: StateFlow<Float> = _left
    private val _top = MutableStateFlow(0.06f)
    val top: StateFlow<Float> = _top
    private val _right = MutableStateFlow(0.06f)
    val right: StateFlow<Float> = _right
    private val _bottom = MutableStateFlow(0.06f)
    val bottom: StateFlow<Float> = _bottom
    private val _pageRange = MutableStateFlow("all")
    val pageRange: StateFlow<String> = _pageRange

    fun pick(uri: Uri) {
        runTask("Membuka PDF…") {
            val loaded = PdfInputs.load(getApplication(), uri)
            val bmp = withContext(Dispatchers.Default) {
                runCatching {
                    PdfPageRenderer(loaded.file).use { it.renderToWidthAdaptive(0, 720, 1100) }
                }.getOrNull()
            }
            _preview.value?.let { if (!it.isRecycled) it.recycle() }
            _preview.value = bmp
            _source.value = loaded
        }
    }

    fun clear() {
        _preview.value?.let { if (!it.isRecycled) it.recycle() }
        _preview.value = null
        _source.value = null
    }

    fun setLeft(v: Float) { _left.value = v.coerceIn(0f, 0.35f) }
    fun setTop(v: Float) { _top.value = v.coerceIn(0f, 0.35f) }
    fun setRight(v: Float) { _right.value = v.coerceIn(0f, 0.35f) }
    fun setBottom(v: Float) { _bottom.value = v.coerceIn(0f, 0.35f) }
    fun setPageRange(r: String) { _pageRange.value = r }
    fun applyUniformPreset(frac: Float) {
        val c = frac.coerceIn(0f, 0.35f)
        _left.value = c; _top.value = c; _right.value = c; _bottom.value = c
    }

    fun export() {
        val src = _source.value ?: return
        runTask("Memotong margin PDF…", write = true) {
            val stem = "${FileUtils.baseName(src.name)}_cropped"
            stagePdfOutput(defaultStem = stem, toolName = "Crop PDF") { out ->
                PdfPowerTools.cropMargins(
                    source = src.file,
                    leftFrac = _left.value,
                    topFrac = _top.value,
                    rightFrac = _right.value,
                    bottomFrac = _bottom.value,
                    pageRange = _pageRange.value,
                    out = out
                )
            }
        }
    }

    override fun onCleared() {
        _preview.value?.let { if (!it.isRecycled) it.recycle() }
        super.onCleared()
    }
}

// ============================================================ Grayscale / Ink-Saver PDF

@HiltViewModel
class GrayscalePdfViewModel @Inject constructor(
    app: Application,
    coordinator: AppCoordinator
) : ToolViewModel(app, coordinator) {

    private val _source = MutableStateFlow<PdfSource?>(null)
    val source: StateFlow<PdfSource?> = _source

    private val _highContrast = MutableStateFlow(true)
    val highContrast: StateFlow<Boolean> = _highContrast

    private val _dpi = MutableStateFlow(150)
    val dpi: StateFlow<Int> = _dpi

    fun pick(uri: Uri) {
        runTask("Membaca PDF…") { _source.value = PdfInputs.load(getApplication(), uri) }
    }

    fun clear() { _source.value = null }
    fun setHighContrast(v: Boolean) { _highContrast.value = v }
    fun setDpi(v: Int) { _dpi.value = v.coerceIn(110, 220) }

    fun export() {
        val src = _source.value ?: return
        runTask("Mengonversi ke Hitam-Putih…", write = true) {
            val stem = "${FileUtils.baseName(src.name)}_grayscale"
            stagePdfOutput(defaultStem = stem, toolName = "PDF Grayscale") { out ->
                PdfPowerTools.convertToGrayscale(
                    source = src.file,
                    dpi = _dpi.value,
                    highContrastInkSaver = _highContrast.value,
                    out = out
                ) { frac -> setProgress("Memproses halaman…", frac) }
            }
        }
    }
}

// ============================================================ Compare 2 PDFs

@HiltViewModel
class ComparePdfViewModel @Inject constructor(
    app: Application,
    coordinator: AppCoordinator
) : ToolViewModel(app, coordinator) {

    private val _sourceA = MutableStateFlow<PdfSource?>(null)
    val sourceA: StateFlow<PdfSource?> = _sourceA

    private val _sourceB = MutableStateFlow<PdfSource?>(null)
    val sourceB: StateFlow<PdfSource?> = _sourceB

    private val _summary = MutableStateFlow<PdfDiffSummary?>(null)
    val summary: StateFlow<PdfDiffSummary?> = _summary

    fun pickA(uri: Uri) {
        runTask("Membaca PDF Pertama…") {
            _summary.value = null
            _sourceA.value = PdfInputs.load(getApplication(), uri)
        }
    }

    fun pickB(uri: Uri) {
        runTask("Membaca PDF Kedua…") {
            _summary.value = null
            _sourceB.value = PdfInputs.load(getApplication(), uri)
        }
    }

    fun clearAll() {
        _sourceA.value = null
        _sourceB.value = null
        _summary.value = null
    }

    fun compare() {
        val a = _sourceA.value ?: return
        val b = _sourceB.value ?: return
        runTask("Membandingkan isi teks kedua PDF…") {
            val res = withContext(Dispatchers.Default) { PdfPowerTools.comparePdfs(a.file, b.file) }
            _summary.value = res
            if (res.addedCount == 0 && res.removedCount == 0) {
                showInfo("Isi teks kedua dokumen PDF identik (${res.unchangedCount} baris sama).")
            }
        }
    }
}

// ============================================================ PDF Metadata Editor & Privacy Stripper

@HiltViewModel
class PdfMetadataViewModel @Inject constructor(
    app: Application,
    coordinator: AppCoordinator
) : ToolViewModel(app, coordinator) {

    private val _source = MutableStateFlow<PdfSource?>(null)
    val source: StateFlow<PdfSource?> = _source

    private val _meta = MutableStateFlow(PdfMetadataInfo())
    val meta: StateFlow<PdfMetadataInfo> = _meta

    fun pick(uri: Uri) {
        runTask("Membaca metadata PDF…") {
            val loaded = PdfInputs.load(getApplication(), uri)
            val info = withContext(Dispatchers.IO) { PdfPowerTools.readMetadata(loaded.file) }
            _source.value = loaded
            _meta.value = info
        }
    }

    fun clear() {
        _source.value = null
        _meta.value = PdfMetadataInfo()
    }

    fun update(transform: (PdfMetadataInfo) -> PdfMetadataInfo) {
        _meta.value = transform(_meta.value)
    }

    fun saveMetadata(stripAll: Boolean) {
        val src = _source.value ?: return
        runTask(if (stripAll) "Menghapus seluruh metadata…" else "Menyimpan metadata PDF…", write = true) {
            val suffix = if (stripAll) "_clean" else "_meta"
            val stem = "${FileUtils.baseName(src.name)}$suffix"
            stagePdfOutput(
                defaultStem = stem,
                toolName = if (stripAll) "Hapus Metadata PDF" else "Edit Metadata PDF",
                onSaved = { saved ->
                    if (stripAll) _meta.value = PdfMetadataInfo()
                    showInfo("Tersimpan: ${saved.name}")
                }
            ) { out ->
                PdfPowerTools.writeMetadata(src.file, _meta.value, clearAll = stripAll, out = out)
            }
        }
    }
}
