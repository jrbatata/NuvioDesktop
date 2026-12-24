package com.nuvio.app.features.streamingplatform

import com.nuvio.app.features.home.HomeCatalogDefinition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StreamingPlatformAddonMatcherTest {
    private val netflix = StreamingPlatformCatalog.first { it.id == StreamingPlatformId.Netflix }

    @Test
    fun matchesCatalogOrAddonNameKeywords() {
        val definitions = listOf(
            definition(catalogName = "Netflix Top 10", addonName = "Cinemeta"),
            definition(catalogName = "Popular", addonName = "Netflix Brasil"),
            definition(catalogName = "Trending", addonName = "Torrentio"),
        )
        val matches = matchingAddonCatalogsForPlatform(netflix, definitions)
        assertEquals(2, matches.size)
        assertTrue(matches.any { it.catalogName == "Netflix Top 10" })
        assertTrue(matches.any { it.addonName == "Netflix Brasil" })
    }

    private fun definition(
        catalogName: String,
        addonName: String,
    ): HomeCatalogDefinition = HomeCatalogDefinition(
        key = "$addonName:$catalogName",
        defaultTitle = catalogName,
        catalogName = catalogName,
        addonName = addonName,
        manifestUrl = "https://example.test/manifest.json",
        type = "movie",
        catalogId = "top",
        supportsPagination = false,
        descriptorSignature = "sig",
    )
}