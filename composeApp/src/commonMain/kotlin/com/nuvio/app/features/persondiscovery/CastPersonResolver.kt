package com.nuvio.app.features.persondiscovery

import com.nuvio.app.features.tmdb.TmdbMetadataService

/**
 * Resolves cast/crew names to TMDB person ids (BestCine-TV `pessoa.c` style) and opens filmography via [PersonDetailScreen].
 */
object CastPersonResolver {

    private val cache = mutableMapOf<String, Int?>()

    suspend fun resolveTmdbPersonId(
        name: String,
        releaseYear: Int? = null,
        preferCrewDepartment: Boolean = false,
    ): Int? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val cacheKey = buildString {
            append(trimmed.lowercase())
            append('|')
            append(releaseYear ?: 0)
            append('|')
            append(preferCrewDepartment)
        }
        if (cache.containsKey(cacheKey)) return cache[cacheKey]

        val resolved = TmdbMetadataService.searchPersonId(
            query = trimmed,
            releaseYear = releaseYear,
            preferCrewDepartment = preferCrewDepartment,
        )
        cache[cacheKey] = resolved
        return resolved
    }

    internal fun pickBestSearchMatch(
        query: String,
        results: List<PersonSearchHit>,
        preferCrewDepartment: Boolean,
    ): Int? {
        if (results.isEmpty()) return null
        val normalizedQuery = normalizePersonName(query)
        val scored = results
            .filter { it.id > 0 && it.name.isNotBlank() }
            .map { hit ->
                val normalizedName = normalizePersonName(hit.name)
                var score = 0
                when {
                    normalizedName == normalizedQuery -> score += 100
                    normalizedName.startsWith(normalizedQuery) || normalizedQuery.startsWith(normalizedName) -> score += 60
                    normalizedQuery.split(' ').all { token -> token.length > 1 && normalizedName.contains(token) } -> score += 40
                    else -> score += 10
                }
                score += (hit.popularity / 10.0).toInt().coerceAtMost(30)
                val department = hit.knownForDepartment?.lowercase().orEmpty()
                if (preferCrewDepartment) {
                    if (department.contains("direct") || department.contains("writ") || department.contains("creat")) {
                        score += 25
                    }
                } else if (department.contains("act")) {
                    score += 20
                }
                hit to score
            }
            .sortedByDescending { it.second }
        return scored.firstOrNull { it.second >= 40 }?.first?.id
            ?: scored.maxByOrNull { it.second }?.first?.id
    }

    private fun normalizePersonName(value: String): String =
        value.trim().lowercase()
            .replace(Regex("[^a-z0-9\\s]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
}