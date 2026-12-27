package com.mediaforge.studio.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.MergeType
import androidx.compose.material.icons.automirrored.rounded.TextSnippet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.FilterBAndW
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Rotate90DegreesCw
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediaforge.studio.core.SavedFile
import com.mediaforge.studio.ui.components.EngravedIconBadge
import com.mediaforge.studio.ui.components.GlassCard
import com.mediaforge.studio.ui.components.GlassTextField
import com.mediaforge.studio.ui.components.Hint
import com.mediaforge.studio.ui.components.LiquidGlassTopHeader
import com.mediaforge.studio.ui.components.LocalHazeState
import com.mediaforge.studio.ui.components.RecentCreationsCard
import com.mediaforge.studio.ui.components.SectionLabel
import com.mediaforge.studio.ui.components.StatusPill
import com.mediaforge.studio.ui.components.clearGlassScrollMask
import com.mediaforge.studio.ui.components.diagonalGlassBorder
import com.mediaforge.studio.ui.screens.pdf.ComparePdfScreen
import com.mediaforge.studio.ui.screens.pdf.CompressPdfScreen
import com.mediaforge.studio.ui.screens.pdf.CropPdfScreen
import com.mediaforge.studio.ui.screens.pdf.DocumentScannerScreen
import com.mediaforge.studio.ui.screens.pdf.EditPdfScreen
import com.mediaforge.studio.ui.screens.pdf.ExtractPdfTextScreen
import com.mediaforge.studio.ui.screens.pdf.GrayscalePdfScreen
import com.mediaforge.studio.ui.screens.pdf.ImagesToPdfScreen
import com.mediaforge.studio.ui.screens.pdf.MergePdfScreen
import com.mediaforge.studio.ui.screens.pdf.PageNumbersScreen
import com.mediaforge.studio.ui.screens.pdf.PdfMetadataScreen
import com.mediaforge.studio.ui.screens.pdf.PdfToDocxScreen
import com.mediaforge.studio.ui.screens.pdf.PdfToImagesScreen
import com.mediaforge.studio.ui.screens.pdf.ProtectPdfScreen
import com.mediaforge.studio.ui.screens.pdf.SplitPdfScreen
import com.mediaforge.studio.ui.screens.pdf.TextToPdfScreen
import com.mediaforge.studio.ui.screens.pdf.UnlockPdfScreen
import com.mediaforge.studio.ui.screens.pdf.VisualPdfEditorScreen
import com.mediaforge.studio.ui.screens.pdf.WatermarkPdfScreen
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.vm.ComparePdfViewModel
import com.mediaforge.studio.vm.CompressPdfViewModel
import com.mediaforge.studio.vm.CropPdfViewModel
import com.mediaforge.studio.vm.DocumentScannerViewModel
import com.mediaforge.studio.vm.EditPdfViewModel
import com.mediaforge.studio.vm.ExtractPdfTextViewModel
import com.mediaforge.studio.vm.GrayscalePdfViewModel
import com.mediaforge.studio.vm.ImagesToPdfViewModel
import com.mediaforge.studio.vm.MergePdfViewModel
import com.mediaforge.studio.vm.PageNumbersViewModel
import com.mediaforge.studio.vm.PdfMetadataViewModel
import com.mediaforge.studio.vm.PdfSource
import com.mediaforge.studio.vm.PdfToDocxViewModel
import com.mediaforge.studio.vm.PdfToImagesViewModel
import com.mediaforge.studio.vm.ProtectPdfViewModel
import com.mediaforge.studio.vm.SplitPdfViewModel
import com.mediaforge.studio.vm.TextToPdfViewModel
import com.mediaforge.studio.vm.UnlockPdfViewModel
import com.mediaforge.studio.vm.VisualPdfEditorViewModel
import com.mediaforge.studio.vm.WatermarkPdfViewModel

