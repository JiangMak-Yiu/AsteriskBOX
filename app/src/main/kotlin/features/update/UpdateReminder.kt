// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.update

import android.content.Context

private const val UpdateReminderPreferencesName = "update_reminder"
private const val UpdateReminderVersionCodeKey = "notified_version_code"

/**
 * Checks for a newer build at startup and returns its manifest once per version, so the app
 * reminds the user only after an update is actually published.
 */
internal suspend fun pendingUpdateReminder(context: Context): UpdateManifest? {
    val outcome = fetchUpdateOutcome()
    val manifest = (outcome as? UpdateCheckOutcome.Available)?.manifest ?: return null
    UpdateController.applyAvailable(manifest)
    val preferences = context.getSharedPreferences(UpdateReminderPreferencesName, Context.MODE_PRIVATE)
    if (manifest.versionCode <= preferences.getInt(UpdateReminderVersionCodeKey, 0)) return null
    preferences.edit().putInt(UpdateReminderVersionCodeKey, manifest.versionCode).apply()
    return manifest
}
