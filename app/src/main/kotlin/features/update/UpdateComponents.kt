// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import app.R
import ui.components.AsteriskActionButton
import ui.components.AsteriskListRow
import ui.components.AsteriskSection
import ui.icons.AsteriskIcons as Icons

@Composable
internal fun AboutUpdateSection(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val state by UpdateController.state.collectAsState()
    var dismissedVersionCode by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        if (UpdateController.state.value is UpdateUiState.Idle) UpdateController.check()
    }

    AsteriskSection(
        modifier = modifier.fillMaxWidth(),
        title = stringResource(R.string.update_section_title),
    ) {
        AsteriskListRow(
            title = stringResource(R.string.update_check_row),
            summary = updateStateSummary(state),
            leadingIcon = Icons.Rounded.CloudSync,
            enabled = state !is UpdateUiState.Checking && state !is UpdateUiState.Downloading,
            onClick = {
                when (state) {
                    is UpdateUiState.Available, is UpdateUiState.ReadyToInstall -> dismissedVersionCode = null
                    is UpdateUiState.Checking, is UpdateUiState.Downloading -> Unit
                    else -> UpdateController.check()
                }
            },
            trailingContent = {
                val downloading = state as? UpdateUiState.Downloading
                when {
                    state is UpdateUiState.Checking -> CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                    downloading != null -> Text(
                        text = stringResource(
                            R.string.update_downloading_percent,
                            downloadPercent(downloading),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
    }

    val manifest = state.manifestOrNull() ?: return
    if (dismissedVersionCode == manifest.versionCode) return
    UpdateAvailableDialog(
        state = state,
        manifest = manifest,
        onDismiss = { dismissedVersionCode = manifest.versionCode },
        onDownload = { UpdateController.download(context, manifest) },
        onInstall = { filePath -> UpdateController.install(context, manifest, filePath) },
    )
}

@Composable
private fun updateStateSummary(state: UpdateUiState): String? =
    when (state) {
        UpdateUiState.Idle, UpdateUiState.Checking -> null
        is UpdateUiState.UpToDate -> stringResource(R.string.update_up_to_date, state.versionName)
        is UpdateUiState.Available -> stringResource(
            R.string.update_available_summary,
            state.manifest.versionName,
            state.manifest.versionCode,
        )
        is UpdateUiState.Downloading -> stringResource(
            R.string.update_downloading_percent,
            downloadPercent(state),
        )
        is UpdateUiState.ReadyToInstall -> stringResource(R.string.update_ready_to_install)
        is UpdateUiState.Failed -> stringResource(R.string.update_failed_summary, state.reason)
    }

@Composable
private fun UpdateAvailableDialog(
    state: UpdateUiState,
    manifest: UpdateManifest,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onInstall: (String) -> Unit,
) {
    val downloading = state as? UpdateUiState.Downloading
    val busy = downloading != null
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !busy,
            dismissOnClickOutside = !busy,
        ),
        title = { Text(stringResource(R.string.update_available_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(
                        R.string.update_available_summary,
                        manifest.versionName,
                        manifest.versionCode,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                )
                if (manifest.notes.isNotBlank()) {
                    Text(
                        text = manifest.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (downloading != null) {
                    LinearProgressIndicator(
                        progress = { downloadFraction(downloading) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = stringResource(
                            R.string.update_downloading_percent,
                            downloadPercent(downloading),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (state is UpdateUiState.Failed) {
                    Text(
                        text = stringResource(R.string.update_failed_summary, state.reason),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateUiState.ReadyToInstall -> AsteriskActionButton(
                    text = stringResource(R.string.update_install),
                    icon = Icons.Rounded.FileDownload,
                    onClick = { onInstall(state.filePath) },
                )
                is UpdateUiState.Downloading -> {}
                else -> AsteriskActionButton(
                    text = stringResource(R.string.update_download),
                    icon = Icons.Rounded.Download,
                    onClick = onDownload,
                )
            }
        },
        dismissButton = {
            if (!busy) {
                AsteriskActionButton(
                    text = stringResource(R.string.update_later),
                    icon = Icons.Rounded.Close,
                    onClick = onDismiss,
                )
            }
        },
    )
}

private fun downloadFraction(state: UpdateUiState.Downloading): Float {
    val total = state.total.takeIf { it > 0L } ?: return 0f
    return (state.received.toFloat() / total.toFloat()).coerceIn(0f, 1f)
}

private fun downloadPercent(state: UpdateUiState.Downloading): Int =
    (downloadFraction(state) * 100f).toInt()

private fun UpdateUiState.manifestOrNull(): UpdateManifest? =
    when (this) {
        is UpdateUiState.Available -> manifest
        is UpdateUiState.Downloading -> manifest
        is UpdateUiState.ReadyToInstall -> manifest
        else -> null
    }