enum class PdfTool(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val pillTag: String? = null,
    val keywords: List<String> = emptyList()
) {
    EDIT_PDF(
        "Edit PDF",
        "Tanda tangan, teks, stabilo & sensor",
        Icons.Rounded.Draw,
        "Editor Visual",
        listOf("edit", "ttd", "tanda tangan", "sign", "coret", "teks", "stabilo", "highlight", "sensor", "redact", "tipe-x", "ubah")
    ),
    SCAN_DOCUMENT(
        "Scan Document",
        "Auto-crop kamera ke PDF tajam",
        Icons.Rounded.DocumentScanner,
        "Kamera",
        listOf("scan", "kamera", "foto", "pindai", "kertas")
    ),
    EXTRACT_TEXT(
        "Ekstrak Teks PDF",
        "OCR lokal cepat ke AI Studio",
        Icons.Rounded.TextFields,
        "OCR Offline",
        listOf("ekstrak", "teks", "ocr", "salin", "copy", "ai")
    ),
    PDF_TO_WORD("PDF to Word", "Ekspor PDF ke berkas .docx", Icons.Rounded.Description, keywords = listOf("word", "docx", "konversi")),
    WORD_TO_PDF("Word to PDF", ".docx, Markdown atau teks", Icons.AutoMirrored.Rounded.TextSnippet, keywords = listOf("word", "docx", "teks", "markdown")),
    IMAGES_TO_PDF("Images to PDF", "Foto galeri jadi satu PDF", Icons.Rounded.PictureAsPdf, keywords = listOf("gambar", "foto", "jpg", "png")),
    PDF_TO_IMAGES("PDF to Images", "Render halaman ke JPG/PNG", Icons.Rounded.Image, keywords = listOf("gambar", "foto", "jpg", "png")),
    MERGE("Merge PDFs", "Gabung & atur urutan file", Icons.AutoMirrored.Rounded.MergeType, keywords = listOf("gabung", "satukan", "combine")),
    SPLIT("Split / Extract", "Pisahkan rentang halaman", Icons.Rounded.ContentCut, keywords = listOf("pisah", "potong", "halaman")),
    COMPRESS("Compress PDF", "Kecilkan ukuran tanpa buram", Icons.Rounded.Compress, keywords = listOf("kompres", "kecilkan", "ukuran", "kb")),
    ROTATE_DELETE("Urutkan & Putar", "Atur urutan, putar atau hapus halaman", Icons.Rounded.Rotate90DegreesCw, keywords = listOf("urutkan", "reorder", "putar", "hapus", "rotasi", "halaman")),
    CROP_MARGINS("Crop Margin", "Potong margin putih berlebih PDF", Icons.Rounded.Crop, keywords = listOf("crop", "potong", "margin", "tepi", "rapikan")),
    GRAYSCALE("PDF Hitam-Putih", "Mode cetak hemat tinta & kontras tinggi", Icons.Rounded.FilterBAndW, keywords = listOf("grayscale", "hitam putih", "bw", "tinta", "cetak", "print")),
    PAGE_NUMBERS("Page Numbers", "Nomor halaman otomatis 1 of N", Icons.Rounded.FormatListNumbered, keywords = listOf("nomor", "halaman", "numbering")),
    WATERMARK("Text Watermark", "Cap teks diagonal transparan", Icons.Rounded.WaterDrop, keywords = listOf("watermark", "cap", "stempel")),
    PROTECT("Protect PDF", "Kunci dokumen dengan sandi", Icons.Rounded.Lock, keywords = listOf("kunci", "password", "sandi", "proteksi")),
    UNLOCK("Unlock PDF", "Hapus proteksi sandi PDF", Icons.Rounded.LockOpen, keywords = listOf("buka", "password", "sandi", "unlock")),
    COMPARE("Bandingkan 2 PDF", "Deteksi beda teks antar dua versi", Icons.AutoMirrored.Rounded.CompareArrows, keywords = listOf("bandingkan", "compare", "diff", "beda", "revisi")),
    METADATA("Metadata PDF", "Edit atau hapus info penulis privasi", Icons.Rounded.Info, keywords = listOf("metadata", "properti", "penulis", "author", "privasi", "hapus"));

    fun matchesQuery(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return title.lowercase().contains(q) ||
            subtitle.lowercase().contains(q) ||
            (pillTag?.lowercase()?.contains(q) == true) ||
            keywords.any { it.contains(q) }
    }
}

private val PdfFeaturedPair = listOf(PdfTool.SCAN_DOCUMENT, PdfTool.EXTRACT_TEXT)
private val PdfToolCategories = listOf(
    "Convert" to listOf(PdfTool.PDF_TO_WORD, PdfTool.WORD_TO_PDF, PdfTool.IMAGES_TO_PDF, PdfTool.PDF_TO_IMAGES),
    "Organize & Optimize" to listOf(
        PdfTool.MERGE,
        PdfTool.SPLIT,
        PdfTool.COMPRESS,
        PdfTool.ROTATE_DELETE,
        PdfTool.CROP_MARGINS,
        PdfTool.GRAYSCALE
    ),
    "Annotate & Security" to listOf(
        PdfTool.PAGE_NUMBERS,
        PdfTool.WATERMARK,
        PdfTool.PROTECT,
        PdfTool.UNLOCK,
        PdfTool.COMPARE,
        PdfTool.METADATA
    )
)

