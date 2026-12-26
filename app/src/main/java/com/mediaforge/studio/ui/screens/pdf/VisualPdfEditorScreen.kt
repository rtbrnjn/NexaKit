package com.mediaforge.studio.ui.screens.pdf

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mediaforge.studio.pdf.NormalizedPoint
import com.mediaforge.studio.pdf.PdfBoxEdit
import com.mediaforge.studio.pdf.PdfDetectedTextBlock
import com.mediaforge.studio.pdf.PdfEditorTool
import com.mediaforge.studio.pdf.PdfFontFamily
import com.mediaforge.studio.pdf.PdfStrokeEdit
import com.mediaforge.studio.pdf.PdfTextEdit
import com.mediaforge.studio.ui.components.ChoiceRow
import com.mediaforge.studio.ui.components.EmptyPicker
import com.mediaforge.studio.ui.components.GlassButton
import com.mediaforge.studio.ui.components.GlassCard
import com.mediaforge.studio.ui.components.GlassChip
import com.mediaforge.studio.ui.components.GlassIconButton
import com.mediaforge.studio.ui.components.GlassTextField
import com.mediaforge.studio.ui.components.Hint
import com.mediaforge.studio.ui.components.LabeledSlider
import com.mediaforge.studio.ui.components.SectionLabel
import com.mediaforge.studio.ui.components.ToolPage
import com.mediaforge.studio.ui.components.blockParentPagerSwipe
import com.mediaforge.studio.ui.components.diagonalGlassBorder
import com.mediaforge.studio.ui.components.horizontalCarouselScroll
import com.mediaforge.studio.ui.components.readableGlassDialog
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.vm.EditorInkColor
import com.mediaforge.studio.vm.VisualPdfEditorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private sealed interface TextEditorTarget {
    data class NewText(val anchor: NormalizedPoint) : TextEditorTarget
    data class ExistingBlock(val block: PdfDetectedTextBlock) : TextEditorTarget
    data class EditOverlay(val existing: PdfTextEdit) : TextEditorTarget
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun VisualPdfEditorScreen(
    vm: VisualPdfEditorViewModel,
    onBack: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val source by vm.source.collectAsState()
    val currentPage by vm.currentPage.collectAsState()
    val pageBitmap by vm.pageBitmap.collectAsState()
    val pageAspectRatio by vm.pageAspectRatio.collectAsState()
    val pageDimensionsPt by vm.pageDimensionsPt.collectAsState()
    val detectedBlocks by vm.detectedTextBlocks.collectAsState()
    val detectingText by vm.detectingText.collectAsState()
    val annotations by vm.annotations.collectAsState()
    val canRedo by vm.canRedo.collectAsState()
    val activeTool by vm.activeTool.collectAsState()
    val inkColor by vm.inkColor.collectAsState()
    val penThicknessPt by vm.penThicknessPt.collectAsState()
    val highlightThicknessPt by vm.highlightThicknessPt.collectAsState()
    val defaultFontFamily by vm.fontFamily.collectAsState()
    val defaultFontSizePt by vm.fontSizePt.collectAsState()
    val defaultBold by vm.textBold.collectAsState()
    val defaultItalic by vm.textItalic.collectAsState()
    val hasSavedSignature by vm.hasSavedSignature.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()

    var editorTarget by remember { mutableStateOf<TextEditorTarget?>(null) }
    var selectedTextId by remember { mutableStateOf<Long?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pick(uri)
    }

    val pageEdits = remember(annotations, currentPage) {
        annotations.filter { it.pageIndex == currentPage }
    }
    val canUndo = pageEdits.isNotEmpty()
    val editedBlockIds = remember(pageEdits) {
        pageEdits.filterIsInstance<PdfTextEdit>().mapNotNull { it.sourceBlockId }.toSet()
    }

    ToolPage(
        title = "Edit PDF",
        subtitle = "Edit teks asli PDF, ubah font/ukuran/tebal, TTD tersimpan & sensor offline",
        progress = progress,
        message = message,
        onDismissMessage = vm::dismissMessage,
        onBack = onBack
    ) {
        val src = source
        if (src == null) {
            EmptyPicker(
                title = "Pilih File PDF untuk Diedit",
                subtitle = "Edit teks bawaan PDF, tambah teks dengan pilihan font/ukuran/bold/italic, tanda tangan tersimpan, stabilo & sensor",
                icon = Icons.Rounded.Draw,
                onClick = { picker.launch(arrayOf("application/pdf")) }
            )
            GlassCard(Modifier.fillMaxWidth()) {
                SectionLabel("Editor PDF Visual Lengkap (Offline)")
                Spacer(Modifier.height(6.dp))
                Hint("• Edit Teks: Ketuk teks apa saja di dalam PDF untuk mengubah isi, jenis font (Sans/Serif/Mono), ukuran (8–48pt), Bold/Italic, atau menghapus teks aslinya.")
                Spacer(Modifier.height(4.dp))
                Hint("• Tambah Teks & Stempel: Tambah teks bebas atau stempel cepat (Tanggal, Disetujui, LUNAS, RAHASIA) & ketuk ulang untuk edit.")
                Spacer(Modifier.height(4.dp))
                Hint("• Coret / TTD Tersimpan: Atur ketebalan garis bebas (1–24pt), simpan tanda tangan sekali lalu tempel di dokumen mana saja.")
                Spacer(Modifier.height(4.dp))
                Hint("• Stabilo, Tipe-X & Sensor: Sorot kalimat atau tutup data sensitif permanen.")
            }
        } else {
            // 1. Document Bar with Close (X) button + Page Switcher + Undo / Redo / Clear
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            src.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = Glass.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val textHint = when {
                            detectingText -> "Mendeteksi teks halaman…"
                            detectedBlocks.isNotEmpty() -> "${detectedBlocks.size} baris teks terdeteksi"
                            else -> "Mode kanvas bebas"
                        }
                        Text(
                            "Hal ${currentPage + 1}/${src.pageCount} · ${annotations.size} edit · $textHint",
                            style = Glass.MonoSmall,
                            color = Glass.TextDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    GlassButton(
                        text = "Ganti",
                        primary = false,
                        compact = true,
                        onClick = { picker.launch(arrayOf("application/pdf")) }
                    )
                    Spacer(Modifier.width(6.dp))
                    GlassIconButton(
                        icon = Icons.Rounded.Close,
                        description = "Tutup file PDF",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTextId = null
                            editorTarget = null
                            vm.clearDocument()
                        },
                        tint = Glass.Danger,
                        framed = true
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            description = "Halaman sebelumnya",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTextId = null
                                vm.prevPage()
                            },
                            enabled = currentPage > 0,
                            framed = true
                        )
                        Text(
                            "${currentPage + 1} / ${src.pageCount}",
                            style = Glass.MonoSmall,
                            color = Glass.TextPrimary
                        )
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            description = "Halaman berikutnya",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTextId = null
                                vm.nextPage()
                            },
                            enabled = currentPage < src.pageCount - 1,
                            framed = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.Undo,
                            description = "Undo",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                vm.undo()
                            },
                            enabled = canUndo,
                            framed = true
                        )
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.Redo,
                            description = "Redo",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                vm.redo()
                            },
                            enabled = canRedo,
                            framed = true
                        )
                        GlassIconButton(
                            icon = Icons.Rounded.DeleteSweep,
                            description = "Bersihkan halaman ini",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTextId = null
                                vm.clearCurrentPage()
                            },
                            enabled = canUndo,
                            framed = true
                        )
                    }
                }
            }

            // 2. Interactive Visual PDF Canvas
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(8.dp)) {
                val livePoints = remember(currentPage, activeTool) { mutableStateListOf<NormalizedPoint>() }
                var liveBoxStart by remember(currentPage, activeTool) { mutableStateOf<NormalizedPoint?>(null) }
                var liveBoxEnd by remember(currentPage, activeTool) { mutableStateOf<NormalizedPoint?>(null) }

                val density = LocalDensity.current
                val visualPageW = pageDimensionsPt.first.coerceAtLeast(100f)
                val visualPageH = pageDimensionsPt.second.coerceAtLeast(100f)

                BoxWithConstraints(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(pageAspectRatio)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, diagonalGlassBorder(isDark = Glass.IsDark), RoundedCornerShape(12.dp))
                        .blockParentPagerSwipe()
                ) {
                    val canvasW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                    val canvasH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                    val bmp = pageBitmap

                    if (bmp != null && !bmp.isRecycled) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Halaman PDF ${currentPage + 1}",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Merender halaman…", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
                        }
                    }

                    // Drawing + Detected Text Hitboxes + Cover Patches + Strokes Layer
                    Canvas(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(currentPage, activeTool, inkColor, penThicknessPt, highlightThicknessPt) {
                                when (activeTool) {
                                    PdfEditorTool.PEN, PdfEditorTool.HIGHLIGHT -> {
                                        detectDragGestures(
                                            onDragStart = { start ->
                                                selectedTextId = null
                                                livePoints.clear()
                                                livePoints.add(
                                                    NormalizedPoint(
                                                        (start.x / size.width).coerceIn(0f, 1f),
                                                        (start.y / size.height).coerceIn(0f, 1f)
                                                    )
                                                )
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val p = change.position
                                                livePoints.add(
                                                    NormalizedPoint(
                                                        (p.x / size.width).coerceIn(0f, 1f),
                                                        (p.y / size.height).coerceIn(0f, 1f)
                                                    )
                                                )
                                            },
                                            onDragEnd = {
                                                if (livePoints.isNotEmpty()) {
                                                    vm.addStroke(livePoints.toList())
                                                    livePoints.clear()
                                                }
                                            },
                                            onDragCancel = { livePoints.clear() }
                                        )
                                    }

                                    PdfEditorTool.WHITEOUT, PdfEditorTool.REDACT -> {
                                        detectDragGestures(
                                            onDragStart = { start ->
                                                selectedTextId = null
                                                val pt = NormalizedPoint(
                                                    (start.x / size.width).coerceIn(0f, 1f),
                                                    (start.y / size.height).coerceIn(0f, 1f)
                                                )
                                                liveBoxStart = pt
                                                liveBoxEnd = pt
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val p = change.position
                                                liveBoxEnd = NormalizedPoint(
                                                    (p.x / size.width).coerceIn(0f, 1f),
                                                    (p.y / size.height).coerceIn(0f, 1f)
                                                )
                                            },
                                            onDragEnd = {
                                                val s = liveBoxStart
                                                val e = liveBoxEnd
                                                if (s != null && e != null &&
                                                    (abs(e.x - s.x) > 0.01f || abs(e.y - s.y) > 0.01f)
                                                ) {
                                                    vm.addBox(s.x, s.y, e.x, e.y)
                                                }
                                                liveBoxStart = null
                                                liveBoxEnd = null
                                            },
                                            onDragCancel = {
                                                liveBoxStart = null
                                                liveBoxEnd = null
                                            }
                                        )
                                    }

                                    PdfEditorTool.TEXT -> {
                                        detectTapGestures { offset ->
                                            selectedTextId = null
                                            editorTarget = TextEditorTarget.NewText(
                                                NormalizedPoint(
                                                    (offset.x / size.width).coerceIn(0.02f, 0.85f),
                                                    (offset.y / size.height).coerceIn(0.02f, 0.90f)
                                                )
                                            )
                                        }
                                    }

                                    PdfEditorTool.EDIT_TEXT -> {
                                        detectTapGestures { offset ->
                                            selectedTextId = null
                                            val nx = (offset.x / size.width).coerceIn(0f, 1f)
                                            val ny = (offset.y / size.height).coerceIn(0f, 1f)
                                            val hit = detectedBlocks.firstOrNull { b ->
                                                nx in (b.left - 0.015f)..(b.right + 0.015f) &&
                                                    ny in (b.top - 0.012f)..(b.bottom + 0.012f)
                                            }
                                            if (hit != null) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val existingOverlay = pageEdits
                                                    .filterIsInstance<PdfTextEdit>()
                                                    .lastOrNull { it.sourceBlockId == hit.id }
                                                editorTarget = if (existingOverlay != null) {
                                                    TextEditorTarget.EditOverlay(existingOverlay)
                                                } else {
                                                    TextEditorTarget.ExistingBlock(hit)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                    ) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

                        // 0. Selectable existing PDF text guides when in EDIT_TEXT mode
                        if (activeTool == PdfEditorTool.EDIT_TEXT) {
                            detectedBlocks.forEach { b ->
                                if (b.id in editedBlockIds) return@forEach
                                val rx = b.left * size.width
                                val ry = b.top * size.height
                                val rw = ((b.right - b.left) * size.width).coerceAtLeast(8f)
                                val rh = ((b.bottom - b.top) * size.height).coerceAtLeast(8f)
                                drawRect(
                                    color = Color(0xFF06B6D4).copy(alpha = 0.08f),
                                    topLeft = Offset(rx, ry),
                                    size = Size(rw, rh)
                                )
                                drawRect(
                                    color = Color(0xFF0284C7).copy(alpha = 0.55f),
                                    topLeft = Offset(rx, ry),
                                    size = Size(rw, rh),
                                    style = Stroke(width = 1.4f, pathEffect = dash)
                                )
                            }
                        }

                        // 1a. Committed whiteout / redact boxes
                        pageEdits.filterIsInstance<PdfBoxEdit>().forEach { b ->
                            val l = min(b.left, b.right) * size.width
                            val t = min(b.top, b.bottom) * size.height
                            val w = abs(b.right - b.left) * size.width
                            val h = abs(b.bottom - b.top) * size.height
                            drawRect(color = Color(b.colorArgb), topLeft = Offset(l, t), size = Size(w, h))
                        }

                        // 1b. Paper-matched cover patches for edited existing PDF text
                        pageEdits.filterIsInstance<PdfTextEdit>().filter { it.hasCoverPatch }.forEach { t ->
                            val padX = (2.0f / visualPageW) * size.width
                            val padY = (2.0f / visualPageH) * size.height
                            val l = (min(t.coverLeft!!, t.coverRight!!) * size.width - padX).coerceAtLeast(0f)
                            val tp = (min(t.coverTop!!, t.coverBottom!!) * size.height - padY).coerceAtLeast(0f)
                            val w = abs(t.coverRight - t.coverLeft) * size.width + padX * 2f
                            val h = abs(t.coverBottom - t.coverTop) * size.height + padY * 2f
                            drawRect(color = Color(t.coverBgArgb!!), topLeft = Offset(l, tp), size = Size(w, h))
                        }

                        // 2 & 3. Committed highlights + pen strokes
                        val highlights = pageEdits.filterIsInstance<PdfStrokeEdit>().filter { it.isHighlight }
                        val strokes = pageEdits.filterIsInstance<PdfStrokeEdit>().filter { !it.isHighlight }
                        (highlights + strokes).forEach { s ->
                            drawNormalizedStroke(
                                points = s.points,
                                color = Color(s.colorArgb).copy(alpha = s.alpha),
                                strokeWidthPx = (s.widthFraction * size.width).coerceAtLeast(2f)
                            )
                        }

                        // Live active stroke preview
                        if (livePoints.isNotEmpty()) {
                            val isHl = activeTool == PdfEditorTool.HIGHLIGHT
                            val liveWidthPt = if (isHl) highlightThicknessPt else penThicknessPt
                            val liveWidthFrac = (liveWidthPt / visualPageW).coerceIn(0.0015f, 0.08f)
                            drawNormalizedStroke(
                                points = livePoints,
                                color = if (isHl) Color(0xFFFACC15).copy(alpha = 0.38f) else Color(inkColor.argb),
                                strokeWidthPx = (liveWidthFrac * size.width).coerceAtLeast(2f)
                            )
                        }

                        // Live active box preview
                        val bs = liveBoxStart
                        val be = liveBoxEnd
                        if (bs != null && be != null) {
                            val l = min(bs.x, be.x) * size.width
                            val t = min(bs.y, be.y) * size.height
                            val w = abs(be.x - bs.x) * size.width
                            val h = abs(be.y - bs.y) * size.height
                            val isWhite = activeTool == PdfEditorTool.WHITEOUT
                            drawRect(
                                color = if (isWhite) Color.White.copy(alpha = 0.90f) else Color.Black.copy(alpha = 0.85f),
                                topLeft = Offset(l, t),
                                size = Size(w, h)
                            )
                            drawRect(
                                color = Color(0xFF06B6D4),
                                topLeft = Offset(l, t),
                                size = Size(w, h),
                                style = Stroke(width = 2f)
                            )
                        }
                    }

                    // 4. Interactive Draggable & Re-Editable Text Overlays (BOTH new & edited existing text!)
                    pageEdits.filterIsInstance<PdfTextEdit>().forEach { item ->
                        val isSelected = selectedTextId == item.id
                        val textPt = item.resolvedFontSizePt(visualPageH)
                        val fontPx = (textPt / visualPageH) * canvasH
                        val fontSp = with(density) { fontPx.coerceIn(10f, 72f).toSp() }
                        val composeFamily = when (item.fontFamily) {
                            PdfFontFamily.SANS -> FontFamily.SansSerif
                            PdfFontFamily.SERIF -> FontFamily.Serif
                            PdfFontFamily.MONO -> FontFamily.Monospace
                        }

                        Box(
                            Modifier
                                .offset {
                                    IntOffset(
                                        (item.x * canvasW).roundToInt(),
                                        (item.y * canvasH).roundToInt()
                                    )
                                }
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .border(1.2.dp, Color(0xFF06B6D4), RoundedCornerShape(4.dp))
                                            .background(Color(0x1806B6D4), RoundedCornerShape(4.dp))
                                    } else if (item.hasCoverPatch && item.text.isBlank()) {
                                        Modifier.border(1.dp, Color(0x6606B6D4), RoundedCornerShape(4.dp))
                                    } else Modifier
                                )
                                .pointerInput(item.id, canvasW, canvasH) {
                                    detectTapGestures(
                                        onTap = {
                                            if (isSelected) {
                                                editorTarget = TextEditorTarget.EditOverlay(item)
                                            } else {
                                                selectedTextId = item.id
                                            }
                                        },
                                        onDoubleTap = {
                                            editorTarget = TextEditorTarget.EditOverlay(item)
                                        }
                                    )
                                }
                                .pointerInput(item.id, canvasW, canvasH) {
                                    detectDragGestures(
                                        onDragStart = { selectedTextId = item.id },
                                        onDrag = { change, drag ->
                                            change.consume()
                                            vm.moveText(item.id, drag.x / canvasW, drag.y / canvasH)
                                        }
                                    )
                                }
                                .padding(horizontal = 2.dp, vertical = 1.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (item.text.isNotBlank()) item.text else "[Teks dihapus]",
                                    color = if (item.text.isNotBlank()) Color(item.colorArgb) else Color(0xFF64748B),
                                    fontSize = fontSp,
                                    lineHeight = fontSp * 1.24f,
                                    fontFamily = composeFamily,
                                    fontWeight = if (item.bold) FontWeight.Bold else FontWeight.Normal,
                                    fontStyle = if (item.italic) FontStyle.Italic else FontStyle.Normal
                                )
                                if (isSelected) {
                                    Spacer(Modifier.width(4.dp))
                                    Box(
                                        Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF0284C7))
                                            .clickable { editorTarget = TextEditorTarget.EditOverlay(item) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Edit, "Ubah teks", tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                    Spacer(Modifier.width(3.dp))
                                    Box(
                                        Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFDC2626))
                                            .clickable {
                                                vm.deleteAnnotation(item.id)
                                                selectedTextId = null
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Close, "Hapus teks", tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Hint(
                    when (activeTool) {
                        PdfEditorTool.EDIT_TEXT ->
                            if (detectedBlocks.isNotEmpty()) "Ketuk kotak biru pada teks asli PDF untuk mengubah teks, font, ukuran, atau menghapusnya."
                            else "Tidak ada teks terdeteksi di halaman ini — gunakan alat Tambah Teks atau Tipe-X."
                        PdfEditorTool.TEXT -> "Ketuk posisi di halaman untuk menambah teks baru. Ketuk ulang teks untuk edit atau geser."
                        PdfEditorTool.PEN -> "Coret langsung dengan jari di halaman (ketebalan ${penThicknessPt.roundToInt()} pt)."
                        PdfEditorTool.HIGHLIGHT -> "Tarik jari di atas kalimat untuk memberi stabilo kuning (${highlightThicknessPt.roundToInt()} pt)."
                        PdfEditorTool.WHITEOUT -> "Tarik kotak putih (Tipe-X) untuk menutupi area salah ketik."
                        PdfEditorTool.REDACT -> "Tarik kotak hitam (Sensor) untuk menutupi data sensitif secara permanen."
                    }
                )
            }

            // 3. Tool Strip + Contextual Typography / Stroke / Saved Signature Controls
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                SectionLabel("Alat Edit")
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalCarouselScroll(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PdfEditorTool.entries.forEach { tool ->
                        GlassChip(
                            text = tool.label,
                            selected = activeTool == tool,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                vm.selectTool(tool)
                            }
                        )
                    }
                }

                if (activeTool == PdfEditorTool.PEN || activeTool == PdfEditorTool.TEXT || activeTool == PdfEditorTool.EDIT_TEXT) {
                    Spacer(Modifier.height(12.dp))
                    SectionLabel("Warna Tinta")
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        EditorInkColor.entries.forEach { swatch ->
                            val selected = inkColor == swatch
                            Box(
                                Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(swatch.argb))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Glass.Cyan else Glass.Stroke,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        vm.selectInkColor(swatch)
                                    }
                            )
                        }
                    }
                }

                when (activeTool) {
                    PdfEditorTool.PEN -> {
                        Spacer(Modifier.height(10.dp))
                        LabeledSlider(
                            label = "Ketebalan Garis / TTD",
                            valueText = "${penThicknessPt.roundToInt()} pt",
                            value = penThicknessPt,
                            range = 1f..24f,
                            onChange = vm::setPenThicknessPt
                        )
                        Spacer(Modifier.height(8.dp))
                        SectionLabel("Tanda Tangan Tersimpan (TTD)")
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassButton(
                                text = "Simpan TTD",
                                icon = Icons.Rounded.BookmarkAdd,
                                primary = false,
                                compact = true,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.saveCurrentPageStrokesAsSignature()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            GlassButton(
                                text = "Tempel TTD",
                                icon = Icons.Rounded.Draw,
                                primary = hasSavedSignature,
                                compact = true,
                                enabled = hasSavedSignature,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.stampSavedSignature()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (hasSavedSignature) {
                                GlassIconButton(
                                    icon = Icons.Rounded.Delete,
                                    description = "Hapus TTD tersimpan",
                                    onClick = vm::clearSavedSignature,
                                    tint = Glass.Danger,
                                    framed = true
                                )
                            }
                        }
                    }

                    PdfEditorTool.HIGHLIGHT -> {
                        Spacer(Modifier.height(10.dp))
                        LabeledSlider(
                            label = "Ketebalan Stabilo",
                            valueText = "${highlightThicknessPt.roundToInt()} pt",
                            value = highlightThicknessPt,
                            range = 8f..36f,
                            onChange = vm::setHighlightThicknessPt
                        )
                    }

                    PdfEditorTool.TEXT, PdfEditorTool.EDIT_TEXT -> {
                        Spacer(Modifier.height(12.dp))
                        SectionLabel("Font & Gaya Default")
                        Spacer(Modifier.height(6.dp))
                        ChoiceRow(
                            options = PdfFontFamily.entries,
                            selected = defaultFontFamily,
                            label = { it.shortLabel },
                            onSelect = vm::setFontFamily
                        )
                        Spacer(Modifier.height(8.dp))
                        LabeledSlider(
                            label = "Ukuran Font Default",
                            valueText = "${defaultFontSizePt.roundToInt()} pt",
                            value = defaultFontSizePt,
                            range = 8f..48f,
                            onChange = vm::setFontSizePt
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassChip(
                                text = "Bold (B)",
                                selected = defaultBold,
                                onClick = { vm.setTextBold(!defaultBold) }
                            )
                            GlassChip(
                                text = "Italic (I)",
                                selected = defaultItalic,
                                onClick = { vm.setTextItalic(!defaultItalic) }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        GlassButton(
                            text = "Tambah Teks / Stempel Baru",
                            icon = Icons.Rounded.Add,
                            primary = false,
                            compact = true,
                            onClick = {
                                editorTarget = TextEditorTarget.NewText(NormalizedPoint(0.20f, 0.44f))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    else -> Unit
                }
            }

            // 4. Permanent Burn-In Save CTA
            GlassButton(
                text = if (annotations.isEmpty()) "Simpan PDF Hasil Edit" else "Simpan PDF Hasil Edit (${annotations.size} perubahan)",
                icon = Icons.Rounded.Save,
                primary = true,
                enabled = annotations.isNotEmpty(),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    vm.saveEditedPdf()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // 5. Full Typography Text Editor Dialog (for Existing PDF Text, New Text, and Re-editing Placed Text!)
    val activeTarget = editorTarget
    if (activeTarget != null) {
        PdfTypographyEditorDialog(
            target = activeTarget,
            defaultFontFamily = defaultFontFamily,
            defaultFontSizePt = defaultFontSizePt,
            defaultBold = defaultBold,
            defaultItalic = defaultItalic,
            defaultColorArgb = inkColor.argb,
            onDismiss = { editorTarget = null },
            onConfirm = { newText, family, sizePt, bold, italic, colorArgb ->
                when (activeTarget) {
                    is TextEditorTarget.NewText -> {
                        vm.addText(newText, activeTarget.anchor.x, activeTarget.anchor.y, family, sizePt, bold, italic, colorArgb)
                    }
                    is TextEditorTarget.ExistingBlock -> {
                        vm.applyExistingTextEdit(activeTarget.block, newText, family, sizePt, bold, italic, colorArgb)
                    }
                    is TextEditorTarget.EditOverlay -> {
                        vm.updateTextEdit(activeTarget.existing.id, newText, family, sizePt, bold, italic, colorArgb)
                    }
                }
                editorTarget = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PdfTypographyEditorDialog(
    target: TextEditorTarget,
    defaultFontFamily: PdfFontFamily,
    defaultFontSizePt: Float,
    defaultBold: Boolean,
    defaultItalic: Boolean,
    defaultColorArgb: Int,
    onDismiss: () -> Unit,
    onConfirm: (text: String, family: PdfFontFamily, sizePt: Float, bold: Boolean, italic: Boolean, colorArgb: Int) -> Unit
) {
    val initialText = when (target) {
        is TextEditorTarget.NewText -> ""
        is TextEditorTarget.ExistingBlock -> target.block.text
        is TextEditorTarget.EditOverlay -> target.existing.text
    }
    val initialFamily = when (target) {
        is TextEditorTarget.NewText -> defaultFontFamily
        is TextEditorTarget.ExistingBlock -> target.block.fontFamily
        is TextEditorTarget.EditOverlay -> target.existing.fontFamily
    }
    val initialSize = when (target) {
        is TextEditorTarget.NewText -> defaultFontSizePt
        is TextEditorTarget.ExistingBlock -> target.block.fontSizePt.coerceIn(8f, 48f)
        is TextEditorTarget.EditOverlay -> (target.existing.fontSizePt ?: defaultFontSizePt).coerceIn(8f, 48f)
    }
    val initialBold = when (target) {
        is TextEditorTarget.NewText -> defaultBold
        is TextEditorTarget.ExistingBlock -> target.block.bold
        is TextEditorTarget.EditOverlay -> target.existing.bold
    }
    val initialItalic = when (target) {
        is TextEditorTarget.NewText -> defaultItalic
        is TextEditorTarget.ExistingBlock -> target.block.italic
        is TextEditorTarget.EditOverlay -> target.existing.italic
    }
    val initialColor = when (target) {
        is TextEditorTarget.NewText -> defaultColorArgb
        is TextEditorTarget.ExistingBlock -> defaultColorArgb
        is TextEditorTarget.EditOverlay -> target.existing.colorArgb
    }

    var text by remember(target) { mutableStateOf(initialText) }
    var family by remember(target) { mutableStateOf(initialFamily) }
    var sizePt by remember(target) { mutableFloatStateOf(initialSize) }
    var bold by remember(target) { mutableStateOf(initialBold) }
    var italic by remember(target) { mutableStateOf(initialItalic) }
    var colorArgb by remember(target) { mutableStateOf(initialColor) }

    val isExistingReplacement = target is TextEditorTarget.ExistingBlock ||
        (target is TextEditorTarget.EditOverlay && target.existing.hasCoverPatch)

    val todayStamp = remember {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
    }
    val quickStamps = remember(todayStamp) {
        listOf(todayStamp, "Disetujui", "LUNAS", "RAHASIA", "Salinan Resmi")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .readableGlassDialog(RoundedCornerShape(26.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when (target) {
                    is TextEditorTarget.ExistingBlock -> "Edit Teks Asli PDF"
                    is TextEditorTarget.EditOverlay -> "Ubah Teks & Gaya Huruf"
                    is TextEditorTarget.NewText -> "Tambah Teks ke PDF"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Glass.TextPrimary
            )

            GlassTextField(
                value = text,
                onValueChange = { text = it },
                label = if (isExistingReplacement) "Isi teks pengganti (kosongkan untuk hapus)" else "Isi teks",
                placeholder = "Misal: Disetujui · $todayStamp",
                minLines = 2,
                maxLines = 4
            )

            // Quick Stamp Chips
            SectionLabel("Stempel Cepat")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickStamps.forEach { stamp ->
                    GlassChip(
                        text = stamp,
                        selected = text == stamp,
                        onClick = { text = stamp }
                    )
                }
            }

            // Font Family Selector
            SectionLabel("Jenis Font")
            ChoiceRow(
                options = PdfFontFamily.entries,
                selected = family,
                label = { it.shortLabel },
                onSelect = { family = it }
            )

            // Exact Font Size Slider (8–48 pt)
            LabeledSlider(
                label = "Ukuran Font",
                valueText = "${sizePt.roundToInt()} pt",
                value = sizePt,
                range = 8f..48f,
                onChange = { sizePt = it }
            )

            // Bold + Italic + Color
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassChip(
                    text = "Bold",
                    selected = bold,
                    onClick = { bold = !bold }
                )
                GlassChip(
                    text = "Italic",
                    selected = italic,
                    onClick = { italic = !italic }
                )
            }

            SectionLabel("Warna Teks")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorInkColor.entries.forEach { swatch ->
                    val selected = colorArgb == swatch.argb
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(swatch.argb))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Glass.Cyan else Glass.Stroke,
                                shape = CircleShape
                            )
                            .clickable { colorArgb = swatch.argb }
                    )
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassButton(
                    text = "Batal",
                    primary = false,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                GlassButton(
                    text = if (isExistingReplacement && text.isBlank()) "Hapus Teks Asli" else "Terapkan",
                    primary = true,
                    enabled = isExistingReplacement || text.isNotBlank(),
                    onClick = { onConfirm(text, family, sizePt, bold, italic, colorArgb) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNormalizedStroke(
    points: List<NormalizedPoint>,
    color: Color,
    strokeWidthPx: Float
) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(
            color = color,
            radius = strokeWidthPx * 0.5f,
            center = Offset(points.first().x * size.width, points.first().y * size.height)
        )
        return
    }
    val path = Path().apply {
        moveTo(points.first().x * size.width, points.first().y * size.height)
        for (i in 1 until points.size) {
            lineTo(points[i].x * size.width, points[i].y * size.height)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
