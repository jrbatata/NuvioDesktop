package com.nuvio.app.features.auth

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.nuvio.app.isDesktop
import nuvio.composeapp.generated.resources.login_email_title
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.nuvio.app.core.ui.NuvioLoadingIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.auth.AuthRepository
import com.nuvio.app.core.auth.DeviceLinkAuthRepository
import com.nuvio.app.core.auth.DeviceLinkAuthState
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.features.settings.AppBrandWordmark
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.compose_auth_already_have_account
import nuvio.composeapp.generated.resources.compose_auth_continue_without_account
import nuvio.composeapp.generated.resources.compose_auth_create_account
import nuvio.composeapp.generated.resources.compose_auth_dont_have_account
import nuvio.composeapp.generated.resources.compose_auth_email
import nuvio.composeapp.generated.resources.compose_auth_or_separator
import nuvio.composeapp.generated.resources.compose_auth_password
import nuvio.composeapp.generated.resources.compose_auth_sign_in
import nuvio.composeapp.generated.resources.compose_auth_sign_in_subtitle
import nuvio.composeapp.generated.resources.compose_auth_sign_up
import nuvio.composeapp.generated.resources.compose_auth_sign_up_subtitle
import nuvio.composeapp.generated.resources.compose_auth_store_locally
import nuvio.composeapp.generated.resources.compose_auth_terms_link
import nuvio.composeapp.generated.resources.compose_auth_terms_prefix
import nuvio.composeapp.generated.resources.compose_auth_welcome_back
import org.jetbrains.compose.resources.stringResource

// design.md — Nuvio Dark, auth canvas
private val AuthPageBackground = if (isDesktop) Color(0xFF0E1015) else Color(0xFF000000)
internal val AuthTextPrimary = Color(0xFFFFFFFF)
internal val AuthTextSecondary = Color(0xFFAEAEB2)
private val AuthTextMuted = Color(0xFF8E8E93)
internal val AuthFieldBackground = Color(0xFF2C2C2E)
internal val AuthFieldBorder = Color.White.copy(alpha = 0.12f)
private val AuthFieldFocusBorder = Color(0xFF2997FF)
private val AuthDividerColor = Color.White.copy(alpha = 0.12f)
private val AuthFillSecondary = Color.White.copy(alpha = 0.18f)
private val AuthPrimaryButtonBackground = Color(0xFFFFFFFF)
private val AuthPrimaryButtonText = Color(0xFF000000)
internal val AuthAccent = Color(0xFF2997FF)

private val AuthFieldShape = RoundedCornerShape(10.dp)
private val AuthPillShape = RoundedCornerShape(percent = 50)

private data class AuthFormMetrics(
    val fieldHeight: Dp,
    val fieldHorizontalPadding: Dp,
    val passwordIconSize: Dp,
    val primaryTop: Dp,
    val primaryHeight: Dp,
    val dividerTop: Dp,
    val secondaryTop: Dp,
    val secondaryHeight: Dp,
)

private val BaseAuthFormMetrics = AuthFormMetrics(
    fieldHeight = 50.dp,
    fieldHorizontalPadding = 16.dp,
    passwordIconSize = 20.dp,
    primaryTop = 20.dp,
    primaryHeight = 50.dp,
    dividerTop = 20.dp,
    secondaryTop = 20.dp,
    secondaryHeight = 50.dp,
)

private fun authFormMetrics(scale: Float): AuthFormMetrics = BaseAuthFormMetrics.copy(
    fieldHeight = BaseAuthFormMetrics.fieldHeight * scale,
    fieldHorizontalPadding = BaseAuthFormMetrics.fieldHorizontalPadding * scale,
    passwordIconSize = BaseAuthFormMetrics.passwordIconSize * scale,
    primaryTop = BaseAuthFormMetrics.primaryTop * scale,
    primaryHeight = BaseAuthFormMetrics.primaryHeight * scale,
    dividerTop = BaseAuthFormMetrics.dividerTop * scale,
    secondaryTop = BaseAuthFormMetrics.secondaryTop * scale,
    secondaryHeight = BaseAuthFormMetrics.secondaryHeight * scale,
)

