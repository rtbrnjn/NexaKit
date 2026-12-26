package com.mediaforge.studio.ui.screens.ai

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mediaforge.studio.ai.DocTask
import com.mediaforge.studio.ui.components.ChoiceRow
import com.mediaforge.studio.ui.components.EngravedIconBadge
import com.mediaforge.studio.ui.components.GlassButton
import com.mediaforge.studio.ui.components.GlassCard
import com.mediaforge.studio.ui.components.GlassChip
import com.mediaforge.studio.ui.components.GlassIconButton
import com.mediaforge.studio.ui.components.GlassSwitch
import com.mediaforge.studio.ui.components.GlassTextField
import com.mediaforge.studio.ui.components.Hint
import com.mediaforge.studio.ui.components.MarkdownText
import com.mediaforge.studio.ui.components.ProgressOverlay
import com.mediaforge.studio.ui.components.SectionLabel
import com.mediaforge.studio.ui.components.StatusBanner
import com.mediaforge.studio.ui.components.bringIntoViewOnFocus
import com.mediaforge.studio.ui.components.clearGlassFillBrush
import com.mediaforge.studio.ui.components.diagonalGlassBorder
import com.mediaforge.studio.ui.components.liquidGlassChrome
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.vm.ExtractDepth
import com.mediaforge.studio.vm.PdfAiViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PdfAssistantTab(
    vm: PdfAiViewModel,
    aiReady: Boolean,
    topPadding: Dp,
    hazeState: HazeState?
) {
    val ctx = LocalContext.current
    val source by vm.source.collectAsState()
    val pageRange by vm.pageRange.collectAsState()
    val depth by vm.depth.collectAsState()
    val visionMode by vm.visionMode.collectAsState()
    val isScannedPdf by vm.isScannedPdf.collectAsState()
    val extractInfo by vm.extractInfo.collectAsState()
    val messages by vm.messages.collectAsState()
    val isStreaming by vm.isStreaming.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()

    var question by rememberSaveable { mutableStateOf("") }
    var showScope by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pick(uri)
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) listState.scrollToItem(messages.lastIndex)
    }

    val density = LocalDensity.current
    val imeOpen = WindowInsets.ime.getBottom(density) > 0
    val isDark = Glass.IsDark
    val userBubbleBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.13f), Color.White.copy(alpha = 0.03f))
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.16f))
            )
        }
    }
    val aiFillBrush = clearGlassFillBrush(isDark = isDark)
    val aiBorderBrush = diagonalGlassBorder(isDark = isDark)
    val strongBorderBrush = diagonalGlassBorder(isDark = isDark, strong = true)

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .let { if (hazeState != null) it.hazeSource(hazeState, zIndex = 1f) else it }
                .padding(horizontal = 16.dp)
                .padding(top = topPadding, bottom = if (imeOpen) 12.dp else 102.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusBanner(message, vm::dismissMessage)

            val src = source
            if (src != null) {
                GlassCard(Modifier.fillMaxWidth(), accent = Glass.Cyan, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EngravedIconBadge(
                            icon = Icons.Rounded.PictureAsPdf,
                            accent = Glass.Cyan,
                            size = 36.dp,
                            iconSize = 18.dp,
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(src.name, style = MaterialTheme.typography.titleSmall, color = Glass.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${src.pageCount}p · $extractInfo", style = Glass.MonoSmall, color = Glass.TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        GlassIconButton(Icons.Rounded.Tune, "Page scope & OCR", { showScope = !showScope }, tint = if (showScope) Glass.Cyan else Glass.TextSecondary)
                        if (messages.isNotEmpty()) {
                            GlassIconButton(Icons.Rounded.DeleteSweep, "Bersihkan chat", vm::clearChat)
                        }
                        GlassIconButton(Icons.Rounded.Close, "Lepas PDF", vm::clearDocument, tint = Glass.TextSecondary)
                        GlassButton("Ganti", primary = false, compact = true, onClick = { picker.launch(arrayOf("application/pdf")) })
                    }

                    if (showScope) {
                        Spacer(Modifier.height(10.dp))
                        SectionLabel("Smart Extraction Scope")
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            GlassTextField(
                                value = pageRange,
                                onValueChange = vm::setPageRange,
                                label = "Pages (e.g. 1-5, all)",
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .bringIntoViewOnFocus(pageRange.length)
                            )
                            Spacer(Modifier.width(8.dp))
                            GlassButton("Apply", primary = false, compact = true, onClick = vm::applyRange)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("1-5", "1-10", "all").forEach { preset ->
                                GlassChip(
                                    text = if (preset == "all") "All (${src.pageCount}p)" else "Pages $preset",
                                    selected = pageRange.equals(preset, ignoreCase = true),
                                    onClick = { vm.setPageRange(preset); vm.applyRange() }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        SectionLabel("Character Budget")
                        Spacer(Modifier.height(6.dp))
                        ChoiceRow(ExtractDepth.entries, depth, { it.label }, onSelect = vm::setDepth)

                        if (isScannedPdf || visionMode) {
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Vision Mode (Upload Page Images)", style = MaterialTheme.typography.bodyMedium, color = Glass.TextPrimary)
                                    Hint("Default uses fast offline ML Kit OCR; enable Vision Mode only for charts/diagrams.")
                                }
                                GlassSwitch(visionMode, vm::setVisionMode)
                            }
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                if (src != null) {
                    item(key = "docTasks") {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DocTask.entries.forEach { task ->
                                GlassChip(
                                    text = task.label,
                                    selected = false,
                                    onClick = { if (aiReady && !isStreaming) vm.runDocTask(task) },
                                    color = Glass.Emerald
                                )
                            }
                        }
                    }
                }
                if (messages.isEmpty()) {
                    item(key = "welcomeCard") {
                        GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                            if (src == null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    EngravedIconBadge(
                                        icon = Icons.Rounded.PictureAsPdf,
                                        accent = Glass.Cyan,
                                        size = 40.dp,
                                        iconSize = 20.dp,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("Chat AI & Tanya PDF", style = MaterialTheme.typography.titleMedium, color = Glass.TextPrimary)
                                        Hint("Tanya langsung di bawah atau lampirkan PDF.")
                                    }
                                    GlassButton(
                                        text = "Pilih PDF",
                                        primary = false,
                                        compact = true,
                                        onClick = { picker.launch(arrayOf("application/pdf")) }
                                    )
                                }
                            } else {
                                Text(
                                    "Siap menganalisis \"${src.name}\"",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Glass.TextPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Hint("Ketuk aksi cepat di atas atau tulis pertanyaan di bawah. Jawaban ditampilkan dengan format rapi.")
                            }
                        }
                    }
                } else {
                    items(messages) { msg ->
                        if (msg.fromUser) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                val userShape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = 20.dp,
                                    bottomEnd = 6.dp
                                )
                                Column(
                                    Modifier
                                        .widthIn(max = 305.dp)
                                        .clip(userShape)
                                        .background(userBubbleBrush)
                                        .border(1.dp, strongBorderBrush, userShape)
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Glass.TextPrimary)
                                }
                            }
                        } else {
                            val aiShape = RoundedCornerShape(20.dp)
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(aiShape)
                                    .background(aiFillBrush)
                                    .border(1.dp, aiBorderBrush, aiShape)
                                    .padding(14.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Glass.TextPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        if (msg.isStreaming) (msg.streamPhase ?: "Menjawab…") else "DocPix AI",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Glass.TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (msg.isStreaming) {
                                        CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 1.8.dp, color = Glass.TextPrimary)
                                    } else if (msg.text.isNotBlank()) {
                                        GlassIconButton(
                                            icon = Icons.Rounded.ContentCopy,
                                            description = "Salin jawaban",
                                            onClick = { copyToClipboard(ctx, "AI Answer", msg.text) },
                                            tint = Glass.TextPrimary,
                                            framed = true
                                        )
                                    }
                                }
                                if (msg.text.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    MarkdownText(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Glass.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Frosted Glass Pinned Composer Dock
            Column(
                Modifier
                    .fillMaxWidth()
                    .liquidGlassChrome(
                        shape = RoundedCornerShape(22.dp),
                        hazeState = hazeState,
                        blurRadius = 14.dp,
                        shadowElevation = 6.dp
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickPasteResetRow(
                    hasText = question.isNotBlank(),
                    onPaste = { pasted -> question = if (question.isBlank()) pasted else "$question $pasted" },
                    onClear = { question = "" }
                )

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (src == null) {
                        GlassIconButton(
                            icon = Icons.Rounded.PictureAsPdf,
                            description = "Lampirkan PDF",
                            onClick = { picker.launch(arrayOf("application/pdf")) },
                            tint = Glass.Cyan,
                            framed = true
                        )
                        if (messages.isNotEmpty()) {
                            Spacer(Modifier.width(4.dp))
                            GlassIconButton(
                                icon = Icons.Rounded.DeleteSweep,
                                description = "Bersihkan chat",
                                onClick = vm::clearChat,
                                framed = true
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                    }
                    GlassTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = if (src != null) "Tanya tentang PDF ini…" else "Tanya apa saja atau tentang PDF…",
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .bringIntoViewOnFocus(question.length)
                    )
                    Spacer(Modifier.width(8.dp))
                    if (isStreaming) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Glass.Danger.copy(alpha = 0.16f))
                                .border(1.dp, Glass.Danger.copy(alpha = 0.5f), CircleShape)
                                .clickable { vm.stopStreaming() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.StopCircle, "Stop", tint = Glass.Danger, modifier = Modifier.size(20.dp))
                        }
                    } else {
                        val canSend = aiReady && question.isNotBlank()
                        val sendBrush = remember(isDark, canSend) {
                            when {
                                canSend && isDark -> Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f))
                                )
                                canSend -> Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.68f), Color.White.copy(alpha = 0.28f))
                                )
                                isDark -> Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.02f))
                                )
                                else -> Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.12f))
                                )
                            }
                        }
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(sendBrush)
                                .border(1.dp, if (canSend) strongBorderBrush else aiBorderBrush, CircleShape)
                                .clickable(enabled = canSend) {
                                    val q = question
                                    question = ""
                                    vm.ask(q)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Send,
                                "Kirim",
                                tint = if (canSend) Glass.TextPrimary else Glass.TextDim,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
        ProgressOverlay(progress)
    }
}
