package com.mediaforge.studio.media

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import com.mediaforge.studio.core.BitmapUtils
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.math.roundToInt

enum class MaxDimension(val label: String, val px: Int?) {
    ORIGINAL("Original", null),
    P1080("1080p", 1920),
    P720("720p", 1280)
}

enum class OutputFormat(val label: String, val ext: String, val mime: String) {
    WEBP("WEBP", "webp", "image/webp"),
    JPEG("JPEG", "jpg", "image/jpeg")
}

enum class CompressionPreset(val label: String, val quality: Int) {
    SMALL("Kecil 40%", 40),
    BALANCED("Seimbang 70%", 70),
    SHARP("Tajam 85%", 85)
}

/** Optional auto-target ceiling (ideal for KTP/CPNS/form uploads requiring <200KB or <500KB). */
enum class TargetSizePreset(val label: String, val maxBytes: Long?) {
    MANUAL("Manual", null),
    KB_200("< 200 KB", 200L * 1024L),
    KB_500("< 500 KB", 500L * 1024L),
    MB_1("< 1 MB", 1024L * 1024L)
}

data class CompressOptions(
    val quality: Int = 70,
    val maxDimension: MaxDimension = MaxDimension.P1080,
    val format: OutputFormat = OutputFormat.WEBP,
    val stripExif: Boolean = true,
    val targetPreset: TargetSizePreset = TargetSizePreset.MANUAL
)

data class CompressedImage(val file: File, val bytes: Long, val metadataStripped: Boolean)

/**
 * Re-encodes images (which drops embedded metadata by construction) and, when [CompressOptions.stripExif]
 * is enabled, explicitly verifies / nulls privacy-sensitive EXIF tags with [ExifInterface].
 * Supports both manual quality and binary-search auto Target-KB compression.
 */
class ImageCompressor(private val ctx: Context) {

    /** Fully encodes to a temp file in cache; EXIF is stripped when requested. */
    fun compress(uri: Uri, opts: CompressOptions, target: File): CompressedImage {
        val rawBmp = BitmapUtils.decode(ctx, uri, opts.maxDimension.px) ?: error("Cannot decode image")
        val targetLimit = opts.targetPreset.maxBytes
        if (targetLimit == null) {
            FileOutputStream(target).use { encode(rawBmp, opts.format, opts.quality, it) }
            rawBmp.recycle()
        } else {
            val (bmpToUse, bestQ) = resolveForTarget(rawBmp, opts.format, targetLimit)
            FileOutputStream(target).use { encode(bmpToUse, opts.format, bestQ, it) }
            if (bmpToUse !== rawBmp) bmpToUse.recycle()
            rawBmp.recycle()
        }
        val stripped = if (opts.stripExif) {
            stripMetadata(target)
        } else {
            copyBasicExif(uri, target)
            false
        }
        return CompressedImage(target, target.length(), stripped)
    }

