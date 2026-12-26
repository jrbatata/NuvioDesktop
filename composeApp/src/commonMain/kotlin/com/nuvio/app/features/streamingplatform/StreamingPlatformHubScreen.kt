package com.nuvio.app.features.streamingplatform

import androidx.compose.runtime.mutableIntStateOf
import com.nuvio.app.isDesktop
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.poster.CustomPosterScreen
import com.nuvio.app.core.poster.CustomPosterUrlRepository
import com.nuvio.app.core.poster.withCustomPosterUrls
import com.nuvio.app.core.ui.NuvioBackButton
import com.nuvio.app.features.addons.AddonRepository
import com.nuvio.app.features.addons.enabledAddons
import com.nuvio.app.features.catalog.CatalogTarget
import com.nuvio.app.features.details.TmdbEntityBrowseScreen
import com.nuvio.app.features.home.HomeCatalogDefinition
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.buildHomeCatalogDefinitions
import com.nuvio.app.features.tmdb.TmdbEntityBrowseData
import com.nuvio.app.features.tmdb.TmdbEntityKind
import com.nuvio.app.features.tmdb.TmdbMetadataService
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.streaming_platform_addon_catalogs_title
import nuvio.composeapp.generated.resources.streaming_platform_tmdb_disabled
import org.jetbrains.compose.resources.stringResource

private sealed interface PlatformHubBrowseState {
    data object Loading : PlatformHubBrowseState
    data class Ready(val data: TmdbEntityBrowseData) : PlatformHubBrowseState
    data class Error(val message: String) : PlatformHubBrowseState
}

@Composable
fun StreamingPlatformHubScreen(
    platform: StreamingPlatformDefinition,
    onBack: () -> Unit,
    onOpenMeta: (MetaPreview) -> Unit,
    onOpenAddonCatalog: (title: String, subtitle: String, target: CatalogTarget.Addon) -> Unit,
    modifier: Modifier = Modifier,
) {
    val watchRegion = remember { resolveStreamingPlatformWatchRegion() }
    var browseState by remember(platform.id) {
        mutableStateOf<PlatformHubBrowseState>(PlatformHubBrowseState.Loading)
    }
    val addonUiState by remember {
        AddonRepository.initialize()
        AddonRepository.uiState
    }.collectAsStateWithLifecycle()
    val addonCatalogs = remember(addonUiState.addons, platform.id) {
        matchingAddonCatalogsForPlatform(
            platform,
            buildHomeCatalogDefinitions(addonUiState.addons.enabledAddons()),
        )
    }
    val tmdbDisabledMessage = stringResource(Res.string.streaming_platform_tmdb_disabled)

    var attempt by remember(platform.id) { mutableIntStateOf(0) }

    LaunchedEffect(platform.id, watchRegion, attempt) {
        browseState = PlatformHubBrowseState.Loading
        val settings = TmdbSettingsRepository.snapshot()
        if (!settings.enabled) {
            browseState = PlatformHubBrowseState.Error(tmdbDisabledMessage)
            return@LaunchedEffect
        }
        val data = TmdbMetadataService.fetchWatchProviderBrowse(
            watchProviderIds = platform.watchProviderIds,
            platformName = platform.displayName,
            watchRegion = watchRegion,
        )
        browseState = if (data != null) {
            CustomPosterUrlRepository.ensureLoaded()
            val pattern = CustomPosterUrlRepository.patternForScreen(CustomPosterScreen.DETAILS)
            PlatformHubBrowseState.Ready(data.withCustomPosterUrls(pattern))
        } else {
            PlatformHubBrowseState.Error(tmdbDisabledMessage)
        }
    }

    if (isDesktop) {
        val catalogStrip: (@Composable () -> Unit)? = if (addonCatalogs.isEmpty()) null else {
            {
                PlatformAddonCatalogStrip(
                    platformName = platform.displayName,
                    addonCatalogs = addonCatalogs,
                    onOpenAddonCatalog = onOpenAddonCatalog,
                )
            }
        }
        when (val state = browseState) {
            PlatformHubBrowseState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is PlatformHubBrowseState.Error -> DesktopHubEmpty(
                platform = platform,
                message = state.message.takeUnless { TmdbSettingsRepository.snapshot().enabled },
                onRetry = { attempt++ },
                addonCatalogs = catalogStrip,
                modifier = modifier,
            )
            is PlatformHubBrowseState.Ready -> DesktopHubContent(
                platform = platform,
                rails = state.data.rails,
                onOpenMeta = onOpenMeta,
                addonCatalogs = catalogStrip,
                modifier = modifier,
            )
        }
        return
    }

    when (val state = browseState) {
        PlatformHubBrowseState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is PlatformHubBrowseState.Error -> {
            PlatformHubFallbackContent(
                platform = platform,
                addonCatalogs = addonCatalogs,
                message = state.message,
                onBack = onBack,
                onOpenAddonCatalog = onOpenAddonCatalog,
                modifier = modifier,
            )
        }
        is PlatformHubBrowseState.Ready -> {
            Column(modifier = modifier.fillMaxSize()) {
                if (addonCatalogs.isNotEmpty()) {
                    PlatformAddonCatalogStrip(
                        platformName = platform.displayName,
                        addonCatalogs = addonCatalogs,
                        onOpenAddonCatalog = onOpenAddonCatalog,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                TmdbEntityBrowseScreen(
                    entityKind = TmdbEntityKind.COMPANY,
                    entityId = platform.tmdbWatchProviderId,
                    entityName = platform.displayName,
                    sourceType = "tv",
                    onBack = onBack,
                    onOpenMeta = onOpenMeta,
                    prefetchedData = state.data,
                    indicateStreamAvailability = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlatformAddonCatalogStrip(
    platformName: String,
    addonCatalogs: List<HomeCatalogDefinition>,
    onOpenAddonCatalog: (title: String, subtitle: String, target: CatalogTarget.Addon) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.streaming_platform_addon_catalogs_title, platformName),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            addonCatalogs.forEach { definition ->
                OutlinedButton(
                    onClick = {
                        onOpenAddonCatalog(
                            definition.titleFor(showCatalogType = true),
                            definition.addonName,
                            CatalogTarget.Addon(
                                manifestUrl = definition.manifestUrl,
                                contentType = definition.type,
                                catalogId = definition.catalogId,
                                genre = definition.genre,
                                supportsPagination = definition.supportsPagination,
                            ),
                        )
                    },
                ) {
                    Text(text = definition.catalogName)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun PlatformHubFallbackContent(
    platform: StreamingPlatformDefinition,
    addonCatalogs: List<HomeCatalogDefinition>,
    message: String,
    onBack: () -> Unit,
    onOpenAddonCatalog: (title: String, subtitle: String, target: CatalogTarget.Addon) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NuvioBackButton(onClick = onBack)
        StreamingPlatformLogo(platform = platform, height = 28.dp, maxWidth = 160.dp)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (addonCatalogs.isNotEmpty()) {
            PlatformAddonCatalogStrip(
                platformName = platform.displayName,
                addonCatalogs = addonCatalogs,
                onOpenAddonCatalog = onOpenAddonCatalog,
            )
        }
    }
}