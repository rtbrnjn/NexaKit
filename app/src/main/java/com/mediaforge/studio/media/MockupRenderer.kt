package com.mediaforge.studio.media

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Camera
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Draws `src` (cropped to `srcRect`) into `dest` with anti-aliased rounded corners. */
internal fun Canvas.drawRoundedBitmap(src: Bitmap, srcRect: Rect?, dest: RectF, radius: Float) {
    val sr = RectF(srcRect ?: Rect(0, 0, src.width, src.height))
    val shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    val m = Matrix().apply { setRectToRect(sr, dest, Matrix.ScaleToFit.FILL) }
    shader.setLocalMatrix(m)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.shader = shader }
    drawRoundRect(dest, radius, radius, paint)
}

/** Draws `src` inside `dest` clipped by independent per-corner radii `[tl, tl, tr, tr, br, br, bl, bl]`. */
private fun Canvas.drawRadiiBitmap(src: Bitmap, dest: RectF, radii: FloatArray) {
    val sr = RectF(0f, 0f, src.width.toFloat(), src.height.toFloat())
    val shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    val m = Matrix().apply { setRectToRect(sr, dest, Matrix.ScaleToFit.FILL) }
    shader.setLocalMatrix(m)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.shader = shader }
    val path = Path().apply { addRoundRect(dest, radii, Path.Direction.CW) }
    drawPath(path, paint)
}

/** Center-crop source rectangle so that it has the aspect ratio of `dest`. */
internal fun centerCropRect(srcW: Int, srcH: Int, dest: RectF): Rect {
    val destAspect = dest.width() / dest.height()
    val srcAspect = srcW.toFloat() / srcH
    return if (srcAspect > destAspect) {
        val w = (srcH * destAspect).toInt().coerceAtLeast(1)
        val x = (srcW - w) / 2
        Rect(x, 0, x + w, srcH)
    } else {
        val h = (srcW / destAspect).toInt().coerceAtLeast(1)
        val y = (srcH - h) / 2
        Rect(0, y, srcW, y + h)
    }
}

enum class CanvasRatio(val label: String, val w: Int, val h: Int) {
    SQUARE("1:1 Square", 1, 1),
    PORTRAIT("4:5 Portrait", 4, 5),
    STORY("9:16 Story", 9, 16),
    LANDSCAPE("16:9 Wide", 16, 9)
}

enum class DeviceFrameStyle(val label: String, val subtitle: String) {
    FLAT_SMARTPHONE("Smartphone", "Bezel tipis & punch-hole modern"),
    DYNAMIC_ISLAND("iPhone Island", "Bingkai titanium & Dynamic Island"),
    FRAMELESS_GLASS("Frameless Glass", "Bingkai kaca Liquid Glass tipis"),
    BROWSER_WINDOW("Browser Window", "Frame jendela desktop minimalis"),
    LAPTOP_STUDIO("Laptop Pro", "Layar laptop modern & bodi aluminium"),
    TABLET("Tablet", "Bingkai tablet proporsional"),
    PERSPECTIVE_3D("3D Card", "Perspektif 3D isometrik dengan sisi metalik"),
    POLAROID_CARD("Polaroid", "Bingkai foto cetak instan klasik & bayangan studio"),
    GLASS_BENTO("Glass Bento", "Kartu kaca mengapung berlapis gaya keynote")
}

/** Metallic device hardware finish for Smartphone, Island, Tablet, Laptop & 3D Card frames. */
enum class DeviceFinish(
    val label: String,
    val bodyStart: Int,
    val bodyEnd: Int,
    val rimColor: Int,
    val buttonColor: Int
) {
    OBSIDIAN(
        "Obsidian",
        0xFF181D26.toInt(),
        0xFF0C0F16.toInt(),
        0x5FE2E8F0,
        0xFF2A303C.toInt()
    ),
    TITANIUM(
        "Titanium",
        0xFF707680.toInt(),
        0xFF484D56.toInt(),
        0x91F1F5F9.toInt(),
        0xFF8A909A.toInt()
    ),
    SILVER(
        "Silver",
        0xFFE2E8F0.toInt(),
        0xFFB0BAC8.toInt(),
        0xBEFFFFFF.toInt(),
        0xFFCBD5E1.toInt()
    ),
    GOLD(
        "Gold",
        0xFFD4B680.toInt(),
        0xFF9A7A4A.toInt(),
        0xAAFEF3C7.toInt(),
        0xFFC4A66E.toInt()
    )
}

/** Architectural texture overlay rendered on top of any Mockup canvas background. */
enum class CanvasPattern(val label: String) {
    NONE("Polos"),
    DOT_GRID("Dot Grid"),
    ARCHITECT_GRID("Grid Studio"),
    DIAGONAL_STRIPE("Diagonal"),
    SPOTLIGHT("Spotlight")
}

enum class MockupBadgePosition(val label: String) {
    TOP_RIGHT("Kanan Atas"),
    TOP_LEFT("Kiri Atas"),
    BOTTOM_RIGHT("Kanan Bawah")
}

/** One-tap curated pro studio recipes for instant designer mockups. */
enum class MockupTemplate(val label: String, val subtitle: String) {
    APP_LAUNCH("App Launch", "iPhone Island · Aurora · Dot Grid"),
    KEYNOTE_3D("3D Keynote", "3D Card · Titanium · Spotlight"),
    PLAY_PROMO("Store Promo", "Glass Bento · Smart Palette · Badge"),
    POLAROID_STORY("Polaroid", "Polaroid Print · Rose Silk · Tilt"),
    MINIMAL_STUDIO("Minimalist", "Browser · Silver Studio · Grid")
}

internal data class Blob(val x: Float, val y: Float, val r: Float, val color: Int)