private fun authContentHeightEstimate(
    isSignUp: Boolean,
    authError: String?,
    deviceLinkEnabled: Boolean,
    deviceLinkAuthState: DeviceLinkAuthState,
    useWideLayout: Boolean,
): Float {
    var height = if (useWideLayout) 400f else 520f
    if (isSignUp) height += 32f
    if (authError != null) height += 28f
    if (!isSignUp && deviceLinkEnabled) {
        height += when (deviceLinkAuthState) {
            DeviceLinkAuthState.Idle -> 70f
            DeviceLinkAuthState.Starting -> 70f
            is DeviceLinkAuthState.Waiting -> 210f
            is DeviceLinkAuthState.Failed -> 84f
        }
    }
    return height
}

private fun authViewportScale(
    availableHeight: Dp,
    screenWidth: Dp,
    isSignUp: Boolean,
    authError: String?,
    deviceLinkEnabled: Boolean,
    deviceLinkAuthState: DeviceLinkAuthState,
    useWideLayout: Boolean,
): Float {
    val widthScale = if (screenWidth < 390.dp) {
        (screenWidth.value / 390f).coerceIn(0.86f, 1f)
    } else {
        1f
    }
    val needed = authContentHeightEstimate(
        isSignUp = isSignUp,
        authError = authError,
        deviceLinkEnabled = deviceLinkEnabled,
        deviceLinkAuthState = deviceLinkAuthState,
        useWideLayout = useWideLayout,
    )
    val heightScale = if (availableHeight.value <= 0f) {
        1f
    } else {
        (availableHeight.value / needed).coerceIn(0.68f, 1f)
    }
    return minOf(widthScale, heightScale)
}

