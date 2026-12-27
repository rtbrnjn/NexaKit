package com.mediaforge.studio.ui.screens.media

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropLandscape
import androidx.compose.material.icons.rounded.CropPortrait
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FilterFrames
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mediaforge.studio.media.COLLAGE_BACKGROUNDS
import com.mediaforge.studio.media.CanvasPattern
import com.mediaforge.studio.media.CanvasRatio
import com.mediaforge.studio.media.CollageAspect
import com.mediaforge.studio.media.CollageCaptionStyle
import com.mediaforge.studio.media.CollageCellTransform
import com.mediaforge.studio.media.CollageFilter
import com.mediaforge.studio.media.CollageGradientPreset
import com.mediaforge.studio.media.CollagePhotoMode
import com.mediaforge.studio.media.CollageRatioCategory
import com.mediaforge.studio.media.CollageRenderer
import com.mediaforge.studio.media.CollageStyle
import com.mediaforge.studio.media.DeviceFinish
import com.mediaforge.studio.media.DeviceFrameStyle
import com.mediaforge.studio.media.MeshPreset
import com.mediaforge.studio.media.MockBackground
import com.mediaforge.studio.media.MockupBadgePosition
import com.mediaforge.studio.media.MockupRenderer
import com.mediaforge.studio.media.MockupTemplate
import com.mediaforge.studio.media.STUDIO_SOLID_PRESETS
import com.mediaforge.studio.ui.components.ChoiceRow
import com.mediaforge.studio.ui.components.EmptyPicker
import com.mediaforge.studio.ui.components.GlassButton
import com.mediaforge.studio.ui.components.GlassCard
import com.mediaforge.studio.ui.components.GlassChip
import com.mediaforge.studio.ui.components.GlassIconButton
import com.mediaforge.studio.ui.components.GlassSegmentedBar
import com.mediaforge.studio.ui.components.GlassSwitch
import com.mediaforge.studio.ui.components.GlassTextField
import com.mediaforge.studio.ui.components.Hint
import com.mediaforge.studio.ui.components.LabeledSlider
import com.mediaforge.studio.ui.components.SectionLabel
import com.mediaforge.studio.ui.components.ToolPage
import com.mediaforge.studio.ui.components.UriImage
import com.mediaforge.studio.ui.components.blockParentPagerSwipe
import com.mediaforge.studio.ui.components.horizontalCarouselScroll
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.vm.CollageViewModel
import com.mediaforge.studio.vm.MockupViewModel
import dev.chrisbanes.haze.HazeState
import kotlin.math.roundToInt

