/*
 * SPDX-FileCopyrightText: 2025-2026 kenway214
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.gamebar

import java.io.BufferedReader
import java.io.FileReader
import java.io.IOException

object GameBarMemInfo {

    fun getRamUsage(): String {
        var memTotal = 0L
        var memAvailable = 0L

        try {
            BufferedReader(FileReader(GameBarConfig.procMeminfoPath)).use { br ->
                var line: String?
                while (br.readLine().also { line = it } != null) {
                    line?.let {
                        when {
                            it.startsWith("MemTotal:") -> memTotal = parseMemValue(it)
                            it.startsWith("MemAvailable:") -> memAvailable = parseMemValue(it)
                        }
                        if (memTotal > 0 && memAvailable > 0) {
                            return@use
                        }
                    }
                }
            }
        } catch (_: IOException) {
            return "N/A"
        }

        if (memTotal == 0L) {
            return "N/A"
        }

        val usedKb = memTotal - memAvailable
        val usedMb = usedKb / 1024
        return usedMb.toString()
    }

    private fun parseMemValue(line: String): Long {
        val parts = line.split("\\s+".toRegex())
        if (parts.size < 2) {
            return 0L
        }
        return try {
            parts[1].toLong()
        } catch (_: NumberFormatException) {
            0L
        }
    }

    fun getRamSpeed(): String {
        val path = GameBarConfig.ramFreqPath ?: return "N/A"
        try {
            BufferedReader(FileReader(path)).use { br ->
                val line = br.readLine()
                if (!line.isNullOrEmpty()) {
                    val raw = line.trim().split("\\s+".toRegex())[0].replace(Regex("[^0-9]"), "").toLongOrNull()
                    if (raw != null) {
                        val mhz = when {
                            raw > 100_000_000L -> raw / 1_000_000f // Hz -> MHz
                            raw > 100_000L     -> raw / 1_000f     // KHz -> MHz
                            else               -> raw.toFloat()    // Already MHz
                        }
                        return if (mhz >= 1000f) {
                            String.format("%.3f GHz", mhz / 1000f)
                        } else {
                            String.format("%.0f MHz", mhz)
                        }
                    }
                }
            }
        } catch (_: Exception) {}
        return "N/A"
    }

    fun getRamTemp(): String {
        val (path, divider) = GameBarConfig.getRamTempConfig()
        if (path.isNullOrEmpty()) return "N/A"
        try {
            BufferedReader(FileReader(path)).use { br ->
                val line = br.readLine()
                if (!line.isNullOrEmpty()) {
                    val raw = line.trim().toIntOrNull()
                    if (raw != null) {
                        val div = if (divider > 0) divider else 1000
                        val celsius = raw / div.toFloat()
                        return String.format("%.1f°C", celsius)
                    }
                }
            }
        } catch (_: Exception) {}
        return "N/A"
    }

    fun getAppRamUsage(context: android.content.Context, packageName: String): String {
        try {
            val am = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val pids = am.runningAppProcesses?.filter { it.processName == packageName }?.map { it.pid }?.toIntArray()
            if (pids != null && pids.isNotEmpty()) {
                val memInfos = am.getProcessMemoryInfo(pids)
                var totalPssKb = 0
                for (info in memInfos) {
                    totalPssKb += info.totalPss
                }
                return (totalPssKb / 1024).toString()
            }
        } catch (_: Exception) {}
        return "N/A"
    }
}