@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
) {
    val authError by AuthRepository.error.collectAsStateWithLifecycle()
    val deviceLinkAuthState by DeviceLinkAuthRepository.state.collectAsStateWithLifecycle()
    val serverConnectionState by ServerConnectionController.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    var isSignUp by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var emailFieldBounds by remember { mutableStateOf<Rect?>(null) }
    var passwordFieldBounds by remember { mutableStateOf<Rect?>(null) }
    var showServerSheet by rememberSaveable { mutableStateOf(false) }
    var showOfficialServerDialog by rememberSaveable { mutableStateOf(false) }

    fun submitAuth() {
        if (email.isBlank() || password.length < 6 || isLoading) return
        DeviceLinkAuthRepository.cancel()
        isLoading = true
        focusManager.clearFocus(force = true)
        scope.launch {
            if (isSignUp) AuthRepository.signUpWithEmail(email, password)
            else AuthRepository.signInWithEmail(email, password)
            isLoading = false
        }
    }

    fun toggleAuthMode() {
        DeviceLinkAuthRepository.cancel()
        isSignUp = !isSignUp
        AuthRepository.clearError()
    }

    fun startDeviceLink() {
        if (isLoading) return
        focusManager.clearFocus(force = true)
        AuthRepository.clearError()
        DeviceLinkAuthRepository.start()
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(serverConnectionState.activeServer.backendUrl) {
        DeviceLinkAuthRepository.cancel()
        if (!serverConnectionState.activeServer.isCustom) {
            showOfficialServerDialog = false
        }
    }

    DisposableEffect(Unit) {
        onDispose(DeviceLinkAuthRepository::cancel)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AuthPageBackground)
            .pointerInput(emailFieldBounds, passwordFieldBounds) {
                awaitEachGesture {
                    val down = awaitFirstDown(
                        requireUnconsumed = false,
                        pass = PointerEventPass.Initial,
                    )
                    val tappedTextField = listOfNotNull(emailFieldBounds, passwordFieldBounds)
                        .any { bounds -> bounds.contains(down.position) }
                    if (!tappedTextField) {
                        focusManager.clearFocus(force = true)
                    }
                }
            },
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
        ) {
            val screenWidth = maxWidth
            val availableHeight = maxHeight - statusBarTop - navigationBarBottom - 32.dp
            val useWideLayout = screenWidth >= 1024.dp && availableHeight < 720.dp
            val scale = authViewportScale(
                availableHeight = availableHeight,
                screenWidth = screenWidth,
                isSignUp = isSignUp,
                authError = authError,
                deviceLinkEnabled = serverConnectionState.activeServer.capabilities.tvLogin,
                deviceLinkAuthState = deviceLinkAuthState,
                useWideLayout = useWideLayout,
            )
            val formMetrics = authFormMetrics(scale)
            val formMaxWidth = when {
                screenWidth >= 1024.dp -> 400.dp
                screenWidth >= 768.dp -> 380.dp
                else -> minOf(screenWidth - 40.dp, 360.dp)
            }

            AuthCenteredLayout(
                modifier = Modifier.fillMaxSize(),
                isSignUp = isSignUp,
                email = email,
                password = password,
                passwordVisible = passwordVisible,
                isLoading = isLoading,
                authError = authError,
                deviceLinkAuthState = deviceLinkAuthState,
                deviceLinkEnabled = serverConnectionState.activeServer.capabilities.tvLogin,
                statusBarTop = statusBarTop,
                navigationBarBottom = navigationBarBottom,
                formMaxWidth = formMaxWidth,
                formMetrics = formMetrics,
                scale = scale,
                useWideLayout = useWideLayout,
                onEmailChange = {
                    email = it
                    AuthRepository.clearError()
                },
                onPasswordChange = {
                    password = it
                    AuthRepository.clearError()
                },
                onPasswordVisibilityToggle = { passwordVisible = !passwordVisible },
                onSubmit = ::submitAuth,
                onToggleAuthMode = ::toggleAuthMode,
                onContinueWithoutAccount = {
                    focusManager.clearFocus(force = true)
                    DeviceLinkAuthRepository.cancel()
                    AuthRepository.signInAnonymously()
                },
                onStartDeviceLink = ::startDeviceLink,
                onCancelDeviceLink = DeviceLinkAuthRepository::cancel,
                onEmailBoundsChange = { emailFieldBounds = it },
                onPasswordBoundsChange = { passwordFieldBounds = it },
            )
        }

        if (AppFeaturePolicy.customServerConnectionsEnabled) {
            ServerConnectionMenu(
                activeServer = serverConnectionState.activeServer,
                onUseOfficial = {
                    ServerConnectionController.resetDiscovery()
                    showOfficialServerDialog = true
                },
                onConnectCustom = {
                    ServerConnectionController.resetDiscovery()
                    showServerSheet = true
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = statusBarTop + 4.dp),
            )
        }
    }

    if (
        AppFeaturePolicy.customServerConnectionsEnabled &&
        showServerSheet &&
        serverConnectionState.discoveredServer == null
    ) {
        ServerConnectionSheet(
            state = serverConnectionState,
            onDiscover = ServerConnectionController::discover,
            onDismiss = {
                showServerSheet = false
                ServerConnectionController.resetDiscovery()
            },
        )
    }

    serverConnectionState.discoveredServer?.let { server ->
        if (AppFeaturePolicy.customServerConnectionsEnabled) {
            ServerTrustDialog(
                server = server,
                isSwitching = serverConnectionState.isSwitching,
                switchFailure = serverConnectionState.switchFailure,
                onConfirm = ServerConnectionController::connectDiscovered,
                onDismiss = {
                    showServerSheet = false
                    ServerConnectionController.resetDiscovery()
                },
            )
        }
    }

    if (AppFeaturePolicy.customServerConnectionsEnabled && showOfficialServerDialog) {
        OfficialServerDialog(
            isSwitching = serverConnectionState.isSwitching,
            switchFailure = serverConnectionState.switchFailure,
            onConfirm = ServerConnectionController::useOfficial,
            onDismiss = {
                showOfficialServerDialog = false
                ServerConnectionController.resetDiscovery()
            },
        )
    }
}

