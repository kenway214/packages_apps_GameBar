/*
 * SPDX-FileCopyrightText: 2026 kenway214
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.gamebar.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.android.gamebar.GameBar
import com.android.gamebar.GameBarMonitorService
import com.android.gamebar.FpsRecordControlOverlayService
import com.android.gamebar.model.GameBarTab
import com.android.gamebar.model.SelectOption
import com.android.gamebar.ui.components.*

@Composable
fun GeneralTab(
    gameBarEnabled: Boolean,
    onGameBarEnabledChange: (Boolean) -> Unit,
    fpsRecordControlEnabled: Boolean,
    onFpsRecordControlEnabledChange: (Boolean) -> Unit,
    overlayFormat: String,
    onOverlayFormatClick: () -> Unit,
    splitMode: String,
    onSplitModeClick: () -> Unit,
    onOpenFpsRecord: () -> Unit,
    onNavigateTab: (GameBarTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val hasOverlayPermission = Settings.canDrawOverlays(context)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        if (!hasOverlayPermission) {
            item {
                InfoBannerCard(
                    message = "Overlay permission required. Tap here to grant permission in Android Settings.",
                    isWarning = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            MasterSwitchCard(
                title = "Enable GameBar Overlay",
                subtitle = "Universal real-time performance and system metric overlay",
                checked = gameBarEnabled,
                onCheckedChange = { checked ->
                    if (checked && !Settings.canDrawOverlays(context)) {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                        return@MasterSwitchCard
                    }
                    onGameBarEnabledChange(checked)
                },
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Display Configuration")
                OptionsCardContainer {
                    SelectOptionRow(
                        title = "Overlay Format",
                        subtitle = "Choose between detailed view and minimal view",
                        selectedLabel = if (overlayFormat == "minimal") "Minimal" else "Full",
                        onClick = onOverlayFormatClick,
                    )
                    CardDivider()
                    SelectOptionRow(
                        title = "Split Mode",
                        subtitle = "Multi-column stats alignment layout",
                        selectedLabel = if (splitMode == "stacked") "Stacked" else "Side-by-Side",
                        onClick = onSplitModeClick,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "FPS Recording")
                OptionsCardContainer {
                    SwitchRow(
                        title = "Floating Recording Bubble",
                        subtitle = "Draggable play/record overlay bubble without main gamebar",
                        checked = fpsRecordControlEnabled,
                        onCheckedChange = onFpsRecordControlEnabledChange,
                    )
                    CardDivider()
                    ActionRow(
                        title = "View FPS Records",
                        subtitle = "Inspect recorded frametime charts, logs, and statistics",
                        onClick = onOpenFpsRecord,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Quick Navigation")
                OptionsCardContainer {
                    ActionRow(
                        title = "Performance & Sensor Monitors",
                        subtitle = "Toggle FPS, CPU, GPU, RAM, and temperature readouts",
                        onClick = { onNavigateTab(GameBarTab.MONITORS) },
                    )
                    CardDivider()
                    ActionRow(
                        title = "Visual Customization & Styling",
                        subtitle = "Adjust sizes, colors, font styling, and spacing",
                        onClick = { onNavigateTab(GameBarTab.STYLE) },
                    )
                    CardDivider()
                    ActionRow(
                        title = "Overlay Gesture Controls",
                        subtitle = "Configure single tap, double tap, and long press actions",
                        onClick = { onNavigateTab(GameBarTab.GESTURES) },
                    )
                    CardDivider()
                    ActionRow(
                        title = "Presets & Per-App Config",
                        subtitle = "Manage game presets and per-app auto-enable rules",
                        onClick = { onNavigateTab(GameBarTab.PRESETS) },
                    )
                }
            }
        }
    }
}
