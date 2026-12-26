package com.nuvio.app.features.player

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

class PlayerTrackShortcutsTest {

    private fun audio(index: Int, language: String?) = AudioTrack(index = index, id = "$index", label = "a$index", language = language)

    private fun addon(language: String) =
        AddonSubtitle(id = language, url = "u", language = language, display = language, addonName = "x")

    private fun build(
        audio: List<AudioTrack>,
        addons: List<AddonSubtitle> = emptyList(),
        original: String? = "en",
        preferred: List<String> = listOf("pt", "en"),
        selectedAudio: Int = 0
    ) = buildTrackShortcuts(audio, emptyList(), addons, original, preferred, selectedAudio, -1, null)

    @Test
    fun `offers original, dubbed and subtitled when all exist`() {
        val result = build(listOf(audio(0, "eng"), audio(1, "por")), listOf(addon("por")))

        assertEquals(
            listOf(TrackShortcutKind.Original, TrackShortcutKind.Dubbed, TrackShortcutKind.Subtitled),
            result.map { it.kind }
        )
        assertEquals(listOf(true, false, false), result.map { it.selected })
        assertEquals(0, result.last().audioIndex)
    }

    @Test
    fun `a single option is not offered`() {
        assertTrue(build(listOf(audio(0, "eng"))).isEmpty())
    }

    @Test
    fun `unknown original with several audio languages has no original shortcut`() {
        val result = build(listOf(audio(0, "eng"), audio(1, "por")), original = null)

        assertTrue(result.none { it.kind == TrackShortcutKind.Original })
    }
}