@Composable
private fun AuthCenteredLayout(
    modifier: Modifier = Modifier,
    isSignUp: Boolean,
    email: String,
    password: String,
    passwordVisible: Boolean,
    isLoading: Boolean,
    authError: String?,
    deviceLinkAuthState: DeviceLinkAuthState,
    deviceLinkEnabled: Boolean,
    statusBarTop: Dp,
    navigationBarBottom: Dp,
    formMaxWidth: Dp,
    formMetrics: AuthFormMetrics,
    scale: Float,
    useWideLayout: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibilityToggle: () -> Unit,
    onSubmit: () -> Unit,
    onToggleAuthMode: () -> Unit,
    onContinueWithoutAccount: () -> Unit,
    onStartDeviceLink: () -> Unit,
    onCancelDeviceLink: () -> Unit,
    onEmailBoundsChange: (Rect) -> Unit,
    onPasswordBoundsChange: (Rect) -> Unit,
) {
    val headingStyle = MaterialTheme.typography.headlineLarge.copy(
        color = AuthTextPrimary,
        fontSize = (28f * scale).sp,
        lineHeight = (32f * scale).sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (0.36f * scale).sp,
        textAlign = TextAlign.Center,
    )
    val subtitleStyle = MaterialTheme.typography.bodyLarge.copy(
        color = AuthTextSecondary,
        fontSize = (13f * scale).sp,
        lineHeight = (16f * scale).sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.08f * scale).sp,
        textAlign = TextAlign.Center,
    )
    val captionStyle = MaterialTheme.typography.bodyMedium.copy(
        color = AuthTextMuted,
        fontSize = (13f * scale).sp,
        lineHeight = (16f * scale).sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.08f * scale).sp,
    )

    val horizontalPadding = if (useWideLayout) 32.dp else 20.dp

    @Composable
    fun AuthFormBlock() {
        AuthForm(
            isSignUp = isSignUp,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            isLoading = isLoading,
            authError = authError,
            deviceLinkAuthState = deviceLinkAuthState,
            deviceLinkEnabled = deviceLinkEnabled,
            metrics = formMetrics,
            scale = scale,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onPasswordVisibilityToggle = onPasswordVisibilityToggle,
            onSubmit = onSubmit,
            onStartDeviceLink = onStartDeviceLink,
            onCancelDeviceLink = onCancelDeviceLink,
            onEmailBoundsChange = onEmailBoundsChange,
            onPasswordBoundsChange = onPasswordBoundsChange,
        )
    }

    @Composable
    fun AuthFooter() {
        AuthModeToggle(
            isSignUp = isSignUp,
            scale = scale,
            onToggleAuthMode = onToggleAuthMode,
        )
        Spacer(modifier = Modifier.height(12.dp * scale))
        AuthSecondaryButton(
            text = stringResource(Res.string.compose_auth_continue_without_account),
            enabled = !isLoading,
            height = formMetrics.secondaryHeight,
            scale = scale,
            modifier = Modifier.widthIn(max = formMaxWidth).fillMaxWidth(),
            onClick = onContinueWithoutAccount,
        )
        Spacer(modifier = Modifier.height(8.dp * scale))
        Text(
            text = stringResource(Res.string.compose_auth_store_locally),
            modifier = Modifier.widthIn(max = formMaxWidth),
            style = captionStyle,
            textAlign = TextAlign.Center,
        )
    }

    Box(
        modifier = modifier.padding(
            start = horizontalPadding,
            top = statusBarTop + 16.dp,
            end = horizontalPadding,
            bottom = navigationBarBottom + 16.dp,
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (isDesktop) {
            DesktopAuthCard(
                title = stringResource(
                    if (isSignUp) Res.string.compose_auth_create_account else Res.string.login_email_title,
                ),
                qr = if (deviceLinkEnabled) {
                    { DesktopQrLogin(deviceLinkAuthState, enabled = !isLoading, onStart = onStartDeviceLink) }
                } else {
                    null
                },
                form = { AuthFormBlock() },
                footer = {
                    AuthModeToggle(isSignUp = isSignUp, scale = 1f, onToggleAuthMode = onToggleAuthMode)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(Res.string.compose_auth_continue_without_account),
                        style = MaterialTheme.typography.labelLarge,
                        color = AuthTextSecondary,
                        modifier = Modifier
                            .clip(AuthPillShape)
                            .clickable(enabled = !isLoading, onClick = onContinueWithoutAccount)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                },
            )
            return@Box
        }
        Column(
            modifier = Modifier.widthIn(max = if (useWideLayout) 880.dp else formMaxWidth),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (useWideLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(40.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        AppBrandWordmark(
                            contentDescription = null,
                            modifier = Modifier.height(36.dp * scale),
                        )
                        Spacer(modifier = Modifier.height(24.dp * scale))
                        AuthHeading(
                            isSignUp = isSignUp,
                            centered = false,
                            headingStyle = headingStyle.copy(textAlign = TextAlign.Start),
                            subtitleStyle = subtitleStyle.copy(textAlign = TextAlign.Start),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = formMaxWidth),
                    ) {
                        AuthFormBlock()
                    }
                }
                Spacer(modifier = Modifier.height(20.dp * scale))
                AuthFooter()
            } else {
                AppBrandWordmark(
                    contentDescription = null,
                    modifier = Modifier.height(32.dp * scale),
                )
                Spacer(modifier = Modifier.height(20.dp * scale))
                AuthHeading(
                    isSignUp = isSignUp,
                    centered = true,
                    headingStyle = headingStyle,
                    subtitleStyle = subtitleStyle,
                )
                Spacer(modifier = Modifier.height(24.dp * scale))
                AuthFormBlock()
                Spacer(modifier = Modifier.height(20.dp * scale))
                AuthFooter()
            }
        }
    }
}

