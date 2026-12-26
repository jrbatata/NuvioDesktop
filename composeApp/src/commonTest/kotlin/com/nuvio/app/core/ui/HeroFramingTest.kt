package com.nuvio.app.core.ui

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

class HeroFramingTest {
    private val width = 160
    private val height = 90

    private fun picture(color: (x: Int, y: Int) -> Int) =
        IntArray(width * height) { val v = color(it % width, it / width); 0xFF shl 24 or (v shl 16) or (v shl 8) or v }

    @Test
    fun `an empty dark banner stays in place with the lightest shade`() {
        val framing = framingOf(picture { _, _ -> 20 }, width, height, emptyList())
        assertEquals(0f, framing.shift)
        assertEquals(0.3f, framing.darkness, 0.001f)
    }

    @Test
    fun `a bright banner gets a stronger shade`() {
        val framing = framingOf(picture { _, _ -> 240 }, width, height, emptyList())
        assertEquals(0f, framing.shift)
        assertTrue(framing.darkness > 0.6f)
    }

    @Test
    fun `a face behind the text moves the banner`() {
        val framing = framingOf(picture { _, _ -> 60 }, width, height, listOf(FaceSpot(0.3f, 0.6f, 0.05f)))
        assertTrue(framing.shift > 0f)
    }

    @Test
    fun `a face near the end is not pushed off the screen`() {
        val framing = framingOf(picture { _, _ -> 60 }, width, height, listOf(FaceSpot(0.93f, 0.5f, 0.05f)))
        assertEquals(0f, framing.shift)
    }

    @Test
    fun `the same picture mirrored gets the same framing`() {
        val art = { x: Int, y: Int -> if (x in 30..60 && (x + y) % 4 < 2) 200 else 40 }
        val plain = framingOf(picture(art), width, height, emptyList())
        val mirrored = framingOf(picture { x, y -> art(width - 1 - x, y) }, width, height, emptyList(), mirrored = true)
        assertTrue(plain.shift > 0f)
        assertEquals(plain.shift, mirrored.shift)
    }

    @Test
    fun `detail outside a smaller text area leaves the banner in place`() {
        val art = picture { x, y -> if (x in 40..70 && (x + y) % 4 < 2) 200 else 40 }
        assertTrue(framingOf(art, width, height, emptyList()).shift > 0f)
        assertEquals(0f, framingOf(art, width, height, emptyList(), text = HeroTextArea(end = 0.2f)).shift)
    }
}
