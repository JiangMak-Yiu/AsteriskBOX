// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package features.outbound.list

import app.modes.OutboundListLayoutAuto
import app.modes.OutboundListLayoutDouble
import app.modes.OutboundListLayoutMultiple
import app.modes.OutboundListLayoutSingle
import app.modes.OutboundListLayoutUltraCompact

internal const val OutboundListBaseBottomExtraDp = 12
internal const val OutboundGridSpacingDp = 8
internal const val OutboundCardHeightDp = 76
internal const val OutboundUltraCompactCardHeightDp = 56

// 单列卡片占满宽度，一行标题就够，不需要双列那样的两行高度。
internal const val OutboundSingleColumnCardHeightDp = 60

internal data class OutboundCardMenuIconOffsetDp(
    val x: Int,
    val y: Int,
)

internal fun outboundCardMenuIconOffsetDp(
    touchTargetDp: Int,
    iconSizeDp: Int,
): OutboundCardMenuIconOffsetDp {
    require(touchTargetDp >= iconSizeDp)
    val centeredInsetDp = (touchTargetDp - iconSizeDp) / 2
    return OutboundCardMenuIconOffsetDp(
        x = centeredInsetDp,
        y = -centeredInsetDp,
    )
}

internal fun resolveOutboundListColumns(
    layout: Int,
    isWideScreen: Boolean,
): Int = when (layout) {
    OutboundListLayoutSingle -> 1
    OutboundListLayoutDouble -> 2
    OutboundListLayoutMultiple -> 3
    OutboundListLayoutUltraCompact -> 2
    OutboundListLayoutAuto -> if (isWideScreen) 3 else 2
    else -> if (isWideScreen) 3 else 2
}

internal fun Long?.toOutboundPingSortKey(): Long {
    return when {
        this == null -> Long.MAX_VALUE
        this < 0L -> Long.MAX_VALUE - 1L
        else -> this
    }
}
