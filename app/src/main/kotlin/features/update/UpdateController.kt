// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.update

import android.content.Context
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** App-wide update state shared by the About page and the startup reminder. */
internal object UpdateController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    fun check() {
        val current = _state.value
        if (current is UpdateUiState.Checking || current is UpdateUiState.Downloading) return
        _state.value = UpdateUiState.Checking
        scope.launch {
            _state.value = when (val outcome = fetchUpdateOutcome()) {
                is UpdateCheckOutcome.UpToDate -> UpdateUiState.UpToDate(outcome.versionName)
                is UpdateCheckOutcome.Available -> UpdateUiState.Available(outcome.manifest)
                is UpdateCheckOutcome.Failed -> UpdateUiState.Failed(outcome.message)
            }
        }
    }

    internal fun applyAvailable(manifest: UpdateManifest) {
        val current = _state.value
        if (current is UpdateUiState.Downloading || current is UpdateUiState.ReadyToInstall) return
        _state.value = UpdateUiState.Available(manifest)
    }

    fun download(context: Context, manifest: UpdateManifest) {
        val appContext = context.applicationContext
        val current = _state.value
        if (current is UpdateUiState.Downloading) return
        isUpdateDownloaded(appContext, manifest)?.let { file ->
            _state.value = UpdateUiState.ReadyToInstall(manifest, file.absolutePath)
            return
        }
        _state.value = UpdateUiState.Downloading(manifest, 0L, manifest.size)
        scope.launch {
            try {
                val file = downloadUpdateApk(appContext, manifest) { received, total ->
                    _state.value = UpdateUiState.Downloading(manifest, received, total)
                }
                _state.value = UpdateUiState.ReadyToInstall(manifest, file.absolutePath)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _state.value = UpdateUiState.Failed(error.message ?: error.javaClass.simpleName)
            }
        }
    }

    fun install(context: Context, manifest: UpdateManifest, filePath: String) {
        val file = File(filePath)
        if (!installUpdateApk(context, file)) {
            if (!canInstallUpdatePackages(context)) return
            _state.value = UpdateUiState.Failed("Cannot open the installer")
            return
        }
        _state.value = UpdateUiState.Idle
    }

    /** One silent check per app process; the About page keeps whatever it found. */
    fun checkOnceInBackground() {
        if (_state.value !is UpdateUiState.Idle) return
        check()
    }
}