enum class MeshPreset(val label: String, internal val base: Int, internal val light: Boolean, internal val blobs: List<Blob>) {
    AURORA(
        "Monochrome Mist", 0xFF0B0E13.toInt(), false,
        listOf(
            Blob(0.14f, 0.12f, 0.85f, 0x4DB8C7D9),
            Blob(0.88f, 0.86f, 0.90f, 0x3D8AB59D),
            Blob(0.85f, 0.14f, 0.55f, 0x3364748B)
        )
    ),
    OCEAN(
        "Silver Studio", 0xFFF4F6F9.toInt(), true,
        listOf(
            Blob(0.15f, 0.15f, 0.90f, 0xCCFFFFFF.toInt()),
            Blob(0.90f, 0.90f, 0.90f, 0x80CBD5E1.toInt()),
            Blob(0.80f, 0.20f, 0.50f, 0x4D94A3B8)
        )
    ),
    SUNSET(
        "Rose Silk", 0xFFFFF1F5.toInt(), true,
        listOf(
            Blob(0.12f, 0.88f, 0.90f, 0x99FFD1DC.toInt()),
            Blob(0.90f, 0.12f, 0.85f, 0x80FBCFE8.toInt())
        )
    ),
    GRAPHITE(
        "Graphite", 0xFF111827.toInt(), false,
        listOf(
            Blob(0.20f, 0.10f, 0.90f, 0x99475569.toInt()),
            Blob(0.90f, 0.90f, 0.80f, 0xCC1E293B.toInt())
        )
    ),
    COSMOS_AURORA(
        "Aurora", 0xFF070B14.toInt(), false,
        listOf(
            Blob(0.16f, 0.16f, 0.80f, 0x9906B6D4.toInt()),
            Blob(0.86f, 0.22f, 0.85f, 0x992563EB.toInt()),
            Blob(0.50f, 0.82f, 0.85f, 0x807C3AED.toInt())
        )
    ),
    SUNSET_CORAL(
        "Sunset", 0xFF160B18.toInt(), false,
        listOf(
            Blob(0.18f, 0.20f, 0.85f, 0x99F59E0B.toInt()),
            Blob(0.84f, 0.78f, 0.90f, 0x99EC4899.toInt()),
            Blob(0.76f, 0.14f, 0.70f, 0x776366F1)
        )
    ),
    OCEAN_BREEZE(
        "Ocean", 0xFF04111E.toInt(), false,
        listOf(
            Blob(0.16f, 0.18f, 0.85f, 0x9914B8A6.toInt()),
            Blob(0.86f, 0.84f, 0.90f, 0x990284C7.toInt())
        )
    ),
    EMERALD_GLASS(
        "Emerald", 0xFF051410.toInt(), false,
        listOf(
            Blob(0.20f, 0.15f, 0.85f, 0x9910B981.toInt()),
            Blob(0.84f, 0.86f, 0.85f, 0x802DD4BF.toInt())
        )
    )
}

data class SolidBackdropPreset(val label: String, val color: Int)

val STUDIO_SOLID_PRESETS = listOf(
    SolidBackdropPreset("Obsidian Dark", 0xFF0B0E13.toInt()),
    SolidBackdropPreset("Pure White", 0xFFFFFFFF.toInt()),
    SolidBackdropPreset("Soft Pastel Pink", 0xFFFFD1DC.toInt()),
    SolidBackdropPreset("Slate Gray", 0xFF475569.toInt()),
    SolidBackdropPreset("Warm Cream", 0xFFF5F0E6.toInt()),
    SolidBackdropPreset("Muted Sage", 0xFFDCE8E1.toInt()),
    SolidBackdropPreset("Cool Mist", 0xFFE2E8F0.toInt()),
    SolidBackdropPreset("Midnight Navy", 0xFF141B29.toInt())
)

val SOLID_SWATCHES = STUDIO_SOLID_PRESETS.map { it.color }

sealed interface MockBackground {
    data class Solid(val color: Int) : MockBackground
    data object BlurredImage : MockBackground
    data object SmartPalette : MockBackground
    data class Mesh(val preset: MeshPreset) : MockBackground
}

data class MockupParams(
    val ratio: CanvasRatio = CanvasRatio.SQUARE,
    val frameStyle: DeviceFrameStyle = DeviceFrameStyle.FLAT_SMARTPHONE,
    val finish: DeviceFinish = DeviceFinish.OBSIDIAN,
    val background: MockBackground = MockBackground.Mesh(MeshPreset.COSMOS_AURORA),
    val pattern: CanvasPattern = CanvasPattern.NONE,
    /** 0..100, in px of a 1080-wide canvas. */
    val cornerRadius: Float = 44f,
    /** 0..1 */
    val shadow: Float = 0.6f,
    /** Fraction of shortest canvas dimension, 0.04..0.30 */
    val padding: Float = 0.12f,
    val glassReflection: Boolean = true,
    val watermark: String = "",
    /** Optional floating promo tag sticker (e.g. "NEW", "PRO", "50% OFF"). */
    val promoBadge: String = "",
    val badgePosition: MockupBadgePosition = MockupBadgePosition.TOP_RIGHT,
    /** Interactive zoom scale (`0.65f..1.45f`), pan (`-0.28f..0.28f`), and tilt (`-15°..+15°`). */
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val tiltDegrees: Float = 0f,
    /** Optional promotional headline & subtitle rendered crisply above the device frame. */
    val headline: String = "",
    val subtitle: String = ""
) {
    fun applyTemplate(template: MockupTemplate): MockupParams = when (template) {
        MockupTemplate.APP_LAUNCH -> copy(
            frameStyle = DeviceFrameStyle.DYNAMIC_ISLAND,
            finish = DeviceFinish.OBSIDIAN,
            background = MockBackground.Mesh(MeshPreset.COSMOS_AURORA),
            pattern = CanvasPattern.DOT_GRID,
            glassReflection = true,
            shadow = 0.72f,
            tiltDegrees = 0f,
            scale = 1.0f,
            offsetX = 0f,
            offsetY = 0f,
            promoBadge = if (promoBadge.isBlank()) "NEW" else promoBadge
        )
        MockupTemplate.KEYNOTE_3D -> copy(
            frameStyle = DeviceFrameStyle.PERSPECTIVE_3D,
            finish = DeviceFinish.TITANIUM,
            background = MockBackground.Mesh(MeshPreset.GRAPHITE),
            pattern = CanvasPattern.SPOTLIGHT,
            glassReflection = true,
            shadow = 0.80f,
            tiltDegrees = -4f,
            scale = 1.02f,
            offsetX = 0f,
            offsetY = 0f,
            promoBadge = if (promoBadge.isBlank()) "PRO" else promoBadge
        )
        MockupTemplate.PLAY_PROMO -> copy(
            frameStyle = DeviceFrameStyle.GLASS_BENTO,
            finish = DeviceFinish.SILVER,
            background = MockBackground.SmartPalette,
            pattern = CanvasPattern.DOT_GRID,
            glassReflection = true,
            shadow = 0.68f,
            tiltDegrees = 0f,
            scale = 1.0f,
            offsetX = 0f,
            offsetY = 0f,
            promoBadge = if (promoBadge.isBlank()) "FEATURED" else promoBadge
        )
        MockupTemplate.POLAROID_STORY -> copy(
            frameStyle = DeviceFrameStyle.POLAROID_CARD,
            finish = DeviceFinish.SILVER,
            background = MockBackground.Mesh(MeshPreset.SUNSET),
            pattern = CanvasPattern.NONE,
            glassReflection = false,
            shadow = 0.65f,
            tiltDegrees = -5f,
            scale = 0.96f,
            offsetX = 0f,
            offsetY = 0f
        )
        MockupTemplate.MINIMAL_STUDIO -> copy(
            frameStyle = DeviceFrameStyle.BROWSER_WINDOW,
            finish = DeviceFinish.SILVER,
            background = MockBackground.Mesh(MeshPreset.OCEAN),
            pattern = CanvasPattern.ARCHITECT_GRID,
            glassReflection = true,
            shadow = 0.55f,
            tiltDegrees = 0f,
            scale = 1.0f,
            offsetX = 0f,
            offsetY = 0f,
            promoBadge = ""
        )
    }
}

