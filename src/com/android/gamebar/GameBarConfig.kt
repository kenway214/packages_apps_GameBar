/*
 * SPDX-FileCopyrightText: 2025-2026 kenway214
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.gamebar

import android.app.ActivityThread
import android.content.Context
import com.android.gamebar.utils.SysfsDetector

/**
 * Centralized configuration for GameBar hardware paths and conversion factors.
 * All values are loaded from resources to support device-specific overlays,
 * with comprehensive dynamic detection across all vendors.
 */
object GameBarConfig {
    
    private var appContext: Context? = null

    val context: Context?
        get() = appContext ?: try {
            ActivityThread.currentApplication()
        } catch (_: Throwable) {
            null
        }

    fun init(ctx: Context) {
        appContext = ctx.applicationContext
    }
    
    // FPS paths
    val fpsSysfsPath: String?
        get() {
            val ctx = context
            if (ctx != null) {
                try {
                    val resPath = ctx.getString(R.string.config_fps_sysfs_path)
                    if (resPath != "dynamic" && resPath.isNotEmpty()) {
                        return resPath
                    }
                } catch (_: Exception) {}
            }
            return SysfsDetector.getFpsPath()
        }
    
    // Battery configuration
    val batteryTempPath: String?
        get() = getBatteryTempConfig().first

    val batteryTempDivider: Int
        get() = getBatteryTempConfig().second

    fun getBatteryTempConfig(): Pair<String?, Int> {
        val ctx = context
        if (ctx != null) {
            try {
                val resPath = ctx.getString(R.string.config_battery_temp_path)
                val resDivider = ctx.resources.getInteger(R.integer.config_battery_temp_divider)

                if (resPath != "dynamic" && resPath.isNotEmpty()) {
                    val divider = if (resDivider > 0) resDivider else SysfsDetector.detectTemperatureDivider(resPath)
                    return Pair(resPath, divider)
                }
            } catch (_: Exception) {}
        }
        return SysfsDetector.getBatteryTempInfo()
    }

    // CPU configuration
    val cpuBasePath: String?
        get() = SysfsDetector.getCpuBasePath()
    
    val cpuTempPath: String?
        get() = getCpuTempConfig().first

    val cpuTempDivider: Int
        get() = getCpuTempConfig().second

    fun getCpuTempConfig(): Pair<String?, Int> {
        val ctx = context
        if (ctx != null) {
            try {
                val resPath = ctx.getString(R.string.config_cpu_temp_path)
                val resDivider = ctx.resources.getInteger(R.integer.config_cpu_temp_divider)

                if (resPath != "dynamic" && resPath.isNotEmpty()) {
                    val divider = if (resDivider > 0) resDivider else SysfsDetector.detectTemperatureDivider(resPath)
                    return Pair(resPath, divider)
                }

                val customTypes = try {
                    ctx.resources.getStringArray(R.array.config_cpu_thermal_types)
                } catch (_: Exception) {
                    null
                }

                val detectorInfo = SysfsDetector.getCpuTempInfo(customTypes)
                val finalDivider = if (resDivider > 0) resDivider else detectorInfo.second
                return Pair(detectorInfo.first, finalDivider)
            } catch (_: Exception) {}
        }

        return SysfsDetector.getCpuTempInfo()
    }
    
    // GPU configuration
    val gpuUsagePath: String?
        get() {
            val ctx = context
            if (ctx != null) {
                try {
                    val resPath = ctx.getString(R.string.config_gpu_usage_path)
                    if (resPath != "dynamic" && resPath.isNotEmpty()) {
                        return resPath
                    }
                } catch (_: Exception) {}
            }
            return SysfsDetector.getGpuUsagePath()
        }

    val gpuClockPath: String?
        get() {
            val ctx = context
            if (ctx != null) {
                try {
                    val resPath = ctx.getString(R.string.config_gpu_clock_path)
                    if (resPath != "dynamic" && resPath.isNotEmpty()) {
                        return resPath
                    }
                } catch (_: Exception) {}
            }
            return SysfsDetector.getGpuClockPath()
        }

    val gpuTempPath: String?
        get() = getGpuTempConfig().first

    val gpuTempDivider: Int
        get() = getGpuTempConfig().second

    val gpuClockDivider: Int
        get() {
            val ctx = context
            if (ctx != null) {
                try {
                    return ctx.resources.getInteger(R.integer.config_gpu_clock_divider)
                } catch (_: Exception) {}
            }
            return 0
        }

    fun getGpuTempConfig(): Pair<String?, Int> {
        val ctx = context
        if (ctx != null) {
            try {
                val resPath = ctx.getString(R.string.config_gpu_temp_path)
                val resDivider = ctx.resources.getInteger(R.integer.config_gpu_temp_divider)

                if (resPath != "dynamic" && resPath.isNotEmpty()) {
                    val divider = if (resDivider > 0) resDivider else SysfsDetector.detectTemperatureDivider(resPath)
                    return Pair(resPath, divider)
                }
            } catch (_: Exception) {}
        }

        val detectorInfo = SysfsDetector.getGpuTempInfo()
        val ctxDivider = try { context?.resources?.getInteger(R.integer.config_gpu_temp_divider) ?: 0 } catch (_: Exception) { 0 }
        val finalDivider = if (ctxDivider > 0) ctxDivider else detectorInfo.second
        return Pair(detectorInfo.first, finalDivider)
    }
    
    // RAM configuration
    val ramFreqPath: String?
        get() {
            val ctx = context
            if (ctx != null) {
                try {
                    val resPath = ctx.getString(R.string.config_ram_freq_path)
                    if (resPath != "dynamic" && resPath.isNotEmpty()) {
                        return resPath
                    }
                } catch (_: Exception) {}
            }
            return SysfsDetector.getRamFreqPath()
        }

    val ramTempPath: String?
        get() = getRamTempConfig().first

    val ramTempDivider: Int
        get() = getRamTempConfig().second

    fun getRamTempConfig(): Pair<String?, Int> {
        val ctx = context
        if (ctx != null) {
            try {
                val resPath = ctx.getString(R.string.config_ram_temp_path)
                val resDivider = ctx.resources.getInteger(R.integer.config_ram_temp_divider)

                if (resPath != "dynamic" && resPath.isNotEmpty()) {
                    val divider = if (resDivider > 0) resDivider else SysfsDetector.detectTemperatureDivider(resPath)
                    return Pair(resPath, divider)
                }
            } catch (_: Exception) {}
        }

        val detectorInfo = SysfsDetector.getRamTempInfo()
        val ctxDivider = try { context?.resources?.getInteger(R.integer.config_ram_temp_divider) ?: 0 } catch (_: Exception) { 0 }
        val finalDivider = if (ctxDivider > 0) ctxDivider else detectorInfo.second
        return Pair(detectorInfo.first, finalDivider)
    }
    
    // Proc filesystem paths
    val procStatPath: String
        get() = try {
            context?.getString(R.string.config_proc_stat_path) ?: "/proc/stat"
        } catch (_: Exception) {
            "/proc/stat"
        }

    val procMeminfoPath: String
        get() = try {
            context?.getString(R.string.config_proc_meminfo_path) ?: "/proc/meminfo"
        } catch (_: Exception) {
            "/proc/meminfo"
        }

    fun isSystemSupported(): Boolean {
        return listOf(
            batteryTempPath,
            fpsSysfsPath,
            cpuTempPath,
            gpuUsagePath
        ).any { it != null }
    }
}
