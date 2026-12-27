// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ui.layout.ProxyNodeLayout
import ui.theme.AsteriskShapeTokens

@Composable
internal fun ProxyNodeDelayLine(
    protocol: String,
    delayText: String,
    delayColor: Color,
    testing: Boolean,
    enabled: Boolean,
    layout: ProxyNodeLayout,
    onClick: () -> Unit,
    selected: Boolean = false,
    onClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
) {
    val labelStyle = layout.delayLabelStyle
    val delayTextStyle = layout.delayTextStyle
    // Only the latency readout reacts to taps/long-presses: the rest of the footer belongs to
    // the card, so a tap on the chip or the empty space must not start a delay test.
    val readoutModifier = if (onLongClick != null && enabled && !testing) {
        Modifier.combinedClickable(
            onClickLabel = onClickLabel,
            onClick = onClick,
            onLongClick = onLongClick,
            onLongClickLabel = onLongClickLabel,
            hapticFeedbackEnabled = true,
        )
    } else if (onLongClick != null) {
        val delayInteractionSource = remember { MutableInteractionSource() }
        val currentOnLongClick = rememberUpdatedState(onLongClick)
        val hapticFeedback = LocalHapticFeedback.current
        Modifier.asteriskLongPressOnly(
            interactionSource = delayInteractionSource,
            indication = LocalIndication.current,
            onLongClickLabel = onLongClickLabel,
            hapticFeedback = hapticFeedback,
            onLongClickState = currentOnLongClick,
        )
    } else {
        Modifier.clickable(enabled = enabled, onClickLabel = onClickLabel) { if (!testing) onClick() }
    }
    Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(layout.delaySlotHeight)
                .wrapContentHeight(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsteriskInfoChip(
                text = protocol,
                modifier = Modifier.weight(1f, fill = false),
                emphasized = selected,
                horizontalPadding = layout.chipPadding,
                textStyle = labelStyle,
            )
            Box(
                modifier = Modifier
                    .height(layout.delaySlotHeight)
                    .padding(end = layout.delayEndPadding)
                    .clip(AsteriskShapeTokens.Pill)
                    .then(readoutModifier)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (testing) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(if (layout.ultraCompact) 14.dp else 20.dp)
                            .semantics { contentDescription = delayText },
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Text(
                        text = delayText,
                        style = delayTextStyle,
                        fontWeight = FontWeight.Medium,
                        color = delayColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
}
