// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package app.modes

const val ColorModeSystem = 0
const val ColorModeLight = 1
const val ColorModeDark = 2

fun normalizeColorMode(value: Int): Int = when (value) {
    ColorModeSystem, ColorModeLight, ColorModeDark -> value
    else -> ColorModeSystem
}

// How the home "network activity" card draws its history.
const val NetworkActivityStyleDotted = 0
const val NetworkActivityStyleLines = 1

fun normalizeNetworkActivityStyle(value: Int): Int = when (value) {
    NetworkActivityStyleDotted, NetworkActivityStyleLines -> value
    else -> NetworkActivityStyleDotted
}

const val LanguageModeSystem = 0
const val LanguageModeEnglish = 1
const val LanguageModeSimplifiedChinese = 2

// Bottom navigation bar layout: the full-width glass bar or the compact
// circle-pill bar with icon-only tabs.
const val NavigationBarStyleClassic = 0
const val NavigationBarStyleCompact = 1

fun normalizeNavigationBarStyle(value: Int): Int = when (value) {
    NavigationBarStyleClassic, NavigationBarStyleCompact -> value
    else -> NavigationBarStyleClassic
}

const val MainSwitchLocationNavigationBar = 0
const val MainSwitchLocationHomeCard = 1

fun normalizeMainSwitchLocation(value: Int): Int = when (value) {
    MainSwitchLocationNavigationBar, MainSwitchLocationHomeCard -> value
    else -> MainSwitchLocationNavigationBar
}

const val AppIconDefault = 0
const val AppIconBlackWhite = 1
const val AppIconCyberpunk = 2
const val AppIconDark = 3
const val AppIconDruid = 4
const val AppIconHalloween = 5
const val AppIconHeavens = 6
const val AppIconLight = 7
const val AppIconMidnight = 8
const val AppIconNekobox = 9
const val AppIconOldNekoboxPlus = 10
const val AppIconPink = 11
const val AppIconRed = 12
const val AppIconRussian = 13
const val AppIconText = 14

/** Unknown stored values (older build, resource removed) fall back to the default icon. */
fun normalizeAppIcon(value: Int): Int = if (value in AppIconDefault..AppIconText) value else AppIconDefault

const val QuickSettingsTileLongPressOpenApp = 0
const val QuickSettingsTileLongPressSwitchProxy = 1

fun normalizeQuickSettingsTileLongPress(value: Int): Int = when (value) {
    QuickSettingsTileLongPressOpenApp, QuickSettingsTileLongPressSwitchProxy -> value
    else -> QuickSettingsTileLongPressOpenApp
}
