package com.nuvio.app.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Precision
import coil3.size.Scale
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.features.tmdb.originalTmdbImageUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/** How one banner has to be placed and shaded for the text at its bottom start corner. */
internal data class HeroFraming(
    /** How far the banner moves toward the end, as a part of its width. */
    val shift: Float,
    /** Shade behind the text: only what its contrast needs. */
    val darkness: Float,
    /** The hue of the banner, taken almost to black. */
    val shade: Color,
) {
    companion object {
        val Default = HeroFraming(shift = 0f, darkness = 0.7f, shade = Color.Black)
    }
}

/** What the text covers, as parts of the banner. The defaults are the TV's fixed layout. */
internal data class HeroTextArea(val end: Float = 0.37f, val top: Float = 0.4f, val bottom: Float = 0.82f)

private const val SAMPLE_WIDTH = 320

/** Faces need a larger picture than contrast does. */
private const val FACE_SCALE = 2
private val SHIFTS = floatArrayOf(0f, 0.05f, 0.1f, 0.15f, 0.2f, 0.25f)

/** White text over this luminance has a contrast of 7:1. */
private const val TARGET_LUMINANCE = 0.1

private val framings = linkedMapOf<String, HeroFraming>()

/** Measures the part of [url] a banner of this [aspectRatio] shows; later calls answer from memory. */
private suspend fun heroFraming(
    context: PlatformContext,
    key: String,
    url: String,
    aspectRatio: Float,
    text: HeroTextArea,
    mirrored: Boolean,
): HeroFraming {
    framings[key]?.let { return it }
    val height = (SAMPLE_WIDTH / aspectRatio).roundToInt().coerceAtLeast(2)
    val request = ImageRequest.Builder(context)
        .data(url)
        .size(SAMPLE_WIDTH * FACE_SCALE, height * FACE_SCALE)
        .scale(Scale.FILL)
        .precision(Precision.INEXACT)
        .build()
    val image = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image
        ?: return HeroFraming.Default
    val detector = FaceDetector.load()
    return withContext(Dispatchers.Default) {
        runCatching {
            val wide = SAMPLE_WIDTH * FACE_SCALE
            val tall = height * FACE_SCALE
            val large = cropArtwork(readArtworkPixels(image), wide, tall, verticalBias = -1f)
            val faces = detector?.find(large, wide, tall).orEmpty().map { face ->
                val u = face.x / wide
                FaceSpot(if (mirrored) 1f - u else u, face.y / tall, face.size / 2 / wide)
            }
            framingOf(halved(large, wide, tall), SAMPLE_WIDTH, height, faces, mirrored = mirrored, text = text)
        }.getOrDefault(HeroFraming.Default)
    }.also {
        framings[key] = it
        if (framings.size > 60) framings.remove(framings.keys.first())
    }
}

private fun halved(pixels: IntArray, width: Int, height: Int): IntArray =
    IntArray((width / 2) * (height / 2)) { i ->
        val at = i / (width / 2) * 2 * width + i % (width / 2) * 2
        var color = 0xFF
        for (shift in 16 downTo 0 step 8) {
            val sum = (pixels[at] shr shift and 0xFF) + (pixels[at + 1] shr shift and 0xFF) +
                (pixels[at + width] shr shift and 0xFF) + (pixels[at + width + 1] shr shift and 0xFF)
            color = color shl 8 or sum / 4
        }
        color
    }

/** The middle of a face and half its width, as parts of the picture. */
internal data class FaceSpot(val u: Float, val v: Float, val reach: Float)

/** Same measure as on TV. */
internal fun framingOf(
    pixels: IntArray,
    width: Int,
    height: Int,
    faces: List<FaceSpot>,
    mirrored: Boolean = false,
    text: HeroTextArea = HeroTextArea(),
): HeroFraming {
    val luma = FloatArray(pixels.size) {
        val p = pixels[it]
        0.3f * (p shr 16 and 0xFF) + 0.59f * (p shr 8 and 0xFF) + 0.11f * (p and 0xFF)
    }
    // Detail, by column, in the whole picture and in the band the text sits on.
    val detail = DoubleArray(width)
    val detailInBand = DoubleArray(width)
    for (y in 1 until height - 1) {
        val inBand = (y + 0.5f) / height in text.top..text.bottom
        for (x in 1 until width - 1) {
            val i = y * width + x
            val edge = abs(luma[i + 1] - luma[i - 1]) + abs(luma[i + width] - luma[i - width]) - 14f
            if (edge <= 0f) continue
            val column = if (mirrored) width - 1 - x else x
            detail[column] += edge.toDouble()
            if (inBand) detailInBand[column] += edge.toDouble()
        }
    }
    val total = max(1.0, detail.sum())

    var shift = 0f
    var lowest = Double.MAX_VALUE
    for (candidate in SHIFTS) {
        var covered = 0.0
        var lost = 0.0
        for (x in 0 until width) {
            val u = (x + 0.5f) / width + candidate
            if (u > 1f) lost += detail[x] else if (u < text.end) covered += detailInBand[x]
        }
        var cost = (covered * 2.2 + lost * 1.2) / total + candidate * 0.9
        for (face in faces) {
            val u = face.u + candidate
            if (u + face.reach > 1f) cost += 0.5
            if (u - face.reach < text.end && face.v + face.reach > text.top && face.v - face.reach < text.bottom) {
                // Worse the deeper the face is behind the text, so a partial move still counts.
                cost += 0.2 + 0.6 * ((text.end - (u - face.reach)) / text.end).coerceIn(0f, 1f)
            }
        }
        if (cost < lowest - 0.004) {
            lowest = cost
            shift = candidate
        }
    }

    // The brighter pixels that end up behind the text decide the shade.
    val behind = ArrayList<Double>()
    val sums = LongArray(3)
    for (y in 0 until height) {
        val v = (y + 0.5f) / height
        for (x in 0 until width) {
            val p = pixels[y * width + x]
            for (i in 0..2) sums[i] += (p shr (16 - 8 * i) and 0xFF).toLong()
            val u = (x + 0.5f) / width
            val placed = (if (mirrored) 1f - u else u) + shift
            if (placed < text.end && v in text.top..text.bottom) {
                behind += 0.2126 * linear(p shr 16 and 0xFF) + 0.7152 * linear(p shr 8 and 0xFF) +
                    0.0722 * linear(p and 0xFF)
            }
        }
    }
    behind.sort()
    val bright = behind.getOrElse((behind.size * 0.9).toInt()) { 0.0 }
    val needed = if (bright <= TARGET_LUMINANCE) 0.0 else 1.0 - (TARGET_LUMINANCE / bright).pow(1 / 2.2)
    val peak = sums.max().coerceAtLeast(1L)
    return HeroFraming(
        shift = shift,
        darkness = (needed + 0.08).coerceIn(0.3, 0.88).toFloat(),
        shade = Color(
            red = sums[0] * 24f / peak / 255f,
            green = sums[1] * 24f / peak / 255f,
            blue = sums[2] * 24f / peak / 255f,
        ),
    )
}