/** The TV's sign-in card. A keyboard is always at hand here, so the e-mail form sits beside the QR. */
@Composable
private fun DesktopAuthCard(
    title: String,
    qr: (@Composable () -> Unit)?,
    form: @Composable () -> Unit,
    footer: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .widthIn(max = if (qr != null) 780.dp else 420.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF1C1C1E))
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppBrandWordmark(contentDescription = null, modifier = Modifier.height(28.dp))
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
        ) {
            if (qr != null) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) { qr() }
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 20.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = AuthTextPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                form()
            }
        }
        Spacer(Modifier.height(20.dp))
        footer()
    }
}

@Composable
private fun AuthHeading(
    isSignUp: Boolean,
    headingStyle: TextStyle,
    subtitleStyle: TextStyle,
    centered: Boolean = false,
) {
    val horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = horizontalAlignment,
    ) {
        AnimatedContent(
            targetState = isSignUp,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "authHeading",
        ) { signUp ->
            Text(
                text = if (signUp) stringResource(Res.string.compose_auth_create_account)
                else stringResource(Res.string.compose_auth_welcome_back),
                style = headingStyle,
                color = AuthTextPrimary,
                modifier = if (centered) Modifier.fillMaxWidth() else Modifier,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            )
        }
        AnimatedContent(
            targetState = isSignUp,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "authSubtitle",
        ) { signUp ->
            Text(
                text = if (signUp) stringResource(Res.string.compose_auth_sign_up_subtitle)
                else stringResource(Res.string.compose_auth_sign_in_subtitle),
                style = subtitleStyle,
                color = AuthTextSecondary,
                modifier = if (centered) Modifier.fillMaxWidth() else Modifier,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            )
        }
    }
}

