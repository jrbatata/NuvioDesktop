package com.nuvio.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nuvio.app.CatalogLaunchStore
import com.nuvio.app.features.catalog.CatalogLaunch
import com.nuvio.app.features.catalog.CatalogTarget
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.streamingplatform.StreamingPlatformHubScreen
import com.nuvio.app.features.streamingplatform.streamingPlatformForSlug
import com.nuvio.app.navigation.CatalogRoute
import com.nuvio.app.navigation.NuvioNavigator
import com.nuvio.app.navigation.StreamingPlatformRoute
import com.nuvio.app.navigation.rememberGuardedPopBackStack
import com.nuvio.app.navigation.rememberOpenMeta

@Composable
internal fun StreamingPlatformDestination(
    route: StreamingPlatformRoute,
    navController: NuvioNavigator,
) {
    val onBack = rememberGuardedPopBackStack(navController, route)
    val platform = streamingPlatformForSlug(route.platformSlug)
    if (platform == null) {
        onBack()
        return
    }
    val onOpenMeta = rememberOpenMeta(navController)
    StreamingPlatformHubScreen(
        platform = platform,
        onBack = onBack,
        onOpenMeta = onOpenMeta,
        onOpenAddonCatalog = { title, subtitle, target ->
            val launchId = CatalogLaunchStore.put(
                CatalogLaunch(
                    title = title,
                    subtitle = subtitle,
                    target = target,
                ),
            )
            navController.navigate(
                CatalogRoute(
                    launchId = launchId,
                    title = title,
                    subtitle = subtitle,
                ),
            )
        },
        modifier = Modifier.fillMaxSize(),
    )
}