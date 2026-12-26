package com.nuvio.app.features.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.unit.dp
import com.nuvio.app.controller.LocalIsControllerNavigationActive
import com.nuvio.app.core.ui.LocalPosterCardStyleUiState
import com.nuvio.app.core.ui.NuvioShelfSection
import com.nuvio.app.core.ui.NuvioTheme
import com.nuvio.app.core.ui.PosterCardStyleUiState
import com.nuvio.app.features.home.components.HomePosterCard
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals

class GrownCardTest {
    @get:Rule
    val compose = createComposeRule()

    private fun bounds(tag: String): Rect = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    @Test
    fun landscapeCardGrowsBothWaysAndTheRowKeepsItsPlace() {
        val style = PosterCardStyleUiState(hoverPreviewOpenDelayMillis = 300, hideLabelsEnabled = true, reduceAnimations = false)
        compose.setContent {
            NuvioTheme {
                CompositionLocalProvider(
                    LocalIsControllerNavigationActive provides false,
                    LocalPosterCardStyleUiState provides style,
                ) {
                    Column(Modifier.size(1400.dp, 900.dp)) {
                        NuvioShelfSection(title = "Row", entries = listOf("a", "b", "c"), key = { it }) { id ->
                            HomePosterCard(
                                item = MetaPreview(id, "movie", id),
                                modifier = Modifier.testTag(id),
                                useLandscapeBackdropMode = true,
                                onClick = {},
                            )
                        }
                        Spacer(Modifier.fillMaxWidth().height(10.dp).testTag("below"))
                    }
                }
            }
        }
        compose.waitForIdle()
        val small = bounds("a")
        val below = bounds("below").top

        compose.onNodeWithTag("a").performMouseInput { enter(center) }
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val grown = bounds("a")
        assertEquals(small.width * 1.5f, grown.width, 3f)
        assertEquals(small.height * 1.5f, grown.height, 3f)
        assertEquals(grown.center.y, bounds("b").center.y, 2f)
        val pushed = bounds("below").top
        assertEquals(below + small.height * 0.5f, pushed, 3f)

        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("a").performMouseInput { exit() }
        compose.onNodeWithTag("b").performMouseInput { enter(center) }
        repeat(60) {
            compose.mainClock.advanceTimeBy(16)
            assertEquals(pushed, bounds("below").top, 3f)
        }
        compose.onNodeWithTag("b").performMouseInput { exit() }
        compose.mainClock.advanceTimeBy(2_000)
        assertEquals(below, bounds("below").top, 2f)
    }
}
