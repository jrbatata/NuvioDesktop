package com.nuvio.app.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.nuvio.app.controller.ControllerFocusZone
import com.nuvio.app.controller.controllerFocusable
import com.nuvio.app.features.settings.NavBarStyle
import com.nuvio.app.features.streamingplatform.StreamingPlatformDefinition
import com.nuvio.app.features.streamingplatform.StreamingPlatformId
import com.nuvio.app.features.streamingplatform.logo
import com.nuvio.app.features.streamingplatform.logoSize
import org.jetbrains.compose.resources.painterResource

internal val DesktopNavLabelExpansion = 64.dp

/** Vertical space the floating bar takes; screens that are not full-bleed pad by this. */
internal val DesktopTopMenuHeight = 72.dp

private val GlassFill = Color(0xD91A1D24)
private val GlassBorder = Color(0x1FFFFFFF)
private val MenuFill = Color(0xF21A1D24)
private val SelectedFill = Color(0x2EFFFFFF)
private val FocusedFill = Color(0xFFE5E5EA)
private val OnFocusedFill = Color.Black
private val IdleContent = Color(0xFFD1D1D6)
private val IdleLogo = Color(0xFF8E8E93)

/** One entry of the menu that opens from the avatar. */
internal data class DesktopMenuEntry(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean = false,
    val onClick: () -> Unit,
)

internal data class DesktopTopMenuState(
    val homeSelected: Boolean,
    val searchSelected: Boolean,
    val selectedPlatform: StreamingPlatformId?,
    /** The current screen lives in the avatar menu (library, calendar, settings...). */
    val profileSelected: Boolean,
)

internal data class DesktopTopMenuLabels(
    val home: String,
    val search: String,
    val hubs: String,
    val profile: String,
)

/**
 * The desktop's only navigation: Home, Search, Hubs and the avatar, in the TV's glass pill.
 * Unlike on TV it never hides, so there is no side rail to fall back to.
 */
@Composable
internal fun DesktopTopMenu(
    state: DesktopTopMenuState,
    labels: DesktopTopMenuLabels,
    platforms: List<StreamingPlatformDefinition>,
    profileEntries: List<DesktopMenuEntry>,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onPlatformSelected: (StreamingPlatformDefinition) -> Unit,
    modifier: Modifier = Modifier,
    showScrim: Boolean = true,
    avatar: @Composable () -> Unit,
) {
    var hubsOpen by remember { mutableStateOf(false) }
    var profileOpen by remember { mutableStateOf(false) }
    val background = MaterialTheme.nuvio.colors.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(DesktopTopMenuHeight)
            // Keeps the pill legible over bright artwork.
            .then(
                if (showScrim) {
                    Modifier.background(
                        Brush.verticalGradient(listOf(background.copy(alpha = 0.9f), Color.Transparent)),
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .nuvioTrackTopBarFocus()
                .background(GlassFill, CircleShape)
                .border(1.dp, GlassBorder, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopMenuTab(id = "top_nav_home", label = labels.home, selected = state.homeSelected, onClick = onHome)
            TopMenuTab(id = "top_nav_search", label = labels.search, selected = state.searchSelected, onClick = onSearch)
            Box {
                TopMenuTab(
                    id = "top_nav_hubs",
                    label = labels.hubs,
                    selected = state.selectedPlatform != null,
                    onClick = { hubsOpen = true },
                    trailing = Icons.Rounded.KeyboardArrowDown,
                )
                if (hubsOpen) {
                    TopMenuPopup(width = 188.dp, onDismiss = { hubsOpen = false }) {
                        platforms.forEach { platform ->
                            HubRow(
                                platform = platform,
                                selected = platform.id == state.selectedPlatform,
                                onClick = {
                                    hubsOpen = false
                                    onPlatformSelected(platform)
                                },
                            )
                        }
                    }
                }
            }
            Box {
                TopMenuButton(
                    id = "top_nav_settings",
                    label = labels.profile,
                    selected = state.profileSelected || profileOpen,
                    onClick = { profileOpen = true },
                    modifier = Modifier.size(36.dp),
                ) { avatar() }
                if (profileOpen) {
                    TopMenuPopup(width = 220.dp, onDismiss = { profileOpen = false }) {
                        profileEntries.forEach { entry ->
                            ProfileMenuRow(
                                entry = entry,
                                onClick = {
                                    profileOpen = false
                                    entry.onClick()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopMenuTab(
    id: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    trailing: ImageVector? = null,
) {
    TopMenuButton(id = id, label = label, selected = selected, onClick = onClick) { content ->
        Row(
            modifier = Modifier.height(36.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = content,
                maxLines = 1,
            )
            if (trailing != null) {
                Icon(trailing, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Shared look of everything in the bar: one fill per state, hover and keyboard focus read the same. */
@Composable
private fun TopMenuButton(
    id: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = CircleShape,
    zone: ControllerFocusZone? = ControllerFocusZone.Navigation,
    content: @Composable BoxScope.(contentColor: Color) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val active = hovered || focused
    Box(
        modifier = modifier
            .controllerFocusable(id = id, zone = zone, shape = shape, selectLabel = label, onSelect = onClick)
            .clip(shape)
            .background(
                when {
                    active -> FocusedFill
                    selected -> SelectedFill
                    else -> Color.Transparent
                },
            )
            .semantics {
                contentDescription = label
                role = Role.Tab
                this.selected = selected
            }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content(
            when {
                active -> OnFocusedFill
                selected -> Color.White
                else -> IdleContent
            },
        )
    }
}

@Composable
private fun TopMenuPopup(
    width: Dp,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val offset = with(LocalDensity.current) { 48.dp.roundToPx() }
    Popup(
        alignment = Alignment.TopCenter,
        offset = IntOffset(0, offset),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .width(width)
                .background(MenuFill, RoundedCornerShape(20.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) { content() }
    }
}

@Composable
private fun HubRow(
    platform: StreamingPlatformDefinition,
    selected: Boolean,
    onClick: () -> Unit,
) {
    TopMenuButton(
        id = "top_nav_hub_${platform.id.routeSlug}",
        label = platform.displayName,
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
    ) { color ->
        // One ink per state: black on the light pill, white when current, grey otherwise.
        Box(Modifier.height(44.dp), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(platform.id.logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(if (color == IdleContent) IdleLogo else color),
                modifier = Modifier.size(platform.id.logoSize * 1.2f),
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(entry: DesktopMenuEntry, onClick: () -> Unit) {
    TopMenuButton(
        id = "top_nav_menu_${entry.label}",
        label = entry.label,
        selected = entry.selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
    ) { color ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(entry.icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(
                text = entry.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = color,
                maxLines = 1,
            )
        }
    }
}

internal fun desktopNavigationLabelFraction(
    style: NavBarStyle,
    isHomeSelected: Boolean,
    isHeroEnabled: Boolean,
    isHovered: Boolean,
    profileSwitcherOpen: Boolean,
    isScrolledAwayFromTop: Boolean,
): Float = when (style) {
    NavBarStyle.EXPANDED -> 1f
    NavBarStyle.COMPACT -> 0f
    else -> when {
        isHovered || profileSwitcherOpen -> 1f
        isHomeSelected && isHeroEnabled -> 0f
        isHomeSelected && isScrolledAwayFromTop -> 0f
        else -> 1f
    }
}