@Composable
internal fun MockupTab(vm: MockupViewModel, topPadding: Dp, hazeState: HazeState?) {
    val uri by vm.uri.collectAsState()
    val params by vm.params.collectAsState()
    val preview by vm.preview.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()
    val (exportW, exportH) = MockupRenderer.outputSize(params.ratio, 1440)
    val canvasAspect = (params.ratio.w.toFloat() / params.ratio.h.coerceAtLeast(1)).coerceIn(0.56f, 1.9f)

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
        if (u != null) vm.setProduct(u)
    }

    ToolPage(
        title = null,
        subtitle = null,
        progress = progress,
        message = message,
        onDismissMessage = vm::dismissMessage,
        topPadding = topPadding,
        hazeState = hazeState
    ) {
        if (uri == null) {
            EmptyPicker(
                title = "Pilih Foto / Screenshot",
                subtitle = "9 bingkai studio (3D Card, iPhone Island, Polaroid, Glass Bento, Laptop), 4 finish metalik, pola & stiker promo",
                icon = Icons.Rounded.FilterFrames,
                onClick = { picker.launch("image/*") }
            )
        } else {
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        params.frameStyle.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = Glass.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${params.ratio.w}:${params.ratio.h} • ${(params.scale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Glass.Cyan
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 330.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Glass.CardFillSubtle)
                        .blockParentPagerSwipe(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .aspectRatio(canvasAspect)
                            .clip(RoundedCornerShape(12.dp))
                            .pointerInput(params.ratio) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    if (zoom != 1f || pan != Offset.Zero) {
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        vm.transformMockup(zoom, pan.x / w, pan.y / h)
                                    }
                                }
                            }
                    ) {
                        val bmp = preview
                        if (bmp != null && !bmp.isRecycled) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Mockup preview",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Hint("Cubit 2 jari untuk zoom atau geser 1 jari untuk atur posisi bingkai di canvas.")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(
                        text = "Ganti Foto",
                        icon = Icons.Rounded.PhotoLibrary,
                        primary = false,
                        compact = true,
                        onClick = { picker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    )
                    GlassButton(
                        text = "Reset Posisi",
                        icon = Icons.Rounded.Refresh,
                        primary = false,
                        compact = true,
                        onClick = vm::resetTransform,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionLabel("Template Studio 1-Ketuk")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MockupTemplate.entries.forEach { tpl ->
                    GlassChip(
                        text = tpl.label,
                        selected = false,
                        onClick = { vm.applyTemplate(tpl) }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            SectionLabel("Bingkai Perangkat (9 Gaya)")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeviceFrameStyle.entries.forEach { style ->
                    GlassChip(
                        text = style.label,
                        selected = params.frameStyle == style,
                        onClick = { vm.setFrameStyle(style) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Hint(params.frameStyle.subtitle)

            Spacer(Modifier.height(12.dp))
            SectionLabel("Material / Finish Bodi")
            Spacer(Modifier.height(6.dp))
            ChoiceRow(DeviceFinish.entries, params.finish, { it.label }, vm::setFinish)

            Spacer(Modifier.height(12.dp))
            SectionLabel("Rasio Ekspor (${exportW}×${exportH} px)")
            Spacer(Modifier.height(6.dp))
            ChoiceRow(CanvasRatio.entries, params.ratio, { it.label }, vm::setRatio)
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionLabel("Latar Belakang Canvas")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                val smartSelected = params.background is MockBackground.SmartPalette
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF06B6D4), Color(0xFF8B5CF6), Color(0xFFEC4899))
                                )
                            )
                            .border(
                                width = if (smartSelected) 2.5.dp else 1.dp,
                                color = if (smartSelected) Glass.Cyan else Glass.Stroke,
                                shape = CircleShape
                            )
                            .clickable { vm.setBackground(MockBackground.SmartPalette) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = "Auto Palette",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Auto Color",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (smartSelected) Glass.Cyan else Glass.TextSecondary
                    )
                }

                val blurredSelected = params.background is MockBackground.BlurredImage
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Glass.Cyan.copy(alpha = 0.45f), Glass.Emerald.copy(alpha = 0.35f))
                                )
                            )
                            .border(
                                width = if (blurredSelected) 2.5.dp else 1.dp,
                                color = if (blurredSelected) Glass.Cyan else Glass.Stroke,
                                shape = CircleShape
                            )
                            .clickable { vm.setBackground(MockBackground.BlurredImage) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.BlurOn,
                            contentDescription = "Blurred Photo",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Blurred",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (blurredSelected) Glass.Cyan else Glass.TextSecondary
                    )
                }

                STUDIO_SOLID_PRESETS.forEach { preset ->
                    val selected = (params.background as? MockBackground.Solid)?.color == preset.color
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ColorSwatchCircle(
                            argb = preset.color,
                            selected = selected,
                            sizeDp = 46.dp,
                            onClick = { vm.setBackground(MockBackground.Solid(preset.color)) }
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Glass.Cyan else Glass.TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            SectionLabel("Ambient Gradient (8 Tema)")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MeshPreset.entries.forEach { preset ->
                    val selected = (params.background as? MockBackground.Mesh)?.preset == preset
                    val colors = listOf(Color(preset.base)) + preset.blobs.take(2).map { Color(it.color).copy(alpha = 0.92f) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(colors))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Glass.Cyan else Glass.Stroke,
                                    shape = CircleShape
                                )
                                .clickable { vm.setBackground(MockBackground.Mesh(preset)) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    null,
                                    tint = if (preset.light) Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Glass.Cyan else Glass.TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            SectionLabel("Pola Tekstur Canvas")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CanvasPattern.entries.forEach { pat ->
                    GlassChip(
                        text = pat.label,
                        selected = params.pattern == pat,
                        onClick = { vm.setPattern(pat) }
                    )
                }
            }
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionLabel("Teks Promo, Stiker Badge & Watermark")
            Spacer(Modifier.height(8.dp))
            val quickBadges = listOf("", "NEW", "PRO", "50% OFF", "v1.6", "FREE")
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickBadges.forEach { badge ->
                    GlassChip(
                        text = if (badge.isEmpty()) "Tanpa Badge" else badge,
                        selected = params.promoBadge.equals(badge, ignoreCase = true),
                        onClick = { vm.update { it.copy(promoBadge = badge) } }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            GlassTextField(
                value = params.promoBadge,
                onValueChange = { txt -> vm.update { it.copy(promoBadge = txt.take(18)) } },
                label = "Teks Stiker Badge Sudut (Opsional)",
                placeholder = "mis. NEW, PRO, DISKON 30%",
                singleLine = true
            )
            if (params.promoBadge.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                ChoiceRow(MockupBadgePosition.entries, params.badgePosition, { it.label }, vm::setBadgePosition)
            }
            Spacer(Modifier.height(10.dp))
            GlassTextField(
                value = params.headline,
                onValueChange = { txt -> vm.update { it.copy(headline = txt.take(42)) } },
                label = "Judul Promo Atas (Opsional)",
                placeholder = "mis. DocPix v1.6 · Liquid Glass",
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            GlassTextField(
                value = params.subtitle,
                onValueChange = { txt -> vm.update { it.copy(subtitle = txt.take(64)) } },
                label = "Subjudul Promo (Opsional)",
                placeholder = "mis. 19 Alat PDF & Media Offline",
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            GlassTextField(
                value = params.watermark,
                onValueChange = { txt -> vm.update { it.copy(watermark = txt.take(40)) } },
                label = "Watermark Bawah (Opsional)",
                placeholder = "mis. @docpix.app",
                singleLine = true
            )
        }

        GlassCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Pantulan Kaca Tipis", style = MaterialTheme.typography.titleMedium, color = Glass.TextPrimary)
                    Hint("Kilau kaca halus pada layar & bingkai perangkat")
                }
                GlassSwitch(params.glassReflection) { on -> vm.update { it.copy(glassReflection = on) } }
            }
            Spacer(Modifier.height(8.dp))
            LabeledSlider(
                label = "Zoom / Skala Bingkai",
                valueText = "${(params.scale * 100).roundToInt()}%",
                value = params.scale,
                range = 0.65f..1.45f,
                onChange = { v -> vm.update { it.copy(scale = v) } }
            )
            LabeledSlider(
                label = "Kemiringan (Tilt)",
                valueText = "${params.tiltDegrees.roundToInt()}°",
                value = params.tiltDegrees,
                range = -15f..15f,
                onChange = { v -> vm.update { it.copy(tiltDegrees = v) } }
            )
            LabeledSlider(
                label = "Padding Canvas",
                valueText = "${(params.padding * 100).toInt()}%",
                value = params.padding,
                range = 0.04f..0.30f,
                onChange = { v -> vm.update { it.copy(padding = v) } }
            )
            LabeledSlider(
                label = "Sudut Lengkung (Radius)",
                valueText = "${params.cornerRadius.toInt()} px",
                value = params.cornerRadius,
                range = 0f..90f,
                onChange = { v -> vm.update { it.copy(cornerRadius = v) } }
            )
            LabeledSlider(
                label = "Soft Drop Shadow",
                valueText = "${(params.shadow * 100).toInt()}%",
                value = params.shadow,
                range = 0f..1f,
                onChange = { v -> vm.update { it.copy(shadow = v) } }
            )
        }

        GlassButton(
            text = "Ekspor Mockup PNG (${params.ratio.w}:${params.ratio.h})",
            icon = Icons.Rounded.Download,
            enabled = uri != null,
            onClick = vm::export,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun CollageTab(vm: CollageViewModel, topPadding: Dp, hazeState: HazeState?) {
    val haptics = LocalHapticFeedback.current
    val photos by vm.photos.collectAsState()
    val params by vm.params.collectAsState()
    val selectedCell by vm.selectedCell.collectAsState()
    val preview by vm.preview.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()
    val (exportW, exportH) = CollageRenderer.outputSize(params.aspect, 2160)
    val collageAspect = (params.aspect.w.toFloat() / params.aspect.h.coerceAtLeast(1)).coerceIn(0.56f, 1.9f)

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) vm.setPhotos(uris)
    }
    val addMorePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) vm.addPhotos(uris)
    }

    val cellBounds = remember(params.style, params.aspect, params.spacing, params.outerMargin, params.caption, photos.size) {
        if (photos.size >= 2) CollageRenderer.normalizedCellBounds(params, photos.size) else emptyList()
    }
    val activeCellIdx = selectedCell.coerceIn(0, (photos.lastIndex).coerceAtLeast(0))
    val activeTx = params.cellTransforms[activeCellIdx] ?: CollageCellTransform()

    ToolPage(
        title = null,
        subtitle = null,
        progress = progress,
        message = message,
        onDismissMessage = vm::dismissMessage,
        topPadding = topPadding,
        hazeState = hazeState
    ) {
        if (photos.size < 2) {
            EmptyPicker(
                title = "Pilih 2 hingga 9 Foto",
                subtitle = if (photos.size == 1) "1 foto dipilih — pilih 2–9 gambar untuk kolase" else "10 layout studio (Film 35mm, Diagonal, Majalah, Scrapbook), 7 filter warna, cubit & geser bebas",
                icon = Icons.Rounded.AutoAwesomeMosaic,
                onClick = { picker.launch("image/*") }
            )
        } else {
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${params.aspect.category.label} ${params.aspect.label} · Foto #${activeCellIdx + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Glass.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${exportW}×${exportH} · ${(activeTx.scale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Glass.Cyan
                    )
                }
                Spacer(Modifier.height(6.dp))

                // Interactive Pinch-to-Zoom, Drag-to-Pan & Tap-to-Select Collage Canvas
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 330.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Glass.CardFillSubtle)
                        .blockParentPagerSwipe(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .aspectRatio(collageAspect)
                            .clip(RoundedCornerShape(10.dp))
                            .pointerInput(cellBounds) {
                                detectTapGestures { offset ->
                                    val nx = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                    val ny = (offset.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                    val hit = cellBounds.indexOfFirst { r ->
                                        nx in r.left..r.right && ny in r.top..r.bottom
                                    }
                                    if (hit >= 0) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        vm.selectCell(hit)
                                    }
                                }
                            }
                            .pointerInput(activeCellIdx, cellBounds) {
                                detectTransformGestures { centroid, pan, zoom, _ ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val nx = (centroid.x / w).coerceIn(0f, 1f)
                                    val ny = (centroid.y / h).coerceIn(0f, 1f)
                                    val targetIdx = cellBounds.indexOfFirst { r ->
                                        nx in r.left..r.right && ny in r.top..r.bottom
                                    }.takeIf { it >= 0 } ?: activeCellIdx
                                    val cell = cellBounds.getOrNull(targetIdx)
                                    val cellW = ((cell?.width() ?: 0.5f) * w).coerceAtLeast(24f)
                                    val cellH = ((cell?.height() ?: 0.5f) * h).coerceAtLeast(24f)
                                    if (zoom != 1f || pan != Offset.Zero) {
                                        vm.transformCell(targetIdx, zoom, pan.x / cellW, pan.y / cellH)
                                    }
                                }
                            }
                    ) {
                        val bmp = preview
                        if (bmp != null && !bmp.isRecycled) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Interactive collage preview",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        // Highlight active selected cell outline cleanly
                        Canvas(Modifier.fillMaxSize()) {
                            val sel = cellBounds.getOrNull(activeCellIdx) ?: return@Canvas
                            val rx = sel.left * size.width
                            val ry = sel.top * size.height
                            val rw = (sel.right - sel.left) * size.width
                            val rh = (sel.bottom - sel.top) * size.height
                            drawRoundRect(
                                color = Color(0xFF06B6D4),
                                topLeft = Offset(rx, ry),
                                size = Size(rw, rh),
                                cornerRadius = CornerRadius(10f, 10f),
                                style = Stroke(width = 3.2f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Hint("Ketuk sel foto untuk memilih, cubit 2 jari untuk zoom, dan geser 1 jari untuk memposisikan foto.")

                // Manual Zoom, Rotate & Reset controls for the selected grid cell
                Spacer(Modifier.height(8.dp))
                LabeledSlider(
                    label = "Zoom Manual Foto #${activeCellIdx + 1}",
                    valueText = "${String.format("%.2fx", activeTx.scale)}",
                    value = activeTx.scale,
                    range = 1f..4f,
                    onChange = { s -> vm.setCellScale(activeCellIdx, s) }
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(
                        text = "Putar",
                        icon = Icons.AutoMirrored.Rounded.RotateRight,
                        primary = false,
                        compact = true,
                        onClick = { vm.rotateCell(activeCellIdx) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassButton(
                        text = "Balik",
                        icon = Icons.Rounded.Flip,
                        primary = activeTx.flipH,
                        compact = true,
                        onClick = { vm.flipCellHorizontal(activeCellIdx) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassButton(
                        text = "Acak",
                        icon = Icons.Rounded.Shuffle,
                        primary = false,
                        compact = true,
                        onClick = vm::shufflePhotos,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(
                        text = "Reset #${activeCellIdx + 1}",
                        icon = Icons.Rounded.Refresh,
                        primary = false,
                        compact = true,
                        onClick = { vm.resetCell(activeCellIdx) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassButton(
                        text = "Reset Semua",
                        primary = false,
                        compact = true,
                        onClick = vm::resetAllCells,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalCarouselScroll(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    photos.forEachIndexed { index, uri ->
                        val isSel = index == activeCellIdx
                        Column(
                            Modifier
                                .width(78.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Glass.CardFillSubtle)
                                .border(
                                    width = if (isSel) 1.8.dp else 1.dp,
                                    color = if (isSel) Glass.Cyan else Glass.Stroke,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { vm.selectCell(index) }
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp))) {
                                UriImage(uri, Modifier.fillMaxSize(), maxDim = 220)
                                Box(
                                    Modifier
                                        .align(Alignment.TopStart)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (isSel) Color(0xCC06B6D4) else Color.Black.copy(alpha = 0.6f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("${index + 1}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(3.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.65f))
                                        .clickable { vm.remove(index) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Close, "Remove", tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Left", { vm.move(index, -1) }, enabled = index > 0)
                                GlassIconButton(Icons.AutoMirrored.Rounded.ArrowForward, "Right", { vm.move(index, 1) }, enabled = index < photos.lastIndex)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(
                        text = "Pilih Ulang",
                        icon = Icons.Rounded.PhotoLibrary,
                        primary = false,
                        compact = true,
                        onClick = { picker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    )
                    if (photos.size < 9) {
                        GlassButton(
                            text = "Tambah (${photos.size}/9)",
                            icon = Icons.Rounded.AddPhotoAlternate,
                            primary = false,
                            compact = true,
                            onClick = { addMorePicker.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionLabel("Aspect Ratio")
            Spacer(Modifier.height(8.dp))
            GlassSegmentedBar(
                items = CollageRatioCategory.entries,
                selected = params.aspect.category,
                label = { it.label },
                icon = { cat ->
                    when (cat) {
                        CollageRatioCategory.SQUARE -> Icons.Rounded.CropSquare
                        CollageRatioCategory.PORTRAIT -> Icons.Rounded.CropPortrait
                        CollageRatioCategory.LANDSCAPE -> Icons.Rounded.CropLandscape
                    }
                },
                onSelect = vm::setRatioCategory,
                hazeState = null
            )

            Spacer(Modifier.height(10.dp))
            val categoryRatios = CollageAspect.entries.filter { it.category == params.aspect.category }
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categoryRatios.forEach { ratio ->
                    val pillLabel = when (ratio) {
                        CollageAspect.SQUARE -> "1:1 Feed Persegi"
                        CollageAspect.PORTRAIT_4_5 -> "4:5 Portrait Feed"
                        CollageAspect.PORTRAIT_9_16 -> "9:16 Reels / TikTok"
                        CollageAspect.LANDSCAPE_16_9 -> "16:9 YouTube / Banner"
                        CollageAspect.LANDSCAPE_4_3 -> "4:3 Presentasi"
                    }
                    GlassChip(
                        text = pillLabel,
                        selected = params.aspect == ratio,
                        onClick = { vm.setAspect(ratio) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Hint(params.aspect.description)
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionLabel("Pola Layout Studio (10 Gaya)")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CollageStyle.entries.forEach { style ->
                    GlassChip(
                        text = style.label,
                        selected = params.style == style,
                        onClick = { vm.setStyle(style) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            SectionLabel("Filter Warna Studio (Global)")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CollageFilter.entries.forEach { filter ->
                    GlassChip(
                        text = filter.label,
                        selected = params.globalFilter == filter,
                        onClick = { vm.setGlobalFilter(filter) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            SectionLabel("Penyesuaian Foto")
            Spacer(Modifier.height(6.dp))
            ChoiceRow(CollagePhotoMode.entries, params.photoMode, { it.label }, vm::setPhotoMode)
            Spacer(Modifier.height(4.dp))
            Hint(params.photoMode.description)

            Spacer(Modifier.height(12.dp))
            LabeledSlider(
                label = "Jarak Antar Foto (Gutter)",
                valueText = "${params.spacing.toInt()} px",
                value = params.spacing,
                range = 0f..60f,
                onChange = { v -> vm.update { it.copy(spacing = v) } }
            )
            LabeledSlider(
                label = "Margin Bingkai Luar",
                valueText = "${params.outerMargin.toInt()} px",
                value = params.outerMargin,
                range = 0f..72f,
                onChange = { v -> vm.update { it.copy(outerMargin = v) } }
            )
            LabeledSlider(
                label = "Corner Radius",
                valueText = "${params.cornerRadius.toInt()} px",
                value = params.cornerRadius,
                range = 0f..64f,
                onChange = { v -> vm.update { it.copy(cornerRadius = v) } }
            )
            LabeledSlider(
                label = "Bingkai Foto Cetak (Border)",
                valueText = "${params.cellBorderWidth.toInt()} px",
                value = params.cellBorderWidth,
                range = 0f..14f,
                onChange = { v -> vm.update { it.copy(cellBorderWidth = v) } }
            )
            LabeledSlider(
                label = "Bayangan Kartu (Shadow)",
                valueText = "${(params.cellShadow * 100).toInt()}%",
                value = params.cellShadow,
                range = 0f..1f,
                onChange = { v -> vm.update { it.copy(cellShadow = v) } }
            )
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionLabel("Tipografi Caption & Stiker Stamp")
            Spacer(Modifier.height(8.dp))
            val quickStamps = listOf("", "✦ 2026", "MEMORIES", "BEFORE / AFTER", "NEW DROP")
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickStamps.forEach { st ->
                    GlassChip(
                        text = if (st.isEmpty()) "Tanpa Stamp" else st,
                        selected = params.stampTag.equals(st, ignoreCase = true),
                        onClick = { vm.update { it.copy(stampTag = st) } }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            GlassTextField(
                value = params.caption,
                onValueChange = { txt -> vm.update { it.copy(caption = txt.take(48)) } },
                label = "Caption / Judul Bawah (Opsional)",
                placeholder = "mis. Liburan Bali · Des 2026",
                singleLine = true
            )
            if (params.caption.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                ChoiceRow(CollageCaptionStyle.entries, params.captionStyle, { it.label }, vm::setCaptionStyle)
            }

            Spacer(Modifier.height(14.dp))
            SectionLabel("Latar Gradasi Studio")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CollageGradientPreset.entries.forEach { grad ->
                    val selected = params.gradientPreset == grad
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (grad == CollageGradientPreset.NONE) Brush.linearGradient(listOf(Color(params.background), Color(params.background)))
                                    else Brush.linearGradient(listOf(Color(grad.startArgb), Color(grad.endArgb)))
                                )
                                .border(
                                    width = if (selected) 2.4.dp else 1.dp,
                                    color = if (selected) Glass.Cyan else Glass.Stroke,
                                    shape = CircleShape
                                )
                                .clickable { vm.setGradientPreset(grad) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            grad.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Glass.Cyan else Glass.TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Tekstur Titik Canvas (Dot Grid)", style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                    Hint("Tambahkan pola titik halus di latar kolase")
                }
                GlassSwitch(checked = params.canvasDots) { on -> vm.update { it.copy(canvasDots = on) } }
            }

            Spacer(Modifier.height(12.dp))
            SectionLabel("Warna Solid Bingkai (10 Warna)")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                COLLAGE_BACKGROUNDS.forEach { argb ->
                    ColorSwatchCircle(
                        argb = argb,
                        selected = params.gradientPreset == CollageGradientPreset.NONE && params.background == argb,
                        onClick = { vm.update { it.copy(gradientPreset = CollageGradientPreset.NONE, background = argb) } }
                    )
                }
            }
        }

        GlassButton(
            text = "Ekspor Kolase PNG (${params.aspect.label})",
            icon = Icons.Rounded.Download,
            enabled = photos.size >= 2,
            onClick = vm::export,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ColorSwatchCircle(
    argb: Int,
    selected: Boolean,
    sizeDp: Dp = 38.dp,
    onClick: () -> Unit
) {
    val swatchColor = Color(argb)
    Box(
        Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(swatchColor)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) Glass.Cyan else Glass.Stroke,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            val darkCheck = swatchColor.red * 0.3f + swatchColor.green * 0.6f > 0.5f
            Icon(Icons.Rounded.Check, null, tint = if (darkCheck) Color.Black else Color.White, modifier = Modifier.size(16.dp))
        }
    }
}
