/*
 * SPDX-FileCopyrightText: 2025-2026 kenway214
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.gamebar

import com.android.gamebar.utils.SysfsDetector
import java.io.BufferedReader
import java.io.FileReader
import java.io.IOException
import java.util.Locale

object GameBarGpuInfo {

    fun getGpuUsage(): String {
        val path = GameBarConfig.gpuUsagePath ?: return "N/A"
        val line = readLine(path) ?: return "N/A"
        val cleanLine = line.replace("%", "").trim()
        
        // Handle formats like "45@600" or "45 600" from some devfreq/mali drivers
        val token = when {
            cleanLine.contains("@") -> cleanLine.substringBefore("@").trim()
            cleanLine.contains(" ") -> cleanLine.substringBefore(" ").trim()
            else -> cleanLine
        }

        return try {
            val value = token.toInt()
            value.coerceIn(0, 100).toString()
        } catch (_: NumberFormatException) {
            "N/A"
        }
    }

    fun getGpuClock(): String {
        val path = GameBarConfig.gpuClockPath ?: return "N/A"
        val line = readLine(path) ?: return "N/A"
        val cleanLine = line.trim()
        return try {
            val firstToken = cleanLine.split("\\s+".toRegex())[0].replace(Regex("[^0-9]"), "")
            if (firstToken.isEmpty()) return "N/A"
            val raw = firstToken.toLong()
            val configuredDivider = GameBarConfig.gpuClockDivider
            val mhz = if (configuredDivider > 0) {
                raw / configuredDivider
            } else {
                when {
                    raw > 100_000_000L -> raw / 1_000_000L // Hz -> MHz
                    raw > 100_000L     -> raw / 1_000L     // KHz -> MHz
                    else               -> raw              // Already in MHz
                }
            }
            mhz.toString()
        } catch (_: Exception) {
            "N/A"
        }
    }

    fun getGpuTemp(): String {
        val (path, divider) = GameBarConfig.getGpuTempConfig()
        if (!path.isNullOrEmpty()) {
            val line = readLine(path)
            if (line != null) {
                val cleanLine = line.trim()
                try {
                    val raw = cleanLine.toInt()
                    val div = if (divider > 0) divider else 1000
                    val celsius = raw / div.toFloat()
                    if (celsius in 0f..150f) {
                        return String.format(Locale.getDefault(), "%.1f", celsius)
                    }
                } catch (_: NumberFormatException) {}
            }
        }

        // Fallback: HardwarePropertiesManager framework API
        GameBarConfig.context?.let { ctx ->
            SysfsDetector.getHardwarePropertiesGpuTemp(ctx)?.let { c ->
                return String.format(Locale.getDefault(), "%.1f", c)
            }
        }

        return "N/A"
    }

    private fun readLine(path: String): String? {
        return try {
            BufferedReader(FileReader(path)).use { it.readLine() }
        } catch (_: IOException) {
            null
        }
    }
}
