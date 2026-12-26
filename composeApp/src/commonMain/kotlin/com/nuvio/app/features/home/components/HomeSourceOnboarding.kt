package com.nuvio.app.features.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import com.nuvio.app.controller.controllerFocusable
import com.nuvio.app.isDesktop
import kotlinx.coroutines.delay
import nuvio.composeapp.generated.resources.source_setup_title
import nuvio.composeapp.generated.resources.source_setup_addon
import nuvio.composeapp.generated.resources.source_setup_addon_body
import nuvio.composeapp.generated.resources.source_setup_plugin
import nuvio.composeapp.generated.resources.source_setup_plugin_body
import nuvio.composeapp.generated.resources.source_setup_server
import nuvio.composeapp.generated.resources.source_setup_refresh
import nuvio.composeapp.generated.resources.source_setup_refreshed
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.NuvioInputField
import com.nuvio.app.core.ui.NuvioPrimaryButton
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.addons.AddAddonResult
import com.nuvio.app.features.addons.AddonRepository
import com.nuvio.app.features.addons.TrackingAddonConsentDialog
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_back
import nuvio.composeapp.generated.resources.addons_error_enter_url
import nuvio.composeapp.generated.resources.addons_input_placeholder
import nuvio.composeapp.generated.resources.addons_install_button
import nuvio.composeapp.generated.resources.home_onboarding_addon_body
import nuvio.composeapp.generated.resources.home_onboarding_addon_title
import nuvio.composeapp.generated.resources.home_onboarding_choose_addon
import nuvio.composeapp.generated.resources.home_onboarding_choose_addon_body
import nuvio.composeapp.generated.resources.home_onboarding_choose_server
import nuvio.composeapp.generated.resources.home_onboarding_choose_server_body
import nuvio.composeapp.generated.resources.home_onboarding_eyebrow
import nuvio.composeapp.generated.resources.home_onboarding_server_action
import nuvio.composeapp.generated.resources.home_onboarding_server_body
import nuvio.composeapp.generated.resources.home_onboarding_server_title
import nuvio.composeapp.generated.resources.home_onboarding_step
import nuvio.composeapp.generated.resources.home_onboarding_subtitle
import nuvio.composeapp.generated.resources.home_onboarding_title
import org.jetbrains.compose.resources.stringResource

/** Opens the plugin settings; null where the app has no plugins. */
val LocalOpenPlugins = staticCompositionLocalOf<(() -> Unit)?> { null }

private enum class HomeOnboardingStep {
    Choose,
    Addon,
    Server,
}

