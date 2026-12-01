// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import ui.icons.AsteriskIcons as Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.AsteriskApplication
import app.ProjectInfo
import app.R
import system.LauncherIconSwitcher
import ui.components.AsteriskListRow
import ui.components.AsteriskSection
import ui.theme.AsteriskShapeTokens

private const val ProjectSourceUri = "https://github.com/Asterisk4Magisk/AsteriskBOX"
private const val TelegramChannelUri = "https://t.me/Asterisk4Magisk"
private const val AboutIconForegroundScale = 1.5f

@Composable
internal fun AboutIdentityHeader(
    modifier: Modifier = Modifier,
) {
    val identity = buildAboutIdentityState(
        projectName = ProjectInfo.PROJECT_NAME,
        versionName = ProjectInfo.VERSION_NAME,
        versionCode = ProjectInfo.VERSION_CODE,
        androidLibBoxLiteVersion = ProjectInfo.ANDROID_LIB_BOX_LITE_VERSION,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(top = 20.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AboutAppIcon(Modifier.size(88.dp))
        Spacer(Modifier.height(12.dp))
        Text(
            text = identity.projectName,
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = identity.versionLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AboutAppIcon(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val iconRes = remember {
        when (LauncherIconSwitcher.resolveCurrent(context)) {
            app.modes.AppIconBlackWhite -> R.drawable.ic_launcher_black_white
            app.modes.AppIconCyberpunk -> R.drawable.ic_launcher_cyberpunk
            app.modes.AppIconDark -> R.drawable.ic_launcher_dark
            app.modes.AppIconDruid -> R.drawable.ic_launcher_druid
            app.modes.AppIconHalloween -> R.drawable.ic_launcher_halloween
            app.modes.AppIconHeavens -> R.drawable.ic_launcher_heavens
            app.modes.AppIconLight -> R.drawable.ic_launcher_light
            app.modes.AppIconMidnight -> R.drawable.ic_launcher_midnight
            app.modes.AppIconNekobox -> R.drawable.ic_launcher_nekobox
            app.modes.AppIconOldNekoboxPlus -> R.drawable.ic_launcher_old_nekobox_plus
            app.modes.AppIconPink -> R.drawable.ic_launcher_pink
            app.modes.AppIconRed -> R.drawable.ic_launcher_red
            app.modes.AppIconRussian -> R.drawable.ic_launcher_russian
            app.modes.AppIconText -> R.drawable.ic_launcher_text
            else -> R.drawable.ic_launcher_default
        }
    }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            shape = AsteriskShapeTokens.PageCard,
            color = colorResource(R.color.ic_launcher_background),
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = ProjectInfo.PROJECT_NAME,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().scale(AboutIconForegroundScale),
            )
        }
    }
}

@Composable
internal fun AboutRuntimeSection(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // The live sing-box version is only known once the command session has
    // connected at least once; until then fall back to the packaged libbox tag.
    val singBoxVersion = remember {
        val app = context.applicationContext as? AsteriskApplication
        app?.singBoxRuntime?.state?.value?.version?.version.orEmpty()
    }
    AsteriskSection(
        modifier = modifier.fillMaxWidth(),
        title = stringResource(R.string.about_runtime),
    ) {
        AboutRuntimeRow(
            "sing-box",
            singBoxVersion.ifEmpty { ProjectInfo.ANDROID_LIB_BOX_LITE_VERSION.substringBefore("-android") },
            Icons.Rounded.Memory,
        )
        AboutRuntimeRow(
            "AndroidLibBoxLite",
            ProjectInfo.ANDROID_LIB_BOX_LITE_VERSION,
            Icons.Rounded.Memory,
        )
        AboutRuntimeRow("hev-socks5-tunnel", ProjectInfo.HEV_SOCKS5_TUNNEL_VERSION, Icons.Rounded.VpnLock)
    }
}

@Composable
private fun AboutRuntimeRow(name: String, version: String, icon: ImageVector) {
    AsteriskListRow(
        title = name,
        summary = version,
        leadingIcon = icon,
    )
}

@Composable
internal fun AboutLinksSection(
    title: String,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    AsteriskSection(
        modifier = modifier.fillMaxWidth(),
        title = title,
    ) {
        AboutLinkRow(
            title = stringResource(R.string.about_view_source),
            icon = Icons.Rounded.Code,
            onClick = { uriHandler.openUri(ProjectSourceUri) },
        )
        AboutLinkRow(
            title = stringResource(R.string.about_join_telegram),
            icon = Icons.AutoMirrored.Rounded.Send,
            onClick = { uriHandler.openUri(TelegramChannelUri) },
        )
    }
}

@Composable
private fun AboutLinkRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    AsteriskListRow(
        title = title,
        leadingIcon = icon,
        onClick = onClick,
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}
