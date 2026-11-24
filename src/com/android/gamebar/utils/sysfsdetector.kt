/*
 * SPDX-FileCopyrightText: 2025-2026 kenway214
 * SPDX-FileCopyrightText: 2025 carlos 'klozz' jesus
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.gamebar.utils

import android.content.Context
import android.os.HardwarePropertiesManager
import android.util.Log
import java.io.File

/**
 * Universal utility to automatically detect sysfs nodes and hardware properties
 * for hardware monitoring across Qualcomm, MediaTek, Google Tensor, and Samsung Exynos.
 */
object SysfsDetector {
    private const val TAG = "SysfsDetector"
    
    // Cache for detected paths to avoid repeated filesystem scans
    private val detectedPaths = mutableMapOf<String, String?>()

    // Cache for detected dividers
    private val detectedDividers = mutableMapOf<String, Int>()

    /**
     * Automatically detects temperature divider based on value magnitude
     * (milli: 1000, centi: 100, deci: 10, or celsius: 1)
     */
    fun detectTemperatureDivider(path: String): Int {
        return try {
            val file = File(path)
            if (!file.exists() || !file.canRead()) return 1000

            val content = file.readText().trim()
            if (content.isEmpty()) return 1000

            val rawValue = content.toInt()

            when {
                rawValue in 20000..120000 -> 1000 // Milli-celsius (e.g. 35000 = 35°C)
                rawValue in 2000..12000   -> 100  // Centi-celsius (e.g. 3500 = 35°C)
                rawValue in 200..1200     -> 10   // Deci-celsius (e.g. 350 = 35°C)
                rawValue in 20..150       -> 1    // Celsius
                else -> 1000
            }.also { divider ->
                Log.d(TAG, "Detected temperature divider for $path: $divider (raw: $rawValue)")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to detect temperature divider for $path, fallback 1000")
            1000
        }
    }

    /**
     * Detects path and divider for battery temperature
     */
    fun getBatteryTempInfo(): Pair<String?, Int> {
        val path = getBatteryTempPath() ?: return Pair(null, 1000)
        
        detectedDividers["battery_temp"]?.let { return Pair(path, it) }
        
        val divider = detectTemperatureDivider(path)
        detectedDividers["battery_temp"] = divider
        return Pair(path, divider)
    }

    /**
     * Dynamically searches for CPU temperature node with prioritized sensor types
     */
    fun findCpuTempPath(customTypes: Array<String>? = null): String? {
        detectedPaths["cpu_temp"]?.let { return it }

        val thermalBaseDirs = arrayOf(
            "/sys/class/thermal",
            "/sys/devices/virtual/thermal"
        )

        val priorityTypes = customTypes?.takeIf { it.isNotEmpty() } ?: arrayOf(
            "cpu_therm",
            "cpuss",
            "cpu-1-0-usr",
            "soc-thermal",
            "cpu",
            "cluster0"
        )

        for (baseDirPath in thermalBaseDirs) {
            val baseDir = File(baseDirPath)
            if (!baseDir.exists() || !baseDir.isDirectory()) continue

            // First pass: search by priority type order
            for (priorityType in priorityTypes) {
                val pLower = priorityType.lowercase()
                baseDir.listFiles()?.forEach { zone ->
                    val typeFile = File(zone, "type")
                    val tempFile = File(zone, "temp")

                    if (typeFile.exists() && tempFile.exists() && tempFile.canRead()) {
                        try {
                            val type = typeFile.readText().trim().lowercase()
                            val isMatch = when {
                                pLower == "cpuss" && type.startsWith("cpuss") -> true
                                pLower == "cpu_therm" && type.startsWith("cpu_therm") -> true
                                else -> type == pLower || type.startsWith(pLower)
                            }

                            if (isMatch) {
                                val path = tempFile.absolutePath
                                detectedPaths["cpu_temp"] = path
                                Log.d(TAG, "Found CPU temp (priority): $path (type=$type)")
                                return path
                            }
                        } catch (_: Exception) {}
                    }
                }
            }

            // Second pass: fallback pattern matching
            baseDir.listFiles()?.forEach { zone ->
                val typeFile = File(zone, "type")
                val tempFile = File(zone, "temp")

                if (typeFile.exists() && tempFile.exists() && tempFile.canRead()) {
                    try {
                        val type = typeFile.readText().trim().lowercase()
                        if (type.contains("cpu") ||
                            type.contains("core") ||
                            type.contains("cluster") ||
                            type.contains("tsens") ||
                            type.startsWith("thermal")) {
                            
                            val tempValue = tempFile.readText().trim().toIntOrNull()
                            if (tempValue != null && tempValue in 20000..120000) {
                                val path = tempFile.absolutePath
                                detectedPaths["cpu_temp"] = path
                                Log.d(TAG, "Found CPU temp (fallback): $path (type=$type)")
                                return path
                            }
                        }
                    } catch (_: Exception) {}
                }
            }
        }

        Log.w(TAG, "No suitable CPU temperature node found")
        detectedPaths["cpu_temp"] = null
        return null
    }

    /**
     * Gets CPU temperature path and divider
     */
    fun getCpuTempInfo(customTypes: Array<String>? = null): Pair<String?, Int> {
        val path = findCpuTempPath(customTypes) ?: return Pair(null, 1000)

        detectedDividers["cpu_temp"]?.let { return Pair(path, it) }

        val divider = detectTemperatureDivider(path)
        detectedDividers["cpu_temp"] = divider
        return Pair(path, divider)
    }

    // Fallback paths across Qualcomm, MediaTek, Tensor, Exynos, OPlus
    private val BATTERY_TEMP_PATHS = arrayOf(
        "/sys/class/power_supply/battery/temp",
        "/sys/class/power_supply/battery/batt_temp",
        "/sys/class/power_supply/bms/temp",
        "/sys/class/oplus_chg/battery/temp",
        "/sys/class/oplus_chg/battery/batt_temp",
        "/sys/class/oplus_chg/battery/temperature",
        "/sys/class/oplus_chg/bq27541/temp",
        "/sys/class/thermal/thermal_zone0/temp"
    )
    
    private val FPS_PATHS = arrayOf(
        "/sys/class/drm/sde-crtc-0/measured_fps",
        "/sys/class/drm/card0/sde_crtc_fps",
        "/sys/class/graphics/fb0/measured_fps",
        "/sys/class/graphics/fb0/fps"
    )

    private val GPU_USAGE_PATHS = arrayOf(
        "/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage",
        "/sys/class/kgsl/kgsl-3d0/gpubusy",
        "/sys/class/misc/mali0/device/gpu_busy",
        "/sys/devices/platform/13040000.mali/gpu_busy",
        "/sys/devices/platform/13000000.mali/gpu_busy",
        "/sys/class/devfreq/gpufreq/load",
        "/sys/class/devfreq/3d0.gpu/load"
    )

    private val GPU_CLOCK_PATHS = arrayOf(
        "/sys/class/kgsl/kgsl-3d0/gpuclk",
        "/sys/class/kgsl/kgsl-3d0/devfreq/cur_freq",
        "/sys/class/misc/mali0/device/cur_freq",
        "/sys/devices/platform/13040000.mali/cur_freq",
        "/sys/devices/platform/13000000.mali/cur_freq",
        "/sys/kernel/ged/hal/current_freq",
        "/sys/class/devfreq/gpufreq/cur_freq",
        "/sys/class/devfreq/3d0.gpu/cur_freq"
    )

    private val RAM_FREQ_PATHS = arrayOf(
        "/sys/devices/system/cpu/bus_dcvs/DDR/cur_freq",
        "/sys/class/devfreq/soc:qcom,cpu-cpu-llcc-bw/cur_freq",
        "/sys/class/devfreq/soc:qcom,cpu-llcc-ddr-bw/cur_freq",
        "/sys/devices/platform/10012000.dvfsrc/helio-dvfsrc/opp_table",
        "/sys/class/devfreq/dramfreq/cur_freq",
        "/sys/class/devfreq/ddrfreq/cur_freq",
        "/sys/class/devfreq/scene-frequency/sprd_governor/ddr_cur_freq"
    )

    private fun detectPath(pathType: String, possiblePaths: Array<String>): String? {
        detectedPaths[pathType]?.let { return it }
        
        for (path in possiblePaths) {
            val file = File(path)
            if (file.exists() && file.canRead()) {
                Log.d(TAG, "Detected $pathType: $path")
                detectedPaths[pathType] = path
                return path
            }
        }
        
        Log.w(TAG, "No valid path found for $pathType")
        detectedPaths[pathType] = null
        return null
    }

    private fun findThermalZonePath(vararg possibleTypes: String): String? {
        val thermalBaseDirs = arrayOf("/sys/class/thermal", "/sys/devices/virtual/thermal")
        for (baseDirPath in thermalBaseDirs) {
            val baseDir = File(baseDirPath)
            if (!baseDir.exists() || !baseDir.isDirectory()) continue

            baseDir.listFiles()?.forEach { zone ->
                val typeFile = File(zone, "type")
                val tempFile = File(zone, "temp")

                if (typeFile.exists() && tempFile.exists() && tempFile.canRead()) {
                    try {
                        val type = typeFile.readText().trim().lowercase()
                        for (pt in possibleTypes) {
                            val ptLower = pt.lowercase()
                            if (type == ptLower || type.startsWith(ptLower)) {
                                return tempFile.absolutePath
                            }
                        }
                    } catch (_: Exception) {}
                }
            }
        }
        return null
    }

    /** GPU temperature sysfs path and divider */
    fun getGpuTempInfo(): Pair<String?, Int> {
        if (detectedPaths.containsKey("gpu_temp")) {
            val path = detectedPaths["gpu_temp"]
            val divider = detectedDividers["gpu_temp"] ?: 1000
            return Pair(path, divider)
        }

        var path: String? = "/sys/class/kgsl/kgsl-3d0/temp"
        val kgslFile = File(path!!)
        if (!kgslFile.exists() || !kgslFile.canRead()) {
            path = findThermalZonePath("gpuss-0", "gpu", "gpuss", "mali", "sgx")
        }

        if (path != null) {
            val file = File(path)
            if (file.exists() && file.canRead()) {
                val divider = detectTemperatureDivider(path)
                detectedPaths["gpu_temp"] = path
                detectedDividers["gpu_temp"] = divider
                return Pair(path, divider)
            }
        }
        
        return Pair(null, 1000)
    }

    /** RAM/Memory temperature sysfs path and divider */
    fun getRamTempInfo(): Pair<String?, Int> {
        if (detectedPaths.containsKey("ram_temp")) {
            val path = detectedPaths["ram_temp"]
            val divider = detectedDividers["ram_temp"] ?: 1000
            return Pair(path, divider)
        }

        val path = findThermalZonePath("ddr", "ram", "mch", "pop")
        if (path != null) {
            val file = File(path)
            if (file.exists() && file.canRead()) {
                val divider = detectTemperatureDivider(path)
                detectedPaths["ram_temp"] = path
                detectedDividers["ram_temp"] = divider
                return Pair(path, divider)
            }
        }
        return Pair(null, 1000)
    }

    // Public detection accessors
    fun getFpsPath(): String? = detectPath("fps", FPS_PATHS)
    fun getBatteryTempPath(): String? = detectPath("battery_temp", BATTERY_TEMP_PATHS)
    fun getCpuTempPath(): String? = findCpuTempPath()
    fun getGpuUsagePath(): String? = detectPath("gpu_usage", GPU_USAGE_PATHS)
    fun getGpuClockPath(): String? = detectPath("gpu_clock", GPU_CLOCK_PATHS)
    fun getRamFreqPath(): String? = detectPath("ram_freq", RAM_FREQ_PATHS)

    fun getCpuBasePath(): String? {
        detectedPaths["cpu_base"]?.let { return it }
        val path = "/sys/devices/system/cpu"
        val file = File(path)
        if (file.exists() && file.isDirectory()) {
            detectedPaths["cpu_base"] = path
            return path
        }
        detectedPaths["cpu_base"] = null
        return null
    }

    /** Framework HardwarePropertiesManager thermal fallbacks */
    fun getHardwarePropertiesCpuTemp(context: Context): Float? {
        return try {
            val hpm = context.getSystemService(Context.HARDWARE_PROPERTIES_SERVICE) as? HardwarePropertiesManager
            val temps = hpm?.getDeviceTemperatures(
                HardwarePropertiesManager.DEVICE_TEMPERATURE_CPU,
                HardwarePropertiesManager.TEMPERATURE_CURRENT
            )
            if (temps != null && temps.isNotEmpty()) {
                val temp = temps[0]
                if (temp != HardwarePropertiesManager.UNDEFINED_TEMPERATURE && temp in 0f..150f) {
                    temp
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun getHardwarePropertiesGpuTemp(context: Context): Float? {
        return try {
            val hpm = context.getSystemService(Context.HARDWARE_PROPERTIES_SERVICE) as? HardwarePropertiesManager
            val temps = hpm?.getDeviceTemperatures(
                HardwarePropertiesManager.DEVICE_TEMPERATURE_GPU,
                HardwarePropertiesManager.TEMPERATURE_CURRENT
            )
            if (temps != null && temps.isNotEmpty()) {
                val temp = temps[0]
                if (temp != HardwarePropertiesManager.UNDEFINED_TEMPERATURE && temp in 0f..150f) {
                    temp
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun getHardwarePropertiesBatteryTemp(context: Context): Float? {
        return try {
            val hpm = context.getSystemService(Context.HARDWARE_PROPERTIES_SERVICE) as? HardwarePropertiesManager
            val temps = hpm?.getDeviceTemperatures(
                HardwarePropertiesManager.DEVICE_TEMPERATURE_BATTERY,
                HardwarePropertiesManager.TEMPERATURE_CURRENT
            )
            if (temps != null && temps.isNotEmpty()) {
                val temp = temps[0]
                if (temp != HardwarePropertiesManager.UNDEFINED_TEMPERATURE && temp in -30f..120f) {
                    temp
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun resetDetection() {
        detectedPaths.clear()
        detectedDividers.clear()
        Log.d(TAG, "Sysfs detection cache cleared")
    }
}