@Composable
fun PdfSuiteScreen(
    visualEditorVm: VisualPdfEditorViewModel = viewModel(),
    scannerVm: DocumentScannerViewModel = viewModel(),
    extractTextVm: ExtractPdfTextViewModel = viewModel(),
    pdfToDocxVm: PdfToDocxViewModel = viewModel(),
    textToPdfVm: TextToPdfViewModel = viewModel(),
    imagesToPdfVm: ImagesToPdfViewModel = viewModel(),
    pdfToImagesVm: PdfToImagesViewModel = viewModel(),
    mergeVm: MergePdfViewModel = viewModel(),
    splitVm: SplitPdfViewModel = viewModel(),
    compressVm: CompressPdfViewModel = viewModel(),
    editVm: EditPdfViewModel = viewModel(),
    pageNumbersVm: PageNumbersViewModel = viewModel(),
    watermarkVm: WatermarkPdfViewModel = viewModel(),
    protectVm: ProtectPdfViewModel = viewModel(),
    unlockVm: UnlockPdfViewModel = viewModel(),
    cropVm: CropPdfViewModel = viewModel(),
    grayscaleVm: GrayscalePdfViewModel = viewModel(),
    compareVm: ComparePdfViewModel = viewModel(),
    metadataVm: PdfMetadataViewModel = viewModel(),
    requestedTool: PdfTool? = null,
    onToolHandled: () -> Unit = {},
    resetSignal: Int = 0,
    isTabActive: Boolean = true,
    recentFiles: List<SavedFile> = emptyList(),
    onRemoveRecent: (SavedFile) -> Unit = {},
    onSendExtractedToAi: (PdfSource, String, Boolean) -> Unit = { _, _, _ -> }
) {
    var activeTool by rememberSaveable { mutableStateOf<PdfTool?>(null) }

    LaunchedEffect(requestedTool) {
        if (requestedTool != null) {
            activeTool = requestedTool
            onToolHandled()
        }
    }

    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) activeTool = null
    }

    BackHandler(enabled = isTabActive && activeTool != null) { activeTool = null }

    AnimatedContent(
        targetState = activeTool,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = tween(220)))
                .togetherWith(fadeOut(tween(180)))
        },
        label = "pdfToolTransition"
    ) { tool ->
        when (tool) {
            null -> PdfHubGrid(
                onSelect = { activeTool = it },
                resetSignal = resetSignal,
                recentFiles = recentFiles,
                onRemoveRecent = onRemoveRecent
            )
            PdfTool.EDIT_PDF -> VisualPdfEditorScreen(visualEditorVm, onBack = { activeTool = null })
            PdfTool.SCAN_DOCUMENT -> DocumentScannerScreen(scannerVm, onBack = { activeTool = null })
            PdfTool.EXTRACT_TEXT -> ExtractPdfTextScreen(
                vm = extractTextVm,
                onBack = { activeTool = null },
                onSendToAi = onSendExtractedToAi
            )
            PdfTool.PDF_TO_WORD -> PdfToDocxScreen(pdfToDocxVm, onBack = { activeTool = null })
            PdfTool.WORD_TO_PDF -> TextToPdfScreen(textToPdfVm, onBack = { activeTool = null })
            PdfTool.IMAGES_TO_PDF -> ImagesToPdfScreen(imagesToPdfVm, onBack = { activeTool = null })
            PdfTool.PDF_TO_IMAGES -> PdfToImagesScreen(pdfToImagesVm, onBack = { activeTool = null })
            PdfTool.MERGE -> MergePdfScreen(mergeVm, onBack = { activeTool = null })
            PdfTool.SPLIT -> SplitPdfScreen(splitVm, onBack = { activeTool = null })
            PdfTool.COMPRESS -> CompressPdfScreen(compressVm, onBack = { activeTool = null })
            PdfTool.ROTATE_DELETE -> EditPdfScreen(editVm, onBack = { activeTool = null })
            PdfTool.CROP_MARGINS -> CropPdfScreen(cropVm, onBack = { activeTool = null })
            PdfTool.GRAYSCALE -> GrayscalePdfScreen(grayscaleVm, onBack = { activeTool = null })
            PdfTool.PAGE_NUMBERS -> PageNumbersScreen(pageNumbersVm, onBack = { activeTool = null })
            PdfTool.WATERMARK -> WatermarkPdfScreen(watermarkVm, onBack = { activeTool = null })
            PdfTool.PROTECT -> ProtectPdfScreen(protectVm, onBack = { activeTool = null })
            PdfTool.UNLOCK -> UnlockPdfScreen(unlockVm, onBack = { activeTool = null })
            PdfTool.COMPARE -> ComparePdfScreen(compareVm, onBack = { activeTool = null })
            PdfTool.METADATA -> PdfMetadataScreen(metadataVm, onBack = { activeTool = null })
        }
    }
}

