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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediaforge.studio.pdf.NormalizedPoint
import com.mediaforge.studio.pdf.PdfBoxEdit
import com.mediaforge.studio.pdf.PdfEditorTool
import com.mediaforge.studio.pdf.PdfStrokeEdit
import com.mediaforge.studio.pdf.PdfTextEdit
import com.mediaforge.studio.pdf.StrokeSizePreset
import com.mediaforge.studio.pdf.TextSizePreset
import com.mediaforge.studio.ui.components.EmptyPicker
import com.mediaforge.studio.ui.components.GlassButton
import com.mediaforge.studio.ui.components.GlassCard
import com.mediaforge.studio.ui.components.GlassChip
import com.mediaforge.studio.ui.components.GlassIconButton
import com.mediaforge.studio.ui.components.GlassTextField
import com.mediaforge.studio.ui.components.Hint
import com.mediaforge.studio.ui.components.SectionLabel
import com.mediaforge.studio.ui.components.ToolPage
import com.mediaforge.studio.ui.components.blockParentPagerSwipe
import com.mediaforge.studio.ui.components.diagonalGlassBorder
import com.mediaforge.studio.ui.components.horizontalCarouselScroll
import com.mediaforge.studio.ui.components.plainGlassSheetColor
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.vm.EditorInkColor
import com.mediaforge.studio.vm.VisualPdfEditorViewModel
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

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
    val annotations by vm.annotations.collectAsState()
    val canRedo by vm.canRedo.collectAsState()
    val activeTool by vm.activeTool.collectAsState()
    val inkColor by vm.inkColor.collectAsState()
    val strokeSize by vm.strokeSize.collectAsState()
    val textSize by vm.textSize.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()

    var pendingTextAnchor by remember { mutableStateOf<NormalizedPoint?>(null) }
    var draftText by remember { mutableStateOf("") }
    var selectedTextId by remember { mutableStateOf<Long?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pick(uri)
    }

    val pageEdits = remember(annotations, currentPage) {
        annotations.filter { it.pageIndex == currentPage }
    }
    val canUndo = pageEdits.isNotEmpty()

    ToolPage(
        title = "Edit PDF",
        subtitle = "Tanda tangan, tambah teks, stabilo & sensor offline",
        progress = progress,
        message = message,
        onDismissMessage = vm::dismissMessage,
        onBack = onBack
    ) {
        val src = source
        if (src == null) {
            EmptyPicker(
                title = "Pilih File PDF untuk Diedit",
                subtitle = "Coret / tanda tangan, tambah teks bebas, stabilo, atau tipe-x / sensor langsung di halaman PDF",
                icon = Icons.Rounded.Draw,
                onClick = { picker.launch(arrayOf("application/pdf")) }
            )
            GlassCard(Modifier.fillMaxWidth()) {
                SectionLabel("Alat Editor Visual Offline")
                Spacer(Modifier.height(6.dp))
                Hint("• Coret / TTD: Gambar tanda tangan langsung dengan jari di halaman PDF.")
                Spacer(Modifier.height(4.dp))
                Hint("• Teks: Ketuk posisi di halaman untuk menempel teks & geser bebas.")
                Spacer(Modifier.height(4.dp))
                Hint("• Stabilo: Tandai kalimat penting dengan warna kuning transparan.")
                Spacer(Modifier.height(4.dp))
                Hint("• Tipe-X & Sensor: Tutup salah ketik dengan kotak putih atau sensor data sensitif dengan kotak hitam.")
            }
        } else {
            // 1. Document Bar + Page Switcher + Undo / Redo / Clear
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
                        Text(
                            "Hal ${currentPage + 1}/${src.pageCount} · ${annotations.size} anotasi",
                            style = Glass.MonoSmall,
                            color = Glass.TextDim
                        )
                    }
                    GlassButton(
                        text = "Ganti",
                        primary = false,
                        compact = true,
                        onClick = { picker.launch(arrayOf("application/pdf")) }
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

                BoxWithConstraints(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(pageAspectRatio)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, diagonalGlassBorder(), RoundedCornerShape(14.dp))
                        .blockParentPagerSwipe()
                ) {
                    val density = LocalDensity.current
                    val canvasW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                    val canvasH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

                    val bmp = pageBitmap
                    if (bmp != null && !bmp.isRecycled) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Halaman PDF ${currentPage + 1}",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Gesture layer for drawing, highlighting, whiteout/redact boxes, or tapping to add text
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(activeTool, currentPage, canvasW, canvasH) {
                                when (activeTool) {
                                    PdfEditorTool.TEXT -> {
                                        detectTapGestures { pos ->
                                            selectedTextId = null
                                            draftText = ""
                                            pendingTextAnchor = NormalizedPoint(
                                                (pos.x / canvasW).coerceIn(0.03f, 0.85f),
                                                (pos.y / canvasH).coerceIn(0.03f, 0.90f)
                                            )
                                        }
                                    }
                                    PdfEditorTool.PEN, PdfEditorTool.HIGHLIGHT -> {
                                        detectDragGestures(
                                            onDragStart = { pos ->
                                                selectedTextId = null
                                                livePoints.clear()
                                                livePoints.add(
                                                    NormalizedPoint(
                                                        (pos.x / canvasW).coerceIn(0f, 1f),
                                                        (pos.y / canvasH).coerceIn(0f, 1f)
                                                    )
                                                )
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                livePoints.add(
                                                    NormalizedPoint(
                                                        (change.position.x / canvasW).coerceIn(0f, 1f),
                                                        (change.position.y / canvasH).coerceIn(0f, 1f)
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
                                            onDragStart = { pos ->
                                                selectedTextId = null
                                                val p = NormalizedPoint(
                                                    (pos.x / canvasW).coerceIn(0f, 1f),
                                                    (pos.y / canvasH).coerceIn(0f, 1f)
                                                )
                                                liveBoxStart = p
                                                liveBoxEnd = p
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                liveBoxEnd = NormalizedPoint(
                                                    (change.position.x / canvasW).coerceIn(0f, 1f),
                                                    (change.position.y / canvasH).coerceIn(0f, 1f)
                                                )
                                            },
                                            onDragEnd = {
                                                val s = liveBoxStart
                                                val e = liveBoxEnd
                                                if (s != null && e != null && (abs(e.x - s.x) > 0.01f || abs(e.y - s.y) > 0.01f)) {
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
                                }
                            }
                    )

                    // Vector canvas drawing committed boxes/highlights/strokes + active drag preview
                    Canvas(Modifier.fillMaxSize()) {
                        val boxes = pageEdits.filterIsInstance<PdfBoxEdit>()
                        val highlights = pageEdits.filterIsInstance<PdfStrokeEdit>().filter { it.isHighlight }
                        val strokes = pageEdits.filterIsInstance<PdfStrokeEdit>().filter { !it.isHighlight }

                        boxes.forEach { b ->
                            val l = min(b.left, b.right) * size.width
                            val t = min(b.top, b.bottom) * size.height
                            val w = abs(b.right - b.left) * size.width
                            val h = abs(b.bottom - b.top) * size.height
                            drawRect(Color(b.colorArgb), Offset(l, t), Size(w, h))
                        }

                        val bs = liveBoxStart
                        val be = liveBoxEnd
                        if (bs != null && be != null) {
                            val l = min(bs.x, be.x) * size.width
                            val t = min(bs.y, be.y) * size.height
                            val w = abs(be.x - bs.x) * size.width
                            val h = abs(be.y - bs.y) * size.height
                            val fill = if (activeTool == PdfEditorTool.WHITEOUT) Color.White else Color.Black
                            drawRect(fill.copy(alpha = 0.85f), Offset(l, t), Size(w, h))
                            drawRect(Color(0xFF1D4ED8), Offset(l, t), Size(w, h), style = Stroke(width = 2f))
                        }

                        (highlights + strokes).forEach { s ->
                            drawNormalizedStroke(
                                points = s.points,
                                color = Color(s.colorArgb).copy(alpha = s.alpha),
                                strokeWidthPx = (s.widthFraction * size.width).coerceAtLeast(2f)
                            )
                        }

                        if (livePoints.isNotEmpty()) {
                            val isHl = activeTool == PdfEditorTool.HIGHLIGHT
                            drawNormalizedStroke(
                                points = livePoints,
                                color = Color(if (isHl) 0xFFFACC15.toInt() else inkColor.argb).copy(alpha = if (isHl) 0.36f else 1f),
                                strokeWidthPx = ((if (isHl) 0.032f else strokeSize.widthFraction) * size.width).coerceAtLeast(2f)
                            )
                        }
                    }

                    // Draggable text overlays on top of boxes & strokes
                    pageEdits.filterIsInstance<PdfTextEdit>().forEach { item ->
                        val isSelected = selectedTextId == item.id
                        val pxX = (item.x * canvasW).roundToInt()
                        val pxY = (item.y * canvasH).roundToInt()
                        val fontSp = with(density) { (item.heightFraction * canvasH).toSp() }.value.coerceIn(10f, 34f).sp

                        Box(
                            Modifier
                                .offset { IntOffset(pxX, pxY) }
                                .then(
                                    if (isSelected) Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x221D4ED8))
                                        .border(1.dp, Color(0xFF1D4ED8), RoundedCornerShape(6.dp))
                                    else Modifier
                                )
                                .pointerInput(item.id, canvasW, canvasH) {
                                    detectDragGestures(
                                        onDragStart = { selectedTextId = item.id },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            vm.moveText(item.id, dragAmount.x / canvasW, dragAmount.y / canvasH)
                                        }
                                    )
                                }
                                .clickable { selectedTextId = if (isSelected) null else item.id }
                                .padding(horizontal = 3.dp, vertical = 1.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.text,
                                    color = Color(item.colorArgb),
                                    fontSize = fontSp,
                                    fontWeight = if (item.bold) FontWeight.Bold else FontWeight.Normal,
                                    lineHeight = fontSp * 1.25f
                                )
                                if (isSelected) {
                                    Spacer(Modifier.width(4.dp))
                                    Box(
                                        Modifier
                                            .size(18.dp)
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

                Spacer(Modifier.height(8.dp))
                val tip = when (activeTool) {
                    PdfEditorTool.PEN -> "Geser jari di atas halaman untuk tanda tangan atau mencoret."
                    PdfEditorTool.TEXT -> "Ketuk halaman PDF untuk menambah teks, lalu geser teks untuk memindahkan posisi."
                    PdfEditorTool.HIGHLIGHT -> "Geser jari di atas kalimat untuk menandai dengan stabilo kuning."
                    PdfEditorTool.WHITEOUT -> "Seret kotak putih (Tipe-X) untuk menutup teks yang salah, lalu timpa dengan alat Teks."
                    PdfEditorTool.REDACT -> "Seret kotak hitam untuk menyensor data sensitif secara permanen."
                }
                Hint(tip)
            }

            // 3. Tool Selector & Contextual Ink / Size Controls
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

                if (activeTool == PdfEditorTool.PEN || activeTool == PdfEditorTool.TEXT) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SectionLabel("Warna Tinta")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            EditorInkColor.entries.forEach { swatch ->
                                val selected = inkColor == swatch
                                Box(
                                    Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(swatch.argb))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) Color.White else Glass.Stroke,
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
                }

                if (activeTool == PdfEditorTool.PEN) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StrokeSizePreset.entries.forEach { preset ->
                            GlassChip(
                                text = preset.label,
                                selected = strokeSize == preset,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.selectStrokeSize(preset)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else if (activeTool == PdfEditorTool.TEXT) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextSizePreset.entries.forEach { preset ->
                            GlassChip(
                                text = preset.label,
                                selected = textSize == preset,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.selectTextSize(preset)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    GlassButton(
                        text = "Tambah Teks di Tengah Halaman",
                        icon = Icons.Rounded.Add,
                        primary = false,
                        compact = true,
                        onClick = {
                            draftText = ""
                            pendingTextAnchor = NormalizedPoint(0.24f, 0.45f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 4. Permanent Burn-In Save CTA
            GlassButton(
                text = if (annotations.isEmpty()) "Simpan PDF Hasil Edit" else "Simpan PDF Hasil Edit (${annotations.size} anotasi)",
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

    val anchor = pendingTextAnchor
    if (anchor != null) {
        AlertDialog(
            onDismissRequest = { pendingTextAnchor = null },
            containerColor = plainGlassSheetColor(),
            titleContentColor = Glass.TextPrimary,
            textContentColor = Glass.TextPrimary,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Tambah Teks ke PDF", style = MaterialTheme.typography.titleMedium) },
            text = {
                GlassTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    label = "Isi teks",
                    placeholder = "Misal: Disetujui · 26 Des 2026",
                    minLines = 2,
                    maxLines = 4
                )
            },
            confirmButton = {
                GlassButton(
                    text = "Tempel",
                    primary = true,
                    compact = true,
                    enabled = draftText.isNotBlank(),
                    onClick = {
                        vm.addText(draftText, anchor.x, anchor.y)
                        pendingTextAnchor = null
                    }
                )
            },
            dismissButton = {
                GlassButton(
                    text = "Batal",
                    primary = false,
                    compact = true,
                    onClick = { pendingTextAnchor = null }
                )
            }
        )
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
