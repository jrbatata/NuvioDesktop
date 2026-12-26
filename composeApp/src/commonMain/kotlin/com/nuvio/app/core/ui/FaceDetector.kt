package com.nuvio.app.core.ui

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import nuvio.composeapp.generated.resources.Res
import kotlin.math.max
import kotlin.math.min

/** A square around a face, in pixels. */
internal data class FaceBox(val x: Float, val y: Float, val size: Float, val score: Float)

/**
 * Finds upright faces with the decision trees of pico (MIT, see files/licenses/pico_NOTICE.md).
 * It runs in plain Kotlin, so every desktop system gives the same answer.
 */
internal class FaceDetector(model: ByteArray) {
    private val depth = model.int(8)
    private val trees = model.int(12)
    private val leaves = 1 shl depth
    private val tests = ByteArray(trees * leaves * 4)
    private val predictions = FloatArray(trees * leaves)
    private val thresholds = FloatArray(trees)

    init {
        var at = 16
        for (tree in 0 until trees) {
            // The trees count their nodes from 1, so the first four values stay empty.
            val nodes = leaves * 4 - 4
            model.copyInto(tests, tree * leaves * 4 + 4, at, at + nodes)
            at += nodes
            for (leaf in 0 until leaves) predictions[tree * leaves + leaf] = Float.fromBits(model.int(at + leaf * 4))
            at += leaves * 4
            thresholds[tree] = Float.fromBits(model.int(at))
            at += 4
        }
    }

    fun find(argb: IntArray, width: Int, height: Int): List<FaceBox> {
        val gray = IntArray(argb.size) {
            val p = argb[it]
            (2 * (p shr 16 and 0xFF) + 7 * (p shr 8 and 0xFF) + (p and 0xFF)) / 10
        }
        val found = ArrayList<FaceBox>()
        var size = MIN_SIZE
        while (size <= height * 0.95f) {
            val step = max(size * 0.1f, 1f).toInt()
            val edge = (size / 2 + 1).toInt()
            for (y in edge..height - edge step step) {
                for (x in edge..width - edge step step) {
                    val score = score(gray, width, x, y, size.toInt())
                    if (score > 0f) found += FaceBox(x.toFloat(), y.toFloat(), size, score)
                }
            }
            size *= 1.1f
        }
        return merge(found).filter { it.score > MIN_SCORE }
    }

    private fun score(gray: IntArray, stride: Int, x: Int, y: Int, size: Int): Float {
        var total = 0f
        for (tree in 0 until trees) {
            val root = tree * leaves * 4
            var node = 1
            repeat(depth) {
                val at = root + node * 4
                val first = gray[(y * 256 + tests[at] * size shr 8) * stride + (x * 256 + tests[at + 1] * size shr 8)]
                val second =
                    gray[(y * 256 + tests[at + 2] * size shr 8) * stride + (x * 256 + tests[at + 3] * size shr 8)]
                node = node * 2 + if (first <= second) 1 else 0
            }
            total += predictions[tree * leaves + node - leaves]
            if (total <= thresholds[tree]) return -1f
        }
        return total - thresholds[trees - 1]
    }

    /** One face answers at many places and sizes; the sum of those answers is how sure it is. */
    private fun merge(found: List<FaceBox>): List<FaceBox> {
        val left = found.sortedByDescending { it.score }.toMutableList()
        val merged = ArrayList<FaceBox>()
        while (left.isNotEmpty()) {
            val best = left.first()
            val same = left.filter { it.overlap(best) > 0.2f }
            left.removeAll(same.toSet())
            merged += FaceBox(
                x = same.sumOf { it.x.toDouble() }.toFloat() / same.size,
                y = same.sumOf { it.y.toDouble() }.toFloat() / same.size,
                size = same.sumOf { it.size.toDouble() }.toFloat() / same.size,
                score = same.sumOf { it.score.toDouble() }.toFloat(),
            )
        }
        return merged
    }

    private fun FaceBox.overlap(other: FaceBox): Float {
        val reach = (size + other.size) / 2
        val smaller = min(size, other.size)
        val wide = (reach - kotlin.math.abs(x - other.x)).coerceIn(0f, smaller)
        val tall = (reach - kotlin.math.abs(y - other.y)).coerceIn(0f, smaller)
        val shared = wide * tall
        return shared / (size * size + other.size * other.size - shared)
    }

    companion object {
        private const val MIN_SIZE = 28f

        /** Lower than in a video call: on a banner a miss hides a character, a false hit only moves it. */
        private const val MIN_SCORE = 5f

        private val lock = Mutex()
        private var loaded: FaceDetector? = null

        /** Null when the model cannot be read; the banner is then placed by its detail alone. */
        suspend fun load(): FaceDetector? = lock.withLock {
            loaded ?: try {
                FaceDetector(Res.readBytes("files/facefinder.bin")).also { loaded = it }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Throwable) {
                null
            }
        }
    }
}

private fun ByteArray.int(at: Int): Int =
    (this[at].toInt() and 0xFF) or (this[at + 1].toInt() and 0xFF shl 8) or
        (this[at + 2].toInt() and 0xFF shl 16) or (this[at + 3].toInt() shl 24)
