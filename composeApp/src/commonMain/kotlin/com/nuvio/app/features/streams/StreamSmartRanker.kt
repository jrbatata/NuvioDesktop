package com.nuvio.app.features.streams

import com.nuvio.app.features.tmdb.TmdbSettingsRepository

object StreamSmartRanker {

    fun ranked(streams: List<StreamItem>): List<StreamItem> =
        streams.withIndex().sortedWith(
            compareByDescending<IndexedValue<StreamItem>> { score(it.value, preferPortugueseDub()) }
                .thenBy { it.index },
        ).map { it.value }

    internal fun preferPortugueseDub(): Boolean {
        val language = TmdbSettingsRepository.snapshot().language.lowercase()
        return language.startsWith("pt")
    }

    internal fun score(stream: StreamItem, preferPortugueseDub: Boolean = preferPortugueseDub()): Int {
        val searchable = stream.searchableText()
        var points = 0
        if (preferPortugueseDub) {
            points += portugueseAudioScore(searchable)
        }
        val height = parseVideoHeight(searchable)
        points += when {
            height >= 2160 -> 420
            height >= 1080 -> 360
            height >= 720 -> 300
            height >= 480 -> 180
            height >= 360 -> 100
            height > 0 -> 60
            else -> 200
        }
        val sizeBytes = stream.behaviorHints.videoSize ?: parseByteSize(searchable)
        if (sizeBytes != null) {
            points += when {
                sizeBytes >= 800L * 1024 * 1024 -> 50
                sizeBytes >= 400L * 1024 * 1024 -> 35
                sizeBytes >= 150L * 1024 * 1024 -> 20
                sizeBytes >= 50L * 1024 * 1024 -> 10
                else -> 0
            }
            if (height >= 1080 && sizeBytes < 200L * 1024 * 1024) points -= 80
        }
        if (stream.playableDirectUrl != null) points += 25
        if (stream.serverTarget != null) points += 15
        if (CAM_PATTERN.containsMatchIn(searchable)) points -= 120
        if (TELESYNC_PATTERN.containsMatchIn(searchable)) points -= 100
        return points
    }

    internal fun portugueseAudioScore(searchableLowercase: String): Int {
        var points = 0
        if (PORTUGUESE_DUB_PATTERN.containsMatchIn(searchableLowercase)) points += 95
        if (PORTUGUESE_SUB_ONLY_PATTERN.containsMatchIn(searchableLowercase)) points -= 35
        if (ENGLISH_ONLY_AUDIO_PATTERN.containsMatchIn(searchableLowercase) &&
            !PORTUGUESE_DUB_PATTERN.containsMatchIn(searchableLowercase)
        ) {
            points -= 45
        }
        return points
    }

    private fun StreamItem.searchableText(): String = buildString {
        append(addonName).append(' ')
        append(name.orEmpty()).append(' ')
        append(streamLabel).append(' ')
        append(description.orEmpty()).append(' ')
        append(streamSubtitle.orEmpty()).append(' ')
        append(url.orEmpty())
    }.lowercase()

    internal fun parseVideoHeight(text: String): Int {
        FOUR_K_PATTERN.find(text)?.let { return 2160 }
        HEIGHT_PATTERN.findAll(text).forEach { match ->
            val value = match.groupValues[1].toIntOrNull() ?: return@forEach
            if (value in 144..4320) return value
        }
        return 0
    }

    internal fun parseByteSize(text: String): Long? {
        SIZE_GB_PATTERN.find(text)?.let { match ->
            val amount = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
            return (amount * 1024 * 1024 * 1024).toLong()
        }
        SIZE_MB_PATTERN.find(text)?.let { match ->
            val amount = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
            return (amount * 1024 * 1024).toLong()
        }
        return null
    }

    private val FOUR_K_PATTERN = Regex("""(?<!\d)(4k|2160p?)(?!\d)""", RegexOption.IGNORE_CASE)
    private val HEIGHT_PATTERN = Regex("""(?<!\d)(360|480|540|576|720|1080|1440|2160)\s*p(?!\d)""", RegexOption.IGNORE_CASE)
    private val SIZE_GB_PATTERN = Regex("""(\d+(?:[.,]\d+)?)\s*gb""", RegexOption.IGNORE_CASE)
    private val SIZE_MB_PATTERN = Regex("""(\d+(?:[.,]\d+)?)\s*mb""", RegexOption.IGNORE_CASE)
    private val CAM_PATTERN = Regex("""\b(cam|hdcam|ts|telesync|scr|screener)\b""", RegexOption.IGNORE_CASE)
    private val TELESYNC_PATTERN = Regex("""\b(hdts|dvdscr)\b""", RegexOption.IGNORE_CASE)
    private val PORTUGUESE_DUB_PATTERN = Regex(
        """\b(dublado|dub|dubbed|portugu[eê]s|portuguese|pt-?br|audio\.?pt|\[pt\]|\(pt\)|multi\.?pt)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val PORTUGUESE_SUB_ONLY_PATTERN = Regex(
        """\b(legendado|legenda|subtitulado|sub\.?pt|pt\.?sub)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val ENGLISH_ONLY_AUDIO_PATTERN = Regex(
        """\b(english|ingl[eê]s|en-?us|audio\.?en|dual\.?audio)\b""",
        RegexOption.IGNORE_CASE,
    )
}