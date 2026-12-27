package com.mediaforge.studio.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mediaforge.studio.BuildConfig
import com.mediaforge.studio.R
import com.mediaforge.studio.ai.AiEngine
import com.mediaforge.studio.ai.AiPreference
import com.mediaforge.studio.ai.AiRouting
import com.mediaforge.studio.core.Actions
import com.mediaforge.studio.core.FileUtils
import com.mediaforge.studio.core.OutputKind
import com.mediaforge.studio.core.Permissions
import com.mediaforge.studio.core.Storage
import com.mediaforge.studio.data.BackdropTheme
import com.mediaforge.studio.data.UiStyle
import com.mediaforge.studio.pdf.PdfPageMode
import com.mediaforge.studio.ui.components.ChoiceRow
import com.mediaforge.studio.ui.components.EngravedIconBadge
import com.mediaforge.studio.ui.components.GlassButton
import com.mediaforge.studio.ui.components.GlassCard
import com.mediaforge.studio.ui.components.GlassIconButton
import com.mediaforge.studio.ui.components.GlassSwitch
import com.mediaforge.studio.ui.components.Hint
import com.mediaforge.studio.ui.components.LabeledSlider
import com.mediaforge.studio.ui.components.LiquidGlassTopHeader
import com.mediaforge.studio.ui.components.LocalHazeState
import com.mediaforge.studio.ui.components.OfflineBadge
import com.mediaforge.studio.ui.components.OnlineBadge
import com.mediaforge.studio.ui.components.SectionLabel
import com.mediaforge.studio.ui.components.UriImage
import com.mediaforge.studio.ui.components.clearGlassScrollMask
import com.mediaforge.studio.ui.components.diagonalGlassBorder
import com.mediaforge.studio.ui.components.horizontalCarouselScroll
import com.mediaforge.studio.ui.screens.settings.ApiKeyTutorialSheet
import com.mediaforge.studio.ui.screens.settings.ApiKeyVaultSection
import com.mediaforge.studio.ui.screens.settings.FeedbackReportSheet
import com.mediaforge.studio.ui.screens.settings.ModelDropdownSelector
import com.mediaforge.studio.ui.screens.settings.ThemePillSelector
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.vm.SettingsViewModel

private enum class SettingsSection { AI, STORAGE, PREFS, HISTORY }

