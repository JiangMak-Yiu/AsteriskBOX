// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.update

import kotlinx.serialization.Serializable

/** Manifest served at [UpdateManifestUrl]; see the release pipeline for its fields. */
@Serializable
internal data class UpdateManifest(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val shasum: String = "",
    val size: Long = 0L,
    val minAndroid: String? = null,
    val notes: String = "",
    val publishedAt: String? = null,
    val releaseUrl: String? = null,
    val githubApkUrl: String? = null,
)

internal sealed interface UpdateCheckOutcome {
    data class UpToDate(val versionName: String) : UpdateCheckOutcome
    data class Available(val manifest: UpdateManifest) : UpdateCheckOutcome
    data class Failed(val message: String) : UpdateCheckOutcome
}

internal sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val versionName: String) : UpdateUiState
    data class Available(val manifest: UpdateManifest) : UpdateUiState
    data class Downloading(val manifest: UpdateManifest, val received: Long, val total: Long) : UpdateUiState
    data class ReadyToInstall(val manifest: UpdateManifest, val filePath: String) : UpdateUiState
    data class Failed(val reason: String) : UpdateUiState
}