object MockupRenderer {

    fun outputSize(ratio: CanvasRatio, width: Int): Pair<Int, Int> =
        width to (width.toLong() * ratio.h / ratio.w).toInt()

    fun render(product: Bitmap, p: MockupParams, outWidth: Int): Bitmap {
        val (w, h) = outputSize(p.ratio, outWidth)
        val s = outWidth / 1080f
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val bgIsLight = drawBackground(c, product, p.background, w, h)
        if (p.pattern != CanvasPattern.NONE) {
            drawCanvasPattern(c, p.pattern, w, h, bgIsLight, s)
        }

        val pad = p.padding * min(w, h)
        val hasTitle = p.headline.isNotBlank() || p.subtitle.isNotBlank()
        val headerReserve = if (hasTitle) {
            var r = h * 0.095f
            if (p.headline.isNotBlank() && p.subtitle.isNotBlank()) r += h * 0.045f
            r
        } else 0f

        if (hasTitle) {
            drawPromoHeader(c, p.headline, p.subtitle, w, h, pad, bgIsLight, s)
        }

        val avail = RectF(pad, pad + headerReserve, w - pad, h - pad)
        if (avail.width() < 24f || avail.height() < 24f) return out

        val cornerR = p.cornerRadius * s

        c.save()
        val fcx = avail.centerX() + p.offsetX.coerceIn(-0.32f, 0.32f) * w
        val fcy = avail.centerY() + p.offsetY.coerceIn(-0.32f, 0.32f) * h
        c.translate(fcx, fcy)
        if (p.tiltDegrees != 0f) c.rotate(p.tiltDegrees.coerceIn(-18f, 18f))
        val sc = p.scale.coerceIn(0.60f, 1.50f)
        if (sc != 1f) c.scale(sc, sc)
        c.translate(-avail.centerX(), -avail.centerY())

        when (p.frameStyle) {
            DeviceFrameStyle.FRAMELESS_GLASS ->
                drawFramelessGlass(c, product, avail, cornerR, p, bgIsLight, s)
            DeviceFrameStyle.FLAT_SMARTPHONE ->
                drawFlatSmartphone(c, product, avail, cornerR, p, s, dynamicIsland = false)
            DeviceFrameStyle.DYNAMIC_ISLAND ->
                drawFlatSmartphone(c, product, avail, cornerR, p, s, dynamicIsland = true)
            DeviceFrameStyle.BROWSER_WINDOW ->
                drawBrowserWindow(c, product, avail, cornerR, p, bgIsLight, s)
            DeviceFrameStyle.LAPTOP_STUDIO ->
                drawLaptopFrame(c, product, avail, cornerR, p, s)
            DeviceFrameStyle.TABLET ->
                drawTabletFrame(c, product, avail, cornerR, p, s)
            DeviceFrameStyle.PERSPECTIVE_3D ->
                drawPerspective3DCard(c, product, avail, cornerR, p, s)
            DeviceFrameStyle.POLAROID_CARD ->
                drawPolaroidCard(c, product, avail, p, s)
            DeviceFrameStyle.GLASS_BENTO ->
                drawGlassBentoCard(c, product, avail, cornerR, p, bgIsLight, s)
        }
        c.restore()

        if (p.promoBadge.isNotBlank()) {
            drawPromoBadge(c, p.promoBadge.trim(), p.badgePosition, w, h, pad, bgIsLight, s)
        }

        if (p.watermark.isNotBlank()) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = min(w, h) * 0.030f
                color = if (bgIsLight) Color.argb(190, 15, 23, 42) else Color.argb(215, 245, 247, 250)
                letterSpacing = 0.08f
                setShadowLayer(4f * s, 0f, 1f * s, if (bgIsLight) Color.argb(40, 255, 255, 255) else Color.argb(140, 0, 0, 0))
            }
            val y = h - max(pad * 0.38f, h * 0.036f)
            c.drawText(p.watermark.trim(), w / 2f, y, tp)
        }
        return out
    }

    private fun drawFramelessGlass(
        c: Canvas,
        product: Bitmap,
        avail: RectF,
        cornerR: Float,
        p: MockupParams,
        bgIsLight: Boolean,
        s: Float
    ) {
        val frameInset = max(14f * s, min(avail.width(), avail.height()) * 0.026f)
        val innerArea = RectF(avail).apply { inset(frameInset, frameInset) }
        val dest = fitCenteredRect(product.width, product.height, innerArea)
        val outer = RectF(dest).apply { inset(-frameInset, -frameInset) }
        val outerR = cornerR + frameInset * 0.72f

        drawDropShadow(c, outer, outerR, p.shadow, s)

        val glassFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (bgIsLight) Color.argb(165, 255, 255, 255) else Color.argb(36, 255, 255, 255)
        }
        c.drawRoundRect(outer, outerR, outerR, glassFill)

        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, 2f * s)
            color = if (bgIsLight) Color.argb(180, 203, 213, 225) else Color.argb(95, 255, 255, 255)
        }
        c.drawRoundRect(outer, outerR, outerR, border)

        c.drawRoundedBitmap(product, null, dest, cornerR)
        if (p.glassReflection) drawGlassReflection(c, dest, cornerR)
    }

    private fun drawFlatSmartphone(
        c: Canvas,
        product: Bitmap,
        avail: RectF,
        cornerR: Float,
        p: MockupParams,
        s: Float,
        dynamicIsland: Boolean = false
    ) {
        val rawAspect = product.width.toFloat() / product.height.coerceAtLeast(1)
        val screenAspect = rawAspect.coerceIn(0.45f, 0.72f)
        val phoneScreenMax = RectF(avail).apply { inset(avail.width() * 0.04f, avail.height() * 0.04f) }
        val screenBox = fitAspectRect(screenAspect, phoneScreenMax)
        val bezel = max(10f * s, screenBox.width() * 0.036f)
        val outer = RectF(screenBox).apply { inset(-bezel, -bezel) }
        val outerR = max(cornerR, bezel * 2.2f)
        val innerR = max(6f * s, outerR - bezel * 0.85f)

        drawDropShadow(c, outer, outerR, p.shadow, s)

        // Subtle side buttons tinted to chosen DeviceFinish
        val finish = p.finish
        val btnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = finish.buttonColor }
        val btnW = max(3f * s, bezel * 0.24f)
        c.drawRoundRect(
            RectF(outer.right - 1f, outer.top + outer.height() * 0.26f, outer.right + btnW, outer.top + outer.height() * 0.38f),
            btnW, btnW, btnPaint
        )
        c.drawRoundRect(
            RectF(outer.left - btnW, outer.top + outer.height() * 0.22f, outer.left + 1f, outer.top + outer.height() * 0.31f),
            btnW, btnW, btnPaint
        )
        c.drawRoundRect(
            RectF(outer.left - btnW, outer.top + outer.height() * 0.33f, outer.left + 1f, outer.top + outer.height() * 0.42f),
            btnW, btnW, btnPaint
        )

        // Metallic chassis & fine specular rim matching chosen finish
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                outer.left, outer.top, outer.right, outer.bottom,
                finish.bodyStart, finish.bodyEnd, Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(outer, outerR, outerR, bodyPaint)
        c.drawRoundRect(
            outer, outerR, outerR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, 2.2f * s)
                color = finish.rimColor
            }
        )

        // Screen background for non-portrait product images
        c.drawRoundRect(screenBox, innerR, innerR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(11, 14, 19) })
        val contentDest = if (rawAspect in 0.42f..0.78f) screenBox else fitCenteredRect(product.width, product.height, screenBox)
        if (rawAspect in 0.42f..0.78f) {
            c.drawRoundedBitmap(product, centerCropRect(product.width, product.height, screenBox), screenBox, innerR)
        } else {
            c.save()
            val clipPath = Path().apply { addRoundRect(screenBox, innerR, innerR, Path.Direction.CW) }
            c.clipPath(clipPath)
            c.drawRoundedBitmap(product, null, contentDest, min(innerR * 0.5f, 18f * s))
            c.restore()
        }

        if (p.glassReflection) drawGlassReflection(c, screenBox, innerR)

        // Punch-hole camera or Dynamic Island pill + minimal home bar inside screen
        if (dynamicIsland) {
            val pillW = screenBox.width() * 0.29f
            val pillH = max(12f * s, screenBox.width() * 0.068f)
            val pillTop = screenBox.top + pillH * 0.52f
            val pillRect = RectF(screenBox.centerX() - pillW / 2f, pillTop, screenBox.centerX() + pillW / 2f, pillTop + pillH)
            c.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(6, 8, 12) })
            val lensR = pillH * 0.24f
            c.drawCircle(pillRect.right - pillH * 0.55f, pillRect.centerY(), lensR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(30, 44, 68) })
        } else {
            val camR = max(5f * s, screenBox.width() * 0.022f)
            val camY = screenBox.top + camR * 1.9f
            c.drawCircle(screenBox.centerX(), camY, camR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(8, 10, 14) })
            c.drawCircle(
                screenBox.centerX(), camY, camR * 0.52f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(32, 44, 62) }
            )
            c.drawCircle(
                screenBox.centerX() - camR * 0.25f, camY - camR * 0.25f, camR * 0.18f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(115, 255, 255, 255) }
            )
        }

        val homeW = screenBox.width() * 0.28f
        val homeH = max(3f * s, screenBox.height() * 0.006f)
        val homeY = screenBox.bottom - bezel * 0.85f
        c.drawRoundRect(
            RectF(screenBox.centerX() - homeW / 2f, homeY - homeH, screenBox.centerX() + homeW / 2f, homeY),
            homeH, homeH,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(85, 255, 255, 255) }
        )
    }

    private fun drawBrowserWindow(
        c: Canvas,
        product: Bitmap,
        avail: RectF,
        cornerR: Float,
        p: MockupParams,
        bgIsLight: Boolean,
        s: Float
    ) {
        // Reserve top bar proportion relative to available area
        val prelim = fitCenteredRect(product.width, product.height, avail)
        val barRatio = 0.072f
        val estW = prelim.width()
        val barH = max(34f * s, min(72f * s, estW * barRatio))
        val contentAvail = RectF(avail.left, avail.top + barH, avail.right, avail.bottom)
        val contentDest = fitCenteredRect(product.width, product.height, contentAvail)

        val bezel = max(1.5f, 2f * s)
        val outer = RectF(
            contentDest.left,
            contentDest.top - barH,
            contentDest.right,
            contentDest.bottom
        )
        val winR = min(cornerR, barH * 0.52f).coerceAtLeast(14f * s)

        drawDropShadow(c, outer, winR, p.shadow, s)

        // Window chrome fill (Monochrome Dark header on light/dark or matching translucent glass header)
        val chromeColor = if (bgIsLight) Color.rgb(248, 250, 252) else Color.rgb(22, 27, 36)
        val barRect = RectF(outer.left, outer.top, outer.right, contentDest.top)
        val topRadii = floatArrayOf(winR, winR, winR, winR, 0f, 0f, 0f, 0f)
        val chromePath = Path().apply { addRoundRect(barRect, topRadii, Path.Direction.CW) }
        c.drawPath(chromePath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = chromeColor })

        // Monochrome minimal window dots + glass address capsule
        val dotR = barH * 0.14f
        val dotY = barRect.centerY()
        val startX = barRect.left + barH * 0.55f
        val dotColor = if (bgIsLight) Color.argb(85, 15, 23, 42) else Color.argb(110, 255, 255, 255)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor }
        repeat(3) { i -> c.drawCircle(startX + i * dotR * 3.1f, dotY, dotR, dotPaint) }

        val pillW = min(barRect.width() * 0.38f, 220f * s)
        val pillH = barH * 0.44f
        c.drawRoundRect(
            RectF(barRect.centerX() - pillW / 2f, dotY - pillH / 2f, barRect.centerX() + pillW / 2f, dotY + pillH / 2f),
            pillH / 2f, pillH / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (bgIsLight) Color.argb(18, 15, 23, 42) else Color.argb(24, 255, 255, 255)
            }
        )

        // Hairline divider
        c.drawLine(
            outer.left, contentDest.top, outer.right, contentDest.top,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = max(1f, 1.5f * s)
                color = if (bgIsLight) Color.argb(28, 15, 23, 42) else Color.argb(38, 255, 255, 255)
            }
        )

        // Screenshot/content inside lower rounded window bounds
        val bottomRadii = floatArrayOf(0f, 0f, 0f, 0f, winR, winR, winR, winR)
        c.drawRadiiBitmap(product, contentDest, bottomRadii)

        if (p.glassReflection) drawGlassReflection(c, contentDest, winR * 0.5f)

        // Outer glass hairline frame
        c.drawRoundRect(
            outer, winR, winR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = bezel
                color = if (bgIsLight) Color.argb(55, 15, 23, 42) else Color.argb(72, 255, 255, 255)
            }
        )
    }

    private fun drawPromoHeader(
        c: Canvas,
        headline: String,
        subtitle: String,
        w: Int,
        h: Int,
        pad: Float,
        bgIsLight: Boolean,
        s: Float
    ) {
        val baseY = max(pad * 0.72f, h * 0.068f)
        if (headline.isNotBlank()) {
            val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = min(w, h) * 0.048f
                color = if (bgIsLight) Color.rgb(11, 19, 36) else Color.WHITE
                setShadowLayer(8f * s, 0f, 2f * s, if (bgIsLight) Color.argb(30, 255, 255, 255) else Color.argb(110, 0, 0, 0))
            }
            c.drawText(headline.trim(), w / 2f, baseY + hp.textSize * 0.7f, hp)
        }
        if (subtitle.isNotBlank()) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textSize = min(w, h) * 0.026f
                color = if (bgIsLight) Color.argb(190, 40, 53, 72) else Color.argb(210, 226, 232, 240)
            }
            val subY = if (headline.isNotBlank()) baseY + min(w, h) * 0.072f else baseY + sp.textSize
            c.drawText(subtitle.trim(), w / 2f, subY, sp)
        }
    }

    private fun drawLaptopFrame(
        c: Canvas,
        product: Bitmap,
        avail: RectF,
        cornerR: Float,
        p: MockupParams,
        s: Float
    ) {
        val baseH = max(18f * s, avail.height() * 0.048f)
        val screenAvail = RectF(avail.left + avail.width() * 0.07f, avail.top, avail.right - avail.width() * 0.07f, avail.bottom - baseH)
        val screenAspect = (product.width.toFloat() / product.height.coerceAtLeast(1)).coerceIn(1.30f, 1.85f)
        val screenBox = fitAspectRect(screenAspect, screenAvail)
        val bezel = max(12f * s, screenBox.width() * 0.024f)
        val lidOuter = RectF(screenBox.left - bezel, screenBox.top - bezel, screenBox.right + bezel, screenBox.bottom + bezel * 0.9f)
        val lidR = min(cornerR, bezel * 1.9f).coerceAtLeast(14f * s)

        val baseOverhang = lidOuter.width() * 0.08f
        val deckRect = RectF(lidOuter.left - baseOverhang, lidOuter.bottom - 2f * s, lidOuter.right + baseOverhang, lidOuter.bottom + baseH)
        drawDropShadow(c, deckRect, baseH * 0.5f, p.shadow, s)
        drawDropShadow(c, lidOuter, lidR, p.shadow * 0.7f, s)

        // Screen lid chassis
        val lidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(lidOuter.left, lidOuter.top, lidOuter.right, lidOuter.bottom, Color.rgb(30, 36, 48), Color.rgb(14, 18, 26), Shader.TileMode.CLAMP)
        }
        val lidRadii = floatArrayOf(lidR, lidR, lidR, lidR, 4f * s, 4f * s, 4f * s, 4f * s)
        c.drawPath(Path().apply { addRoundRect(lidOuter, lidRadii, Path.Direction.CW) }, lidPaint)
        c.drawPath(
            Path().apply { addRoundRect(lidOuter, lidRadii, Path.Direction.CW) },
            Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = max(1.5f, 2f * s); color = Color.argb(95, 226, 232, 240) }
        )

        // Screen content
        c.drawRoundedBitmap(product, centerCropRect(product.width, product.height, screenBox), screenBox, max(4f * s, lidR * 0.35f))
        if (p.glassReflection) drawGlassReflection(c, screenBox, max(4f * s, lidR * 0.35f))

        // Tiny webcam dot
        c.drawCircle(lidOuter.centerX(), lidOuter.top + bezel * 0.5f, max(2.5f * s, bezel * 0.16f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(68, 80, 102) })

        // Sleek brushed aluminum lower deck + thumb notch
        val deckPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(deckRect.left, deckRect.top, deckRect.right, deckRect.top, intArrayOf(Color.rgb(148, 163, 184), Color.rgb(226, 232, 240), Color.rgb(148, 163, 184)), null, Shader.TileMode.CLAMP)
        }
        val deckRadii = floatArrayOf(3f * s, 3f * s, 3f * s, 3f * s, baseH * 0.55f, baseH * 0.55f, baseH * 0.55f, baseH * 0.55f)
        c.drawPath(Path().apply { addRoundRect(deckRect, deckRadii, Path.Direction.CW) }, deckPaint)
        val notchW = deckRect.width() * 0.14f
        c.drawRoundRect(
            RectF(deckRect.centerX() - notchW / 2f, deckRect.top, deckRect.centerX() + notchW / 2f, deckRect.top + baseH * 0.36f),
            baseH * 0.18f, baseH * 0.18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(90, 15, 23, 42) }
        )
    }

    private fun drawTabletFrame(
        c: Canvas,
        product: Bitmap,
        avail: RectF,
        cornerR: Float,
        p: MockupParams,
        s: Float
    ) {
        val rawAspect = product.width.toFloat() / product.height.coerceAtLeast(1)
        val screenAspect = rawAspect.coerceIn(0.65f, 1.55f)
        val screenMax = RectF(avail).apply { inset(avail.width() * 0.035f, avail.height() * 0.035f) }
        val screenBox = fitAspectRect(screenAspect, screenMax)
        val bezel = max(14f * s, min(screenBox.width(), screenBox.height()) * 0.045f)
        val outer = RectF(screenBox).apply { inset(-bezel, -bezel) }
        val outerR = max(cornerR, bezel * 1.85f)
        val innerR = max(6f * s, outerR - bezel * 0.8f)

        drawDropShadow(c, outer, outerR, p.shadow, s)

        val finish = p.finish
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                outer.left, outer.top, outer.right, outer.bottom,
                finish.bodyStart, finish.bodyEnd, Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(outer, outerR, outerR, bodyPaint)
        c.drawRoundRect(
            outer, outerR, outerR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, 2f * s)
                color = finish.rimColor
            }
        )

        c.drawRoundRect(screenBox, innerR, innerR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(11, 14, 19) })
        if (rawAspect in 0.62f..1.62f) {
            c.drawRoundedBitmap(product, centerCropRect(product.width, product.height, screenBox), screenBox, innerR)
        } else {
            val contentDest = fitCenteredRect(product.width, product.height, screenBox)
            c.save()
            c.clipPath(Path().apply { addRoundRect(screenBox, innerR, innerR, Path.Direction.CW) })
            c.drawRoundedBitmap(product, null, contentDest, min(innerR * 0.5f, 18f * s))
            c.restore()
        }

        if (p.glassReflection) drawGlassReflection(c, screenBox, innerR)

        // Centered subtle front camera on top bezel
        val camY = outer.top + bezel / 2f
        val camR = bezel * 0.17f
        c.drawCircle(outer.centerX(), camY, camR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(45, 58, 78) })
    }

    /** True 3D isometric perspective card rendered with android.graphics.Camera & metallic extruded slab. */
    private fun drawPerspective3DCard(
        c: Canvas,
        product: Bitmap,
        avail: RectF,
        cornerR: Float,
        p: MockupParams,
        s: Float
    ) {
        val innerArea = RectF(avail).apply { inset(avail.width() * 0.06f, avail.height() * 0.06f) }
        val dest = fitCenteredRect(product.width, product.height, innerArea)
        val bezel = max(10f * s, min(dest.width(), dest.height()) * 0.024f)
        val outer = RectF(dest).apply { inset(-bezel, -bezel) }
        val outerR = cornerR + bezel * 0.55f

        val camMatrix = Matrix()
        val cam = Camera()
        cam.save()
        cam.setLocation(0f, 0f, -18f)
        cam.rotateY(13f + p.tiltDegrees * 0.45f)
        cam.rotateX(6f)
        cam.getMatrix(camMatrix)
        cam.restore()
        camMatrix.preTranslate(-outer.centerX(), -outer.centerY())
        camMatrix.postTranslate(outer.centerX(), outer.centerY())

        // Angled directional shadow cast on studio floor
        c.save()
        c.concat(camMatrix)
        drawDropShadow(c, RectF(outer).apply { offset(14f * s, 18f * s) }, outerR, p.shadow, s)

        // Multi-slice extruded 3D metallic edge thickness
        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = p.finish.bodyEnd }
        val depthSteps = 6
        val dxStep = -2.2f * s
        val dyStep = 1.6f * s
        for (i in depthSteps downTo 1) {
            c.drawRoundRect(
                RectF(outer).apply { offset(dxStep * i, dyStep * i) },
                outerR, outerR, edgePaint
            )
        }

        // Front metallic frame chassis
        val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(outer.left, outer.top, outer.right, outer.bottom, p.finish.bodyStart, p.finish.bodyEnd, Shader.TileMode.CLAMP)
        }
        c.drawRoundRect(outer, outerR, outerR, facePaint)
        c.drawRoundRect(
            outer, outerR, outerR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.6f, 2.2f * s)
                color = p.finish.rimColor
            }
        )

        c.drawRoundedBitmap(product, null, dest, cornerR)
        if (p.glassReflection) drawGlassReflection(c, dest, cornerR)
        c.restore()
    }

    /** Classic matte Polaroid instant-print studio card with crisp paper bevel & bottom photo margin. */
    private fun drawPolaroidCard(
        c: Canvas,
        product: Bitmap,
        avail: RectF,
        p: MockupParams,
        s: Float
    ) {
        val sidePad = max(24f * s, min(avail.width(), avail.height()) * 0.055f)
        val bottomExtra = sidePad * 2.85f
        val photoMax = RectF(
            avail.left + sidePad,
            avail.top + sidePad,
            avail.right - sidePad,
            (avail.bottom - bottomExtra).coerceAtLeast(avail.top + sidePad + 32f)
        )
        val photoRect = fitCenteredRect(product.width, product.height, photoMax)
        val cardOuter = RectF(
            photoRect.left - sidePad,
            photoRect.top - sidePad,
            photoRect.right + sidePad,
            photoRect.bottom + bottomExtra
        )
        val cardR = max(8f * s, min(18f * s, sidePad * 0.45f))

        drawDropShadow(c, cardOuter, cardR, p.shadow, s)

        // Warm textured instant-print ivory paper stock
        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cardOuter.left, cardOuter.top, cardOuter.right, cardOuter.bottom,
                Color.rgb(254, 253, 249), Color.rgb(242, 238, 229), Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(cardOuter, cardR, cardR, paperPaint)
        c.drawRoundRect(
            cardOuter, cardR, cardR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.2f, 1.8f * s)
                color = Color.argb(65, 15, 23, 42)
            }
        )

        // Recessed photo print window
        c.drawRoundedBitmap(product, null, photoRect, 4f * s)
        c.drawRoundRect(
            photoRect, 4f * s, 4f * s,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1f, 1.4f * s)
                color = Color.argb(45, 15, 23, 42)
            }
        )
        if (p.glassReflection) drawGlassReflection(c, photoRect, 4f * s)

        // Handwritten-style bottom instant-print caption line (uses watermark or headline if present)
        val caption = p.watermark.ifBlank { p.headline }.trim()
        if (caption.isNotBlank()) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                textSize = min(cardOuter.width(), bottomExtra) * 0.34f
                color = Color.rgb(42, 46, 56)
            }
            c.drawText(caption, cardOuter.centerX(), photoRect.bottom + bottomExtra * 0.62f, tp)
        }
    }

    /** Multi-layer floating Glass Bento keynote showcase frame with frosted pedestal & subtle badge bar. */
    private fun drawGlassBentoCard(
        c: Canvas,
        product: Bitmap,
        avail: RectF,
        cornerR: Float,
        p: MockupParams,
        bgIsLight: Boolean,
        s: Float
    ) {
        val outerPad = max(24f * s, min(avail.width(), avail.height()) * 0.048f)
        val innerPad = outerPad * 0.52f
        val contentMax = RectF(avail).apply { inset(outerPad + innerPad, outerPad + innerPad) }
        val dest = fitCenteredRect(product.width, product.height, contentMax)

        val midBox = RectF(dest).apply { inset(-innerPad, -innerPad) }
        val outerBox = RectF(midBox).apply { inset(-outerPad * 0.62f, -outerPad * 0.62f) }
        val midR = cornerR + innerPad * 0.65f
        val outerR = midR + outerPad * 0.45f

        drawDropShadow(c, outerBox, outerR, p.shadow, s)

        // Outer translucent glass pedestal
        val outerFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                outerBox.left, outerBox.top, outerBox.right, outerBox.bottom,
                if (bgIsLight) Color.argb(135, 255, 255, 255) else Color.argb(46, 255, 255, 255),
                if (bgIsLight) Color.argb(65, 255, 255, 255) else Color.argb(14, 255, 255, 255),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(outerBox, outerR, outerR, outerFill)
        c.drawRoundRect(
            outerBox, outerR, outerR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, 2f * s)
                color = if (bgIsLight) Color.argb(200, 255, 255, 255) else Color.argb(115, 255, 255, 255)
            }
        )

        // Inner frosted crisp mat
        c.drawRoundRect(
            midBox, midR, midR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (bgIsLight) Color.argb(175, 255, 255, 255) else Color.argb(34, 255, 255, 255)
            }
        )
        c.drawRoundRect(
            midBox, midR, midR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1f, 1.4f * s)
                color = if (bgIsLight) Color.argb(140, 203, 213, 225) else Color.argb(72, 255, 255, 255)
            }
        )

        c.drawRoundedBitmap(product, null, dest, cornerR)
        if (p.glassReflection) drawGlassReflection(c, dest, cornerR)
    }

    private fun drawCanvasPattern(
        c: Canvas,
        pattern: CanvasPattern,
        w: Int,
        h: Int,
        bgIsLight: Boolean,
        s: Float
    ) {
        val ink = if (bgIsLight) Color.argb(28, 15, 23, 42) else Color.argb(34, 255, 255, 255)
        when (pattern) {
            CanvasPattern.NONE -> Unit
            CanvasPattern.DOT_GRID -> {
                val step = max(26f * s, min(w, h) * 0.036f)
                val r = max(1.6f * s, 2.2f * s)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        c.drawCircle(x, y, r, paint)
                        x += step
                    }
                    y += step
                }
            }
            CanvasPattern.ARCHITECT_GRID -> {
                val step = max(48f * s, min(w, h) * 0.068f)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (bgIsLight) Color.argb(20, 15, 23, 42) else Color.argb(22, 255, 255, 255)
                    strokeWidth = max(1f, 1.4f * s)
                }
                var x = step
                while (x < w) {
                    c.drawLine(x, 0f, x, h.toFloat(), paint)
                    x += step
                }
                var y = step
                while (y < h) {
                    c.drawLine(0f, y, w.toFloat(), y, paint)
                    y += step
                }
            }
            CanvasPattern.DIAGONAL_STRIPE -> {
                val step = max(42f * s, min(w, h) * 0.055f)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (bgIsLight) Color.argb(18, 15, 23, 42) else Color.argb(20, 255, 255, 255)
                    strokeWidth = max(1.2f, 1.6f * s)
                }
                var x = -h.toFloat()
                while (x < w + h) {
                    c.drawLine(x, h.toFloat(), x + h.toFloat(), 0f, paint)
                    x += step
                }
            }
            CanvasPattern.SPOTLIGHT -> {
                val rad = max(w, h) * 0.82f
                val spot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w * 0.5f, h * 0.08f, rad,
                        if (bgIsLight) Color.argb(95, 255, 255, 255) else Color.argb(75, 255, 255, 255),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), spot)
            }
        }
    }

    private fun drawPromoBadge(
        c: Canvas,
        text: String,
        position: MockupBadgePosition,
        w: Int,
        h: Int,
        pad: Float,
        bgIsLight: Boolean,
        s: Float
    ) {
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = min(w, h) * 0.030f
            color = Color.WHITE
            letterSpacing = 0.09f
        }
        val textW = tp.measureText(text)
        val padH = 26f * s
        val pillW = textW + padH * 2f
        val pillH = tp.textSize * 2.15f
        val margin = max(pad * 0.45f, 36f * s)

        val rect = when (position) {
            MockupBadgePosition.TOP_RIGHT -> RectF(w - margin - pillW, margin, w - margin, margin + pillH)
            MockupBadgePosition.TOP_LEFT -> RectF(margin, margin, margin + pillW, margin + pillH)
            MockupBadgePosition.BOTTOM_RIGHT -> RectF(w - margin - pillW, h - margin - pillH, w - margin, h - margin)
        }
        val r = pillH * 0.5f

        drawDropShadow(c, rect, r, 0.45f, s)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                if (bgIsLight) Color.rgb(37, 99, 235) else Color.rgb(6, 182, 212),
                if (bgIsLight) Color.rgb(79, 70, 229) else Color.rgb(37, 99, 235),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(rect, r, r, fillPaint)
        c.drawRoundRect(
            rect, r, r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.2f, 1.8f * s)
                color = Color.argb(165, 255, 255, 255)
            }
        )
        val fm = tp.fontMetrics
        val baseline = rect.centerY() - (fm.ascent + fm.descent) * 0.5f
        c.drawText(text, rect.left + padH, baseline, tp)
    }

    private fun drawDropShadow(c: Canvas, rect: RectF, cornerR: Float, shadowStrength: Float, s: Float) {
        if (shadowStrength <= 0.01f) return
        val ambientPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((shadowStrength * 135).toInt().coerceIn(0, 255), 0, 0, 0)
            maskFilter = BlurMaskFilter((20f + 46f * shadowStrength) * s, BlurMaskFilter.Blur.NORMAL)
        }
        val offY = (12f + 26f * shadowStrength) * s
        c.drawRoundRect(RectF(rect).apply { offset(0f, offY) }, cornerR, cornerR, ambientPaint)

        val contactPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((shadowStrength * 75).toInt().coerceIn(0, 255), 0, 0, 0)
            maskFilter = BlurMaskFilter(8f * s, BlurMaskFilter.Blur.NORMAL)
        }
        c.drawRoundRect(RectF(rect).apply { offset(0f, 5f * s) }, cornerR, cornerR, contactPaint)
    }

    private fun drawGlassReflection(c: Canvas, rect: RectF, cornerR: Float) {
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.centerX(), rect.bottom * 0.85f,
                intArrayOf(Color.argb(34, 255, 255, 255), Color.argb(10, 255, 255, 255), Color.TRANSPARENT),
                floatArrayOf(0f, 0.35f, 0.72f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(rect, cornerR, cornerR, sheenPaint)
    }

    private fun fitCenteredRect(srcW: Int, srcH: Int, area: RectF): RectF {
        val fit = min(area.width() / srcW.toFloat(), area.height() / srcH.toFloat())
        val dw = srcW * fit
        val dh = srcH * fit
        return RectF(
            area.centerX() - dw / 2f, area.centerY() - dh / 2f,
            area.centerX() + dw / 2f, area.centerY() + dh / 2f
        )
    }

    private fun fitAspectRect(aspect: Float, area: RectF): RectF {
        val areaAspect = area.width() / area.height()
        val dw: Float
        val dh: Float
        if (aspect >= areaAspect) {
            dw = area.width()
            dh = dw / aspect
        } else {
            dh = area.height()
            dw = dh * aspect
        }
        return RectF(
            area.centerX() - dw / 2f, area.centerY() - dh / 2f,
            area.centerX() + dw / 2f, area.centerY() + dh / 2f
        )
    }

    /** @return true when the resulting background is light (used to pick contrasting overlays). */
    private fun drawBackground(c: Canvas, product: Bitmap, bg: MockBackground, w: Int, h: Int): Boolean {
        when (bg) {
            is MockBackground.Solid -> {
                c.drawColor(bg.color)
                val lum = (0.299 * Color.red(bg.color) + 0.587 * Color.green(bg.color) + 0.114 * Color.blue(bg.color)) / 255.0
                return lum > 0.6
            }
            is MockBackground.BlurredImage -> {
                return drawBlurredBackdrop(c, product, w, h)
            }
            is MockBackground.SmartPalette -> {
                return drawSmartPaletteBackdrop(c, product, w, h)
            }
            is MockBackground.Mesh -> {
                c.drawColor(bg.preset.base)
                val big = max(w, h).toFloat()
                bg.preset.blobs.forEach { b ->
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            b.x * w, b.y * h, b.r * big, b.color, b.color and 0x00FFFFFF,
                            Shader.TileMode.CLAMP
                        )
                    }
                    c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
                }
                return bg.preset.light
            }
        }
    }

    /** Automatically extracts dominant colors from the photo to synthesize a harmonious studio mesh backdrop. */
    private fun drawSmartPaletteBackdrop(c: Canvas, src: Bitmap, w: Int, h: Int): Boolean {
        val sw = src.width.coerceAtLeast(1)
        val sh = src.height.coerceAtLeast(1)
        fun sampleRegion(cxFrac: Float, cyFrac: Float): Int {
            val sx = (sw * cxFrac).toInt().coerceIn(0, sw - 1)
            val sy = (sh * cyFrac).toInt().coerceIn(0, sh - 1)
            return src.getPixel(sx, sy)
        }
        val c1 = sampleRegion(0.22f, 0.22f)
        val c2 = sampleRegion(0.78f, 0.30f)
        val c3 = sampleRegion(0.50f, 0.78f)
        val avgR = (Color.red(c1) + Color.red(c2) + Color.red(c3)) / 3
        val avgG = (Color.green(c1) + Color.green(c2) + Color.green(c3)) / 3
        val avgB = (Color.blue(c1) + Color.blue(c2) + Color.blue(c3)) / 3
        val lum = (0.299 * avgR + 0.587 * avgG + 0.114 * avgB) / 255.0

        val base = if (lum > 0.58) {
            Color.rgb((avgR * 0.25f + 245 * 0.75f).toInt(), (avgG * 0.25f + 247 * 0.75f).toInt(), (avgB * 0.25f + 252 * 0.75f).toInt())
        } else {
            Color.rgb((avgR * 0.28f + 10 * 0.72f).toInt(), (avgG * 0.28f + 14 * 0.72f).toInt(), (avgB * 0.28f + 24 * 0.72f).toInt())
        }
        c.drawColor(base)
        val big = max(w, h).toFloat()
        listOf(
            Blob(0.18f, 0.18f, 0.85f, Color.argb(145, Color.red(c1), Color.green(c1), Color.blue(c1))),
            Blob(0.84f, 0.24f, 0.88f, Color.argb(140, Color.red(c2), Color.green(c2), Color.blue(c2))),
            Blob(0.50f, 0.84f, 0.90f, Color.argb(130, Color.red(c3), Color.green(c3), Color.blue(c3)))
        ).forEach { b ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    b.x * w, b.y * h, b.r * big,
                    b.color, b.color and 0x00FFFFFF,
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        }
        return lum > 0.58
    }

    /** Generates a smooth gaussian-like blurred canvas derived directly from the source photo's colors. */
    private fun drawBlurredBackdrop(c: Canvas, src: Bitmap, w: Int, h: Int): Boolean {
        val targetAspect = w.toFloat() / h
        val sampleLong = 72
        val sampleW = if (targetAspect >= 1f) sampleLong else (sampleLong * targetAspect).roundToInt().coerceAtLeast(24)
        val sampleH = if (targetAspect >= 1f) (sampleLong / targetAspect).roundToInt().coerceAtLeast(24) else sampleLong

        val cropped = Bitmap.createBitmap(sampleW, sampleH, Bitmap.Config.ARGB_8888)
        val sc = Canvas(cropped)
        val coverRect = centerCropRect(src.width, src.height, RectF(0f, 0f, sampleW.toFloat(), sampleH.toFloat()))
        sc.drawBitmap(src, coverRect, Rect(0, 0, sampleW, sampleH), Paint(Paint.FILTER_BITMAP_FLAG))

        val pixels = IntArray(sampleW * sampleH)
        cropped.getPixels(pixels, 0, sampleW, 0, 0, sampleW, sampleH)
        repeat(3) {
            boxBlurHorizontal(pixels, sampleW, sampleH, radius = 5)
            boxBlurVertical(pixels, sampleW, sampleH, radius = 5)
        }
        cropped.setPixels(pixels, 0, sampleW, 0, 0, sampleW, sampleH)

        // Average dominant luminance after blur
        var lumSum = 0.0
        for (px in pixels) {
            lumSum += (0.299 * Color.red(px) + 0.587 * Color.green(px) + 0.114 * Color.blue(px)) / 255.0
        }
        val avgLum = lumSum / pixels.size.coerceAtLeast(1)

        c.drawBitmap(cropped, null, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG))
        cropped.recycle()

        // Gentle studio veil for depth and figure-ground separation
        val veilAlpha = if (avgLum > 0.62) 56 else 72
        val veilColor = if (avgLum > 0.62) Color.argb(veilAlpha, 255, 255, 255) else Color.argb(veilAlpha, 11, 14, 19)
        c.drawColor(veilColor)
        return avgLum > 0.62
    }

    private fun boxBlurHorizontal(pixels: IntArray, w: Int, h: Int, radius: Int) {
        val row = IntArray(w)
        val window = radius * 2 + 1
        for (y in 0 until h) {
            val offset = y * w
            var rSum = 0; var gSum = 0; var bSum = 0
            for (k in -radius..radius) {
                val px = pixels[offset + k.coerceIn(0, w - 1)]
                rSum += Color.red(px); gSum += Color.green(px); bSum += Color.blue(px)
            }
            for (x in 0 until w) {
                row[x] = Color.rgb(rSum / window, gSum / window, bSum / window)
                val outX = (x - radius).coerceIn(0, w - 1)
                val inX = (x + radius + 1).coerceIn(0, w - 1)
                val outPx = pixels[offset + outX]
                val inPx = pixels[offset + inX]
                rSum += Color.red(inPx) - Color.red(outPx)
                gSum += Color.green(inPx) - Color.green(outPx)
                bSum += Color.blue(inPx) - Color.blue(outPx)
            }
            System.arraycopy(row, 0, pixels, offset, w)
        }
    }

    private fun boxBlurVertical(pixels: IntArray, w: Int, h: Int, radius: Int) {
        val col = IntArray(h)
        val window = radius * 2 + 1
        for (x in 0 until w) {
            var rSum = 0; var gSum = 0; var bSum = 0
            for (k in -radius..radius) {
                val px = pixels[k.coerceIn(0, h - 1) * w + x]
                rSum += Color.red(px); gSum += Color.green(px); bSum += Color.blue(px)
            }
            for (y in 0 until h) {
                col[y] = Color.rgb(rSum / window, gSum / window, bSum / window)
                val outY = (y - radius).coerceIn(0, h - 1)
                val inY = (y + radius + 1).coerceIn(0, h - 1)
                val outPx = pixels[outY * w + x]
                val inPx = pixels[inY * w + x]
                rSum += Color.red(inPx) - Color.red(outPx)
                gSum += Color.green(inPx) - Color.green(outPx)
                bSum += Color.blue(inPx) - Color.blue(outPx)
            }
            for (y in 0 until h) pixels[y * w + x] = col[y]
        }
    }
}
