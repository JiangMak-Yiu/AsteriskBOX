// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.R
import app.modes.MainSwitchLocationHomeCard
import app.modes.MainSwitchLocationNavigationBar
import app.modes.NavigationBarStyleClassic
import app.modes.NavigationBarStyleCompact
import app.modes.QuickSettingsTileLongPressOpenApp
import app.modes.QuickSettingsTileLongPressSwitchProxy
import ui.KeyColors
import kotlin.math.roundToInt
import ui.components.AsteriskSegmentItem
import ui.components.AsteriskSegmentedControl
import ui.components.IconAccent
import ui.icons.AsteriskIcons as Icons

/**
 * Personalization controls hosted by the Appearance section's popup.
 *
 * Renders the light/system/dark theme selector (a Material 3 single-choice
 * segmented button row), the accent colour picker (a single-row strip of
 * solid colour circles with a sweep-gradient dot for the dynamic option),
 * the network activity chart style, navigation controls and main switch location.
 *
 * The callbacks are passed straight through to the host's
 * `updateAppState { ... .copy(...) }` path so persistence and the live theme
 * resolution keep working exactly as they did when these controls were inline.
 */
@Composable
internal fun PersonalizationSettingsContent(
    colorModeOptions: List<String>,
    colorMode: Int,
    keyColorOptions: List<String>,
    seedIndex: Int,
    chartStyleOptions: List<String>,
    networkActivityStyle: Int,
    navigationBarStyle: Int,
    mainSwitchLocation: Int,
    quickSettingsTileLongPress: Int,
    appIcon: Int,
    autoHideNavigationBar: Boolean,
    uiScalePercent: Int,
    onColorModeChange: (Int) -> Unit,
    onSeedIndexChange: (Int) -> Unit,
    onNetworkActivityStyleChange: (Int) -> Unit,
    onNavigationBarStyleChange: (Int) -> Unit,
    onMainSwitchLocationChange: (Int) -> Unit,
    onQuickSettingsTileLongPressChange: (Int) -> Unit,
    onAppIconChange: (Int) -> Unit,
    onAutoHideNavigationBarChange: (Boolean) -> Unit,
    onUiScalePercentChange: (Int) -> Unit,
) {
    SettingsSegmentedRow(
        title = stringResource(R.string.settings_color_mode),
        options = colorModeOptions,
        selectedIndex = colorMode,
        onSelectedIndexChange = onColorModeChange,
    )
    UiScaleSlider(
        percent = uiScalePercent,
        onChange = onUiScalePercentChange,
    )
    ThemeColorDotPicker(
        options = keyColorOptions,
        selectedIndex = seedIndex,
        onSelectedIndexChange = onSeedIndexChange,
    )
    SettingsSegmentedRow(
        title = stringResource(R.string.settings_network_activity_style),
        options = chartStyleOptions,
        selectedIndex = networkActivityStyle,
        onSelectedIndexChange = onNetworkActivityStyleChange,
    )
    SettingsSegmentedRow(
        title = stringResource(R.string.settings_navigation_bar_style),
        options = listOf(
            stringResource(R.string.option_nav_bar_classic),
            stringResource(R.string.option_nav_bar_compact),
        ),
        // Bind to the persisted constants, not list positions, so reordering
        // the labels can never change which bar the stored value selects.
        values = listOf(NavigationBarStyleClassic, NavigationBarStyleCompact),
        selectedIndex = navigationBarStyle,
        onSelectedIndexChange = onNavigationBarStyleChange,
    )
    SettingsSegmentedRow(
        title = stringResource(R.string.settings_main_switch_location),
        options = listOf(
            stringResource(R.string.option_main_switch_navigation_bar),
            stringResource(R.string.option_main_switch_home_card),
        ),
        values = listOf(MainSwitchLocationNavigationBar, MainSwitchLocationHomeCard),
        selectedIndex = mainSwitchLocation,
        onSelectedIndexChange = onMainSwitchLocationChange,
    )
    AppIconPicker(
        selectedIndex = appIcon,
        onSelectedIndexChange = onAppIconChange,
    )
    SettingsSegmentedRow(
        title = stringResource(R.string.settings_quick_settings_tile_long_press),
        options = listOf(
            stringResource(R.string.option_quick_settings_tile_open_app),
            stringResource(R.string.option_quick_settings_tile_switch_proxy),
        ),
        values = listOf(QuickSettingsTileLongPressOpenApp, QuickSettingsTileLongPressSwitchProxy),
        selectedIndex = quickSettingsTileLongPress,
        onSelectedIndexChange = onQuickSettingsTileLongPressChange,
    )
    SettingsSwitchRow(
        title = stringResource(R.string.settings_auto_hide_navigation_bar),
        summary = stringResource(R.string.settings_auto_hide_navigation_bar_summary),
        icon = Icons.Rounded.ExpandMore,
        checked = autoHideNavigationBar,
        onCheckedChange = onAutoHideNavigationBarChange,
        accent = IconAccent.MaskBlueVariant,
    )
}

