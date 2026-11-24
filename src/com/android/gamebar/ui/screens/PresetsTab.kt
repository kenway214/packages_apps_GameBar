/*
 * SPDX-FileCopyrightText: 2026 kenway214
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.gamebar.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.android.gamebar.R
import com.android.gamebar.ui.components.*

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun PresetsTab(
    autoEnable: Boolean,
    onAutoEnableChange: (Boolean) -> Unit,
    onOpenPerAppConfig: () -> Unit,
    showLauncherIcon: Boolean,
    onShowLauncherIconChange: (Boolean) -> Unit,
    onSavePresetClick: () -> Unit,
    onImportPresetClick: () -> Unit,
    onResetDefaultsClick: () -> Unit,
    onOpenPresetManager: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Per-App Automation")
                OptionsCardContainer {
                    SwitchRow(
                        title = "Auto-Enable for Selected Apps",
                        subtitle = "Automatically turn GameBar on when entering designated games",
                        checked = autoEnable,
                        onCheckedChange = onAutoEnableChange,
                    )
                    CardDivider()
                    ActionRow(
                        title = "Configure Games & Apps",
                        subtitle = "Manage list of games with automatic overlay activation",
                        onClick = onOpenPerAppConfig,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Application Drawer")
                OptionsCardContainer {
                    SwitchRow(
                        title = "Show Launcher Icon",
                        subtitle = "Display GameBar shortcut in launcher application grid",
                        checked = showLauncherIcon,
                        onCheckedChange = onShowLauncherIconChange,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Presets Management")
                OptionsCardContainer {
                    ActionRow(
                        title = "Save Current Configuration",
                        subtitle = "Export active metric positions, colors, and layout to a preset",
                        onClick = onSavePresetClick,
                    )
                    CardDivider()
                    ActionRow(
                        title = "Import Preset from File",
                        subtitle = "Restore a previously exported JSON configuration preset",
                        onClick = onImportPresetClick,
                    )
                    CardDivider()
                    ActionRow(
                        title = "Reset to Factory Defaults",
                        subtitle = "Restore default colors, metrics, sizing, and gesture settings",
                        onClick = onResetDefaultsClick,
                    )
                    CardDivider()
                    ActionRow(
                        title = "Manage Saved Presets",
                        subtitle = "Switch between presets or delete existing configurations",
                        onClick = onOpenPresetManager,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "About GameBar")
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val packageInfo = runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
                        val versionName = packageInfo?.versionName ?: "15.5.0"

                        Text(
                            text = "GameBar v$versionName",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Universal real-time performance overlay toolkit for Android devices",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { ctx ->
                                android.widget.ImageView(ctx).apply {
                                    setImageDrawable(ctx.packageManager.getApplicationIcon(ctx.packageName))
                                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                                }
                            },
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(18.dp)),
                        )

                        Text(
                            text = "Developed by kenway214",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/kenway214/packages_apps_GameBar")))
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.brand_github),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("GitHub")
                            }

                            FilledTonalButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/kenway214/packages_apps_GameBar/issues")))
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BugReport,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Issues")
                            }

                            FilledTonalButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/pandemonium_haydn")))
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.brand_telegram),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Support")
                            }

                            FilledTonalButton(
                                onClick = {
                                    val url = context.getString(R.string.game_bar_user_guide_url)
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Guide")
                            }
                        }
                    }
                }
            }
        }
    }
}
