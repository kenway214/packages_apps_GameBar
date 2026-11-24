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
fun GesturesTab(
    singleTapEnable: Boolean,
    onSingleTapEnableChange: (Boolean) -> Unit,
    singleTapFunctionLabel: String,
    onSingleTapFunctionClick: () -> Unit,
    doubleTapEnable: Boolean,
    onDoubleTapEnableChange: (Boolean) -> Unit,
    doubleTapFunctionLabel: String,
    onDoubleTapFunctionClick: () -> Unit,
    longPressEnable: Boolean,
    onLongPressEnableChange: (Boolean) -> Unit,
    longPressFunctionLabel: String,
    onLongPressFunctionClick: () -> Unit,
    longPressTimeoutLabel: String,
    onLongPressTimeoutClick: () -> Unit,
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
                GroupHeader(title = "Single Tap Gesture")
                OptionsCardContainer {
                    SwitchRow(
                        title = "Enable Single Tap",
                        subtitle = "Tap overlay once to trigger quick action",
                        checked = singleTapEnable,
                        onCheckedChange = onSingleTapEnableChange,
                    )
                    if (singleTapEnable) {
                        CardDivider()
                        SelectOptionRow(
                            title = "Single Tap Action",
                            subtitle = "Action executed on single tap",
                            selectedLabel = singleTapFunctionLabel,
                            onClick = onSingleTapFunctionClick,
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Double Tap Gesture")
                OptionsCardContainer {
                    SwitchRow(
                        title = "Enable Double Tap",
                        subtitle = "Double-tap overlay to trigger quick action",
                        checked = doubleTapEnable,
                        onCheckedChange = onDoubleTapEnableChange,
                    )
                    if (doubleTapEnable) {
                        CardDivider()
                        SelectOptionRow(
                            title = "Double Tap Action",
                            subtitle = "Action executed on double tap",
                            selectedLabel = doubleTapFunctionLabel,
                            onClick = onDoubleTapFunctionClick,
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Long Press Gesture")
                OptionsCardContainer {
                    SwitchRow(
                        title = "Enable Long Press",
                        subtitle = "Press and hold overlay to trigger quick action",
                        checked = longPressEnable,
                        onCheckedChange = onLongPressEnableChange,
                    )
                    if (longPressEnable) {
                        CardDivider()
                        SelectOptionRow(
                            title = "Long Press Action",
                            subtitle = "Action executed on long press",
                            selectedLabel = longPressFunctionLabel,
                            onClick = onLongPressFunctionClick,
                        )
                        CardDivider()
                        SelectOptionRow(
                            title = "Long Press Timeout",
                            subtitle = "Hold duration required to trigger action",
                            selectedLabel = longPressTimeoutLabel,
                            onClick = onLongPressTimeoutClick,
                        )
                    }
                }
            }
        }
    }
}
