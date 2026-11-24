/*
 * SPDX-FileCopyrightText: 2026 kenway214
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.gamebar.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.android.gamebar.ui.components.*

@Composable
fun StyleTab(
    textSize: Int,
    onTextSizeChange: (Int) -> Unit,
    overlayWidthDp: Int,
    onOverlayWidthChange: (Int) -> Unit,
    paddingValue: Int,
    onPaddingValueChange: (Int) -> Unit,
    itemSpacing: Int,
    onItemSpacingChange: (Int) -> Unit,
    cornerRadius: Int,
    onCornerRadiusChange: (Int) -> Unit,
    bgAlpha: Int,
    onBgAlphaChange: (Int) -> Unit,
    bgColor: Int,
    onBgColorClick: () -> Unit,
    titleColor: Int,
    onTitleColorClick: () -> Unit,
    valueColor: Int,
    onValueColorClick: () -> Unit,
    onOpenFontSelector: () -> Unit,
    updateInterval: String,
    onUpdateIntervalClick: () -> Unit,
    overlayFormat: String,
    onOverlayFormatClick: () -> Unit,
    splitMode: String,
    onSplitModeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Dimensions & Sizing")
                OptionsCardContainer {
                    SliderRow(
                        title = "Text Size",
                        value = textSize.toFloat(),
                        range = 10f..40f,
                        steps = 30,
                        unit = "sp",
                        onValueChange = { onTextSizeChange(it.toInt()) },
                    )
                    CardDivider()
                    SliderRow(
                        title = "Overlay Length",
                        value = overlayWidthDp.toFloat(),
                        range = 160f..600f,
                        steps = 22,
                        unit = "dp",
                        onValueChange = { onOverlayWidthChange(it.toInt()) },
                    )
                    CardDivider()
                    SliderRow(
                        title = "Overlay Padding",
                        value = paddingValue.toFloat(),
                        range = 0f..32f,
                        steps = 16,
                        unit = "dp",
                        onValueChange = { onPaddingValueChange(it.toInt()) },
                    )
                    CardDivider()
                    SliderRow(
                        title = "Item Spacing",
                        value = itemSpacing.toFloat(),
                        range = 0f..30f,
                        steps = 15,
                        unit = "dp",
                        onValueChange = { onItemSpacingChange(it.toInt()) },
                    )
                    CardDivider()
                    SliderRow(
                        title = "Corner Radius",
                        value = cornerRadius.toFloat(),
                        range = 0f..50f,
                        steps = 10,
                        unit = "dp",
                        onValueChange = { onCornerRadiusChange(it.toInt()) },
                    )
                    CardDivider()
                    SliderRow(
                        title = "Background Opacity",
                        value = bgAlpha.toFloat(),
                        range = 0f..255f,
                        steps = 17,
                        onValueChange = { onBgAlphaChange(it.toInt()) },
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Colors & Typography")
                OptionsCardContainer {
                    ActionRow(
                        title = "Overlay Background Color",
                        subtitle = String.format("#%08X", bgColor),
                        previewColor = bgColor,
                        onClick = onBgColorClick,
                    )
                    CardDivider()
                    ActionRow(
                        title = "Stat Title Color",
                        subtitle = String.format("#%08X", titleColor),
                        previewColor = titleColor,
                        onClick = onTitleColorClick,
                    )
                    CardDivider()
                    ActionRow(
                        title = "Stat Value Color",
                        subtitle = String.format("#%08X", valueColor),
                        previewColor = valueColor,
                        onClick = onValueColorClick,
                    )
                    CardDivider()
                    ActionRow(
                        title = "Overlay Font Style",
                        subtitle = "Select system or custom font typography for overlay",
                        onClick = onOpenFontSelector,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Refresh & Layout Modes")
                OptionsCardContainer {
                    SelectOptionRow(
                        title = "Update Interval",
                        subtitle = "Telemetry refresh frequency",
                        selectedLabel = when (updateInterval) {
                            "500" -> "Every 500ms"
                            "2000" -> "Every 2 seconds"
                            "5000" -> "Every 5 seconds"
                            else -> "Every second"
                        },
                        onClick = onUpdateIntervalClick,
                    )
                    CardDivider()
                    SelectOptionRow(
                        title = "Overlay Format",
                        subtitle = "Toggle full details or minimal stats",
                        selectedLabel = if (overlayFormat == "minimal") "Minimal" else "Full",
                        onClick = onOverlayFormatClick,
                    )
                    CardDivider()
                    SelectOptionRow(
                        title = "Split Layout Mode",
                        subtitle = "Multi-column layout positioning",
                        selectedLabel = if (splitMode == "stacked") "Stacked" else "Side-by-Side",
                        onClick = onSplitModeClick,
                    )
                }
            }
        }
    }
}
