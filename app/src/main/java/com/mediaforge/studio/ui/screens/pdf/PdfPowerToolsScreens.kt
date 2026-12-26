package com.mediaforge.studio.ui.screens.pdf

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FilterBAndW
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mediaforge.studio.pdf.DiffLineKind
import com.mediaforge.studio.ui.components.ChoiceRow
import com.mediaforge.studio.ui.components.EmptyPicker
import com.mediaforge.studio.ui.components.GlassButton
import com.mediaforge.studio.ui.components.GlassCard
import com.mediaforge.studio.ui.components.GlassChip
import com.mediaforge.studio.ui.components.GlassSwitch
import com.mediaforge.studio.ui.components.GlassTextField
import com.mediaforge.studio.ui.components.Hint
import com.mediaforge.studio.ui.components.LabeledSlider
import com.mediaforge.studio.ui.components.SectionLabel
import com.mediaforge.studio.ui.components.ToolPage
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.vm.ComparePdfViewModel
import com.mediaforge.studio.vm.CropPdfViewModel
import com.mediaforge.studio.vm.GrayscalePdfViewModel
import com.mediaforge.studio.vm.PdfMetadataViewModel
import kotlin.math.roundToInt

// ============================================================ 1. Crop PDF Margins

@Composable
internal fun CropPdfScreen(vm: CropPdfViewModel, onBack: () -> Unit) {
    val source by vm.source.collectAsState()
    val preview by vm.preview.collectAsState()
    val left by vm.left.collectAsState()
    val top by vm.top.collectAsState()
    val right by vm.right.collectAsState()
    val bottom by vm.bottom.collectAsState()
    val pageRange by vm.pageRange.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pick(uri)
    }

    ToolPage(
        title = "Crop Margin PDF",
        subtitle = "Potong margin putih berlebih atau tepi scan secara presisi",
        progress = progress,
        message = message,
        onDismissMessage = vm::dismissMessage,
        onBack = onBack
    ) {
        val src = source
        if (src == null) {
            EmptyPicker(
                title = "Pilih File PDF untuk Dipotong Margin",
                subtitle = "Pratinjau area potong secara langsung sebelum disimpan",
                icon = Icons.Rounded.Crop,
                onClick = { picker.launch(arrayOf("application/pdf")) }
            )
        } else {
            PdfSourceCard(src) { picker.launch(arrayOf("application/pdf")) }

            val bmp = preview
            if (bmp != null && !bmp.isRecycled) {
                val ratio = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.45f, 2f)
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
                    SectionLabel("Pratinjau Area Potong (Hal 1)")
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(ratio)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Preview Crop",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                        Canvas(Modifier.fillMaxSize()) {
                            val cx = left * size.width
                            val cy = top * size.height
                            val cw = ((1f - left - right) * size.width).coerceAtLeast(4f)
                            val ch = ((1f - top - bottom) * size.height).coerceAtLeast(4f)
                            val shade = Color.Black.copy(alpha = 0.45f)
                            drawRect(shade, Offset(0f, 0f), Size(size.width, cy))
                            drawRect(shade, Offset(0f, cy + ch), Size(size.width, (size.height - cy - ch).coerceAtLeast(0f)))
                            drawRect(shade, Offset(0f, cy), Size(cx, ch))
                            drawRect(shade, Offset(cx + cw, cy), Size((size.width - cx - cw).coerceAtLeast(0f), ch))
                            drawRect(
                                color = Color(0xFF06B6D4),
                                topLeft = Offset(cx, cy),
                                size = Size(cw, ch),
                                style = Stroke(width = 3f)
                            )
                        }
                    }
                }
            }

            GlassCard(Modifier.fillMaxWidth()) {
                SectionLabel("Preset Cepat")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tipis 5%" to 0.05f, "Sedang 10%" to 0.10f, "Ketat 18%" to 0.18f, "Reset" to 0f).forEach { (lbl, frac) ->
                        GlassChip(
                            text = lbl,
                            selected = left == frac && top == frac && right == frac && bottom == frac,
                            onClick = { vm.applyUniformPreset(frac) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LabeledSlider("Margin Kiri", "${(left * 100).roundToInt()}%", left, 0f..0.35f, vm::setLeft)
                LabeledSlider("Margin Atas", "${(top * 100).roundToInt()}%", top, 0f..0.35f, vm::setTop)
                LabeledSlider("Margin Kanan", "${(right * 100).roundToInt()}%", right, 0f..0.35f, vm::setRight)
                LabeledSlider("Margin Bawah", "${(bottom * 100).roundToInt()}%", bottom, 0f..0.35f, vm::setBottom)
                Spacer(Modifier.height(8.dp))
                GlassTextField(
                    value = pageRange,
                    onValueChange = vm::setPageRange,
                    label = "Halaman (all atau 1-3, 5)",
                    singleLine = true
                )
            }

            GlassButton(
                text = "Simpan PDF Hasil Potong",
                icon = Icons.Rounded.Download,
                primary = true,
                onClick = vm::export,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ============================================================ 2. Grayscale / Ink-Saver PDF

@Composable
internal fun GrayscalePdfScreen(vm: GrayscalePdfViewModel, onBack: () -> Unit) {
    val source by vm.source.collectAsState()
    val highContrast by vm.highContrast.collectAsState()
    val dpi by vm.dpi.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pick(uri)
    }

    ToolPage(
        title = "PDF Hitam-Putih",
        subtitle = "Konversi PDF berwarna jadi hitam-putih tajam siap cetak hemat tinta",
        progress = progress,
        message = message,
        onDismissMessage = vm::dismissMessage,
        onBack = onBack
    ) {
        val src = source
        if (src == null) {
            EmptyPicker(
                title = "Pilih File PDF Berwarna",
                subtitle = "Ubah ke skala abu-abu atau kontras tinggi hemat tinta printer",
                icon = Icons.Rounded.FilterBAndW,
                onClick = { picker.launch(arrayOf("application/pdf")) }
            )
        } else {
            PdfSourceCard(src) { picker.launch(arrayOf("application/pdf")) }

            GlassCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Mode Hemat Tinta (Kontras Tinggi)", style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                        Hint("Membersihkan bayangan abu-abu kertas scan menjadi putih bersih")
                    }
                    GlassSwitch(highContrast, vm::setHighContrast)
                }
                Spacer(Modifier.height(12.dp))
                SectionLabel("Ketajaman Cetak (DPI)")
                Spacer(Modifier.height(6.dp))
                ChoiceRow(
                    options = listOf(120, 150, 200),
                    selected = dpi,
                    label = { "${it} DPI" },
                    onSelect = vm::setDpi
                )
            }

            GlassButton(
                text = "Buat PDF Hitam-Putih",
                icon = Icons.Rounded.Download,
                primary = true,
                onClick = vm::export,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ============================================================ 3. Compare 2 PDFs

@Composable
internal fun ComparePdfScreen(vm: ComparePdfViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val srcA by vm.sourceA.collectAsState()
    val srcB by vm.sourceB.collectAsState()
    val summary by vm.summary.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()
    var onlyDiffs by remember { mutableStateOf(true) }

    val pickerA = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pickA(uri)
    }
    val pickerB = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pickB(uri)
    }

    ToolPage(
        title = "Bandingkan 2 PDF",
        subtitle = "Cek perbedaan teks antar dua versi dokumen secara offline",
        progress = progress,
        message = message,
        onDismissMessage = vm::dismissMessage,
        onBack = onBack
    ) {
        GlassCard(Modifier.fillMaxWidth()) {
            SectionLabel("Dokumen A (Versi Lama)")
            Spacer(Modifier.height(6.dp))
            if (srcA == null) {
                GlassButton("Pilih PDF Pertama", primary = false, onClick = { pickerA.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth())
            } else {
                PdfSourceCard(srcA!!) { pickerA.launch(arrayOf("application/pdf")) }
            }

            Spacer(Modifier.height(12.dp))
            SectionLabel("Dokumen B (Versi Baru)")
            Spacer(Modifier.height(6.dp))
            if (srcB == null) {
                GlassButton("Pilih PDF Kedua", primary = false, onClick = { pickerB.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth())
            } else {
                PdfSourceCard(srcB!!) { pickerB.launch(arrayOf("application/pdf")) }
            }
        }

        GlassButton(
            text = "Bandingkan Sekarang",
            icon = Icons.AutoMirrored.Rounded.CompareArrows,
            primary = true,
            enabled = srcA != null && srcB != null,
            onClick = vm::compare,
            modifier = Modifier.fillMaxWidth()
        )

        val diff = summary
        if (diff != null) {
            GlassCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DiffStatBadge("+${diff.addedCount} Ditambah", Glass.Emerald, Modifier.weight(1f))
                    DiffStatBadge("-${diff.removedCount} Dihapus", Glass.Danger, Modifier.weight(1f))
                    DiffStatBadge("=${diff.unchangedCount} Sama", Glass.TextSecondary, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    GlassChip("Hanya Perbedaan", selected = onlyDiffs, onClick = { onlyDiffs = !onlyDiffs })
                    Spacer(Modifier.weight(1f))
                    GlassButton(
                        text = "Salin",
                        icon = Icons.Rounded.ContentCopy,
                        primary = false,
                        compact = true,
                        onClick = {
                            val txt = diff.lines.filter { !onlyDiffs || it.kind != DiffLineKind.UNCHANGED }
                                .joinToString("\n") { line ->
                                    when (line.kind) {
                                        DiffLineKind.ADDED -> "+ ${line.text}"
                                        DiffLineKind.REMOVED -> "- ${line.text}"
                                        DiffLineKind.UNCHANGED -> "  ${line.text}"
                                    }
                                }
                            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("PDF Diff", txt.ifBlank { "Tidak ada perbedaan teks." }))
                            Toast.makeText(ctx, "Ringkasan diff disalin", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
                val displayed = diff.lines.filter { !onlyDiffs || it.kind != DiffLineKind.UNCHANGED }
                if (displayed.isEmpty()) {
                    Hint("Tidak ada perbedaan teks yang ditemukan antara kedua dokumen.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        displayed.take(120).forEach { line ->
                            val bg = when (line.kind) {
                                DiffLineKind.ADDED -> Glass.Emerald.copy(alpha = 0.16f)
                                DiffLineKind.REMOVED -> Glass.Danger.copy(alpha = 0.16f)
                                DiffLineKind.UNCHANGED -> Color.Transparent
                            }
                            val fg = when (line.kind) {
                                DiffLineKind.ADDED -> Glass.Emerald
                                DiffLineKind.REMOVED -> Glass.Danger
                                DiffLineKind.UNCHANGED -> Glass.TextSecondary
                            }
                            val prefix = when (line.kind) {
                                DiffLineKind.ADDED -> "+ "
                                DiffLineKind.REMOVED -> "- "
                                DiffLineKind.UNCHANGED -> "  "
                            }
                            Text(
                                text = prefix + line.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = fg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiffStatBadge(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = color)
    }
}

// ============================================================ 4. PDF Metadata Editor & Privacy Stripper

@Composable
internal fun PdfMetadataScreen(vm: PdfMetadataViewModel, onBack: () -> Unit) {
    val source by vm.source.collectAsState()
    val meta by vm.meta.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pick(uri)
    }

    ToolPage(
        title = "Metadata PDF",
        subtitle = "Lihat, edit, atau hapus info penulis & properti tersembunyi PDF",
        progress = progress,
        message = message,
        onDismissMessage = vm::dismissMessage,
        onBack = onBack
    ) {
        val src = source
        if (src == null) {
            EmptyPicker(
                title = "Pilih File PDF",
                subtitle = "Periksa judul, penulis, subjek, dan hapus metadata privasi",
                icon = Icons.Rounded.Info,
                onClick = { picker.launch(arrayOf("application/pdf")) }
            )
        } else {
            PdfSourceCard(src) { picker.launch(arrayOf("application/pdf")) }

            GlassCard(Modifier.fillMaxWidth()) {
                SectionLabel("Properti Dokumen PDF")
                Spacer(Modifier.height(8.dp))
                GlassTextField(meta.title, { v -> vm.update { it.copy(title = v) } }, "Judul (Title)", singleLine = true)
                Spacer(Modifier.height(8.dp))
                GlassTextField(meta.author, { v -> vm.update { it.copy(author = v) } }, "Penulis (Author)", singleLine = true)
                Spacer(Modifier.height(8.dp))
                GlassTextField(meta.subject, { v -> vm.update { it.copy(subject = v) } }, "Subjek (Subject)", singleLine = true)
                Spacer(Modifier.height(8.dp))
                GlassTextField(meta.keywords, { v -> vm.update { it.copy(keywords = v) } }, "Kata Kunci (Keywords)", singleLine = true)
                Spacer(Modifier.height(8.dp))
                GlassTextField(meta.creator, { v -> vm.update { it.copy(creator = v) } }, "Pembuat (Creator)", singleLine = true)
                Spacer(Modifier.height(8.dp))
                GlassTextField(meta.producer, { v -> vm.update { it.copy(producer = v) } }, "Produser (Producer)", singleLine = true)
            }

            GlassButton(
                text = "Simpan Perubahan Metadata",
                icon = Icons.Rounded.Save,
                primary = true,
                onClick = { vm.saveMetadata(stripAll = false) },
                modifier = Modifier.fillMaxWidth()
            )
            GlassButton(
                text = "Hapus Semua Metadata (Mode Privasi)",
                icon = Icons.Rounded.CleaningServices,
                primary = false,
                onClick = { vm.saveMetadata(stripAll = true) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
