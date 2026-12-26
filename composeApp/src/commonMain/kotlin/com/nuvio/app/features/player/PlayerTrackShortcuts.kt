package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.player_shortcut_dubbed
import nuvio.composeapp.generated.resources.player_shortcut_original
import nuvio.composeapp.generated.resources.player_shortcut_subtitled
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Subtitle side of a shortcut: an embedded track, an addon file, or nothing. */
internal sealed interface ShortcutSubtitle {
    data object Off : ShortcutSubtitle
    data class Embedded(val index: Int) : ShortcutSubtitle
    data class Addon(val subtitle: AddonSubtitle) : ShortcutSubtitle
}

internal enum class TrackShortcutKind { Original, Dubbed, Subtitled }

/** One press that sets audio and subtitles together. */
internal data class TrackShortcut(
    val kind: TrackShortcutKind,
    val language: String,
    val audioIndex: Int,
    val subtitle: ShortcutSubtitle,
    val selected: Boolean,
)

private const val MAX_SHORTCUTS = 3

private fun baseLanguage(language: String?): String? =
    normalizeLanguageCode(language)
        ?.substringBefore('-')
        ?.substringBefore('_')
        ?.takeIf { it.length in 2..3 && it !in setOf("und", "mis", "mul", "zxx", "unk") }

/**
 * Builds the shortcuts this title can actually offer, in the order original, dubbed,
 * subtitled. A single option is no choice, so fewer than two returns nothing.
 */
internal fun buildTrackShortcuts(
    audioTracks: List<AudioTrack>,
    subtitleTracks: List<SubtitleTrack>,
    addonSubtitles: List<AddonSubtitle>,
    originalLanguage: String?,
    preferredLanguages: List<String>,
    selectedAudioIndex: Int,
    selectedSubtitleIndex: Int,
    selectedAddonSubtitle: AddonSubtitle?,
): List<TrackShortcut> {
    if (audioTracks.isEmpty()) return emptyList()

    fun audioFor(language: String): AudioTrack? {
        val matches = audioTracks.filter { baseLanguage(it.language) == language }
        return matches.firstOrNull { it.index == selectedAudioIndex } ?: matches.firstOrNull()
    }

    fun subtitleFor(language: String): ShortcutSubtitle? =
        subtitleTracks.firstOrNull { !it.isForced && baseLanguage(it.language) == language }
            ?.let { ShortcutSubtitle.Embedded(it.index) }
            ?: addonSubtitles.firstOrNull { baseLanguage(it.language) == language }
                ?.let { ShortcutSubtitle.Addon(it) }

    fun isSelected(audioIndex: Int, language: String, subtitle: ShortcutSubtitle): Boolean {
        if (audioIndex != selectedAudioIndex) return false
        return when (subtitle) {
            ShortcutSubtitle.Off -> selectedAddonSubtitle == null && selectedSubtitleIndex < 0
            // Any subtitle in the language counts, not only the one the shortcut would pick.
            else -> baseLanguage(
                selectedAddonSubtitle?.language
                    ?: subtitleTracks.firstOrNull { it.index == selectedSubtitleIndex }?.language,
            ) == language
        }
    }

    // With no known original, a title with a single audio language is taken as original.
    val original = baseLanguage(originalLanguage)?.takeIf { audioFor(it) != null }
        ?: audioTracks.map { baseLanguage(it.language) }.distinct().singleOrNull()
    val preferred = preferredLanguages.mapNotNull(::baseLanguage).distinct()

    fun shortcut(kind: TrackShortcutKind, language: String, audio: AudioTrack, subtitle: ShortcutSubtitle) =
        TrackShortcut(kind, language, audio.index, subtitle, isSelected(audio.index, language, subtitle))

    val originalShortcut = original?.let { language ->
        audioFor(language)?.let { shortcut(TrackShortcutKind.Original, language, it, ShortcutSubtitle.Off) }
    }
    val dubbed = preferred.filter { it != original }.mapNotNull { language ->
        audioFor(language)?.let { shortcut(TrackShortcutKind.Dubbed, language, it, ShortcutSubtitle.Off) }
    }
    val subtitledAudio = original?.let(::audioFor)
        ?: audioTracks.firstOrNull { it.index == selectedAudioIndex }
        ?: audioTracks.first()
    val subtitled = preferred.mapNotNull { language ->
        subtitleFor(language)?.let { shortcut(TrackShortcutKind.Subtitled, language, subtitledAudio, it) }
    }

    val picked = (listOfNotNull(originalShortcut) + dubbed.take(1) + subtitled).take(MAX_SHORTCUTS)
    return if (picked.size < 2) emptyList() else picked
}

internal fun PlayerScreenRuntime.trackShortcuts(): List<TrackShortcut> = buildTrackShortcuts(
    audioTracks = serverAudioTracks.ifEmpty { audioTracks },
    subtitleTracks = availableSubtitleTracks,
    addonSubtitles = visibleAddonSubtitles,
    originalLanguage = contentLanguage,
    preferredLanguages = preferredAudioLanguageTargets +
        preferredSubtitleTargetsForSettings(playerSettingsUiState) +
        DeviceLanguagePreferences.preferredLanguageCodes(),
    selectedAudioIndex = serverAudioTracks.firstOrNull { it.isSelected }?.index ?: selectedAudioIndex,
    selectedSubtitleIndex = serverSubtitleTracks.firstOrNull { it.isSelected }?.index ?: selectedSubtitleIndex,
    selectedAddonSubtitle = selectedAddonSubtitle.takeIf { useCustomSubtitles },
)

internal fun PlayerScreenRuntime.applyTrackShortcut(shortcut: TrackShortcut) {
    if (serverAudioTracks.isNotEmpty()) {
        if (serverAudioTracks.none { it.isSelected && it.index == shortcut.audioIndex }) {
            selectServerAudioTrack(shortcut.audioIndex)
        }
    } else {
        selectedAudioIndex = shortcut.audioIndex
        persistAudioPreference(audioTracks.firstOrNull { it.index == shortcut.audioIndex })
        playerController?.selectAudioTrack(shortcut.audioIndex)
    }
    when (val subtitle = shortcut.subtitle) {
        ShortcutSubtitle.Off -> selectBuiltInSubtitleByUser(-1)
        is ShortcutSubtitle.Embedded -> selectBuiltInSubtitleByUser(subtitle.index)
        is ShortcutSubtitle.Addon -> selectAddonSubtitleByUser(subtitle.subtitle)
    }
}

@Composable
internal fun TrackShortcut.toControlItem(): PlayerControlTrackShortcut = PlayerControlTrackShortcut(
    label = when (kind) {
        TrackShortcutKind.Original -> stringResource(Res.string.player_shortcut_original)
        TrackShortcutKind.Dubbed -> languagePhrase(Res.string.player_shortcut_dubbed, language)
        TrackShortcutKind.Subtitled -> languagePhrase(Res.string.player_shortcut_subtitled, language)
    },
    selected = selected,
)

/** "Dublado em português": the language only keeps its capital where it opens the phrase. */
@Composable
private fun languagePhrase(template: StringResource, language: String): String {
    // The region says nothing here: "Português (Portugal)" reads as "português".
    val name = languageLabelForCode(language).substringBefore(" (")
    val phrase = stringResource(template, name)
    return if (phrase.startsWith(name)) phrase else stringResource(template, name.replaceFirstChar(Char::lowercase))
}