@Composable
fun HomeSourceOnboarding(
    modifier: Modifier = Modifier,
    onConnectServer: () -> Unit = {},
) {
    val tokens = MaterialTheme.nuvio
    val coroutineScope = rememberCoroutineScope()
    val pendingTrackingConsent by AddonRepository.pendingTrackingConsent.collectAsStateWithLifecycle()
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var addonUrl by rememberSaveable { mutableStateOf("") }
    var formMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var installing by remember { mutableStateOf(false) }
    val enterUrlMessage = stringResource(Res.string.addons_error_enter_url)
    val step = HomeOnboardingStep.entries[stepIndex.coerceIn(0, HomeOnboardingStep.entries.lastIndex)]

    if (isDesktop && step == HomeOnboardingStep.Choose) {
        DesktopSourceChoice(
            onAddon = { stepIndex = HomeOnboardingStep.Addon.ordinal },
            onServer = { stepIndex = HomeOnboardingStep.Server.ordinal },
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        if (!isDesktop) {
        Text(
            text = stringResource(Res.string.home_onboarding_eyebrow),
            style = MaterialTheme.typography.labelMedium,
            color = tokens.colors.textMuted,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(Res.string.home_onboarding_title),
            style = MaterialTheme.typography.displayLarge,
            color = tokens.colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(Res.string.home_onboarding_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(
                Res.string.home_onboarding_step,
                if (step == HomeOnboardingStep.Choose) 1 else 2,
                2,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.colors.textMuted,
        )
        Spacer(modifier = Modifier.height(24.dp))
        }

        when (step) {
            HomeOnboardingStep.Choose -> {
                OnboardingChoiceCard(
                    title = stringResource(Res.string.home_onboarding_choose_addon),
                    body = stringResource(Res.string.home_onboarding_choose_addon_body),
                    onClick = { stepIndex = HomeOnboardingStep.Addon.ordinal },
                )
                Spacer(modifier = Modifier.height(12.dp))
                OnboardingChoiceCard(
                    title = stringResource(Res.string.home_onboarding_choose_server),
                    body = stringResource(Res.string.home_onboarding_choose_server_body),
                    onClick = { stepIndex = HomeOnboardingStep.Server.ordinal },
                )
            }

            HomeOnboardingStep.Addon -> {
                Text(
                    text = stringResource(Res.string.home_onboarding_addon_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = tokens.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.home_onboarding_addon_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                NuvioInputField(
                    value = addonUrl,
                    onValueChange = {
                        addonUrl = it
                        formMessage = null
                    },
                    placeholder = stringResource(Res.string.addons_input_placeholder),
                )
                formMessage?.let { message ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                NuvioPrimaryButton(
                    text = stringResource(Res.string.addons_install_button),
                    enabled = addonUrl.isNotBlank() && !installing,
                    onClick = {
                        val requestedUrl = addonUrl.trim()
                        if (requestedUrl.isBlank()) {
                            formMessage = enterUrlMessage
                            return@NuvioPrimaryButton
                        }
                        installing = true
                        formMessage = null
                        coroutineScope.launch {
                            when (val result = AddonRepository.addAddon(requestedUrl)) {
                                is AddAddonResult.Success -> addonUrl = ""
                                is AddAddonResult.TrackingConsentRequired -> {
                                    AddonRepository.requestTrackingConsent(result.manifest)
                                }
                                is AddAddonResult.Error -> formMessage = result.message
                            }
                            installing = false
                        }
                    },
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OnboardingBackLink(onClick = { stepIndex = HomeOnboardingStep.Choose.ordinal })
                    if (isDesktop) RefreshSourcesButton()
                }
            }

            HomeOnboardingStep.Server -> {
                Text(
                    text = stringResource(Res.string.home_onboarding_server_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = tokens.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.home_onboarding_server_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                NuvioPrimaryButton(
                    text = stringResource(Res.string.home_onboarding_server_action),
                    onClick = onConnectServer,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OnboardingBackLink(onClick = { stepIndex = HomeOnboardingStep.Choose.ordinal })
            }
        }
    }

    val trackingConsentManifest = pendingTrackingConsent
    if (trackingConsentManifest != null) {
        TrackingAddonConsentDialog(
            manifest = trackingConsentManifest,
            onInstall = {
                coroutineScope.launch {
                    AddonRepository.installWithTrackingConsent(trackingConsentManifest)
                }
            },
            onDismiss = AddonRepository::dismissTrackingConsent,
        )
    }
}

/** The TV's first question: what to add, addon before plugin, each in one plain sentence. */
@Composable
private fun DesktopSourceChoice(
    onAddon: () -> Unit,
    onServer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val openPlugins = LocalOpenPlugins.current
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.source_setup_title),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.nuvio.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(40.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            SourceCard(
                id = "source_setup_addon",
                icon = Icons.Default.Extension,
                title = stringResource(Res.string.source_setup_addon),
                body = stringResource(Res.string.source_setup_addon_body),
                onClick = onAddon,
            )
            if (openPlugins != null) {
                SourceCard(
                    id = "source_setup_plugin",
                    icon = Icons.Default.Build,
                    title = stringResource(Res.string.source_setup_plugin),
                    body = stringResource(Res.string.source_setup_plugin_body),
                    onClick = openPlugins,
                )
            }
            SourceCard(
                id = "source_setup_server",
                icon = Icons.Default.Storage,
                title = stringResource(Res.string.source_setup_server),
                body = stringResource(Res.string.home_onboarding_choose_server_body),
                onClick = onServer,
            )
        }
    }
}

@Composable
private fun SourceCard(
    id: String,
    icon: ImageVector,
    title: String,
    body: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val active = hovered || focused
    val scale by animateFloatAsState(if (active) 1.05f else 1f, tween(180))
    val content = if (active) Color.Black else Color.White
    Column(
        modifier = Modifier
            .width(300.dp)
            .heightIn(min = 190.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .controllerFocusable(
                id = id,
                shape = RoundedCornerShape(20.dp),
                selectLabel = title,
                onSelect = onClick,
            )
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) Color.White else MaterialTheme.nuvio.colors.surface)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(24.dp),
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(36.dp))
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = content,
        )
        Spacer(Modifier.height(6.dp))
        Text(text = body, style = MaterialTheme.typography.bodyLarge, color = content.copy(alpha = 0.7f))
    }
}

/** Fetches what was added on another device, such as the phone. */
@Composable
private fun RefreshSourcesButton() {
    var refreshed by remember { mutableStateOf(false) }
    LaunchedEffect(refreshed) {
        if (refreshed) {
            delay(3_000)
            refreshed = false
        }
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.1f))
            .clickable {
                AddonRepository.refreshAll()
                refreshed = true
            }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Text(
            text = stringResource(if (refreshed) Res.string.source_setup_refreshed else Res.string.source_setup_refresh),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
        )
    }
}

@Composable
private fun OnboardingChoiceCard(
    title: String,
    body: String,
    onClick: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NuvioTokens.Radius.card))
            .background(tokens.colors.surface)
            .clickable(onClick = onClick)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = tokens.colors.textPrimary,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.colors.textSecondary,
        )
    }
}

@Composable
private fun OnboardingBackLink(onClick: () -> Unit) {
    Text(
        text = stringResource(Res.string.action_back),
        style = MaterialTheme.typography.bodyLarge,
        color = if (isDesktop) MaterialTheme.nuvio.colors.textPrimary else Color(0xFF2997FF),
        modifier = Modifier
            .clip(CircleShape)
            .then(if (isDesktop) Modifier.background(Color.White.copy(alpha = 0.1f)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = if (isDesktop) 20.dp else 0.dp, vertical = 8.dp),
    )
}

