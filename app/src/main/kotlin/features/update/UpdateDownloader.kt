// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import utils.runCancellableHttpRequest

private const val UpdateConnectTimeoutMillis = 15_000
private const val UpdateReadTimeoutMillis = 30_000
private const val UpdateDownloadBufferSize = 64 * 1024
private const val UpdateProgressStepBytes = 256L * 1024

internal class UpdateDownloadException(message: String) : Exception(message)

internal suspend fun downloadUpdateApk(
    context: Context,
    manifest: UpdateManifest,
    onProgress: (received: Long, total: Long) -> Unit = { _, _ -> },
): File {
    val directory = File(context.filesDir, UpdateApkDirectoryName).apply { mkdirs() }
    val target = File(directory, UpdateApkFileName(manifest.versionCode))
    if (target.isFile && target.length() > 0L && digestMatches(target, manifest.shasum)) return target
    val partial = File(directory, target.name + ".part")
    partial.delete()
    runCancellableHttpRequest { track ->
        val connection = (URL(manifest.apkUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = UpdateConnectTimeoutMillis
            readTimeout = UpdateReadTimeoutMillis
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/octet-stream")
            setRequestProperty("User-Agent", updateUserAgent())
        }
        track(connection)
        try {
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP $code")
            val total = connection.contentLengthLong.takeIf { it > 0L } ?: manifest.size
            val sink = FileOutputStream(partial)
            try {
                connection.inputStream.use { input ->
                    val buffer = ByteArray(UpdateDownloadBufferSize)
                    var received = 0L
                    var reported = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        sink.write(buffer, 0, read)
                        received += read
                        if (received - reported >= UpdateProgressStepBytes) {
                            reported = received
                            onProgress(received, total)
                        }
                    }
                    onProgress(received, total)
                }
            } finally {
                sink.close()
            }
        } finally {
            connection.disconnect()
        }
    }
    if (partial.length() <= 0L) {
        partial.delete()
        throw UpdateDownloadException("Downloaded file is empty")
    }
    if (!digestMatches(partial, manifest.shasum)) {
        partial.delete()
        throw UpdateDownloadException("SHA-256 mismatch")
    }
    target.delete()
    if (!partial.renameTo(target)) {
        partial.delete()
        throw UpdateDownloadException("Cannot store the update file")
    }
    return target
}

internal fun isUpdateDownloaded(context: Context, manifest: UpdateManifest): File? {
    val file = File(File(context.filesDir, UpdateApkDirectoryName), UpdateApkFileName(manifest.versionCode))
    return file.takeIf { it.isFile && it.length() > 0L && digestMatches(it, manifest.shasum) }
}

internal fun canInstallUpdatePackages(context: Context): Boolean =
    context.packageManager.canRequestPackageInstalls()

internal fun requestInstallPermission(context: Context): Boolean =
    runCatching {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }.isSuccess

internal fun installUpdateApk(context: Context, file: File): Boolean {
    if (!canInstallUpdatePackages(context)) {
        requestInstallPermission(context)
        return false
    }
    return runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.isSuccess
}

private fun digestMatches(file: File, expected: String): Boolean {
    if (expected.isBlank()) return true
    return runCatching {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(UpdateDownloadBufferSize)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString("") { byte -> "%02x".format(byte) }
            .equals(expected.trim(), ignoreCase = true)
    }.getOrDefault(false)
}

private fun UpdateApkFileName(versionCode: Int): String = "AsteriskBOX-$versionCode.apk"

private const val UpdateApkDirectoryName = "updates"
