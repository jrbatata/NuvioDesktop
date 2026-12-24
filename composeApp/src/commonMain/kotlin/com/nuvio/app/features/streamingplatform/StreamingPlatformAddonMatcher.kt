package com.nuvio.app.features.streamingplatform

import com.nuvio.app.features.home.HomeCatalogDefinition

fun matchingAddonCatalogsForPlatform(
    platform: StreamingPlatformDefinition,
    definitions: List<HomeCatalogDefinition>,
): List<HomeCatalogDefinition> {
    if (platform.addonKeywords.isEmpty()) return emptyList()
    return definitions
        .filter { definition -> definition.matchesPlatform(platform) }
        .distinctBy { it.key }
}

internal fun HomeCatalogDefinition.matchesPlatform(platform: StreamingPlatformDefinition): Boolean {
    val haystack = listOf(catalogName, addonName, defaultTitle, catalogId)
        .joinToString(" ")
        .lowercase()
    return platform.addonKeywords.any { keyword ->
        keyword.isNotBlank() && haystack.contains(keyword.lowercase())
    }
}