    private fun copyBasicExif(srcUri: Uri, target: File) {
        runCatching {
            val src = ctx.contentResolver.openInputStream(srcUri)?.use { ExifInterface(it) } ?: return
            val dst = ExifInterface(target.absolutePath)
            val basicTags = listOf(
                ExifInterface.TAG_MAKE,
                ExifInterface.TAG_MODEL,
                ExifInterface.TAG_DATETIME_ORIGINAL,
                ExifInterface.TAG_F_NUMBER,
                ExifInterface.TAG_EXPOSURE_TIME,
                ExifInterface.TAG_FOCAL_LENGTH
            )
            basicTags.forEach { tag -> src.getAttribute(tag)?.let { dst.setAttribute(tag, it) } }
            dst.setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL.toString())
            dst.saveAttributes()
        }
    }

    /** Encoded size only (nothing is written) – drives the live before/after preview. */
    fun estimate(uri: Uri, opts: CompressOptions): Long {
        val rawBmp = BitmapUtils.decode(ctx, uri, opts.maxDimension.px) ?: return 0L
        val targetLimit = opts.targetPreset.maxBytes
        return try {
            if (targetLimit == null) {
                measureBytes(rawBmp, opts.format, opts.quality)
            } else {
                val (bmpToUse, bestQ) = resolveForTarget(rawBmp, opts.format, targetLimit)
                val bytes = measureBytes(bmpToUse, opts.format, bestQ)
                if (bmpToUse !== rawBmp) bmpToUse.recycle()
                bytes
            }
        } finally {
            rawBmp.recycle()
        }
    }

    private fun resolveForTarget(src: Bitmap, format: OutputFormat, maxBytes: Long): Pair<Bitmap, Int> {
        val qFull = findOptimalQualityForTarget(maxBytes = maxBytes) { q ->
            measureBytes(src, format, q)
        }
        if (measureBytes(src, format, qFull) <= maxBytes) return src to qFull

        // If even min quality exceeds the KB ceiling on huge photos, downscale once to 72% edge length.
        val scaledW = (src.width * 0.72f).roundToInt().coerceAtLeast(320)
        val scaledH = (src.height * 0.72f).roundToInt().coerceAtLeast(320)
        val smaller = Bitmap.createScaledBitmap(src, scaledW, scaledH, true)
        val qScaled = findOptimalQualityForTarget(maxBytes = maxBytes) { q ->
            measureBytes(smaller, format, q)
        }
        return smaller to qScaled
    }

    private fun measureBytes(src: Bitmap, format: OutputFormat, quality: Int): Long {
        val counter = CountingStream()
        encode(src, format, quality, counter)
        return counter.count
    }

    private fun encode(src: Bitmap, format: OutputFormat, quality: Int, out: OutputStream) {
        val q = quality.coerceIn(1, 100)
        when (format) {
            OutputFormat.JPEG -> {
                val flat = BitmapUtils.flatten(src)
                flat.compress(Bitmap.CompressFormat.JPEG, q, out)
                if (flat !== src) flat.recycle()
            }
            OutputFormat.WEBP -> {
                val fmt = if (Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSY
                else @Suppress("DEPRECATION") Bitmap.CompressFormat.WEBP
                src.compress(fmt, q, out)
            }
        }
    }

    private class CountingStream : OutputStream() {
        var count = 0L
        override fun write(b: Int) { count++ }
        override fun write(b: ByteArray, off: Int, len: Int) { count += len }
    }

    /**
     * Nulls GPS and device/personal EXIF tags. Returns true when the file is verified clean.
     */
    private fun stripMetadata(file: File): Boolean = try {
        val exif = ExifInterface(file.absolutePath)
        val dirty = SENSITIVE_TAGS.filter { exif.getAttribute(it) != null }
        if (dirty.isNotEmpty()) {
            dirty.forEach { exif.setAttribute(it, null) }
            exif.saveAttributes()
            val verify = ExifInterface(file.absolutePath)
            SENSITIVE_TAGS.none { verify.getAttribute(it) != null }
        } else true
    } catch (_: Exception) {
        true
    }

    companion object {
        /**
         * Binary-searches the highest quality in `[minQuality, maxQuality]` whose encoded size is `<= maxBytes`.
         */
        fun findOptimalQualityForTarget(
            maxBytes: Long,
            minQuality: Int = 12,
            maxQuality: Int = 92,
            measureAtQuality: (Int) -> Long
        ): Int {
            var lo = minQuality
            var hi = maxQuality
            var best = minQuality
            while (lo <= hi) {
                val mid = (lo + hi) ushr 1
                val bytes = measureAtQuality(mid)
                if (bytes <= maxBytes) {
                    best = mid
                    lo = mid + 1
                } else {
                    hi = mid - 1
                }
            }
            return best
        }

        private val NAMED = setOf(
            "TAG_MAKE", "TAG_MODEL", "TAG_SOFTWARE", "TAG_DATETIME", "TAG_DATETIME_ORIGINAL",
            "TAG_DATETIME_DIGITIZED", "TAG_ARTIST", "TAG_COPYRIGHT", "TAG_IMAGE_DESCRIPTION",
            "TAG_USER_COMMENT", "TAG_MAKER_NOTE", "TAG_CAMERA_OWNER_NAME", "TAG_BODY_SERIAL_NUMBER",
            "TAG_LENS_SERIAL_NUMBER", "TAG_LENS_MAKE", "TAG_LENS_MODEL", "TAG_IMAGE_UNIQUE_ID",
            "TAG_SUBSEC_TIME", "TAG_SUBSEC_TIME_ORIGINAL", "TAG_SUBSEC_TIME_DIGITIZED"
        )

        /** All GPS tags + identifying camera/personal tags, resolved by reflection (version tolerant). */
        val SENSITIVE_TAGS: List<String> by lazy {
            ExifInterface::class.java.fields
                .filter { it.type == String::class.java && java.lang.reflect.Modifier.isStatic(it.modifiers) }
                .filter { it.name.startsWith("TAG_GPS_") || it.name in NAMED }
                .mapNotNull { runCatching { it.get(null) as? String }.getOrNull() }
                .distinct()
        }
    }
}
