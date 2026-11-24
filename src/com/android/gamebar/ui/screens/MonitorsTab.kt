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
fun MonitorsTab(
    fpsEnable: Boolean,
    onFpsEnableChange: (Boolean) -> Unit,
    fpsDisplayMode: String,
    onFpsDisplayModeClick: () -> Unit,
    fpsMethod: String,
    onFpsMethodClick: () -> Unit,
    frameTimeEnable: Boolean,
    onFrameTimeEnableChange: (Boolean) -> Unit,
    tempEnable: Boolean,
    onTempEnableChange: (Boolean) -> Unit,
    cpuUsageEnable: Boolean,
    onCpuUsageEnableChange: (Boolean) -> Unit,
    cpuClockEnable: Boolean,
    onCpuClockEnableChange: (Boolean) -> Unit,
    cpuTempEnable: Boolean,
    onCpuTempEnableChange: (Boolean) -> Unit,
    ramEnable: Boolean,
    onRamEnableChange: (Boolean) -> Unit,
    ramSpeedEnable: Boolean,
    onRamSpeedEnableChange: (Boolean) -> Unit,
    ramTempEnable: Boolean,
    onRamTempEnableChange: (Boolean) -> Unit,
    gpuUsageEnable: Boolean,
    onGpuUsageEnableChange: (Boolean) -> Unit,
    gpuClockEnable: Boolean,
    onGpuClockEnableChange: (Boolean) -> Unit,
    gpuTempEnable: Boolean,
    onGpuTempEnableChange: (Boolean) -> Unit,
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
                GroupHeader(title = "Framerate & Performance")
                OptionsCardContainer {
                    SwitchRow(
                        title = "FPS Overlay",
                        subtitle = "Display real-time render framerate",
                        checked = fpsEnable,
                        onCheckedChange = onFpsEnableChange,
                    )
                    CardDivider()
                    SelectOptionRow(
                        title = "FPS Display Mode",
                        subtitle = "Choose between basic and 1% / 0.1% low stats",
                        selectedLabel = if (fpsDisplayMode == "advanced") "Advanced (1% / 0.1%)" else "Basic (Current)",
                        onClick = onFpsDisplayModeClick,
                    )
                    CardDivider()
                    SelectOptionRow(
                        title = "FPS Measurement Method",
                        subtitle = "Select API polling source",
                        selectedLabel = if (fpsMethod == "legacy") "Legacy Sysfs" else "New API (SurfaceFlinger)",
                        onClick = onFpsMethodClick,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "Frame Render Time",
                        subtitle = "Show individual frame time in milliseconds",
                        checked = frameTimeEnable,
                        onCheckedChange = onFrameTimeEnableChange,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "Battery Temperature",
                        subtitle = "Show device battery thermal sensor readout",
                        checked = tempEnable,
                        onCheckedChange = onTempEnableChange,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "CPU & Memory Sensors")
                OptionsCardContainer {
                    SwitchRow(
                        title = "CPU Usage",
                        subtitle = "Show overall processor utilization percentage",
                        checked = cpuUsageEnable,
                        onCheckedChange = onCpuUsageEnableChange,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "CPU Clock Speeds",
                        subtitle = "Show frequency of individual CPU cluster cores",
                        checked = cpuClockEnable,
                        onCheckedChange = onCpuClockEnableChange,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "CPU Temperature",
                        subtitle = "Show CPU core thermal zone temperature",
                        checked = cpuTempEnable,
                        onCheckedChange = onCpuTempEnableChange,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "RAM Usage",
                        subtitle = "Show currently consumed system memory in MB",
                        checked = ramEnable,
                        onCheckedChange = onRamEnableChange,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "RAM Frequency",
                        subtitle = "Show memory bus operational frequency in GHz",
                        checked = ramSpeedEnable,
                        onCheckedChange = onRamSpeedEnableChange,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "RAM Temperature",
                        subtitle = "Show memory hardware thermal zone temperature",
                        checked = ramTempEnable,
                        onCheckedChange = onRamTempEnableChange,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupHeader(title = "Graphics Processor (GPU)")
                OptionsCardContainer {
                    SwitchRow(
                        title = "GPU Usage",
                        subtitle = "Show graphics engine load percentage",
                        checked = gpuUsageEnable,
                        onCheckedChange = onGpuUsageEnableChange,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "GPU Clock Speed",
                        subtitle = "Show current GPU core frequency in MHz",
                        checked = gpuClockEnable,
                        onCheckedChange = onGpuClockEnableChange,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "GPU Temperature",
                        subtitle = "Show GPU hardware thermal sensor temperature",
                        checked = gpuTempEnable,
                        onCheckedChange = onGpuTempEnableChange,
                    )
                }
            }
        }
    }
}
