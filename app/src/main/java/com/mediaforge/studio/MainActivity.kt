package com.mediaforge.studio

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediaforge.studio.core.Permissions
import com.mediaforge.studio.core.SavedFile
import com.mediaforge.studio.data.SettingsStore
import com.mediaforge.studio.data.ThemeMode
import com.mediaforge.studio.data.UiStyle
import com.mediaforge.studio.ui.components.LiquidGlassBackdrop
import com.mediaforge.studio.ui.components.LocalBackdropHazeState
import com.mediaforge.studio.ui.components.LocalBackdropTheme
import com.mediaforge.studio.ui.components.LocalHazeState
import com.mediaforge.studio.ui.components.LocalPagerGestureCoordinator
import com.mediaforge.studio.ui.components.PagerGestureCoordinator
import com.mediaforge.studio.ui.components.clearLiquidLensBrush
import com.mediaforge.studio.ui.components.diagonalGlassBorder
import com.mediaforge.studio.ui.components.liquidGlassChrome
import com.mediaforge.studio.ui.components.supportsNativeLiquidGlassBlur
import com.mediaforge.studio.ui.components.topGlassSpecularHighlight
import com.mediaforge.studio.ui.screens.AiTool
import com.mediaforge.studio.ui.screens.AppUpdateDialog
import com.mediaforge.studio.ui.screens.GeminiAiScreen
import com.mediaforge.studio.ui.screens.MediaLabScreen
import com.mediaforge.studio.ui.screens.MediaTool
import com.mediaforge.studio.ui.screens.PdfRenameDialog
import com.mediaforge.studio.ui.screens.PdfSuiteScreen
import com.mediaforge.studio.ui.screens.PdfTool
import com.mediaforge.studio.ui.screens.ResultSheet
import com.mediaforge.studio.ui.screens.SettingsScreen
import com.mediaforge.studio.ui.screens.ShareIntakeSheet
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.ui.theme.MediaForgeTheme
import com.mediaforge.studio.ui.theme.isThemeDark
import com.mediaforge.studio.vm.AiVaultViewModel
import com.mediaforge.studio.vm.CollageViewModel
import com.mediaforge.studio.vm.ComparePdfViewModel
import com.mediaforge.studio.vm.CompressPdfViewModel
import com.mediaforge.studio.vm.CompressorViewModel
import com.mediaforge.studio.vm.CopywriterViewModel
import com.mediaforge.studio.vm.CropPdfViewModel
import com.mediaforge.studio.vm.DocumentScannerViewModel
import com.mediaforge.studio.vm.EditPdfViewModel
import com.mediaforge.studio.vm.ExtractPdfTextViewModel
import com.mediaforge.studio.vm.GrayscalePdfViewModel
import com.mediaforge.studio.vm.ImagesToPdfViewModel
import com.mediaforge.studio.vm.MergePdfViewModel
import com.mediaforge.studio.vm.MockupViewModel
import com.mediaforge.studio.vm.PageNumbersViewModel
import com.mediaforge.studio.vm.PdfAiViewModel
import com.mediaforge.studio.vm.PdfMetadataViewModel
import com.mediaforge.studio.vm.PdfToDocxViewModel
import com.mediaforge.studio.vm.PdfToImagesViewModel
import com.mediaforge.studio.vm.PromptGeneratorViewModel
import com.mediaforge.studio.vm.ProtectPdfViewModel
import com.mediaforge.studio.vm.SettingsViewModel
import com.mediaforge.studio.vm.SplitPdfViewModel
import com.mediaforge.studio.vm.TextToPdfViewModel
import com.mediaforge.studio.vm.UnlockPdfViewModel
import com.mediaforge.studio.vm.VisualPdfEditorViewModel
import com.mediaforge.studio.vm.WatermarkPdfViewModel
import dagger.hilt.android.AndroidEntryPoint
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign

/**
 * Delegating [HapticFeedback] wrapper backed by live state so long-lived coroutines and child
 * composables always respect the current haptic toggle immediately without stale captures.
 */
internal class ToggleableHapticFeedback(
    private val delegate: HapticFeedback,
    private val isEnabled: () -> Boolean
) : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        if (isEnabled()) {
            delegate.performHapticFeedback(hapticFeedbackType)
        }
    }
}

