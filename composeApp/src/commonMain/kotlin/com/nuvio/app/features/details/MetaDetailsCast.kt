package com.nuvio.app.features.details

/**
 * Builds the horizontal "cast" row: TMDB-enriched cast (includes creators/directors when available)
 * plus string-only directors/writers from addon meta when they are not already listed.
 */
internal fun MetaDetails.castForPersonBrowsing(
    directorRoleLabel: String,
    writerRoleLabel: String,
): List<MetaPerson> {
    if (cast.isNotEmpty()) return cast

    val merged = linkedMapOf<String, MetaPerson>()
    fun put(person: MetaPerson) {
        val key = person.name.trim().lowercase()
        if (key.isEmpty()) return
        val existing = merged[key]
        merged[key] = when {
            existing == null -> person
            existing.tmdbId == null && person.tmdbId != null -> person.copy(role = existing.role ?: person.role)
            else -> existing.copy(
                tmdbId = existing.tmdbId ?: person.tmdbId,
                photo = existing.photo ?: person.photo,
                role = existing.role ?: person.role,
            )
        }
    }

    director.forEach { name ->
        put(MetaPerson(name = name.trim(), role = directorRoleLabel))
    }
    writer.forEach { name ->
        put(MetaPerson(name = name.trim(), role = writerRoleLabel))
    }
    return merged.values.toList()
}

internal fun MetaDetails.primaryReleaseYear(): Int? =
    releaseInfo?.trim()?.take(4)?.toIntOrNull()?.takeIf { it in 1888..2100 }