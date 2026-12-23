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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.mediaforge.studio.ui.components.horizontalCarouselScroll
import com.mediaforge.studio.ui.screens.MediaTool
import com.mediaforge.studio.ui.theme.Glass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/** Editorial Precision Liquid Glass 2.0 upload hero shown before the user picks photo(s). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MediaUploadWelcome(
    topPadding: Dp,
    hazeState: HazeState?,
    onPickPhotos: () -> Unit,
    onScanDocument: () -> Unit = {},
    recentFiles: List<SavedFile> = emptyList(),
    onRemoveRecent: (SavedFile) -> Unit = {}
) {
    Column(
        Modifier
            .fillMaxSize()
            .let { if (hazeState != null) it.hazeSource(hazeState, zIndex = 1f) else it }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = topPadding + 12.dp, bottom = 120.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(
            Modifier.fillMaxWidth(),
            accent = Glass.Cyan,
            onClick = onPickPhotos,
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 28.dp)
        ) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EngravedIconBadge(
                    icon = Icons.Rounded.AddPhotoAlternate,
                    accent = Glass.Cyan,
                    size = 60.dp,
                    iconSize = 29.dp,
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
                    CapabilityPill(Icons.Rounded.OfflineBolt, "100% Offline", Glass.Emerald)
                    CapabilityPill(Icons.Rounded.VerifiedUser, "EXIF Safe", Glass.Cyan)
                    CapabilityPill(Icons.Rounded.FolderZip, "Batch ZIP", Glass.Indigo)
                }
            }
        }

        MediaActionRowCard(
            title = "Scan Dokumen (Kamera)",
            subtitle = "Auto-crop presisi & koreksi perspektif ke PDF atau JPG",
            icon = Icons.Rounded.DocumentScanner,
            accent = Glass.Cyan,
            onClick = onScanDocument
        )

        RecentCreationsCard(
            files = recentFiles,
            onRemove = onRemoveRecent
        )
    }
}

@Composable
private fun CapabilityPill(icon: ImageVector, label: String, accent: Color) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Glass.CardFillSubtle)
            .border(1.dp, Glass.Stroke, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = Glass.TextSecondary)
    }
}

/** Focused tool chooser revealed after photo(s) are uploaded. */
@Composable
internal fun MediaActionChooser(
    uris: List<Uri>,
    topPadding: Dp,
    hazeState: HazeState?,
    onSelectTool: (MediaTool) -> Unit,
    onPickNewPhotos: () -> Unit,
    onReset: () -> Unit,
    recentFiles: List<SavedFile> = emptyList(),
    onRemoveRecent: (SavedFile) -> Unit = {}
) {
    Column(
        Modifier
            .fillMaxSize()
            .let { if (hazeState != null) it.hazeSource(hazeState, zIndex = 1f) else it }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = topPadding, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(Modifier.fillMaxWidth(), accent = Glass.Emerald, contentPadding = PaddingValues(14.dp)) {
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
            accent = Glass.Emerald,
            onClick = { onSelectTool(MediaTool.COMPRESS) }
        )

        MediaActionRowCard(
            title = "Minimalist Product Mockup",
            subtitle = "Bingkai perangkat modern rasio 1:1, 4:5, 9:16, atau 16:9",
            icon = Icons.Rounded.FilterFrames,
            accent = Glass.Cyan,
            onClick = { onSelectTool(MediaTool.MOCKUP) }
        )

        MediaActionRowCard(
            title = "Clean Grid Collage",
            subtitle = if (uris.size >= 2) {
                "Susun ${uris.size.coerceAtMost(4)} foto menjadi kolase PNG tajam 2160px"
            } else {
                "Butuh 2–4 foto · tambah foto di dalam editor Kolase"
            },
            icon = Icons.Rounded.AutoAwesomeMosaic,
            accent = Glass.Indigo,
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
    accent: Color,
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
                accent = accent,
                size = 44.dp,
                iconSize = 22.dp,
                shape = RoundedCornerShape(14.dp)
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
