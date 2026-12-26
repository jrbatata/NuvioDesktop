package com.nuvio.app.features.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.auth.DeviceLinkAuthFailure
import com.nuvio.app.core.auth.DeviceLinkAuthState
import com.nuvio.app.core.ui.NuvioLoadingIndicator
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.login_expired_title
import nuvio.composeapp.generated.resources.login_failed_title
import nuvio.composeapp.generated.resources.login_finishing_title
import nuvio.composeapp.generated.resources.login_open_browser
import nuvio.composeapp.generated.resources.login_qr_refresh
import nuvio.composeapp.generated.resources.login_qr_title
import org.jetbrains.compose.resources.stringResource

private val QrSize = 168.dp

/** The TV's QR sign-in: a white tile, the code under it and one action. */
@Composable
internal fun DesktopQrLogin(
    state: DeviceLinkAuthState,
    enabled: Boolean,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val waiting = state as? DeviceLinkAuthState.Waiting
    val failure = (state as? DeviceLinkAuthState.Failed)?.reason

    LaunchedEffect(Unit) {
        if (state is DeviceLinkAuthState.Idle) onStart()
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(
                when {
                    waiting?.isCompleting == true -> Res.string.login_finishing_title
                    failure == DeviceLinkAuthFailure.Expired -> Res.string.login_expired_title
                    failure != null -> Res.string.login_failed_title
                    else -> Res.string.login_qr_title
                },
            ),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 20.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = AuthTextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(QrSize)
                .clip(RoundedCornerShape(16.dp))
                .background(if (waiting != null) Color.White else AuthFieldBackground),
            contentAlignment = Alignment.Center,
        ) {
            when {
                waiting != null -> QrCode(waiting.verificationUrl)
                failure == null -> NuvioLoadingIndicator(color = AuthTextPrimary, modifier = Modifier.size(28.dp))
            }
        }
        if (waiting != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = waiting.code,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                ),
                color = AuthTextPrimary,
            )
        }
        Spacer(Modifier.height(12.dp))
        val action = when {
            waiting != null -> Res.string.login_open_browser to {
                runCatching { uriHandler.openUri(waiting.verificationUrl) }
                Unit
            }
            failure != null -> Res.string.login_qr_refresh to onStart
            else -> null
        }
        if (action != null) {
            Text(
                text = stringResource(action.first),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = AuthAccent,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = enabled && waiting?.isCompleting != true, onClick = action.second)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        } else {
            Spacer(Modifier.height(36.dp).width(1.dp))
        }
    }
}

@Composable
private fun QrCode(content: String) {
    val modules = remember(content) { qrCodeModules(content) } ?: return
    Canvas(Modifier.fillMaxSize().padding(14.dp)) {
        // Whole pixels, or thin light lines appear between the squares.
        val cell = kotlin.math.floor(size.width / modules.size).coerceAtLeast(1f)
        val start = kotlin.math.floor((size.width - cell * modules.size) / 2f)
        modules.forEachIndexed { y, row ->
            row.forEachIndexed { x, dark ->
                if (dark) {
                    drawRect(Color.Black, Offset(start + x * cell, start + y * cell), Size(cell, cell))
                }
            }
        }
    }
}