private fun linear(channel: Int): Double {
    val v = channel / 255.0
    return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
}

/** Stops of a smooth ramp from 0 to [peak]; a straight one shows where it begins and ends. */
private fun ramp(color: Color, peak: Float, reversed: Boolean = false): Array<Pair<Float, Color>> =
    Array(9) {
        val t = it / 8f
        val eased = t * t * (3f - 2f * t)
        t to color.copy(alpha = peak * if (reversed) 1f - eased else eased)
    }

/**
 * The banner over the whole window: sharp from side to side, softening only at the bottom, where
 * the rows cover it. When something important sits behind the text, the banner moves toward the end
 * and its start edge melts into the page colors, which the caller draws behind.
 */
@Composable
internal fun HeroBanner(
    url: String?,
    textArea: HeroTextArea,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    onLoaded: (coil3.Image) -> Unit = {},
    onError: () -> Unit = {},
) {
    if (url.isNullOrBlank()) return
    BoxWithConstraints(modifier) {
        val context = LocalPlatformContext.current
        val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
        // Rounded so that resizing the window does not measure the picture again for every pixel.
        val ratio = (maxWidth / maxHeight * 20f).roundToInt().coerceAtLeast(1) / 20f
        val area = HeroTextArea(
            end = (textArea.end * 50f).roundToInt() / 50f,
            top = (textArea.top * 50f).roundToInt() / 50f,
            bottom = (textArea.bottom * 50f).roundToInt() / 50f,
        )
        val key = "$url|$ratio|$area|$mirrored"
        val framing by produceState(framings[key], key) {
            value = heroFraming(context, key, url, ratio, area, mirrored)
        }
        var loaded by remember(url) { mutableStateOf(false) }
        val shown = remember(url) { Animatable(0f) }
        // Waits for the measure, so the banner never moves once it is on screen.
        LaunchedEffect(loaded, framing != null) {
            if (loaded && framing != null) shown.animateTo(1f, tween(200))
        }
        val current = framing ?: HeroFraming.Default
        val direction = if (mirrored) -1f else 1f

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = shown.value
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithCache {
                    val start = size.width * current.shift
                    val feather = size.width * 0.24f
                    val side = Brush.horizontalGradient(
                        *ramp(Color.Black, 1f),
                        startX = if (mirrored) size.width - start else start,
                        endX = if (mirrored) size.width - start - feather else start + feather,
                    )
                    val bottom = Brush.verticalGradient(
                        *ramp(Color.Black, 1f, reversed = true),
                        startY = size.height * 0.76f,
                        endY = size.height * 1.02f,
                    )
                    onDrawWithContent {
                        drawContent()
                        if (current.shift > 0f) drawRect(side, blendMode = BlendMode.DstIn)
                        drawRect(bottom, blendMode = BlendMode.DstIn)
                    }
                },
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationX = size.width * current.shift * direction },
            ) {
                AsyncImage(
                    model = originalTmdbImageUrl(url),
                    contentDescription = contentDescription,
                    desktopAnimation = NuvioDesktopAnimation.Always,
                    desktopImageScaling = NuvioDesktopImageScaling.Disabled,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    onSuccess = { state ->
                        loaded = true
                        onLoaded(state.result.image)
                    },
                    onError = { onError() },
                    modifier = Modifier.fillMaxSize(),
                )
                BlurredArtwork(
                    url = url,
                    area = ArtworkTextArea.HERO,
                    aspectRatio = ratio,
                    verticalBias = -1f,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .drawWithCache {
                    // An ellipse around the text, and a lighter band under the rows.
                    val middle = (area.top + area.bottom) / 2f + 0.05f
                    val center = Offset(if (mirrored) size.width else 0f, size.height * middle)
                    val radius = size.width * (area.end + 0.23f)
                    val corner = Brush.radialGradient(
                        *ramp(current.shade, current.darkness, reversed = true),
                        center = center,
                        radius = radius,
                    )
                    val stretch = size.height * 0.66f / radius
                    val band = Brush.verticalGradient(
                        *ramp(current.shade, 0.55f),
                        startY = size.height * 0.7f,
                        endY = size.height,
                    )
                    onDrawBehind {
                        scale(scaleX = 1f, scaleY = stretch, pivot = center) {
                            drawRect(
                                corner,
                                topLeft = Offset(0f, center.y - radius),
                                size = Size(size.width, radius * 2),
                            )
                        }
                        drawRect(band)
                    }
                },
        )
    }
}
