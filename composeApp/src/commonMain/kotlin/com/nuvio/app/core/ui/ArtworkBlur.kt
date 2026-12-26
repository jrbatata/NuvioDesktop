package com.nuvio.app.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Precision
import coil3.size.Scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/** Pixels as unpremultiplied ARGB, row by row. */
internal class ArtworkPixels(val pixels: IntArray, val width: Int, val height: Int)

internal expect fun readArtworkPixels(image: coil3.Image): ArtworkPixels

internal expect fun ArtworkPixels.toImageBitmap(): ImageBitmap

/** Where text sits on the artwork, and so where it has to soften and darken. */
internal enum class ArtworkTextArea(internal val blur: Float, internal val darkness: Float) {
    /** Along the bottom edge of a card. */
    CARD_BOTTOM(blur = 0.05f, darkness = 0.78f),

    /** Along the bottom of a full window banner, under the rows; the text brings its own shade. */
    HERO(blur = 0.035f, darkness = 0f),
}

/** The plain shade, for text over video or over a card without artwork. */
internal val CardTextShade = Brush.verticalGradient(
    0.3f to Color.Transparent,
    0.5f to Color.Black.copy(alpha = 0.16f),
    0.7f to Color.Black.copy(alpha = 0.5f),
    0.85f to Color.Black.copy(alpha = 0.7f),
    1f to Color.Black.copy(alpha = 0.78f),
)

private val textArtworkCache = linkedMapOf<String, ImageBitmap>()

/**
 * Prepares [url], drawn sharp underneath with the same crop, to carry text. The blur grows from
 * nothing toward the edge, instead of fading a fully blurred copy over the sharp one, which shows
 * both at once. The shade takes the picture's own hue. Everything is baked into one small bitmap.
 *
 * [aspectRatio] is the shape of the box; [verticalBias] is where the sharp picture is anchored,
 * from -1 at the top to 1 at the bottom.
 */
@Composable
internal fun BlurredArtwork(
    url: String?,
    area: ArtworkTextArea,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 16f / 9f,
    verticalBias: Float = 0f,
) {
    val context = LocalPlatformContext.current
    // Rounded so that resizing the window does not bake a new picture for every pixel.
    val ratio = (aspectRatio * 20f).roundToInt().coerceAtLeast(1) / 20f
    val key = "$url|$area|$ratio|$verticalBias"
    var image by remember(key) { mutableStateOf(textArtworkCache[key]) }
    LaunchedEffect(key) {
        if (url.isNullOrBlank() || image != null) return@LaunchedEffect
        val width = if (area == ArtworkTextArea.HERO) 480 else 320
        val height = (width / ratio).roundToInt().coerceAtLeast(1)
        val request = ImageRequest.Builder(context)
            .data(url)
            .size(width, height)
            .scale(Scale.FILL)
            .precision(Precision.INEXACT)
            .build()
        val source = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image
            ?: return@LaunchedEffect
        val baked = withContext(Dispatchers.Default) {
            runCatching {
                ProgressiveBlur(area, width, height, verticalBias).transform(readArtworkPixels(source)).toImageBitmap()
            }.getOrNull()
        } ?: return@LaunchedEffect
        textArtworkCache[key] = baked
        if (textArtworkCache.size > 60) textArtworkCache.remove(textArtworkCache.keys.first())
        image = baked
    }
    val baked = image
    if (url.isNullOrBlank()) {
        Box(modifier.background(CardTextShade))
    } else if (baked != null) {
        Image(bitmap = baked, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = modifier)
    }
}