@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    resetSignal: Int = 0
) {
    val ctx = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val chromeHaze = LocalHazeState.current
    val scrollState = rememberScrollState()
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val topPadding = with(LocalDensity.current) { headerHeightPx.toDp() } + 10.dp

    val themeMode by vm.themeMode.collectAsState()
    val uiStyle by vm.uiStyle.collectAsState()
    val backdropTheme by vm.backdropTheme.collectAsState()
    val hapticsEnabled by vm.hapticsEnabled.collectAsState()
    val aiPref by vm.aiPreference.collectAsState()

    val groqKeyInput by vm.groqKeyInput.collectAsState()
    val savedGroqKey by vm.savedGroqKey.collectAsState()
    val groqConnection by vm.groqConnection.collectAsState()
    val groqStatus by vm.groqStatus.collectAsState()

    val keyInput by vm.keyInput.collectAsState()
    val savedGeminiKey by vm.savedKey.collectAsState()
    val connection by vm.connection.collectAsState()
    val status by vm.status.collectAsState()

    val model by vm.model.collectAsState()
    val autoShow by vm.autoShow.collectAsState()
    val defaultQuality by vm.defaultQuality.collectAsState()
    val defaultPdfMode by vm.defaultPdfPageMode.collectAsState()
    val autoStripExif by vm.autoStripExif.collectAsState()
    val totalSaved by vm.totalBytesSaved.collectAsState()
    val cacheBytes by vm.cacheBytes.collectAsState()
    val history by vm.history.collectAsState()
    val online by vm.online.collectAsState()
    val checkingUpdate by vm.checkingUpdate.collectAsState()
    val availableUpdate by vm.availableUpdate.collectAsState()
    val updateStatus by vm.updateStatus.collectAsState()

    var expandedSection by remember { mutableStateOf<SettingsSection?>(null) }
    var showGuideSheet by remember { mutableStateOf(false) }
    var showFeedbackSheet by remember { mutableStateOf(false) }
    var permsGranted by remember { mutableStateOf(Permissions.granted(ctx)) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        permsGranted = Permissions.granted(ctx)
    }

    LaunchedEffect(Unit) { vm.refreshCacheSize() }
    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) {
            expandedSection = null
            showGuideSheet = false
            showFeedbackSheet = false
            scrollState.animateScrollTo(0)
        }
    }

    val primaryEngine = AiRouting.resolvePrimaryEngine(aiPref, savedGroqKey.isNotBlank(), savedGeminiKey.isNotBlank())
    val headerReady = online && primaryEngine != null
    val headerBadgeText = when {
        !online -> "Offline Mode"
        primaryEngine == AiEngine.GROQ -> "Groq LPU Ready"
        primaryEngine == AiEngine.GEMINI -> "Gemini Online"
        else -> "No Key Yet"
    }
    val isDark = Glass.IsDark

    Box(Modifier.fillMaxSize()) {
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
            // 1. Appearance, UI Style (Liquid Glass / Material 3 / Editorial), Background Theme & Haptics
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                SectionLabel("Tampilan & Pengalaman")
                Spacer(Modifier.height(10.dp))
                ThemePillSelector(themeMode = themeMode, onSelect = vm::setThemeMode)

                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel("Gaya Tema", Modifier.weight(1f))
                    Text(uiStyle.label, style = MaterialTheme.typography.labelSmall, color = Glass.Cyan)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UiStyle.entries.forEach { style ->
                        val selected = style == uiStyle
                        val swatchColors = style.swatchColors.map { Color(it) }
                        val cardShape = RoundedCornerShape(16.dp)
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(cardShape)
                                .background(
                                    if (selected) {
                                        if (Glass.IsGlass) {
                                            if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.56f)
                                        } else {
                                            Glass.Cyan.copy(alpha = if (isDark) 0.20f else 0.12f)
                                        }
                                    } else {
                                        Glass.CardFillSubtle
                                    }
                                )
                                .border(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) {
                                        if (Glass.IsGlass) {
                                            if (isDark) Color.White.copy(alpha = 0.65f) else Color.White
                                        } else {
                                            Glass.Cyan
                                        }
                                    } else {
                                        Glass.Stroke
                                    },
                                    shape = cardShape
                                )
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.setUiStyle(style)
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(swatchColors))
                                    .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, style.label, tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                style.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected && !Glass.IsGlass) Glass.Cyan else Glass.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Hint(uiStyle.subtitle)

                if (uiStyle == UiStyle.LIQUID_GLASS) {
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        SectionLabel("Tema Background", Modifier.weight(1f))
                        Text(backdropTheme.label, style = MaterialTheme.typography.labelSmall, color = Glass.Cyan)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalCarouselScroll(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BackdropTheme.entries.forEach { bg ->
                            val selected = bg == backdropTheme
                            val swatchColors = bg.previewColors.map { Color(it) }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.setBackdropTheme(bg)
                                }
                            ) {
                                Box(
                                    Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(swatchColors))
                                        .border(
                                            width = if (selected) 2.2.dp else 1.dp,
                                            color = if (selected) Color.White else Glass.Stroke,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, bg.label, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    bg.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) Glass.TextPrimary else Glass.TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Getaran Haptic", style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                        Hint("Umpan balik getaran ringan saat mengetuk & menggeser menu")
                    }
                    GlassSwitch(checked = hapticsEnabled, onChange = vm::setHapticsEnabled)
                }
            }

            // 2. Collapsible Accordion: AI Engine & API Keys
            ExpandableSettingsCard(
                title = "AI Studio & API Key",
                subtitle = if (primaryEngine != null) "$headerBadgeText · Auto-Fallback" else "Tambahkan Groq atau Gemini API Key",
                icon = Icons.Rounded.AutoAwesome,
                accent = if (primaryEngine == AiEngine.GROQ) Glass.Emerald else Glass.Cyan,
                expanded = expandedSection == SettingsSection.AI,
                onToggle = {
                    expandedSection = if (expandedSection == SettingsSection.AI) null else SettingsSection.AI
                }
            ) {
                SectionLabel("Primary AI Engine")
                Spacer(Modifier.height(8.dp))
                ChoiceRow(
                    options = AiPreference.entries,
                    selected = aiPref,
                    label = { it.label },
                    onSelect = vm::setAiPreference
                )
                Spacer(Modifier.height(14.dp))
                ApiKeyVaultSection(
                    title = "1. Groq API Key (Ultra-Fast LPU)",
                    subtitle = "PDF: llama-3.3-70b-versatile · Vision: llama-4-scout-17b",
                    fieldLabel = "Groq API Key",
                    placeholder = "gsk_…",
                    keyInput = groqKeyInput,
                    onKeyChanged = vm::onGroqKeyChanged,
                    onSave = vm::saveGroqKey,
                    onVerify = vm::testGroqConnection,
                    onDelete = vm::clearGroqKey,
                    connection = groqConnection,
                    statusText = groqStatus,
                    verifiedUnit = "Groq",
                    accent = Glass.Emerald
                )
                Spacer(Modifier.height(16.dp))
                ApiKeyVaultSection(
                    title = "2. Google Gemini API Key (Backup)",
                    subtitle = "Default: gemini-3.8-flash",
                    fieldLabel = "Google Gemini API Key",
                    placeholder = "AIza…",
                    keyInput = keyInput,
                    onKeyChanged = vm::onKeyChanged,
                    onSave = vm::saveKey,
                    onVerify = vm::testConnection,
                    onDelete = vm::clearKey,
                    connection = connection,
                    statusText = status,
                    verifiedUnit = "Gemini",
                    accent = Glass.Cyan
                )
                Spacer(Modifier.height(14.dp))
                SectionLabel("Gemini Model")
                Spacer(Modifier.height(6.dp))
                ModelDropdownSelector(selectedModel = model, onSelectModel = vm::setModel)
            }

            // Quick 1-Tap API Key Tutorial Row (compact, always easy to find)
            GlassCard(
                Modifier.fillMaxWidth(),
                onClick = { showGuideSheet = true },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EngravedIconBadge(
                        icon = Icons.Rounded.TipsAndUpdates,
                        accent = Glass.Cyan,
                        size = 36.dp,
                        iconSize = 18.dp,
                        shape = CircleShape
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Cara Mendapatkan API Key Gratis?", style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                        Hint("Panduan cepat daftar Groq & Gemini")
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Open guide", tint = Glass.TextSecondary, modifier = Modifier.size(20.dp))
                }
            }

            // 3. Collapsible Accordion: Storage, Cache & Output Folders
            ExpandableSettingsCard(
                title = "Penyimpanan & Cache",
                subtitle = "Hemat ${FileUtils.formatBytes(totalSaved)} · Cache ${FileUtils.formatBytes(cacheBytes)}",
                icon = Icons.Rounded.Savings,
                accent = Glass.Emerald,
                expanded = expandedSection == SettingsSection.STORAGE,
                onToggle = {
                    expandedSection = if (expandedSection == SettingsSection.STORAGE) null else SettingsSection.STORAGE
                },
                trailingAction = if (cacheBytes > 0L) {
                    {
                        GlassButton("Clear", primary = false, compact = true, onClick = vm::clearCache)
                    }
                } else null
            ) {
                SectionLabel("STORAGE & TELEMETRY")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (permsGranted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        null,
                        tint = if (permsGranted) Glass.Emerald else Glass.Amber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (permsGranted) "Izin Media Aktif" else "Izin Media Diperlukan",
                        style = MaterialTheme.typography.bodySmall,
                        color = Glass.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (!permsGranted) {
                        GlassButton("Izinkan", compact = true, primary = false, onClick = { permLauncher.launch(Permissions.required()) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                val folders = listOf(
                    "Gambar, Mockup & Kolase" to Storage.folderPath(OutputKind.IMAGE),
                    "Dokumen PDF & Word" to Storage.folderPath(OutputKind.DOCUMENT)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    folders.forEach { (label, path) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Glass.CardFillSubtle)
                                .border(1.dp, Glass.Stroke, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.FolderOpen, null, tint = Glass.Cyan, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(label, style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                                Text(path, style = Glass.MonoSmall, color = Glass.TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            GlassButton("Buka", primary = false, compact = true, onClick = { Actions.openFolder(ctx, path) })
                        }
                    }
                }
            }

            // 4. Collapsible Accordion: Default Export Preferences
            ExpandableSettingsCard(
                title = "Preferensi Media & PDF",
                subtitle = "Kualitas $defaultQuality% · ${if (autoStripExif) "EXIF Safe" else "Simpan EXIF"} · ${defaultPdfMode.label}",
                icon = Icons.Rounded.Tune,
                accent = Glass.TextPrimary,
                expanded = expandedSection == SettingsSection.PREFS,
                onToggle = {
                    expandedSection = if (expandedSection == SettingsSection.PREFS) null else SettingsSection.PREFS
                }
            ) {
                LabeledSlider(
                    label = "Kualitas Kompresi Default",
                    valueText = "$defaultQuality%",
                    value = defaultQuality.toFloat(),
                    range = 10f..95f,
                    onChange = { vm.setDefaultQuality(it.toInt()) }
                )
                SectionLabel("Ukuran Halaman PDF Default")
                Spacer(Modifier.height(6.dp))
                ChoiceRow(PdfPageMode.entries, defaultPdfMode, { it.label }, onSelect = vm::setDefaultPdfPageMode)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Hapus EXIF Otomatis", style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                        Hint("Hapus GPS & detail kamera saat kompresi")
                    }
                    GlassSwitch(autoStripExif, vm::setAutoStripExif)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Lembar Aksi Setelah Simpan", style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                        Hint("Tampilkan tombol Buka / Bagikan otomatis")
                    }
                    GlassSwitch(autoShow, vm::setAutoShow)
                }
            }

            // 5. Collapsible Accordion: Export History
            ExpandableSettingsCard(
                title = "Riwayat Ekspor",
                subtitle = if (history.isEmpty()) "Belum ada file yang dibuat" else "${history.size} berkas tersimpan",
                icon = Icons.Rounded.History,
                accent = Glass.TextPrimary,
                expanded = expandedSection == SettingsSection.HISTORY,
                onToggle = {
                    expandedSection = if (expandedSection == SettingsSection.HISTORY) null else SettingsSection.HISTORY
                },
                trailingAction = if (history.isNotEmpty()) {
                    {
                        GlassIconButton(Icons.Rounded.DeleteSweep, "Bersihkan riwayat", vm::clearHistory, framed = true)
                    }
                } else null
            ) {
                if (history.isEmpty()) {
                    Hint("File hasil Media Lab atau PDF Suite akan muncul di sini.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        history.take(10).forEach { f ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Glass.CardFillSubtle)
                                    .border(1.dp, Glass.Stroke, RoundedCornerShape(14.dp))
                                    .clickable { Actions.open(ctx, f) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (f.isImage) {
                                    UriImage(f.uri, Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)), maxDim = 180)
                                } else {
                                    EngravedIconBadge(
                                        icon = if (f.isZip) Icons.Rounded.FolderZip else Icons.Rounded.Description,
                                        accent = Glass.Cyan,
                                        size = 38.dp,
                                        iconSize = 18.dp,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(f.name, style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${f.tool} · ${FileUtils.formatBytes(f.sizeBytes)}", style = Glass.MonoSmall, color = Glass.TextDim, maxLines = 1)
                                }
                                GlassIconButton(Icons.Rounded.Share, "Share", { Actions.share(ctx, listOf(f)) }, tint = Glass.Cyan)
                                GlassIconButton(Icons.Rounded.Delete, "Remove", { vm.forget(f, deleteFile = false) }, tint = Glass.TextDim)
                            }
                        }
                    }
                }
            }

            // 6. Compact Feedback Row
            GlassCard(
                Modifier.fillMaxWidth(),
                accent = Glass.Amber,
                onClick = { showFeedbackSheet = true },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EngravedIconBadge(
                        icon = Icons.Rounded.BugReport,
                        accent = Glass.Amber,
                        size = 36.dp,
                        iconSize = 18.dp,
                        shape = CircleShape
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Laporkan Bug atau Kirim Saran", style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                        Hint("Kirim masukan ke GitHub Issues atau salin cepat")
                    }
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, "Open feedback form", tint = Glass.Amber, modifier = Modifier.size(18.dp))
                }
            }

            // 7. About DocPix (Showcasing New Stitch Liquid Glass Full-Color Icon)
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val iconShape = RoundedCornerShape(16.dp)
                    Box(
                        Modifier
                            .size(54.dp)
                            .clip(iconShape)
                            .border(1.dp, diagonalGlassBorder(isDark = Glass.IsDark, strong = true), iconShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_background),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "DocPix app icon",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = 1.44f
                                    scaleY = 1.44f
                                }
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "DocPix v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.titleMedium,
                            color = Glass.TextPrimary
                        )
                        Text(
                            "Crystal Clear Liquid Glass · 19-Tool Offline PDF & Media Suite",
                            style = MaterialTheme.typography.bodySmall,
                            color = Glass.TextDim,
                            maxLines = 2
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassButton(
                        text = if (checkingUpdate) "Memeriksa…" else "Cek Pembaruan",
                        icon = if (checkingUpdate) Icons.Rounded.Refresh else Icons.Rounded.SystemUpdate,
                        primary = availableUpdate == null,
                        compact = true,
                        enabled = !checkingUpdate,
                        onClick = { vm.checkForUpdates(userInitiated = true) },
                        modifier = Modifier.weight(1f)
                    )
                    if (availableUpdate != null) {
                        GlassButton(
                            text = "Update ${availableUpdate!!.tagName}",
                            icon = Icons.Rounded.Download,
                            primary = true,
                            compact = true,
                            onClick = vm::openUpdateDialog,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (!updateStatus.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Hint(updateStatus!!)
                }
            }
        }

        LiquidGlassTopHeader(
            title = "DocPix · Settings",
            subtitle = if (uiStyle == UiStyle.LIQUID_GLASS) {
                "${uiStyle.label} · ${backdropTheme.label} · ${if (isDark) "Dark" else "Light"}"
            } else {
                "${uiStyle.label} · ${if (isDark) "Dark" else "Light"}"
            },
            hazeState = chromeHaze,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { headerHeightPx = it.height }
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 4.dp),
            trailing = {
                if (headerReady) {
                    OnlineBadge(
                        label = headerBadgeText,
                        accent = if (primaryEngine == AiEngine.GROQ) Glass.Emerald else Glass.Cyan
                    )
                } else {
                    OfflineBadge(compact = true)
                }
            }
        )

        if (showGuideSheet) {
            ApiKeyTutorialSheet(onDismiss = { showGuideSheet = false })
        }

        if (showFeedbackSheet) {
            FeedbackReportSheet(onDismiss = { showFeedbackSheet = false })
        }
    }
}

@Composable
private fun ExpandableSettingsCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EngravedIconBadge(
                icon = icon,
                accent = accent,
                size = 38.dp,
                iconSize = 19.dp,
                shape = CircleShape
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Glass.TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (trailingAction != null) {
                Spacer(Modifier.width(6.dp))
                trailingAction()
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Tutup $title" else "Buka $title",
                tint = Glass.TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(Modifier.padding(top = 14.dp)) {
                content()
            }
        }
    }
}