@Composable
private fun AuthForm(
    isSignUp: Boolean,
    email: String,
    password: String,
    passwordVisible: Boolean,
    isLoading: Boolean,
    authError: String?,
    deviceLinkAuthState: DeviceLinkAuthState,
    deviceLinkEnabled: Boolean,
    metrics: AuthFormMetrics,
    scale: Float = 1f,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibilityToggle: () -> Unit,
    onSubmit: () -> Unit,
    onStartDeviceLink: () -> Unit,
    onCancelDeviceLink: () -> Unit,
    onEmailBoundsChange: (Rect) -> Unit,
    onPasswordBoundsChange: (Rect) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        AuthTextField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = stringResource(Res.string.compose_auth_email),
            metrics = metrics,
            scale = scale,
            modifier = Modifier.onGloballyPositioned { coordinates ->
                onEmailBoundsChange(coordinates.boundsInRoot())
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )

        Spacer(modifier = Modifier.height(12.dp * scale))

        AuthTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = stringResource(Res.string.compose_auth_password),
            metrics = metrics,
            scale = scale,
            isPassword = true,
            passwordVisible = passwordVisible,
            onPasswordVisibilityToggle = onPasswordVisibilityToggle,
            modifier = Modifier.onGloballyPositioned { coordinates ->
                onPasswordBoundsChange(coordinates.boundsInRoot())
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { onSubmit() },
            ),
        )

        authError?.let { errorText ->
            Spacer(modifier = Modifier.height(12.dp * scale))
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.error,
                    fontSize = (13f * scale).sp,
                    lineHeight = (16f * scale).sp,
                ),
            )
        }

        if (isSignUp) {
            Spacer(modifier = Modifier.height(12.dp * scale))
            AuthTermsAcknowledgement(
                scale = scale,
                onTermsClick = { uriHandler.openUri("https://nuvio.tv/terms") },
            )
        }

        Spacer(modifier = Modifier.height(metrics.primaryTop))

        AuthPrimaryButton(
            text = if (isSignUp) stringResource(Res.string.compose_auth_create_account)
            else stringResource(Res.string.compose_auth_sign_in),
            isLoading = isLoading,
            enabled = !isLoading,
            height = metrics.primaryHeight,
            scale = scale,
            onClick = onSubmit,
        )

        if (!isSignUp && deviceLinkEnabled && !isDesktop) {
            Spacer(modifier = Modifier.height(metrics.dividerTop))
            AuthDivider(scale = scale)
            Spacer(modifier = Modifier.height(metrics.secondaryTop))
            DeviceLinkAuthSection(
                state = deviceLinkAuthState,
                enabled = !isLoading,
                height = metrics.secondaryHeight,
                scale = scale,
                onStart = onStartDeviceLink,
                onCancel = onCancelDeviceLink,
            )
        }
    }
}

@Composable
private fun AuthTermsAcknowledgement(
    scale: Float,
    onTermsClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.compose_auth_terms_prefix),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AuthTextSecondary,
                fontSize = (13f * scale).sp,
                lineHeight = (16f * scale).sp,
                fontWeight = FontWeight.Normal,
            ),
        )
        Spacer(modifier = Modifier.width(4.dp * scale))
        Text(
            text = stringResource(Res.string.compose_auth_terms_link),
            modifier = Modifier.clickable(onClick = onTermsClick),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AuthAccent,
                fontSize = (13f * scale).sp,
                lineHeight = (16f * scale).sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    metrics: AuthFormMetrics,
    scale: Float,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordVisibilityToggle: () -> Unit = {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor = if (focused) AuthFieldFocusBorder else AuthFieldBorder
    val borderWidth = if (focused) 2.dp else 1.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(metrics.fieldHeight)
            .background(AuthFieldBackground, AuthFieldShape)
            .border(borderWidth, borderColor, AuthFieldShape)
            .padding(horizontal = metrics.fieldHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            singleLine = true,
            interactionSource = interactionSource,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = AuthTextPrimary,
                fontSize = (17f * scale).sp,
                lineHeight = (22f * scale).sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.41f * scale).sp,
            ),
            cursorBrush = SolidColor(AuthAccent),
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = AuthTextMuted,
                                fontSize = (17f * scale).sp,
                                lineHeight = (22f * scale).sp,
                                fontWeight = FontWeight.Normal,
                            ),
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (isPassword) {
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onPasswordVisibilityToggle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff
                    else Icons.Rounded.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(metrics.passwordIconSize),
                    tint = AuthTextSecondary,
                )
            }
        }
    }
}

