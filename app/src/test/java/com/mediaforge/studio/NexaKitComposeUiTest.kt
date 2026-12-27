package com.mediaforge.studio

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mediaforge.studio.data.ThemeMode
import com.mediaforge.studio.ui.components.GlassSegmentedBar
import com.mediaforge.studio.ui.components.LiquidGlassBackdrop
import com.mediaforge.studio.ui.components.LiquidGlassTopHeader
import com.mediaforge.studio.ui.components.OfflineBadge
import com.mediaforge.studio.ui.components.OnlineBadge
import com.mediaforge.studio.ui.theme.Glass
import com.mediaforge.studio.ui.theme.MediaForgeTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = HiltTestApplication::class)
class NexaKitMainNavigationUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun initHilt() {
        hiltRule.inject()
    }

    @Test
    fun bottomBarUploadFirstFlowAndFeedbackSheet_workEndToEnd() {
        // 1. Starts on clean upload-first Media Lab with Liquid Glass 2.0 capability pills, Document Scanner & Recent Creations
        composeRule.onNodeWithText("DocPix · Media Lab").assertIsDisplayed()
        composeRule.onNodeWithText("Unggah Foto untuk Memulai").assertIsDisplayed()
        composeRule.onNodeWithText("Pilih Foto dari Galeri").assertIsDisplayed()
        composeRule.onNodeWithText("100% Offline").assertIsDisplayed()
        composeRule.onNodeWithText("EXIF Safe").assertIsDisplayed()
        composeRule.onNodeWithText("Batch ZIP").assertIsDisplayed()
        composeRule.onNodeWithText("Scan Dokumen (Kamera)").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Recent Creations")[0].performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Compression Settings").assertDoesNotExist()

        // 2. Test HorizontalPager swipe left/right between tabs as well as new Edit PDF + Quick Search + centered categorized PDF Suite hub
        composeRule.onRoot().performTouchInput { swipeLeft() }
        composeRule.onNodeWithText("DocPix · PDF Suite").assertIsDisplayed()
        composeRule.onNodeWithText("Edit PDF").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Editor Visual").assertIsDisplayed()

        // Test Quick Search filtering in PDF Suite ("ttd" -> Edit PDF) & clear button
        composeRule.onNodeWithText("Cari alat PDF (edit, ttd, scan, kompres…)").performScrollTo().performTextInput("ttd")
        composeRule.onNodeWithText("HASIL PENCARIAN (1)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Hapus pencarian").performScrollTo().performClick()
        composeRule.onNodeWithText("HASIL PENCARIAN (1)").assertDoesNotExist()

        // Open Interactive Visual PDF Editor ("Edit PDF") and verify tapping bottom navbar "PDF Suite" resets to root hub!
        composeRule.onNodeWithText("Edit PDF").performScrollTo().performClick()
        composeRule.onNodeWithText("Pilih File PDF untuk Diedit").assertIsDisplayed()
        composeRule.onNodeWithText("PDF Suite").performClick()
        composeRule.onNodeWithText("DocPix · PDF Suite").assertIsDisplayed()

        composeRule.onNodeWithText("Scan Document").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Kamera").assertIsDisplayed()
        composeRule.onNodeWithText("Ekstrak Teks PDF").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("OCR Offline").assertIsDisplayed()
        composeRule.onNodeWithText("CONVERT").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ORGANIZE & OPTIMIZE").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Crop Margin").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("PDF Hitam-Putih").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ANNOTATE & SECURITY").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Bandingkan 2 PDF").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Metadata PDF").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Recent Creations").onLast().performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Ekstrak Teks PDF").performScrollTo().performClick()
        composeRule.onNodeWithText("Pilih File PDF").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("DocPix · PDF Suite").assertIsDisplayed()

        composeRule.onRoot().performTouchInput { swipeLeft() }
        composeRule.onNodeWithText("DocPix · AI Studio").assertIsDisplayed()
        composeRule.onRoot().performTouchInput { swipeRight() }
        composeRule.onNodeWithText("DocPix · PDF Suite").assertIsDisplayed()

        composeRule.onNodeWithText("Merge PDFs").performScrollTo().performClick()
        composeRule.onNodeWithText("Add PDF Files").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("DocPix · PDF Suite").assertIsDisplayed()

        // 3. Navigate to AI Studio, verify streamlined 2-tab mode (Chat & Tanya PDF + Prompt Generator), no Image Creation, and AI Vault
        composeRule.onNodeWithText("AI Studio").performClick()
        composeRule.onNodeWithText("DocPix · AI Studio").assertIsDisplayed()
        composeRule.onNodeWithText("Chat & Tanya PDF").assertIsDisplayed()
        composeRule.onNodeWithText("Prompt Generator").assertIsDisplayed()
        composeRule.onNodeWithText("Image AI").assertDoesNotExist()

        composeRule.onNodeWithText("Tempel").assertIsDisplayed()
        composeRule.onNodeWithText("Bersihkan").assertIsNotEnabled()
        composeRule.onNodeWithText("Tanya apa saja atau tentang PDF…").performTextInput("Jelaskan poin penting")
        composeRule.onNodeWithText("Bersihkan").assertIsEnabled().performClick()
        composeRule.onNodeWithText("Bersihkan").assertIsNotEnabled()

        composeRule.onNodeWithText("Prompt Generator").performClick()
        composeRule.onNodeWithText("Ide Singkat Anda").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Liquid Glass 3D").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Buat Prompt Profesional").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Kirim ke Image Creation").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("AI Vault").performClick()
        composeRule.onNodeWithText("AI History Vault is empty").assertIsDisplayed()

        // 4. Navigate to Settings, verify simplified collapsible layout, Gaya Tema (Liquid Glass / Material 3 / Editorial), Background Theme, Haptic Toggle, About DocPix v1.6.4 + Stitch Icon, API Guide & Feedback Sheet
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("DocPix · Settings").assertIsDisplayed()
        composeRule.onNodeWithText("TAMPILAN & PENGALAMAN").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("GAYA TEMA").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Material 3").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Editorial").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("TEMA BACKGROUND").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Getaran Haptic").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("AI Studio & API Key").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Penyimpanan & Cache").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("DocPix v1.6.4 (Build 22)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("DocPix app icon").assertIsDisplayed()
        composeRule.onNodeWithText("Cek Pembaruan").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Cara Mendapatkan API Key Gratis?").performScrollTo().performClick()
        composeRule.onNodeWithText("Cara Mendapatkan API Key Gratis").assertIsDisplayed()
        composeRule.onNodeWithText("Google Gemini").performClick()
        composeRule.onNodeWithText("Buka Google AI Studio").assertIsDisplayed()
        composeRule.onNodeWithText("Tutup Panduan").performClick()

        // Scroll past About DocPix so the Feedback card sits cleanly above the floating bottom dock
        composeRule.onNodeWithText("Cek Pembaruan").performScrollTo()
        composeRule.onNodeWithText("Laporkan Bug atau Kirim Saran").performClick()
        composeRule.onNodeWithText("Laporkan Bug atau Saran").assertIsDisplayed()
        composeRule.onNodeWithText("Salin Laporan").assertIsNotEnabled()
        composeRule.onNodeWithText("Saran Fitur").performClick()
        composeRule.onNodeWithText("Judul Singkat").performTextInput("Tambah batch rename")
        composeRule.onNodeWithText("Detail Saran / Ide Fitur").performTextInput("Otomatis ubah nama output PDF.")
        composeRule.onNodeWithText("Salin Laporan").assertIsEnabled()
        composeRule.onNodeWithText("Kirim GitHub").assertIsEnabled()
        composeRule.onNodeWithText("Tutup").performClick()
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class LiquidGlassComponentsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private enum class DemoTab(val label: String, val icon: ImageVector) {
        FIRST("Groq", Icons.Rounded.Bolt),
        SECOND("Gemini", Icons.Rounded.AutoAwesome)
    }

    @Test
    fun segmentedBarAndBadges_updateSelectionAndRenderInLightAndDarkModes() {
        composeRule.setContent {
            var selectedTab by remember { mutableStateOf(DemoTab.FIRST) }
            var themeMode by remember { mutableStateOf(ThemeMode.DARK) }

            MediaForgeTheme(themeMode = themeMode) {
                CompositionLocalProvider {
                    LiquidGlassBackdrop {
                        Column {
                            LiquidGlassTopHeader(
                                title = "DocPix · UI Check",
                                subtitle = "Active: ${selectedTab.label}",
                                trailing = {
                                    if (selectedTab == DemoTab.FIRST) {
                                        OnlineBadge(label = "Groq LPU Ready", accent = Glass.Emerald)
                                    } else {
                                        OfflineBadge(compact = true)
                                    }
                                }
                            )
                            GlassSegmentedBar(
                                items = DemoTab.entries,
                                selected = selectedTab,
                                label = { it.label },
                                icon = { it.icon },
                                onSelect = {
                                    selectedTab = it
                                    themeMode = if (it == DemoTab.SECOND) ThemeMode.LIGHT else ThemeMode.DARK
                                }
                            )
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithText("DocPix · UI Check").assertIsDisplayed()
        composeRule.onNodeWithText("Active: Groq").assertIsDisplayed()
        composeRule.onNodeWithText("Groq LPU Ready").assertIsDisplayed()

        composeRule.onNodeWithText("Gemini").performClick()
        composeRule.onNodeWithText("Active: Gemini").assertIsDisplayed()
        composeRule.onNodeWithText("Offline Mode").assertIsDisplayed()
    }

    @Test
    fun storagePathsAndGithubUpdateParser_resolveDocPixCorrectly() {
        val docPath = com.mediaforge.studio.core.Storage.folderPath(com.mediaforge.studio.core.OutputKind.DOCUMENT)
        val imgPath = com.mediaforge.studio.core.Storage.folderPath(com.mediaforge.studio.core.OutputKind.IMAGE)
        org.junit.Assert.assertTrue(docPath.endsWith("/DocPix"))
        org.junit.Assert.assertTrue(imgPath.endsWith("/DocPix"))

        val releaseJson = """
            {
              "tag_name": "v1.5.0",
              "name": "DocPix v1.5.0",
              "body": "- Faster Document Scanner\n- Improved monochrome glass",
              "html_url": "https://github.com/rtbrnjn/DocPix/releases/tag/v1.5.0",
              "assets": [
                {
                  "name": "app-release.apk",
                  "browser_download_url": "https://example.com/app-release.apk"
                },
                {
                  "name": "DocPix.apk",
                  "browser_download_url": "https://example.com/DocPix.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = com.mediaforge.studio.data.UpdateChecker.parseReleaseJson(releaseJson)
        org.junit.Assert.assertEquals("v1.5.0", parsed?.tagName)
        org.junit.Assert.assertEquals("1.5.0", parsed?.versionName)
        org.junit.Assert.assertEquals("https://example.com/DocPix.apk", parsed?.apkDownloadUrl)
        org.junit.Assert.assertEquals("https://github.com/rtbrnjn/DocPix/releases/tag/v1.5.0", parsed?.htmlUrl)
    }

    @Test
    fun pdfRenameDialog_prefillsDefaultAndSubmitsEditedName() {
        val tempFile = java.io.File.createTempFile("docpix_test_", ".pdf").apply {
            writeBytes(ByteArray(1024))
            deleteOnExit()
        }
        var committedName: String? = null
        val pending = PendingPdfSave(
            tempFile = tempFile,
            defaultStem = "DocPix_Merged_20261123",
            toolName = "Merge PDFs"
        )

        composeRule.setContent {
            MediaForgeTheme(themeMode = ThemeMode.DARK) {
                com.mediaforge.studio.ui.screens.PdfRenameDialog(
                    pending = pending,
                    saving = false,
                    onConfirm = { committedName = it },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Simpan File PDF").assertIsDisplayed()
        composeRule.onNodeWithText("DocPix_Merged_20261123").performTextReplacement("Invoice_November")
        composeRule.onNodeWithText("Documents/DocPix/Invoice_November.pdf", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Simpan PDF").performClick()

        org.junit.Assert.assertEquals("Invoice_November", committedName)
        tempFile.delete()
    }

    @Test
    fun mockupAndCollageRenderers_renderAllFramesBlurAndAspectRatiosCleanly() {
        val src = android.graphics.Bitmap.createBitmap(120, 200, android.graphics.Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.rgb(66, 133, 244))
        }
        val second = android.graphics.Bitmap.createBitmap(200, 120, android.graphics.Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.rgb(52, 168, 83))
        }

        try {
            // Verify all 9 Mockup frames, SmartPalette, patterns, finishes, and promo badges
            com.mediaforge.studio.media.DeviceFrameStyle.entries.forEachIndexed { idx, frame ->
                val out = com.mediaforge.studio.media.MockupRenderer.render(
                    product = src,
                    p = com.mediaforge.studio.media.MockupParams(
                        ratio = com.mediaforge.studio.media.CanvasRatio.LANDSCAPE,
                        frameStyle = frame,
                        finish = com.mediaforge.studio.media.DeviceFinish.entries[idx % com.mediaforge.studio.media.DeviceFinish.entries.size],
                        background = if (idx % 2 == 0) com.mediaforge.studio.media.MockBackground.SmartPalette else com.mediaforge.studio.media.MockBackground.BlurredImage,
                        pattern = com.mediaforge.studio.media.CanvasPattern.entries[idx % com.mediaforge.studio.media.CanvasPattern.entries.size],
                        glassReflection = true,
                        scale = 1.08f,
                        tiltDegrees = 5f,
                        headline = "DocPix Studio",
                        subtitle = "Pro Mockup",
                        promoBadge = "NEW",
                        watermark = "@docpix"
                    ),
                    outWidth = 320
                )
                org.junit.Assert.assertEquals(320, out.width)
                org.junit.Assert.assertEquals(180, out.height)
                out.recycle()
            }

            // Verify all 10 Collage layouts with up to 9 photos, 7 studio filters, gradients, borders, shadows, flipH & stamps
            val ninePhotos = List(9) { if (it % 2 == 0) src else second }
            com.mediaforge.studio.media.CollageStyle.entries.forEachIndexed { idx, style ->
                val out = com.mediaforge.studio.media.CollageRenderer.render(
                    photos = ninePhotos,
                    p = com.mediaforge.studio.media.CollageParams(
                        style = style,
                        aspect = com.mediaforge.studio.media.CollageAspect.SQUARE,
                        photoMode = com.mediaforge.studio.media.CollagePhotoMode.FILL,
                        globalFilter = com.mediaforge.studio.media.CollageFilter.entries[idx % com.mediaforge.studio.media.CollageFilter.entries.size],
                        gradientPreset = com.mediaforge.studio.media.CollageGradientPreset.entries[idx % com.mediaforge.studio.media.CollageGradientPreset.entries.size],
                        canvasDots = idx % 2 == 0,
                        cellBorderWidth = 6f,
                        cellShadow = 0.5f,
                        caption = "DocPix 9-Grid",
                        captionStyle = com.mediaforge.studio.media.CollageCaptionStyle.entries[idx % com.mediaforge.studio.media.CollageCaptionStyle.entries.size],
                        stampTag = "✦ 2026",
                        cellTransforms = mapOf(
                            0 to com.mediaforge.studio.media.CollageCellTransform(scale = 1.8f, offsetX = 0.2f, offsetY = -0.15f, rotationDeg = 90f, flipH = true)
                        )
                    ),
                    outWidth = 320
                )
                org.junit.Assert.assertEquals(320, out.width)
                org.junit.Assert.assertEquals(320, out.height)
                out.recycle()
            }

            val collagePortrait = com.mediaforge.studio.media.CollageRenderer.render(
                photos = listOf(src, second),
                p = com.mediaforge.studio.media.CollageParams(
                    aspect = com.mediaforge.studio.media.CollageAspect.PORTRAIT_9_16,
                    photoMode = com.mediaforge.studio.media.CollagePhotoMode.FIT
                ),
                outWidth = 360
            )
            org.junit.Assert.assertEquals(360, collagePortrait.width)
            org.junit.Assert.assertEquals(640, collagePortrait.height)
            collagePortrait.recycle()

            val collageWide = com.mediaforge.studio.media.CollageRenderer.render(
                photos = listOf(src, second),
                p = com.mediaforge.studio.media.CollageParams(
                    aspect = com.mediaforge.studio.media.CollageAspect.LANDSCAPE_16_9,
                    photoMode = com.mediaforge.studio.media.CollagePhotoMode.FILL
                ),
                outWidth = 320
            )
            org.junit.Assert.assertEquals(320, collageWide.width)
            org.junit.Assert.assertEquals(180, collageWide.height)
            collageWide.recycle()
        } finally {
            src.recycle()
            second.recycle()
        }
    }

    @Test
    fun labeledSliderInsideHorizontalPager_locksPagerSwipeDuringDrag() {
        val coord = com.mediaforge.studio.ui.components.PagerGestureCoordinator()
        var settledPage = -1

        composeRule.setContent {
            val pagerState = androidx.compose.foundation.pager.rememberPagerState(initialPage = 1, pageCount = { 3 })
            var sliderValue by remember { mutableStateOf(50f) }
            settledPage = pagerState.currentPage

            MediaForgeTheme(themeMode = ThemeMode.DARK) {
                CompositionLocalProvider(
                    com.mediaforge.studio.ui.components.LocalPagerGestureCoordinator provides coord
                ) {
                    androidx.compose.foundation.pager.HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = !coord.isLocked
                    ) { page ->
                        Column {
                            com.mediaforge.studio.ui.components.SectionLabel("Page $page")
                            if (page == 1) {
                                com.mediaforge.studio.ui.components.LabeledSlider(
                                    label = "Padding Test",
                                    valueText = "${sliderValue.toInt()}%",
                                    value = sliderValue,
                                    range = 0f..100f,
                                    onChange = { sliderValue = it }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Swiping horizontally directly on LabeledSlider must stay on page 1 instead of flipping to page 0/2
        composeRule.onNodeWithText("Padding Test").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(1, settledPage)
        org.junit.Assert.assertFalse(coord.isLocked)
    }

    @Test
    fun recentCreationsCard_capsAtFiveItemsAndTriggersRemoveCallback() {
        val items = (1..7).map { idx ->
            com.mediaforge.studio.core.SavedFile(
                uri = android.net.Uri.parse("content://com.mediaforge.studio.fileprovider/doc/$idx"),
                name = "DocPix_File_$idx.pdf",
                mime = "application/pdf",
                sizeBytes = idx * 1024L * 100L,
                folder = "Documents/DocPix",
                tool = "Merge PDFs",
                timestamp = 1_795_000_000_000L + idx * 60_000L
            )
        }
        var removed: com.mediaforge.studio.core.SavedFile? = null

        composeRule.setContent {
            MediaForgeTheme(themeMode = ThemeMode.DARK) {
                com.mediaforge.studio.ui.components.RecentCreationsCard(
                    files = items,
                    onRemove = { removed = it }
                )
            }
        }

        composeRule.onNodeWithText("Recent Creations").assertIsDisplayed()
        composeRule.onNodeWithText("5 berkas").assertIsDisplayed()
        composeRule.onNodeWithText("DocPix_File_1.pdf").assertIsDisplayed()
        composeRule.onNodeWithText("DocPix_File_5.pdf").assertIsDisplayed()
        composeRule.onNodeWithText("DocPix_File_6.pdf").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Hapus DocPix_File_1.pdf dari riwayat").performClick()
        org.junit.Assert.assertEquals("DocPix_File_1.pdf", removed?.name)
    }

    @Test
    @Config(sdk = [30])
    fun preAndroid12Fallback_rendersLiquidGlassChromeAndCardsWithoutNativeBlur() {
        org.junit.Assert.assertFalse(com.mediaforge.studio.ui.components.supportsNativeLiquidGlassBlur())
        composeRule.setContent {
            MediaForgeTheme(themeMode = ThemeMode.DARK) {
                LiquidGlassBackdrop(chromeHaze = null) {
                    Column {
                        LiquidGlassTopHeader(
                            title = "DocPix · API 30 Fallback",
                            subtitle = "Plain translucent fallback active",
                            hazeState = null
                        )
                        com.mediaforge.studio.ui.components.LiquidGlassCard {
                            com.mediaforge.studio.ui.components.SectionLabel("Static Content Surface")
                        }
                    }
                }
            }
        }
        composeRule.onNodeWithText("DocPix · API 30 Fallback").assertIsDisplayed()
        composeRule.onNodeWithText("STATIC CONTENT SURFACE").assertIsDisplayed()
    }

    @Test
    fun adaptiveAndMonochromeIconResources_resolveCleanlyWithThemeColors() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        org.junit.Assert.assertNotNull(androidx.core.content.ContextCompat.getDrawable(ctx, R.drawable.ic_launcher_background))
        org.junit.Assert.assertNotNull(androidx.core.content.ContextCompat.getDrawable(ctx, R.drawable.ic_launcher_foreground))
        org.junit.Assert.assertNotNull(androidx.core.content.ContextCompat.getDrawable(ctx, R.drawable.ic_launcher_monochrome))
        org.junit.Assert.assertNotNull(androidx.core.content.ContextCompat.getDrawable(ctx, R.mipmap.ic_launcher))
        org.junit.Assert.assertNotNull(androidx.core.content.ContextCompat.getDrawable(ctx, R.mipmap.ic_launcher_round))
    }

    @Test
    fun markdownText_rendersFormattedAiReplyWithoutRawMarkdownSymbols() {
        val sample = "## Judul Rilis\n#### Subjudul\n**Ringkasan Utama**\n- Proses *cepat* dan `offline` lihat [DocPix](https://example.com)\n---"
        val parsed = com.mediaforge.studio.ui.components.parseMarkdownToAnnotatedString(sample)
        org.junit.Assert.assertFalse("Must not contain raw #", parsed.text.contains("#"))
        org.junit.Assert.assertFalse("Must not contain raw *", parsed.text.contains("*"))
        org.junit.Assert.assertFalse("Must not contain raw ---", parsed.text.contains("---"))
        org.junit.Assert.assertFalse("Must not contain raw URL", parsed.text.contains("https://"))
        org.junit.Assert.assertTrue("Must contain bold span", parsed.spanStyles.any { it.item.fontWeight == androidx.compose.ui.text.font.FontWeight.Bold })
        org.junit.Assert.assertTrue("Must contain italic span", parsed.spanStyles.any { it.item.fontStyle == androidx.compose.ui.text.font.FontStyle.Italic })

        composeRule.setContent {
            MediaForgeTheme(themeMode = ThemeMode.DARK) {
                com.mediaforge.studio.ui.components.MarkdownText(text = sample)
            }
        }
        composeRule.onNodeWithText("Judul Rilis", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Ringkasan Utama", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("•  Proses cepat dan  offline  lihat DocPix", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("**", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("##", substring = true).assertDoesNotExist()
    }

    @Test
    fun appUpdateDialog_andFileProviderInstallIntents_workAcrossStates() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val apkFile = com.mediaforge.studio.data.UpdateChecker.resolveApkDownloadFile(ctx)
        apkFile.writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 1, 2, 3, 4))

        try {
            // Verify R.xml.file_paths declares the `updates` cache-path for FileProvider
            val parser = ctx.resources.getXml(R.xml.file_paths)
            var foundUpdatesRoot = false
            var event = parser.eventType
            while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                if (event == org.xmlpull.v1.XmlPullParser.START_TAG && parser.name == "cache-path") {
                    if (parser.getAttributeValue(null, "name") == "updates" &&
                        parser.getAttributeValue(null, "path") == "updates/"
                    ) {
                        foundUpdatesRoot = true
                    }
                }
                event = parser.next()
            }
            org.junit.Assert.assertTrue("file_paths.xml must declare cache-path updates/", foundUpdatesRoot)

            val expectedUri = android.net.Uri.parse("content://${ctx.packageName}.fileprovider/updates/${apkFile.name}")
            val installIntent = com.mediaforge.studio.core.Actions.buildInstallApkIntentForUri(expectedUri, apkFile.name)
            org.junit.Assert.assertEquals(android.content.Intent.ACTION_VIEW, installIntent.action)
            org.junit.Assert.assertEquals("application/vnd.android.package-archive", installIntent.type)
            org.junit.Assert.assertEquals(expectedUri, installIntent.data)
            org.junit.Assert.assertTrue((installIntent.flags and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
            org.junit.Assert.assertTrue((installIntent.flags and android.content.Intent.FLAG_ACTIVITY_NEW_TASK) != 0)

            val permIntent = com.mediaforge.studio.core.Actions.buildInstallPermissionIntent(ctx)
            org.junit.Assert.assertEquals(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, permIntent.action)
            org.junit.Assert.assertEquals("package:${ctx.packageName}", permIntent.data.toString())

            val sampleUpdate = com.mediaforge.studio.data.AppUpdateInfo(
                tagName = "v1.6.2",
                versionName = "1.6.2",
                title = "DocPix v1.6.2",
                releaseNotes = "## Pembaruan Utama\n### 1. Fitur Baru\n- **Edit PDF** *offline* dan [panduan](https://example.com)\n---",
                htmlUrl = "https://github.com/rtbrnjn/NexaKit/releases/tag/v1.6.2",
                apkDownloadUrl = "https://github.com/rtbrnjn/NexaKit/releases/download/v1.6.2/DocPix.apk"
            )
            var state by mutableStateOf<com.mediaforge.studio.data.UpdateDownloadState>(
                com.mediaforge.studio.data.UpdateDownloadState.Idle
            )
            var downloadTriggered = false

            composeRule.setContent {
                MediaForgeTheme(themeMode = ThemeMode.DARK) {
                    com.mediaforge.studio.ui.screens.AppUpdateDialog(
                        update = sampleUpdate,
                        downloadState = state,
                        onStartDownload = {
                            downloadTriggered = true
                            state = com.mediaforge.studio.data.UpdateDownloadState.Downloading(
                                downloadedBytes = 32L * 1024 * 1024,
                                totalBytes = 50L * 1024 * 1024,
                                progressPercent = 64
                            )
                        },
                        onCancelDownload = { state = com.mediaforge.studio.data.UpdateDownloadState.Idle },
                        onDismiss = {},
                        autoTriggerInstaller = false
                    )
                }
            }

            composeRule.onNodeWithText("Pembaruan Tersedia").assertIsDisplayed()
            // Markdown release notes render formatted without raw #, **, *, or --- characters
            composeRule.onNodeWithText("Pembaruan Utama", substring = true).assertIsDisplayed()
            composeRule.onNodeWithText("Edit PDF", substring = true).assertIsDisplayed()
            composeRule.onNodeWithText("###", substring = true).assertDoesNotExist()
            composeRule.onNodeWithText("**", substring = true).assertDoesNotExist()
            composeRule.onNodeWithText("---", substring = true).assertDoesNotExist()

            composeRule.onNodeWithText("Update Sekarang").performClick()
            org.junit.Assert.assertTrue(downloadTriggered)

            composeRule.onNodeWithText("Mengunduh DocPix.apk…").assertIsDisplayed()
            composeRule.onNodeWithText("64%").assertIsDisplayed()
            composeRule.onNodeWithText("Batalkan Unduhan").assertIsDisplayed()

            state = com.mediaforge.studio.data.UpdateDownloadState.ReadyToInstall(apkFile)
            composeRule.onNodeWithText("Unduhan Selesai (100%)").assertIsDisplayed()
            composeRule.onNodeWithText("Pasang Sekarang").assertIsDisplayed()

            // Verify post-update cleanup removes both downloaded APK and .part files cleanly
            val partFile = java.io.File(apkFile.parentFile, "${apkFile.name}.part").apply {
                writeBytes(ByteArray(256))
            }
            val freed = com.mediaforge.studio.data.UpdateChecker.cleanupUpdateArtifacts(
                context = ctx,
                forceDeleteAll = true
            )
            org.junit.Assert.assertTrue("Expected freed bytes >= 264, got $freed", freed >= 264L)
            org.junit.Assert.assertFalse("Update APK must be deleted after update", apkFile.exists())
            org.junit.Assert.assertFalse("Partial APK must be deleted after update", partFile.exists())
        } finally {
            apkFile.delete()
        }
    }

    @Test
    fun pdfToolSearch_matchesIndonesianKeywordsAndTargetSizePresets() {
        org.junit.Assert.assertTrue(com.mediaforge.studio.ui.screens.PdfTool.EDIT_PDF.matchesQuery("ttd"))
        org.junit.Assert.assertTrue(com.mediaforge.studio.ui.screens.PdfTool.EDIT_PDF.matchesQuery("sensor"))
        org.junit.Assert.assertTrue(com.mediaforge.studio.ui.screens.PdfTool.EDIT_PDF.matchesQuery("edit"))
        org.junit.Assert.assertTrue(com.mediaforge.studio.ui.screens.PdfTool.COMPRESS.matchesQuery("kompres"))
        org.junit.Assert.assertTrue(com.mediaforge.studio.ui.screens.PdfTool.PROTECT.matchesQuery("kunci"))
        org.junit.Assert.assertFalse(com.mediaforge.studio.ui.screens.PdfTool.MERGE.matchesQuery("stabilo"))

        org.junit.Assert.assertEquals(200L * 1024L, com.mediaforge.studio.media.TargetSizePreset.KB_200.maxBytes)
        org.junit.Assert.assertEquals(500L * 1024L, com.mediaforge.studio.media.TargetSizePreset.KB_500.maxBytes)
        org.junit.Assert.assertEquals(1024L * 1024L, com.mediaforge.studio.media.TargetSizePreset.MB_1.maxBytes)
        org.junit.Assert.assertNull(com.mediaforge.studio.media.TargetSizePreset.MANUAL.maxBytes)
    }

    @Test
    fun visualPdfEditorEngine_burnsBoxesHighlightsStrokesAndTextIntoPdf() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(ctx)

        val src = java.io.File.createTempFile("docpix_edit_src_", ".pdf").apply { deleteOnExit() }
        val dst = java.io.File.createTempFile("docpix_edit_out_", ".pdf").apply { deleteOnExit() }
        try {
            com.tom_roush.pdfbox.pdmodel.PDDocument().use { doc ->
                doc.addPage(com.tom_roush.pdfbox.pdmodel.PDPage(com.tom_roush.pdfbox.pdmodel.common.PDRectangle.A4))
                doc.save(src)
            }

            val annotations = listOf(
                com.mediaforge.studio.pdf.PdfBoxEdit(
                    pageIndex = 0,
                    left = 0.10f,
                    top = 0.10f,
                    right = 0.40f,
                    bottom = 0.18f,
                    colorArgb = 0xFF000000.toInt()
                ),
                com.mediaforge.studio.pdf.PdfStrokeEdit(
                    pageIndex = 0,
                    points = listOf(
                        com.mediaforge.studio.pdf.NormalizedPoint(0.15f, 0.30f),
                        com.mediaforge.studio.pdf.NormalizedPoint(0.65f, 0.30f)
                    ),
                    colorArgb = 0xFFFACC15.toInt(),
                    widthFraction = 0.025f,
                    alpha = 0.38f,
                    isHighlight = true
                ),
                com.mediaforge.studio.pdf.PdfStrokeEdit(
                    pageIndex = 0,
                    points = listOf(
                        com.mediaforge.studio.pdf.NormalizedPoint(0.20f, 0.50f),
                        com.mediaforge.studio.pdf.NormalizedPoint(0.35f, 0.55f),
                        com.mediaforge.studio.pdf.NormalizedPoint(0.50f, 0.48f)
                    ),
                    colorArgb = 0xFF1D4ED8.toInt(),
                    widthFraction = 0.0078f,
                    alpha = 1f,
                    isHighlight = false
                ),
                com.mediaforge.studio.pdf.PdfTextEdit(
                    pageIndex = 0,
                    x = 0.20f,
                    y = 0.70f,
                    text = "Disetujui DocPix",
                    colorArgb = 0xFF111827.toInt(),
                    heightFraction = 0.024f,
                    bold = true
                )
            )

            var finalProgress = 0f
            dst.outputStream().use { out ->
                com.mediaforge.studio.pdf.PdfVisualEditorEngine.applyEdits(
                    source = src,
                    annotations = annotations,
                    out = out,
                    onProgress = { finalProgress = it }
                )
            }

            org.junit.Assert.assertEquals(1f, finalProgress, 0.001f)
            org.junit.Assert.assertTrue(dst.length() > src.length())

            com.tom_roush.pdfbox.pdmodel.PDDocument.load(dst).use { outDoc ->
                org.junit.Assert.assertEquals(1, outDoc.numberOfPages)
                val extracted = com.tom_roush.pdfbox.text.PDFTextStripper().getText(outDoc)
                org.junit.Assert.assertTrue(
                    "Expected burned text 'Disetujui DocPix' in extracted PDF text, got: $extracted",
                    extracted.contains("Disetujui DocPix")
                )
            }
        } finally {
            src.delete()
            dst.delete()
        }
    }

    @Test
    fun realPdfTextEditorAndPowerTools_extractEditCropReorderAndStripMetadata() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(ctx)

        val src = java.io.File.createTempFile("docpix_real_edit_", ".pdf").apply { deleteOnExit() }
        val edited = java.io.File.createTempFile("docpix_real_edited_", ".pdf").apply { deleteOnExit() }
        val reordered = java.io.File.createTempFile("docpix_reordered_", ".pdf").apply { deleteOnExit() }
        val cropped = java.io.File.createTempFile("docpix_cropped_", ".pdf").apply { deleteOnExit() }
        val metaOut = java.io.File.createTempFile("docpix_meta_", ".pdf").apply { deleteOnExit() }
        val stripped = java.io.File.createTempFile("docpix_stripped_", ".pdf").apply { deleteOnExit() }
        try {
            // Create a 2-page PDF with real embedded text on page 1 and page 2
            com.tom_roush.pdfbox.pdmodel.PDDocument().use { doc ->
                listOf("Dokumen Lama 2025", "Halaman Kedua Asli").forEach { line ->
                    val page = com.tom_roush.pdfbox.pdmodel.PDPage(com.tom_roush.pdfbox.pdmodel.common.PDRectangle.A4)
                    doc.addPage(page)
                    com.tom_roush.pdfbox.pdmodel.PDPageContentStream(doc, page).use { cs ->
                        cs.beginText()
                        cs.setFont(com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA_BOLD, 16f)
                        cs.newLineAtOffset(72f, 720f)
                        cs.showText(line)
                        cs.endText()
                    }
                }
                doc.save(src)
            }

            // 1. Extract existing editable text blocks from page 0
            val blocks = com.mediaforge.studio.pdf.PdfVisualEditorEngine.extractEditableTextBlocks(src, 0)
            org.junit.Assert.assertTrue("Expected at least 1 detected text block", blocks.isNotEmpty())
            val firstBlock = blocks.first { it.text.contains("Dokumen Lama 2025") }
            org.junit.Assert.assertTrue(firstBlock.bold)

            // 2. Replace existing text in-place with Serif Bold Italic 18pt + white cover patch
            val replacement = com.mediaforge.studio.pdf.PdfTextEdit(
                pageIndex = 0,
                x = firstBlock.left,
                y = firstBlock.top,
                text = "Dokumen Baru 2026",
                colorArgb = 0xFF1D4ED8.toInt(),
                fontSizePt = 18f,
                fontFamily = com.mediaforge.studio.pdf.PdfFontFamily.SERIF,
                bold = true,
                italic = true,
                sourceBlockId = firstBlock.id,
                coverLeft = firstBlock.left,
                coverTop = firstBlock.top,
                coverRight = firstBlock.right,
                coverBottom = firstBlock.bottom,
                coverBgArgb = 0xFFFFFFFF.toInt()
            )
            edited.outputStream().use { out ->
                com.mediaforge.studio.pdf.PdfVisualEditorEngine.applyEdits(src, listOf(replacement), out)
            }
            com.tom_roush.pdfbox.pdmodel.PDDocument.load(edited).use { outDoc ->
                val text = com.tom_roush.pdfbox.text.PDFTextStripper().apply {
                    suppressDuplicateOverlappingText = false
                }.getText(outDoc)
                org.junit.Assert.assertTrue("Replacement text must exist in edited PDF, got: $text", text.contains("Dokumen Baru 2026"))
            }

            // 3. Reorder pages [1, 0] and rotate original page 0 by 90°
            reordered.outputStream().use { out ->
                com.mediaforge.studio.pdf.PdfPowerTools.organizePages(src, listOf(1, 0), mapOf(0 to 90), out)
            }
            com.tom_roush.pdfbox.pdmodel.PDDocument.load(reordered).use { doc ->
                org.junit.Assert.assertEquals(2, doc.numberOfPages)
                org.junit.Assert.assertEquals(0, doc.getPage(0).rotation)
                org.junit.Assert.assertEquals(90, doc.getPage(1).rotation)
                val firstPageText = com.tom_roush.pdfbox.text.PDFTextStripper().apply { startPage = 1; endPage = 1 }.getText(doc)
                org.junit.Assert.assertTrue("Expected 'Halaman Kedua Asli' on page 1, got: $firstPageText", firstPageText.contains("Halaman Kedua Asli"))
            }

            // 4. Crop margins 10% all sides
            cropped.outputStream().use { out ->
                com.mediaforge.studio.pdf.PdfPowerTools.cropMargins(src, 0.10f, 0.10f, 0.10f, 0.10f, "all", out)
            }
            com.tom_roush.pdfbox.pdmodel.PDDocument.load(cropped).use { doc ->
                val box = doc.getPage(0).cropBox
                org.junit.Assert.assertEquals(com.tom_roush.pdfbox.pdmodel.common.PDRectangle.A4.width * 0.80f, box.width, 2f)
            }

            // 5. Write & Strip PDF Metadata
            metaOut.outputStream().use { out ->
                com.mediaforge.studio.pdf.PdfPowerTools.writeMetadata(
                    src,
                    com.mediaforge.studio.pdf.PdfMetadataInfo(title = "Kontrak Kerja", author = "DocPix"),
                    clearAll = false,
                    out = out
                )
            }
            val readBack = com.mediaforge.studio.pdf.PdfPowerTools.readMetadata(metaOut)
            org.junit.Assert.assertEquals("Kontrak Kerja", readBack.title)
            org.junit.Assert.assertEquals("DocPix", readBack.author)

            stripped.outputStream().use { out ->
                com.mediaforge.studio.pdf.PdfPowerTools.writeMetadata(metaOut, readBack, clearAll = true, out = out)
            }
            val cleaned = com.mediaforge.studio.pdf.PdfPowerTools.readMetadata(stripped)
            org.junit.Assert.assertEquals("", cleaned.title)
            org.junit.Assert.assertEquals("", cleaned.author)
        } finally {
            listOf(src, edited, reordered, cropped, metaOut, stripped).forEach { it.delete() }
        }
    }

    @Test
    fun toggleableHapticFeedback_immediatelySilencesCapturedCallbacksWhenDisabled() {
        var delegateCalls = 0
        val delegate = object : androidx.compose.ui.hapticfeedback.HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: androidx.compose.ui.hapticfeedback.HapticFeedbackType) {
                delegateCalls++
            }
        }
        var enabled by mutableStateOf(true)
        val stableHaptics = ToggleableHapticFeedback(delegate) { enabled }

        // Even if a long-lived coroutine captured `stableHaptics` while enabled=true...
        stableHaptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
        org.junit.Assert.assertEquals(1, delegateCalls)

        // ...switching enabled=false must immediately suppress all subsequent haptic triggers!
        enabled = false
        stableHaptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
        stableHaptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        org.junit.Assert.assertEquals(1, delegateCalls)

        // Re-enabling restores haptic feedback cleanly
        enabled = true
        stableHaptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
        org.junit.Assert.assertEquals(2, delegateCalls)
    }

    @Test
    fun nonLiquidGlassThemes_renderMaterialSolidAndEditorialPaperInLightAndDark() {
        var activeStyle by mutableStateOf(com.mediaforge.studio.data.UiStyle.MATERIAL_SOLID)
        var activeMode by mutableStateOf(ThemeMode.LIGHT)

        composeRule.setContent {
            MediaForgeTheme(themeMode = activeMode, uiStyle = activeStyle) {
                LiquidGlassBackdrop {
                    Column {
                        LiquidGlassTopHeader(
                            title = "Style: ${activeStyle.label}",
                            subtitle = "Mode: ${activeMode.label}"
                        )
                        com.mediaforge.studio.ui.components.GlassCard {
                            com.mediaforge.studio.ui.components.GlassChip(
                                text = "Switch Style",
                                selected = true,
                                onClick = {
                                    activeStyle = com.mediaforge.studio.data.UiStyle.EDITORIAL_PAPER
                                    activeMode = ThemeMode.DARK
                                }
                            )
                            com.mediaforge.studio.ui.components.GlassButton(
                                text = "Solid Action",
                                primary = true,
                                onClick = {}
                            )
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithText("Style: Material 3").assertIsDisplayed()
        composeRule.onNodeWithText("Solid Action").assertIsDisplayed()

        composeRule.onNodeWithText("Switch Style").performClick()
        composeRule.onNodeWithText("Style: Editorial").assertIsDisplayed()
        composeRule.onNodeWithText("Mode: Dark").assertIsDisplayed()
    }
}
