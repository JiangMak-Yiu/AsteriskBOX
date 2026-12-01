// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package system

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import app.modes.AppIconDefault
import app.modes.normalizeAppIcon

/**
 * Switches the launcher icon by enabling exactly one launcher alias per
 * icon (manifest activity-alias entries, `app.ui.LauncherAlias*`). The
 * default entry keeps its historical name (`app.ui.LauncherActivityAlias`)
 * so existing launcher pins and the hide-icon feature keep working.
 *
 * Mutually exclusive with [AndroidLauncherIcon]: hiding the icon wins, and
 * a hidden state survives icon switches (the chosen alias is merely
 * recorded; every launcher alias is disabled while hidden).
 */
object LauncherIconSwitcher {

    /** Manifest alias class names, index-aligned with the AppIcon* mode values. */
    val ALIASES = listOf(
        "app.ui.LauncherActivityAlias", // AppIconDefault
        "app.ui.LauncherAliasBlackWhite",
        "app.ui.LauncherAliasCyberpunk",
        "app.ui.LauncherAliasDark",
        "app.ui.LauncherAliasDruid",
        "app.ui.LauncherAliasHalloween",
        "app.ui.LauncherAliasHeavens",
        "app.ui.LauncherAliasLight",
        "app.ui.LauncherAliasMidnight",
        "app.ui.LauncherAliasNekobox",
        "app.ui.LauncherAliasOldNekoboxPlus",
        "app.ui.LauncherAliasPink",
        "app.ui.LauncherAliasRed",
        "app.ui.LauncherAliasRussian",
        "app.ui.LauncherAliasText",
    )

    fun resolveCurrent(context: Context): Int {
        val pm = context.packageManager
        return ALIASES.indexOfFirst { alias ->
            pm.getComponentEnabledSetting(ComponentName(context.packageName, alias)) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }.let { if (it >= 0) it else AppIconDefault }
    }

    /**
     * Applies [rawIcon] unless the launcher icon is currently hidden (the
     * hidden state takes precedence and the requested value is still the
     * state to persist). Returns true when component states changed.
     */
    fun apply(context: Context, rawIcon: Int): Boolean {
        val icon = normalizeAppIcon(rawIcon)
        val hidden = AndroidLauncherIcon.isHidden(context)
        var changed = false
        ALIASES.forEachIndexed { index, alias ->
            val target = when {
                hidden -> PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                index == icon -> PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                else -> PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            if (setAliasState(context, alias, target)) changed = true
        }
        return changed
    }

    private fun setAliasState(
        context: Context,
        alias: String,
        state: Int,
    ): Boolean {
        val component = ComponentName(context.packageName, alias)
        val pm = context.packageManager
        if (pm.getComponentEnabledSetting(component) == state) return false
        pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
        return true
    }
}
