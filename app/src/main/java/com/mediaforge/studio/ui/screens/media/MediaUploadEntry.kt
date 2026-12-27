package com.mediaforge.studio.ui.screens.media

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.FilterFrames
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mediaforge.studio.core.SavedFile
import com.mediaforge.studio.ui.components.EngravedIconBadge
import com.mediaforge.studio.ui.components.GlassButton
import com.mediaforge.studio.ui.components.GlassCard
import com.mediaforge.studio.ui.components.Hint
import com.mediaforge.studio.ui.components.RecentCreationsCard
import com.mediaforge.studio.ui.components.SectionLabel
import com.mediaforge.studio.ui.components.UriImage
import com.mediaforge.studio.ui.components.clearGlassScrollMask
import com.mediaforge.studio.ui.components.diagonalGlassBorder
import com.mediaforge.studio.ui.components.horizontalCarouselScroll
import com.mediaforge.studio.ui.screens.MediaTool
import com.mediaforge.studio.ui.theme.Glass
import dev.chrisbanes.haze.HazeState

/** Zero-Blur Pure Colorless Crystal Clear upload hero shown before the user picks photo(s). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MediaUploadWelcome(
    topPadding: Dp,
    hazeState: HazeState?,
    resetSignal: Int = 0,
    onPickPhotos: () -> Unit,
    onScanDocument: () -> Unit = {},
    recentFiles: List<SavedFile> = emptyList(),
    onRemoveRecent: (SavedFile) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) scrollState.animateScrollTo(0)
    }

    Column(
        Modifier
            .fillMaxSize()
            .clearGlassScrollMask(topFade = 24.dp, bottomFade = 36.dp)
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = topPadding + 12.dp, bottom = 120.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(
            Modifier.fillMaxWidth(),
            accent = Glass.TextPrimary,
            onClick = onPickPhotos,
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 28.dp)
        ) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EngravedIconBadge(
                    icon = Icons.Rounded.AddPhotoAlternate,
                    size = 60.dp,
                    iconSize = 28.dp,
                    shape = CircleShape
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Unggah Foto untuk Memulai",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Glass.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Kompres cerdas, buat mockup perangkat, atau susun kolase langsung di perangkat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Glass.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                GlassButton(
                    text = "Pilih Foto dari Galeri",
                    icon = Icons.Rounded.AddPhotoAlternate,
                    primary = true,
                    onClick = onPickPhotos,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CapabilityPill(Icons.Rounded.OfflineBolt, "100% Offline")
                    CapabilityPill(Icons.Rounded.VerifiedUser, "EXIF Safe")
                    CapabilityPill(Icons.Rounded.FolderZip, "Batch ZIP")
                }
            }
        }

        MediaActionRowCard(
            title = "Scan Dokumen (Kamera)",
            subtitle = "Auto-crop presisi & koreksi perspektif ke PDF atau JPG",
            icon = Icons.Rounded.DocumentScanner,
            onClick = onScanDocument
        )

        RecentCreationsCard(
            files = recentFiles,
            onRemove = onRemoveRecent
        )
    }
}

@Composable
private fun CapabilityPill(icon: ImageVector, label: String) {
    val isDark = Glass.IsDark
    val isGlass = Glass.IsGlass
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (!isGlass) Glass.CardFillSubtle
                else if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.34f)
            )
            .border(1.dp, diagonalGlassBorder(isDark = isDark), RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (isGlass) Glass.TextPrimary else Glass.Cyan, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = Glass.TextPrimary)
    }
}

/** Focused tool chooser revealed after photo(s) are uploaded. */
@Composable
internal fun MediaActionChooser(
    uris: List<Uri>,
    topPadding: Dp,
    hazeState: HazeState?,
    resetSignal: Int = 0,
    onSelectTool: (MediaTool) -> Unit,
    onPickNewPhotos: () -> Unit,
    onReset: () -> Unit,
    recentFiles: List<SavedFile> = emptyList(),
    onRemoveRecent: (SavedFile) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) scrollState.animateScrollTo(0)
    }

    Column(
        Modifier
            .fillMaxSize()
            .clearGlassScrollMask(topFade = 24.dp, bottomFade = 36.dp)
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = topPadding, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(Modifier.fillMaxWidth(), accent = Glass.TextPrimary, contentPadding = PaddingValues(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${uris.size} Foto Siap Diproses", style = MaterialTheme.typography.titleMedium, color = Glass.TextPrimary)
                    Hint("Pilih alat yang ingin digunakan untuk foto di bawah ini")
                }
                GlassButton(
                    text = "Ganti",
                    icon = Icons.Rounded.AddPhotoAlternate,
                    primary = false,
                    compact = true,
                    onClick = onPickNewPhotos
                )
                Spacer(Modifier.width(6.dp))
                GlassButton(
                    text = "Reset",
                    icon = Icons.Rounded.Refresh,
                    primary = false,
                    compact = true,
                    onClick = onReset
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalCarouselScroll(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uris.take(10).forEach { uri ->
                    UriImage(
                        uri = uri,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        maxDim = 220
                    )
                }
            }
        }

        SectionLabel("Pilih Tindakan")

        MediaActionRowCard(
            title = "Compress & Bersihkan EXIF",
            subtitle = "Perkecil ukuran JPG/WEBP (${uris.size} foto) dan hapus tag lokasi GPS",
            icon = Icons.Rounded.Compress,
            onClick = { onSelectTool(MediaTool.COMPRESS) }
        )

        MediaActionRowCard(
            title = "Studio Product Mockup",
            subtitle = "9 bingkai (3D Card, Island, Polaroid, Bento), 4 finish metalik & badge promo",
            icon = Icons.Rounded.FilterFrames,
            onClick = { onSelectTool(MediaTool.MOCKUP) }
        )

        MediaActionRowCard(
            title = "Creative Collage Studio",
            subtitle = if (uris.size >= 2) {
                "Susun ${uris.size.coerceAtMost(9)} foto · 10 layout (Film 35mm, Scrapbook, Diagonal) & 7 filter"
            } else {
                "Butuh 2–9 foto · tambah foto di dalam editor Kolase Studio"
            },
            icon = Icons.Rounded.AutoAwesomeMosaic,
            onClick = { onSelectTool(MediaTool.COLLAGE) }
        )

        RecentCreationsCard(
            files = recentFiles,
            onRemove = onRemoveRecent
        )
    }
}

@Composable
private fun MediaActionRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    GlassCard(
        Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EngravedIconBadge(
                icon = icon,
                size = 44.dp,
                iconSize = 22.dp,
                shape = CircleShape
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Glass.TextPrimary)
                Spacer(Modifier.height(2.dp))
                Hint(subtitle)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Glass.TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}