private fun smooth(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/** The part of the picture the box shows, at the size of the bitmap being baked. */
internal fun cropArtwork(input: ArtworkPixels, width: Int, height: Int, verticalBias: Float): IntArray {
    val scale = max(width / input.width.toFloat(), height / input.height.toFloat())
    val cropWidth = width / scale
    val cropHeight = height / scale
    val left = (input.width - cropWidth) / 2f
    val top = (input.height - cropHeight) * (1f + verticalBias) / 2f
    return IntArray(width * height) { i ->
        val sx = (left + (i % width + 0.5f) / scale - 0.5f).coerceIn(0f, input.width - 1f)
        val sy = (top + (i / width + 0.5f) / scale - 0.5f).coerceIn(0f, input.height - 1f)
        val x0 = sx.toInt()
        val y0 = sy.toInt()
        val x1 = min(x0 + 1, input.width - 1)
        val y1 = min(y0 + 1, input.height - 1)
        val fx = sx - x0
        val fy = sy - y0
        val a = input.pixels[y0 * input.width + x0]
        val b = input.pixels[y0 * input.width + x1]
        val c = input.pixels[y1 * input.width + x0]
        val d = input.pixels[y1 * input.width + x1]
        var color = 0xFF
        for (shift in 16 downTo 0 step 8) {
            val upper = (a shr shift and 0xFF) * (1f - fx) + (b shr shift and 0xFF) * fx
            val lower = (c shr shift and 0xFF) * (1f - fx) + (d shr shift and 0xFF) * fx
            color = color shl 8 or (upper * (1f - fy) + lower * fy).roundToInt().coerceIn(0, 255)
        }
        color
    }
}

private class ProgressiveBlur(
    private val area: ArtworkTextArea,
    private val width: Int,
    private val height: Int,
    private val verticalBias: Float,
) {
    fun transform(input: ArtworkPixels): ArtworkPixels {
        val count = width * height
        var pixels = cropArtwork(input, width, height, verticalBias)
        val hue = darkHue(pixels)

        val radius = FloatArray(count)
        val cover = FloatArray(count)
        val shade = FloatArray(count)
        for (y in 0 until height) {
            val v = (y + 0.5f) / height
            val t = if (area == ArtworkTextArea.HERO) (v - 0.76f) / 0.24f else (v - 0.45f) / 0.55f
            val blur = t.coerceIn(0f, 1f)
            for (x in 0 until width) {
                val i = y * width + x
                radius[i] = area.blur * width * blur * blur
                // Opaque while the blur is still too small to tell from the sharp picture.
                cover[i] = smooth(blur / 0.18f)
                shade[i] = area.darkness * smooth((v - 0.3f) / 0.7f)
            }
        }
        // Three box passes are close to a gaussian.
        repeat(3) { pixels = boxPass(pixels, radius) }

        for (i in 0 until count) {
            val s = shade[i]
            val alpha = 1f - (1f - cover[i]) * (1f - s)
            var color = (alpha * 255f).roundToInt()
            for (shift in 16 downTo 0 step 8) {
                val channel = pixels[i] shr shift and 0xFF
                val tinted = hue shr shift and 0xFF
                val value = if (alpha <= 0f) 0f else (channel * cover[i] * (1f - s) + tinted * s) / alpha
                color = color shl 8 or value.roundToInt().coerceIn(0, 255)
            }
            pixels[i] = color
        }
        return ArtworkPixels(pixels, width, height)
    }

    /** The average color of the picture, taken almost to black. */
    private fun darkHue(pixels: IntArray): Int {
        val sum = LongArray(3)
        for (pixel in pixels) {
            sum[0] += (pixel shr 16 and 0xFF).toLong()
            sum[1] += (pixel shr 8 and 0xFF).toLong()
            sum[2] += (pixel and 0xFF).toLong()
        }
        val peak = max(sum[0], max(sum[1], sum[2])).coerceAtLeast(1L)
        return sum.fold(0) { color, channel -> color shl 8 or (channel * 24 / peak).toInt() }
    }

    /** A box blur with its own radius for each pixel, read from summed area tables. */
    private fun boxPass(src: IntArray, radius: FloatArray): IntArray {
        val stride = width + 1
        val tables = Array(3) { IntArray(stride * (height + 1)) }
        for (channel in 0..2) {
            val table = tables[channel]
            val shift = 16 - 8 * channel
            for (y in 0 until height) {
                var row = 0
                for (x in 0 until width) {
                    row += src[y * width + x] shr shift and 0xFF
                    val i = (y + 1) * stride + x + 1
                    table[i] = table[i - stride] + row
                }
            }
        }
        fun mean(table: IntArray, x: Int, y: Int, r: Int): Float {
            val x0 = max(0, x - r)
            val x1 = min(width, x + r + 1)
            val y0 = max(0, y - r) * stride
            val y1 = min(height, y + r + 1) * stride
            val area = (x1 - x0) * ((y1 - y0) / stride)
            return (table[y1 + x1] - table[y0 + x1] - table[y1 + x0] + table[y0 + x0]) / area.toFloat()
        }
        val out = src.copyOf()
        for (y in 0 until height) {
            for (x in 0 until width) {
                val i = y * width + x
                val r = radius[i]
                if (r < 0.05f) continue
                val whole = r.toInt()
                val part = r - whole
                var color = 0xFF
                for (channel in 0..2) {
                    val a = mean(tables[channel], x, y, whole)
                    val b = mean(tables[channel], x, y, whole + 1)
                    color = color shl 8 or (a + (b - a) * part).roundToInt().coerceIn(0, 255)
                }
                out[i] = color
            }
        }
        return out
    }
}

/** The colors of a picture as light over [background]: no shape of the picture is left. */
internal fun ambientColorField(input: ArtworkPixels, background: Int): ArtworkPixels {
    val columns = 5
    val rows = 3
    val w = input.width
    val h = input.height

    // One light per cell, led by its most colorful pixels rather than by its average.
    val lights = Array(columns * rows) { cell ->
        val sum = DoubleArray(3)
        var total = 0.0
        for (y in (cell / columns) * h / rows until (cell / columns + 1) * h / rows) {
            for (x in (cell % columns) * w / columns until (cell % columns + 1) * w / columns) {
                val p = input.pixels[y * w + x]
                val r = p shr 16 and 0xFF
                val g = p shr 8 and 0xFF
                val b = p and 0xFF
                val chroma = max(r, max(g, b)) - min(r, min(g, b))
                val weight = 1.0 + chroma * chroma / 40.0
                sum[0] += r * weight
                sum[1] += g * weight
                sum[2] += b * weight
                total += weight
            }
        }
        for (i in 0..2) sum[i] = sum[i] / max(total, 1.0)
        val luma = 0.3 * sum[0] + 0.59 * sum[1] + 0.11 * sum[2]
        for (i in 0..2) sum[i] = max(0.0, luma + (sum[i] - luma) * 1.6)
        val peak = max(1.0, sum.max())
        val saturation = (peak - sum.min()) / peak
        val level = min(1.0, peak / 200.0)
        // Grays stay dim, so a white wall does not become a bright patch.
        val target = (20.0 + 120.0 * level * level) * (0.35 + 0.65 * min(1.0, saturation * 1.6))
        for (i in 0..2) sum[i] = sum[i] * target / peak
        sum
    }

    val outWidth = 320
    val outHeight = 180
    val out = IntArray(outWidth * outHeight)
    val across = Array(outWidth) { x ->
        DoubleArray(columns) { c -> falloff((x + 0.5) / outWidth * columns - (c + 0.5)) }
    }
    val dither = Random(1)
    for (y in 0 until outHeight) {
        val v = (y + 0.5) / outHeight
        val down = DoubleArray(rows) { r -> falloff(v * rows - (r + 0.5)) }
        val strength = 0.76 - 0.44 * smooth(((v - 0.25) / 0.75).toFloat())
        for (x in 0 until outWidth) {
            var total = 0.0
            var red = 0.0
            var green = 0.0
            var blue = 0.0
            for (r in 0 until rows) {
                for (c in 0 until columns) {
                    val weight = down[r] * across[x][c]
                    val light = lights[r * columns + c]
                    total += weight
                    red += light[0] * weight
                    green += light[1] * weight
                    blue += light[2] * weight
                }
            }
            // A little noise hides the steps of a dark gradient on a large screen.
            val noise = dither.nextFloat() - 0.5
            fun mix(light: Double, shift: Int): Int {
                val base = background shr shift and 0xFF
                return (base + (light / total - base) * strength + noise).roundToInt().coerceIn(0, 255)
            }
            out[y * outWidth + x] =
                (0xFF shl 24) or (mix(red, 16) shl 16) or (mix(green, 8) shl 8) or mix(blue, 0)
        }
    }
    return ArtworkPixels(out, outWidth, outHeight)
}

private fun falloff(distance: Double): Double = exp(-distance * distance / 0.75)
