package com.nuvio.app.features.streams

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StreamSmartRankerTest {
    @Test
    fun prefersPortugueseDubWhenScoring() {
        val dub = streamNamed("Filme 1080p Dublado PT-BR")
        val sub = streamNamed("Filme 1080p Legendado")
        val eng = streamNamed("Filme 1080p English 1080p")
        val dubScore = StreamSmartRanker.score(dub, preferPortugueseDub = true)
        val subScore = StreamSmartRanker.score(sub, preferPortugueseDub = true)
        val engScore = StreamSmartRanker.score(eng, preferPortugueseDub = true)
        assertTrue(dubScore > subScore)
        assertTrue(dubScore > engScore)
    }


    private fun streamNamed(label: String): StreamItem =
        StreamItem(name = label, addonName = "Test", addonId = "test")
}