@Composable
internal fun AuthPrimaryButton(
    text: String,
    isLoading: Boolean,
    enabled: Boolean,
    height: Dp,
    scale: Float,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        enabled = enabled,
        shape = AuthPillShape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthPrimaryButtonBackground,
            contentColor = AuthPrimaryButtonText,
            disabledContainerColor = if (isLoading) {
                AuthPrimaryButtonBackground
            } else {
                AuthPrimaryButtonBackground.copy(alpha = 0.45f)
            },
            disabledContentColor = AuthPrimaryButtonText.copy(alpha = 0.55f),
        ),
    ) {
        if (isLoading) {
            NuvioLoadingIndicator(
                modifier = Modifier.size(20.dp * scale),
                color = AuthPrimaryButtonText,
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = (16f * scale).sp,
                    lineHeight = (20f * scale).sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.32f * scale).sp,
                ),
            )
        }
    }
}

@Composable
private fun AuthModeToggle(
    isSignUp: Boolean,
    scale: Float,
    onToggleAuthMode: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = isSignUp,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "authTogglePrompt",
        ) { signUp ->
            Text(
                text = if (signUp) {
                    stringResource(Res.string.compose_auth_already_have_account).trimEnd()
                } else {
                    stringResource(Res.string.compose_auth_dont_have_account).trimEnd()
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AuthTextSecondary,
                    fontSize = (13f * scale).sp,
                    lineHeight = (16f * scale).sp,
                    fontWeight = FontWeight.Normal,
                ),
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        AnimatedContent(
            targetState = isSignUp,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "authToggleAction",
        ) { signUp ->
            Text(
                text = if (signUp) stringResource(Res.string.compose_auth_sign_in)
                else stringResource(Res.string.compose_auth_sign_up),
                modifier = Modifier.clickable(onClick = onToggleAuthMode),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AuthAccent,
                    fontSize = (13f * scale).sp,
                    lineHeight = (16f * scale).sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}

@Composable
private fun AuthDivider(scale: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(AuthDividerColor),
        )
        Text(
            text = stringResource(Res.string.compose_auth_or_separator).trim(),
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AuthTextMuted,
                fontSize = (13f * scale).sp,
                lineHeight = (16f * scale).sp,
                fontWeight = FontWeight.Normal,
            ),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(AuthDividerColor),
        )
    }
}

@Composable
internal fun AuthSecondaryButton(
    text: String,
    enabled: Boolean,
    height: Dp,
    scale: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        enabled = enabled,
        shape = AuthPillShape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthFillSecondary,
            contentColor = AuthTextPrimary,
            disabledContainerColor = AuthFillSecondary.copy(alpha = 0.10f),
            disabledContentColor = AuthTextPrimary.copy(alpha = 0.55f),
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = (16f * scale).sp,
                lineHeight = (20f * scale).sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.32f * scale).sp,
            ),
            textAlign = TextAlign.Center,
        )
    }
}

private fun LayoutCoordinates.boundsInRoot(): Rect {
    val position = positionInRoot()
    return Rect(
        left = position.x,
        top = position.y,
        right = position.x + size.width,
        bottom = position.y + size.height,
    )
}