@Composable
private fun PdfHubGrid(
    onSelect: (PdfTool) -> Unit,
    resetSignal: Int,
    recentFiles: List<SavedFile>,
    onRemoveRecent: (SavedFile) -> Unit
) {
    val chromeHaze = LocalHazeState.current
    val isDark = Glass.IsDark
    val scrollState = rememberScrollState()
    var headerHeightPx by remember { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val topPadding = with(LocalDensity.current) { headerHeightPx.toDp() } + 10.dp

    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) {
            searchQuery = ""
            scrollState.animateScrollTo(0)
        }
    }

    val filteredTools = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else PdfTool.entries.filter { it.matchesQuery(searchQuery) }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .clearGlassScrollMask(topFade = 24.dp, bottomFade = 36.dp)
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = topPadding, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Quick Search Filter Bar across all 15 PDF tools
            GlassTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Cari alat PDF (edit, ttd, scan, kompres…)",
                singleLine = true,
                trailing = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, "Hapus pencarian", tint = Glass.TextSecondary)
                        }
                    } else {
                        Icon(Icons.Rounded.Search, null, tint = Glass.TextSecondary)
                    }
                }
            )

            if (searchQuery.isNotBlank()) {
                if (filteredTools.isEmpty()) {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Text("Alat tidak ditemukan", style = MaterialTheme.typography.titleMedium, color = Glass.TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Hint("Coba kata kunci lain seperti edit, ttd, scan, kompres, word, atau kunci.")
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionLabel("Hasil Pencarian (${filteredTools.size})")
                        filteredTools.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { tool ->
                                    CenteredPdfToolCard(
                                        tool = tool,
                                        modifier = Modifier.weight(1f),
                                        featured = tool.pillTag != null,
                                        onClick = { onSelect(tool) }
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                // Featured Hero: Interactive Visual PDF Editor
                CenteredPdfToolCard(
                    tool = PdfTool.EDIT_PDF,
                    modifier = Modifier.fillMaxWidth(),
                    featured = true,
                    onClick = { onSelect(PdfTool.EDIT_PDF) }
                )

                // Top Featured 2-Up Centered Clear Glass Spotlight Cards
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PdfFeaturedPair.forEach { tool ->
                        CenteredPdfToolCard(
                            tool = tool,
                            modifier = Modifier.weight(1f),
                            featured = true,
                            onClick = { onSelect(tool) }
                        )
                    }
                }

                // Editorial Categorized Centered 2-Column Tool Sections
                PdfToolCategories.forEach { (categoryTitle, tools) ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionLabel(categoryTitle, Modifier.weight(1f))
                            Box(
                                Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (!Glass.IsGlass) Glass.CardFillSubtle
                                        else if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.34f)
                                    )
                                    .border(1.dp, diagonalGlassBorder(isDark = isDark), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${tools.size}", style = Glass.MonoSmall, color = if (Glass.IsGlass) Glass.TextPrimary else Glass.Cyan)
                            }
                        }
                        tools.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { tool ->
                                    CenteredPdfToolCard(
                                        tool = tool,
                                        modifier = Modifier.weight(1f),
                                        featured = false,
                                        onClick = { onSelect(tool) }
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                RecentCreationsCard(
                    files = recentFiles,
                    onRemove = onRemoveRecent
                )
            }
        }

        LiquidGlassTopHeader(
            title = "DocPix · PDF Suite",
            subtitle = "19 Offline Tools · On-Device Only",
            hazeState = chromeHaze,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { headerHeightPx = it.height }
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 4.dp),
            trailing = {
                StatusPill(label = "Offline", accent = Glass.Emerald)
            }
        )
    }
}

@Composable
private fun CenteredPdfToolCard(
    tool: PdfTool,
    modifier: Modifier,
    featured: Boolean,
    onClick: () -> Unit
) {
    val isDark = Glass.IsDark
    GlassCard(
        modifier = modifier,
        accent = if (featured) Glass.TextPrimary else null,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = if (featured) 18.dp else 16.dp)
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EngravedIconBadge(
                icon = tool.icon,
                size = if (featured) 54.dp else 46.dp,
                iconSize = if (featured) 24.dp else 21.dp,
                shape = CircleShape
            )
            Spacer(Modifier.height(if (featured) 12.dp else 11.dp))
            Text(
                tool.title,
                style = if (featured) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                color = Glass.TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                tool.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Glass.TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2
            )
            if (featured && tool.pillTag != null) {
                Spacer(Modifier.height(10.dp))
                val isGlass = Glass.IsGlass
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (!isGlass) Glass.Cyan.copy(alpha = if (isDark) 0.20f else 0.12f)
                            else if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.34f)
                        )
                        .border(1.dp, diagonalGlassBorder(isDark = isDark, strong = !isGlass), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        tool.pillTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isGlass) Glass.TextPrimary else Glass.Cyan
                    )
                }
            }
        }
    }
}