private enum class TopTab(val label: String, val icon: ImageVector) {
    MEDIA_LAB("Media Lab", Icons.Rounded.PhotoLibrary),
    PDF_SUITE("PDF Suite", Icons.Rounded.PictureAsPdf),
    GEMINI_AI("AI Studio", Icons.Rounded.AutoAwesome),
    SETTINGS("Settings", Icons.Rounded.Tune)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var settings: SettingsStore
    @Inject lateinit var coordinator: AppCoordinator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleIncomingIntent(intent)
        setContent {
            val themeMode by settings.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val uiStyle by settings.uiStyle.collectAsState(initial = UiStyle.LIQUID_GLASS)
            val dark = isThemeDark(themeMode)

            SideEffect {
                val style = if (dark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            MediaForgeTheme(themeMode = themeMode, uiStyle = uiStyle) {
                MediaForgeRoot(settings = settings, coordinator = coordinator)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        intent ?: return
        val uris = ArrayList<Uri>()
        when (intent.action) {
            Intent.ACTION_SEND -> {
                IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.let { uris += it }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.let { uris += it }
            }
            else -> return
        }
        if (uris.isEmpty() && intent.clipData != null) {
            val clip = intent.clipData!!
            for (i in 0 until clip.itemCount) clip.getItemAt(i).uri?.let { uris += it }
        }
        if (uris.isNotEmpty()) {
            coordinator.receiveSharedUris(uris)
        }
    }
}

@Composable
private fun MediaForgeRoot(
    settings: SettingsStore,
    coordinator: AppCoordinator
) {
    val ctx = LocalContext.current
    val systemHaptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val chromeHazeState = if (supportsNativeLiquidGlassBlur()) rememberHazeState() else null
    val pagerGestureCoordinator = remember { PagerGestureCoordinator() }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { TopTab.entries.size })
    val currentTabPage by remember(pagerState) { derivedStateOf { pagerState.currentPage } }

    // Activity-scoped ViewModels so incoming Android Share intents can populate any tool directly.
    val settingsVm: SettingsViewModel = viewModel()
    val backdropTheme by settingsVm.backdropTheme.collectAsState()
    val hapticsEnabled by settingsVm.hapticsEnabled.collectAsState()
    val hapticsEnabledState = rememberUpdatedState(hapticsEnabled)
    val activeHaptics: HapticFeedback = remember(systemHaptics) {
        ToggleableHapticFeedback(systemHaptics) { hapticsEnabledState.value }
    }
    val haptics = activeHaptics
    val compressorVm: CompressorViewModel = viewModel()
    val mockupVm: MockupViewModel = viewModel()
    val collageVm: CollageViewModel = viewModel()
    val visualEditorVm: VisualPdfEditorViewModel = viewModel()
    val scannerVm: DocumentScannerViewModel = viewModel()
    val extractTextVm: ExtractPdfTextViewModel = viewModel()
    val pdfToDocxVm: PdfToDocxViewModel = viewModel()
    val textToPdfVm: TextToPdfViewModel = viewModel()
    val imagesToPdfVm: ImagesToPdfViewModel = viewModel()
    val pdfToImagesVm: PdfToImagesViewModel = viewModel()
    val mergeVm: MergePdfViewModel = viewModel()
    val splitVm: SplitPdfViewModel = viewModel()
    val compressPdfVm: CompressPdfViewModel = viewModel()
    val editPdfVm: EditPdfViewModel = viewModel()
    val cropPdfVm: CropPdfViewModel = viewModel()
    val grayscalePdfVm: GrayscalePdfViewModel = viewModel()
    val pageNumbersVm: PageNumbersViewModel = viewModel()
    val watermarkVm: WatermarkPdfViewModel = viewModel()
    val protectVm: ProtectPdfViewModel = viewModel()
    val unlockVm: UnlockPdfViewModel = viewModel()
    val comparePdfVm: ComparePdfViewModel = viewModel()
    val metadataPdfVm: PdfMetadataViewModel = viewModel()
    val copyVm: CopywriterViewModel = viewModel()
    val pdfAiVm: PdfAiViewModel = viewModel()
    val promptVm: PromptGeneratorViewModel = viewModel()
    val aiVaultVm: AiVaultViewModel = viewModel()

    var requestedMediaTool by remember { mutableStateOf<MediaTool?>(null) }
    var requestedPdfTool by remember { mutableStateOf<PdfTool?>(null) }
    var requestedAiTool by remember { mutableStateOf<AiTool?>(null) }
    var requestedShareCopywriter by remember { mutableStateOf(false) }
    var mediaResetSignal by remember { mutableIntStateOf(0) }
    var pdfResetSignal by remember { mutableIntStateOf(0) }
    var aiResetSignal by remember { mutableIntStateOf(0) }
    var settingsResetSignal by remember { mutableIntStateOf(0) }
    var recentFiles by remember { mutableStateOf<List<SavedFile>>(emptyList()) }

    val results by coordinator.results.collectAsState()
    val incomingShare by coordinator.incomingShare.collectAsState()
    val shareDispatch by coordinator.shareDispatch.collectAsState()
    val pendingPdfSave by coordinator.pendingPdfSave.collectAsState()
    val savingPendingPdf by coordinator.savingPendingPdf.collectAsState()
    val completionHapticTick by coordinator.completionHapticTick.collectAsState()
    val showUpdateDialog by settingsVm.showUpdateDialog.collectAsState()
    val availableUpdate by settingsVm.availableUpdate.collectAsState()
    val updateDownloadState by settingsVm.updateDownloadState.collectAsState()

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        scope.launch { settings.setPermissionAsked(true) }
    }

    // Defer disk history scan, permission query, and GitHub update check until after frame 0 renders smoothly.
    LaunchedEffect(Unit) {
        delay(800L)
        launch {
            settingsVm.history.collect { recentFiles = it }
        }
        val alreadyAsked = withContext(Dispatchers.IO) { settings.permissionAsked.first() }
        if (!alreadyAsked && !Permissions.granted(ctx)) {
            permLauncher.launch(Permissions.required())
        }
        settingsVm.cleanupObsoleteUpdateApks()
        settingsVm.checkForUpdates(userInitiated = false)
    }

    var lastHapticPage by remember { mutableIntStateOf(0) }
    var isProgrammaticTabScroll by remember { mutableStateOf(false) }

    fun fireNavHaptic(targetPage: Int) {
        if (targetPage != lastHapticPage) {
            lastHapticPage = targetPage
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Fire haptic only on real manual screen swipes (never on programmatic tab jumps or when haptics are disabled).
    LaunchedEffect(pagerState) {
        snapshotFlow {
            (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                .roundToInt()
                .coerceIn(0, TopTab.entries.lastIndex)
        }
            .distinctUntilChanged()
            .drop(1)
            .collect { crossedPage ->
                if (!isProgrammaticTabScroll) {
                    fireNavHaptic(crossedPage)
                } else {
                    lastHapticPage = crossedPage
                }
            }
    }

    LaunchedEffect(completionHapticTick) {
        if (completionHapticTick > 0L) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun navigateTo(tab: TopTab, resetToRoot: Boolean = false) {
        // Instant 0ms haptic feedback on tap (automatically silenced when haptics toggle is OFF).
        if (tab.ordinal != lastHapticPage || resetToRoot) {
            lastHapticPage = tab.ordinal
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        if (resetToRoot) {
            when (tab) {
                TopTab.MEDIA_LAB -> mediaResetSignal++
                TopTab.PDF_SUITE -> pdfResetSignal++
                TopTab.GEMINI_AI -> aiResetSignal++
                TopTab.SETTINGS -> settingsResetSignal++
            }
        }
        scope.launch {
            isProgrammaticTabScroll = true
            try {
                pagerState.animateScrollToPage(
                    page = tab.ordinal,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f)
                )
            } finally {
                isProgrammaticTabScroll = false
            }
        }
    }

    fun scrubToPage(pageIndex: Int) {
        fireNavHaptic(pageIndex)
        if (pagerState.currentPage != pageIndex) {
            scope.launch {
                pagerState.scrollToPage(pageIndex)
            }
        }
    }

    LaunchedEffect(shareDispatch) {
        val req = shareDispatch ?: return@LaunchedEffect
        when (req.action) {
            ShareAction.COMPRESS_IMAGES -> {
                compressorVm.addImages(req.images)
                requestedMediaTool = MediaTool.COMPRESS
                navigateTo(TopTab.MEDIA_LAB)
            }
            ShareAction.MOCKUP_IMAGE -> {
                req.images.firstOrNull()?.let { mockupVm.setProduct(it) }
                requestedMediaTool = MediaTool.MOCKUP
                navigateTo(TopTab.MEDIA_LAB)
            }
            ShareAction.COLLAGE_IMAGES -> {
                collageVm.setPhotos(req.images)
                requestedMediaTool = MediaTool.COLLAGE
                navigateTo(TopTab.MEDIA_LAB)
            }
            ShareAction.IMAGES_TO_PDF -> {
                imagesToPdfVm.add(req.images)
                requestedPdfTool = PdfTool.IMAGES_TO_PDF
                navigateTo(TopTab.PDF_SUITE)
            }
            ShareAction.AI_COPYWRITER -> {
                req.images.firstOrNull()?.let { copyVm.pick(it) }
                requestedShareCopywriter = true
                navigateTo(TopTab.GEMINI_AI)
            }
            ShareAction.AI_PDF_SUMMARY -> {
                req.pdfs.firstOrNull()?.let { pdfAiVm.pick(it) }
                requestedAiTool = AiTool.PDF_CHAT
                navigateTo(TopTab.GEMINI_AI)
            }
            ShareAction.EDIT_PDF -> {
                req.pdfs.firstOrNull()?.let { visualEditorVm.pick(it) }
                requestedPdfTool = PdfTool.EDIT_PDF
                navigateTo(TopTab.PDF_SUITE)
            }
            ShareAction.PDF_TO_WORD -> {
                req.pdfs.firstOrNull()?.let { pdfToDocxVm.pick(it) }
                requestedPdfTool = PdfTool.PDF_TO_WORD
                navigateTo(TopTab.PDF_SUITE)
            }
            ShareAction.PDF_TO_IMAGES -> {
                req.pdfs.firstOrNull()?.let { pdfToImagesVm.pick(it) }
                requestedPdfTool = PdfTool.PDF_TO_IMAGES
                navigateTo(TopTab.PDF_SUITE)
            }
            ShareAction.MERGE_PDFS -> {
                mergeVm.add(req.pdfs)
                requestedPdfTool = PdfTool.MERGE
                navigateTo(TopTab.PDF_SUITE)
            }
            ShareAction.SPLIT_PDF -> {
                req.pdfs.firstOrNull()?.let { splitVm.pick(it) }
                requestedPdfTool = PdfTool.SPLIT
                navigateTo(TopTab.PDF_SUITE)
            }
            ShareAction.COMPRESS_PDF -> {
                req.pdfs.firstOrNull()?.let { compressPdfVm.pick(it) }
                requestedPdfTool = PdfTool.COMPRESS
                navigateTo(TopTab.PDF_SUITE)
            }
        }
        coordinator.consumeShareDispatch()
    }

    CompositionLocalProvider(
        LocalBackdropHazeState provides null,
        LocalBackdropTheme provides backdropTheme,
        LocalHazeState provides chromeHazeState,
        LocalHapticFeedback provides activeHaptics,
        LocalPagerGestureCoordinator provides pagerGestureCoordinator
    ) {
        LiquidGlassBackdrop(
            backdropHaze = null,
            chromeHaze = chromeHazeState,
            backdropTheme = backdropTheme
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 0,
                    userScrollEnabled = !pagerGestureCoordinator.isLocked,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (TopTab.entries[page]) {
                        TopTab.MEDIA_LAB -> MediaLabScreen(
                            compressorVm = compressorVm,
                            mockupVm = mockupVm,
                            collageVm = collageVm,
                            requestedTool = requestedMediaTool,
                            onToolHandled = { requestedMediaTool = null },
                            resetSignal = mediaResetSignal,
                            onScanDocument = {
                                requestedPdfTool = PdfTool.SCAN_DOCUMENT
                                navigateTo(TopTab.PDF_SUITE)
                            },
                            isTabActive = currentTabPage == TopTab.MEDIA_LAB.ordinal,
                            recentFiles = recentFiles,
                            onRemoveRecent = { settingsVm.forget(it, deleteFile = false) }
                        )
                        TopTab.PDF_SUITE -> PdfSuiteScreen(
                            visualEditorVm = visualEditorVm,
                            scannerVm = scannerVm,
                            extractTextVm = extractTextVm,
                            pdfToDocxVm = pdfToDocxVm,
                            textToPdfVm = textToPdfVm,
                            imagesToPdfVm = imagesToPdfVm,
                            pdfToImagesVm = pdfToImagesVm,
                            mergeVm = mergeVm,
                            splitVm = splitVm,
                            compressVm = compressPdfVm,
                            editVm = editPdfVm,
                            pageNumbersVm = pageNumbersVm,
                            watermarkVm = watermarkVm,
                            protectVm = protectVm,
                            unlockVm = unlockVm,
                            cropVm = cropPdfVm,
                            grayscaleVm = grayscalePdfVm,
                            compareVm = comparePdfVm,
                            metadataVm = metadataPdfVm,
                            requestedTool = requestedPdfTool,
                            onToolHandled = { requestedPdfTool = null },
                            resetSignal = pdfResetSignal,
                            isTabActive = currentTabPage == TopTab.PDF_SUITE.ordinal,
                            recentFiles = recentFiles,
                            onRemoveRecent = { settingsVm.forget(it, deleteFile = false) },
                            onSendExtractedToAi = { src, text, usedOcr ->
                                pdfAiVm.loadExtractedDocument(
                                    src = src,
                                    text = text,
                                    usedOcr = usedOcr,
                                    range = extractTextVm.pageRange.value,
                                    autoSummarize = true
                                )
                                requestedAiTool = AiTool.PDF_CHAT
                                navigateTo(TopTab.GEMINI_AI)
                            }
                        )
                        TopTab.GEMINI_AI -> GeminiAiScreen(
                            settingsVm = settingsVm,
                            onOpenVault = { navigateTo(TopTab.SETTINGS) },
                            copyVm = copyVm,
                            pdfAiVm = pdfAiVm,
                            promptVm = promptVm,
                            vaultVm = aiVaultVm,
                            requestedTool = requestedAiTool,
                            onToolHandled = { requestedAiTool = null },
                            requestedShareCopywriter = requestedShareCopywriter,
                            onShareCopywriterHandled = { requestedShareCopywriter = false },
                            resetSignal = aiResetSignal,
                            isTabActive = currentTabPage == TopTab.GEMINI_AI.ordinal
                        )
                        TopTab.SETTINGS -> SettingsScreen(settingsVm, resetSignal = settingsResetSignal)
                    }
                }

                val density = LocalDensity.current
                val imeVisible = WindowInsets.ime.getBottom(density) > 0
                AnimatedVisibility(
                    visible = !imeVisible,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    LiquidGlassBottomBar(
                        pagerState = pagerState,
                        onSelect = { tab -> navigateTo(tab, resetToRoot = true) },
                        onScrubPage = ::scrubToPage
                    )
                }
            }

            ShareIntakeSheet(
                share = incomingShare,
                onSelect = coordinator::dispatchShareAction,
                onDismiss = coordinator::dismissIncomingShare
            )

            PdfRenameDialog(
                pending = pendingPdfSave,
                saving = savingPendingPdf,
                onConfirm = coordinator::commitPendingPdfSave,
                onDismiss = coordinator::cancelPendingPdfSave
            )

            ResultSheet(
                files = results,
                onDismiss = coordinator::dismissResults
            )

            if (showUpdateDialog) {
                AppUpdateDialog(
                    update = availableUpdate,
                    downloadState = updateDownloadState,
                    onStartDownload = settingsVm::startUpdateDownload,
                    onCancelDownload = settingsVm::cancelUpdateDownload,
                    onInstallPermissionResult = settingsVm::onInstallPermissionReturned,
                    onDismiss = settingsVm::dismissUpdateDialog
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassBottomBar(
    pagerState: PagerState,
    onSelect: (TopTab) -> Unit,
    onScrubPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = TopTab.entries
    val isDark = Glass.IsDark
    val isGlass = Glass.IsGlass
    val accentColor = Glass.Cyan
    val dockShape = RoundedCornerShape(32.dp)
    val pillShape = RoundedCornerShape(24.dp)
    val density = LocalDensity.current

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubProgress by remember { mutableFloatStateOf(0f) }

    val scrubBloom by animateFloatAsState(
        targetValue = if (isScrubbing) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 360f),
        label = "dockScrubBloom"
    )

    val rawProgress by remember(pagerState, isScrubbing) {
        derivedStateOf {
            if (isScrubbing) {
                scrubProgress.coerceIn(0f, tabs.lastIndex.toFloat())
            } else {
                (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                    .coerceIn(0f, tabs.lastIndex.toFloat())
            }
        }
    }

    // Dual-spring fluid water physics: leading meniscus surges ahead while trailing tail stretches & jiggles like liquid!
    val waterLead by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 480f),
        label = "waterLead"
    )
    val waterTail by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.44f, stiffness = 165f),
        label = "waterTail"
    )

    val highlightedIndex by remember(rawProgress) {
        derivedStateOf { rawProgress.roundToInt().coerceIn(0, tabs.lastIndex) }
    }

    // Subtle concentric water ripple wave triggered on every tab change (manual tap, scrub, or swipe).
    val rippleAnim = remember { Animatable(1f) }
    var rippleSeed by remember { mutableIntStateOf(0) }
    LaunchedEffect(highlightedIndex, rippleSeed) {
        if (rippleSeed > 0 || highlightedIndex != 0) {
            rippleAnim.snapTo(0f)
            rippleAnim.animateTo(1f, tween(durationMillis = 440, easing = FastOutSlowInEasing))
        }
    }

    val dropletPath = remember { Path() }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .liquidGlassChrome(
                shape = dockShape,
                hazeState = LocalHazeState.current,
                strongBorder = true
            )
            .padding(6.dp)
    ) {
        val tabWidth = maxWidth / tabs.size
        val tabWidthPx = with(density) { tabWidth.toPx() }.coerceAtLeast(1f)
        val liftPx = with(density) { 1.8.dp.toPx() }

        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .pointerInput(tabs.size, tabWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isScrubbing = true
                            val p = ((startOffset.x - tabWidthPx * 0.5f) / tabWidthPx)
                                .coerceIn(0f, tabs.lastIndex.toFloat())
                            scrubProgress = p
                            rippleSeed++
                            onScrubPage(p.roundToInt().coerceIn(0, tabs.lastIndex))
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val p = ((change.position.x - tabWidthPx * 0.5f) / tabWidthPx)
                                .coerceIn(0f, tabs.lastIndex.toFloat())
                            scrubProgress = p
                            onScrubPage(p.roundToInt().coerceIn(0, tabs.lastIndex))
                        },
                        onDragEnd = {
                            val finalIdx = scrubProgress.roundToInt().coerceIn(0, tabs.lastIndex)
                            isScrubbing = false
                            rippleSeed++
                            onSelect(tabs[finalIdx])
                        },
                        onDragCancel = {
                            isScrubbing = false
                        }
                    )
                }
        ) {
            // Organic Fluid Water Droplet Lens: stretches into a surface-tension bridge & wobbles like real water on tap & drag!
            Canvas(Modifier.fillMaxSize()) {
                val lead = waterLead.coerceIn(-0.12f, tabs.lastIndex + 0.12f)
                val tail = waterTail.coerceIn(-0.12f, tabs.lastIndex + 0.12f)
                val delta = lead - tail
                val stretch = abs(delta).coerceIn(0f, 1.45f)
                val stretchNorm = (stretch / 1.45f).coerceIn(0f, 1f)

                val minPos = min(lead, tail)
                val maxPos = max(lead, tail)
                // Cap maximum bridge span so rapid 0 -> 3 jumps keep a cohesive teardrop body
                val spanPositions = (maxPos - minPos).coerceAtMost(0.92f)
                val anchorLeftPos = if (delta >= 0f) maxPos - spanPositions else minPos
                val anchorRightPos = anchorLeftPos + spanPositions

                val bloomPadX = tabWidthPx * 0.03f * scrubBloom
                val leftX = (anchorLeftPos * tabWidthPx - bloomPadX).coerceIn(0f, size.width - tabWidthPx * 0.5f)
                val rightX = ((anchorRightPos + 1f) * tabWidthPx + bloomPadX).coerceIn(leftX + tabWidthPx * 0.6f, size.width)

                val basePadY = (1.dp.toPx() * (1f - scrubBloom)).coerceAtLeast(0f)
                val topY = basePadY
                val botY = (size.height - basePadY).coerceAtLeast(topY + 12f)
                val pillH = botY - topY
                val midY = (topY + botY) * 0.5f
                val midX = (leftX + rightX) * 0.5f

                // Volume-conserving meniscus waist pinch + subtle directional teardrop bulge toward moving leading edge
                val waistPinch = pillH * 0.17f * stretchNorm
                val leadBulge = pillH * 0.055f * stretchNorm * sign(delta)
                val leftHalfH = (pillH * 0.5f - leadBulge).coerceIn(pillH * 0.36f, pillH * 0.52f)
                val rightHalfH = (pillH * 0.5f + leadBulge).coerceIn(pillH * 0.36f, pillH * 0.52f)
                val rLeft = min(leftHalfH, (rightX - leftX) * 0.42f)
                val rRight = min(rightHalfH, (rightX - leftX) * 0.42f)

                dropletPath.reset()
                // Left rounded water cap
                dropletPath.arcTo(
                    rect = Rect(leftX, midY - leftHalfH, leftX + rLeft * 2f, midY + leftHalfH),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                // Top organic water surface meniscus curve (pinches gracefully in middle while stretching)
                dropletPath.cubicTo(
                    leftX + rLeft + (midX - (leftX + rLeft)) * 0.55f, midY - leftHalfH,
                    midX - (rightX - leftX) * 0.12f, topY + waistPinch,
                    midX, topY + waistPinch
                )
                dropletPath.cubicTo(
                    midX + (rightX - leftX) * 0.12f, topY + waistPinch,
                    rightX - rRight - ((rightX - rRight) - midX) * 0.55f, midY - rightHalfH,
                    rightX - rRight, midY - rightHalfH
                )
                // Right rounded water cap
                dropletPath.arcTo(
                    rect = Rect(rightX - rRight * 2f, midY - rightHalfH, rightX, midY + rightHalfH),
                    startAngleDegrees = 270f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                // Bottom organic water surface meniscus curve
                dropletPath.cubicTo(
                    rightX - rRight - ((rightX - rRight) - midX) * 0.55f, midY + rightHalfH,
                    midX + (rightX - leftX) * 0.12f, botY - waistPinch,
                    midX, botY - waistPinch
                )
                dropletPath.cubicTo(
                    midX - (rightX - leftX) * 0.12f, botY - waistPinch,
                    leftX + rLeft + (midX - (leftX + rLeft)) * 0.55f, midY + leftHalfH,
                    leftX + rLeft, midY + leftHalfH
                )
                dropletPath.close()

                val boost = 1f + 0.24f * scrubBloom + 0.16f * stretchNorm
                val fillBrush = if (!isGlass) {
                    val topA = ((if (isDark) 0.30f else 0.18f) * boost).coerceAtMost(0.45f)
                    val midA = ((if (isDark) 0.16f else 0.10f) * boost).coerceAtMost(0.28f)
                    val botA = ((if (isDark) 0.24f else 0.14f) * boost).coerceAtMost(0.36f)
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to accentColor.copy(alpha = topA),
                            0.55f to accentColor.copy(alpha = midA),
                            1.00f to accentColor.copy(alpha = botA)
                        ),
                        startY = topY,
                        endY = botY
                    )
                } else if (isDark) {
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = (0.24f * boost).coerceAtMost(0.38f)),
                            0.50f to Color.White.copy(alpha = (0.06f * boost).coerceAtMost(0.15f)),
                            1.00f to Color.White.copy(alpha = (0.12f * boost).coerceAtMost(0.24f))
                        ),
                        startY = topY,
                        endY = botY
                    )
                } else {
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = (0.72f * boost).coerceAtMost(0.92f)),
                            0.54f to Color.White.copy(alpha = (0.26f * boost).coerceAtMost(0.46f)),
                            1.00f to Color.White.copy(alpha = (0.48f * boost).coerceAtMost(0.68f))
                        ),
                        startY = topY,
                        endY = botY
                    )
                }

                clipPath(dropletPath) {
                    drawPath(path = dropletPath, brush = fillBrush)

                    // Shifting internal water refraction caustic dome near leading edge
                    val causticX = (midX + delta * tabWidthPx * 0.22f).coerceIn(leftX + rLeft * 0.6f, rightX - rRight * 0.6f)
                    val causticR = (pillH * (0.78f + 0.18f * stretchNorm)).coerceAtLeast(12f)
                    val causticColor = if (!isGlass) {
                        accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                    } else if (isDark) {
                        Color.White.copy(alpha = 0.22f)
                    } else {
                        Color.White.copy(alpha = 0.62f)
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(causticColor, Color.Transparent),
                            center = Offset(causticX, topY + pillH * 0.22f),
                            radius = causticR
                        ),
                        radius = causticR,
                        center = Offset(causticX, topY + pillH * 0.22f)
                    )

                    // Expanding water surface ripple on tap / tab arrival
                    val rp = rippleAnim.value
                    if (rp in 0.001f..0.995f) {
                        val rippleR = (tabWidthPx * 0.18f + tabWidthPx * 0.72f * rp).coerceAtLeast(4f)
                        val rippleAlpha = (1f - rp) * (if (!isGlass) 0.34f else if (isDark) 0.30f else 0.58f)
                        drawCircle(
                            color = if (!isGlass) accentColor.copy(alpha = rippleAlpha) else Color.White.copy(alpha = rippleAlpha),
                            radius = rippleR,
                            center = Offset(midX, midY),
                            style = Stroke(width = (2.2.dp.toPx() * (1f - rp * 0.55f)).coerceAtLeast(1f))
                        )
                    }

                    // Top glossy liquid surface meniscus highlight ribbon
                    val highlightAlpha = if (!isGlass) (if (isDark) 0.32f else 0.22f) else (if (isDark) 0.58f else 0.96f)
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.00f to Color.Transparent,
                                0.20f to Color.White.copy(alpha = highlightAlpha),
                                0.50f to Color.White.copy(alpha = (highlightAlpha * 1.15f).coerceAtMost(1f)),
                                0.80f to Color.White.copy(alpha = highlightAlpha),
                                1.00f to Color.Transparent
                            ),
                            startX = leftX + rLeft * 0.4f,
                            endX = rightX - rRight * 0.4f
                        ),
                        start = Offset(leftX + rLeft * 0.55f, topY + waistPinch * 0.5f + 1.5.dp.toPx()),
                        end = Offset(rightX - rRight * 0.55f, topY + waistPinch * 0.5f + 1.5.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx()
                    )
                }

                // Crisp specular surface-tension rim around the organic droplet
                val rimBrush = if (!isGlass) {
                    Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (isDark) 0.72f else 0.58f),
                            accentColor.copy(alpha = if (isDark) 0.34f else 0.28f)
                        ),
                        start = Offset(leftX, topY),
                        end = Offset(rightX, botY)
                    )
                } else if (isDark) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.66f),
                            Color.White.copy(alpha = 0.28f),
                            Color.White.copy(alpha = 0.18f)
                        ),
                        start = Offset(leftX, topY),
                        end = Offset(rightX, botY)
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.98f),
                            Color.White.copy(alpha = 0.78f),
                            Color(0xFF0F172A).copy(alpha = 0.12f)
                        ),
                        start = Offset(leftX, topY),
                        end = Offset(rightX, botY)
                    )
                }
                drawPath(
                    path = dropletPath,
                    brush = rimBrush,
                    style = Stroke(width = 1.15.dp.toPx())
                )
            }

            Row(Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, tab ->
                    val selected = index == highlightedIndex
                    val selectedTint = if (isGlass) Glass.TextPrimary else Glass.Cyan
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .clickable(interactionSource = interaction, indication = null) {
                                rippleSeed++
                                onSelect(tab)
                            }
                            .graphicsLayer {
                                val proximity = (1f - abs(waterLead - index)).coerceIn(0f, 1f)
                                val s = 0.93f + 0.11f * proximity
                                scaleX = s
                                scaleY = s
                                alpha = 0.68f + 0.32f * proximity
                                translationY = -liftPx * proximity
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) selectedTint else Glass.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) selectedTint else Glass.TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
