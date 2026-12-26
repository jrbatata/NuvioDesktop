package com.nuvio.app.core.ui

import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class FaceDetectorTest {
    @Test
    fun `finds nothing in an even picture or in noise`() = runTest {
        val detector = assertNotNull(FaceDetector.load())
        val random = Random(7)
        assertEquals(emptyList(), detector.find(IntArray(320 * 180) { 0xFF202020.toInt() }, 320, 180))
        val noise = IntArray(320 * 180) { (0xFF shl 24) or random.nextInt(0x1000000) }
        assertEquals(emptyList(), detector.find(noise, 320, 180))
    }
}
