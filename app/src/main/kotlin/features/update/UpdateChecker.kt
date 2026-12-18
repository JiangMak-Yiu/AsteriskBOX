// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.update

import app.ProjectInfo
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import utils.runCancellableHttpRequest

internal const val UpdateManifestUrl = "https://abox.xn--9swa.com/update.json"

private const val UpdateHttpTimeoutMillis = 10_000

private val UpdateManifestJson = Json { ignoreUnknownKeys = true }

internal fun parseUpdateManifest(text: String): UpdateManifest =
    UpdateManifestJson.decodeFromString(UpdateManifest.serializer(), text)

internal fun evaluateUpdate(
    manifest: UpdateManifest,
    currentVersionCode: Int,
): UpdateCheckOutcome =
    if (manifest.versionCode > currentVersionCode) {
        UpdateCheckOutcome.Available(manifest)
    } else {
        UpdateCheckOutcome.UpToDate(manifest.versionName)
    }

internal suspend fun fetchUpdateOutcome(
    url: String = UpdateManifestUrl,
    currentVersionCode: Int = ProjectInfo.VERSION_CODE,
): UpdateCheckOutcome =
    try {
        val body = runCancellableHttpRequest { track ->
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = UpdateHttpTimeoutMillis
                readTimeout = UpdateHttpTimeoutMillis
                requestMethod = "GET"
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", updateUserAgent())
            }
            track(connection)
            try {
                val code = connection.responseCode
                if (code !in 200..299) error("HTTP $code")
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }
        evaluateUpdate(parseUpdateManifest(body), currentVersionCode)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (error: Exception) {
        UpdateCheckOutcome.Failed(error.message ?: error.javaClass.simpleName)
    }

internal fun updateUserAgent(): String =
    "${ProjectInfo.PROJECT_NAME}/${ProjectInfo.VERSION_NAME} (${ProjectInfo.VERSION_CODE})"