/** 界面缩放（80%–130%）：松手才应用，避免拖动过程中整屏连续重排。 */
@Composable
private fun UiScaleSlider(percent: Int, onChange: (Int) -> Unit) {
    var draft by remember(percent) { mutableIntStateOf(percent.coerceIn(80, 130)) }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.settings_ui_scale),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "$draft%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = draft.toFloat(),
            onValueChange = { draft = it.roundToInt() },
            onValueChangeFinished = { onChange(draft.coerceIn(80, 130)) },
            valueRange = 80f..130f,
            steps = 9,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** 应用图标选择:横向滚动的缩略图行,选中带描边圈;切换即时生效(启停 launcher alias)。 */
@Composable
private fun AppIconPicker(
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
) {
    val icons = remember {
        listOf(
            R.drawable.ic_launcher_default,
            R.drawable.ic_launcher_black_white,
            R.drawable.ic_launcher_cyberpunk,
            R.drawable.ic_launcher_dark,
            R.drawable.ic_launcher_druid,
            R.drawable.ic_launcher_halloween,
            R.drawable.ic_launcher_heavens,
            R.drawable.ic_launcher_light,
            R.drawable.ic_launcher_midnight,
            R.drawable.ic_launcher_nekobox,
            R.drawable.ic_launcher_old_nekobox_plus,
            R.drawable.ic_launcher_pink,
            R.drawable.ic_launcher_red,
            R.drawable.ic_launcher_russian,
            R.drawable.ic_launcher_text,
        )
    }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = stringResource(R.string.settings_app_icon),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        val safeIndex = if (selectedIndex in icons.indices) selectedIndex else 0
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icons.forEachIndexed { index, res ->
                val isSelected = safeIndex == index
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = androidx.compose.ui.semantics.Role.RadioButton,
                            onClickLabel = stringResource(R.string.settings_app_icon),
                        ) {
                            onSelectedIndexChange(index)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(res),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(32.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape,
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSegmentedRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    values: List<Int> = options.indices.toList(),
) {
    val optionValues = if (values.size == options.size) values else options.indices.toList()
    val safeIndex = optionValues.indexOf(selectedIndex).coerceAtLeast(0)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        AsteriskSegmentedControl(
            items = options.mapIndexed { index, label -> AsteriskSegmentItem(optionValues[index], label) },
            selectedValue = optionValues[safeIndex],
            onSelected = onSelectedIndexChange,
        )
    }
}

@Composable
private fun ThemeColorDotPicker(
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = stringResource(R.string.settings_theme_color),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        val safeIndex = if (selectedIndex in options.indices) selectedIndex else 0
        // Keep every accent reachable when the single-row picker exceeds the screen width.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = safeIndex == index
                val accent = accentColorFor(index)
                // Selection ring colour: track the actual colour the dot
                // shows so the ring reads as part of the same accent when
                // selected. For the dynamic (index 0) option the dot is a
                // rainbow sweep, but the spec asks the ring to use the
                // currently-resolved dynamic accent (MaterialTheme primary)
                // so the selection state reads as one coherent colour.
                val ringColor = accent
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = androidx.compose.ui.semantics.Role.RadioButton,
                            onClickLabel = label,
                        ) {
                            onSelectedIndexChange(index)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        // Outer ring: same colour as the dot, but with a
                        // clearly visible gap to the inner dot. The ring is
                        // a stroked border (no shadow, no extra decoration).
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .border(
                                    width = 2.dp,
                                    color = ringColor,
                                    shape = CircleShape,
                                ),
                        )
                    }
                    // Inner dot: solid accent for explicit colours, sweep
                    // gradient for the dynamic (index 0) option. Diameter is
                    // 18dp so the gap between ring (28dp outer, 24dp inner
                    // edge) and dot reads as 3dp on each side - clearly
                    // visible but tight enough to keep the row single-line.
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(
                                brush = if (index == 0) dynamicAccentBrush()
                                else solidBrush(accent),
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }
    }
}

/**
 * Solid colour brush helper - kept tiny so the dot's `background(brush = ...)`
 * call has a single uniform call site regardless of which path is taken
 * (gradient vs solid).
 */
private fun solidBrush(color: Color): Brush = SolidColor(color)

/**
 * Sweep gradient for the "system dynamic accent" option. Goes around the
 * circle once so the whole inner dot reads as a continuous rainbow ring
 * without hard sector seams. Centre stays at the start colour so the dot
 * has no internal hole.
 */
private fun dynamicAccentBrush(): Brush = Brush.sweepGradient(
    0.00f to Color(0xFFFF3B30), // red
    0.17f to Color(0xFFFF9500), // orange
    0.33f to Color(0xFFFFCC00), // yellow
    0.50f to Color(0xFF34C759), // green
    0.67f to Color(0xFF007AFF), // blue
    0.83f to Color(0xFF5856D6), // indigo
    1.00f to Color(0xFFFF3B30), // back to red - closes the loop
)

/**
 * Resolves the fill colour for the i-th seed option. Index 0 is the
 * "system default / dynamic" accent - it returns the resolved primary so
 * the selection ring and any non-gradient fallback both reflect the
 * colour the user is actually seeing in the live theme. Indices
 * 1..KeyColors.size map to [KeyColors].
 */
@Composable
private fun accentColorFor(index: Int): Color = when (index) {
    0 -> MaterialTheme.colorScheme.primary
    else -> KeyColors.getOrNull(index - 1) ?: MaterialTheme.colorScheme.primary
}
