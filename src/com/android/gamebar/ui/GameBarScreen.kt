/*
 * SPDX-FileCopyrightText: 2026 kenway214
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.android.gamebar.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.preference.PreferenceManager
import com.android.gamebar.FpsRecordControlOverlayService
import com.android.gamebar.GameBar
import com.android.gamebar.GameBarMonitorService
import com.android.gamebar.GameBarSettingsActivity
import com.android.gamebar.PresetManager
import com.android.gamebar.R
import com.android.gamebar.model.GameBarTab
import com.android.gamebar.model.SelectOption
import com.android.gamebar.ui.components.ExpressiveBottomBar
import com.android.gamebar.ui.components.ExpressiveColorPickerDialog
import com.android.gamebar.ui.components.ExpressiveScaffold
import com.android.gamebar.ui.components.SelectOptionBottomSheet
import com.android.gamebar.ui.screens.*
import java.io.File

private enum class SheetType {
    FPS_MODE,
    FPS_METHOD,
    UPDATE_INTERVAL,
    OVERLAY_FORMAT,
    SPLIT_MODE,
    SINGLE_TAP_ACTION,
    DOUBLE_TAP_ACTION,
    LONG_PRESS_ACTION,
    LONG_PRESS_TIMEOUT,
}

@Composable
fun GameBarScreen(
    onBack: () -> Unit,
    onOpenPerAppConfig: () -> Unit,
    onOpenFpsRecord: () -> Unit,
    onOpenFontSelector: () -> Unit,
    onOpenPresetManager: () -> Unit,
    onToggleLauncherIcon: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(context) }
    val presetManager = remember { PresetManager.getInstance(context) }

    var selectedTab by remember { mutableStateOf(GameBarTab.GENERAL) }
    var activeSheet by remember { mutableStateOf<SheetType?>(null) }

    fun putBoolean(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()
    fun putInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()
    fun putString(key: String, value: String) = prefs.edit().putString(key, value).apply()

    fun applyPrefs(rebuild: Boolean = false) {
        if (!GameBar.isInstanceCreated()) return
        val gameBar = GameBar.getInstance(context)
        gameBar.applyPreferences()
        if (rebuild && GameBar.isShowing()) {
            gameBar.hide()
            gameBar.show()
        }
    }

    var gameBarEnabled by remember { mutableStateOf(prefs.getBoolean("game_bar_enable", false)) }
    var autoEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_auto_enable", false)) }
    var fpsRecordControlEnabled by remember {
        mutableStateOf(prefs.getBoolean("game_bar_fps_record_control_enabled", false))
    }

    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { sharedPrefs, key ->
            when (key) {
                "game_bar_enable" -> gameBarEnabled = sharedPrefs.getBoolean(key, false)
                "game_bar_auto_enable" -> autoEnable = sharedPrefs.getBoolean(key, false)
                "game_bar_fps_record_control_enabled" -> fpsRecordControlEnabled = sharedPrefs.getBoolean(key, false)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    var showLauncherIcon by remember {
        mutableStateOf(
            context.getSharedPreferences(GameBarSettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(GameBarSettingsActivity.KEY_SHOW_LAUNCHER_ICON, true)
        )
    }

    // Monitors
    var fpsEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_fps_enable", true)) }
    var frameTimeEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_frame_time_enable", false)) }
    var tempEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_temp_enable", false)) }
    var cpuUsageEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_cpu_usage_enable", true)) }
    var cpuClockEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_cpu_clock_enable", false)) }
    var cpuTempEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_cpu_temp_enable", false)) }
    var ramEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_ram_enable", false)) }
    var ramSpeedEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_ram_speed_enable", false)) }
    var ramTempEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_ram_temp_enable", false)) }
    var gpuUsageEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_gpu_usage_enable", true)) }
    var gpuClockEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_gpu_clock_enable", false)) }
    var gpuTempEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_gpu_temp_enable", false)) }

    var fpsDisplayMode by remember { mutableStateOf(prefs.getString("game_bar_fps_display_mode", "basic") ?: "basic") }
    var fpsMethod by remember { mutableStateOf(prefs.getString("game_bar_fps_method", "new") ?: "new") }

    // Style
    var textSize by remember { mutableStateOf(prefs.getInt("game_bar_text_size", 15)) }
    var overlayWidthDp by remember { mutableStateOf(prefs.getInt("game_bar_overlay_width_dp", 280)) }
    var paddingValue by remember { mutableStateOf(prefs.getInt("game_bar_padding", 4)) }
    var itemSpacing by remember { mutableStateOf(prefs.getInt("game_bar_item_spacing", 8)) }
    var cornerRadius by remember { mutableStateOf(prefs.getInt("game_bar_corner_radius", 30)) }
    var bgAlpha by remember { mutableStateOf(prefs.getInt("game_bar_background_alpha", 255)) }
    var bgColor by remember { mutableStateOf(prefs.getInt("game_bar_background_color", 0xFF0D1117.toInt())) }
    var titleColor by remember { mutableStateOf(prefs.getInt("game_bar_title_color", 0xFF9FCEDE.toInt())) }
    var valueColor by remember { mutableStateOf(prefs.getInt("game_bar_value_color", 0xFFFFB347.toInt())) }
    var updateInterval by remember { mutableStateOf(prefs.getString("game_bar_update_interval", "1000") ?: "1000") }
    var overlayFormat by remember { mutableStateOf(prefs.getString("game_bar_format", "full") ?: "full") }
    var splitMode by remember { mutableStateOf(prefs.getString("game_bar_split_mode", "side_by_side") ?: "side_by_side") }

    // Gestures
    fun readGestureAction(key: String, defaultValue: String): String {
        val raw = prefs.getString(key, defaultValue) ?: defaultValue
        return if (raw == "capture_logs") {
            putString(key, "toggle_fps_logging")
            "toggle_fps_logging"
        } else {
            raw
        }
    }
    var singleTapEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_single_tap_enable", true)) }
    var singleTapFunction by remember { mutableStateOf(readGestureAction("game_bar_single_tap_function", "toggle_format")) }
    var doubleTapEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_doubletap_enable", true)) }
    var doubleTapFunction by remember { mutableStateOf(readGestureAction("game_bar_doubletap_function", "toggle_fps_logging")) }
    var longPressEnable by remember { mutableStateOf(prefs.getBoolean("game_bar_longpress_enable", true)) }
    var longPressFunction by remember { mutableStateOf(readGestureAction("game_bar_longpress_function", "load_preset")) }
    var longPressTimeout by remember { mutableStateOf(prefs.getString("game_bar_longpress_timeout", "500") ?: "500") }

    // Presets dialogs
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var savePresetName by remember { mutableStateOf("") }
    var showResetDefaultsDialog by remember { mutableStateOf(false) }

    val importPresetLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val imported = runCatching {
            val tmp = File(context.cacheDir, "gamebar_import_${System.currentTimeMillis()}.json")
            context.contentResolver.openInputStream(uri)?.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            } ?: return@runCatching false
            val result = presetManager.importPreset(tmp)
            tmp.delete()
            result
        }.getOrDefault(false)
        Toast.makeText(
            context,
            if (imported) context.getString(R.string.toast_preset_imported) else context.getString(R.string.toast_preset_import_failed),
            Toast.LENGTH_SHORT
        ).show()
    }

    // Color picker target state
    data class ColorPickerTarget(
        val title: String,
        val initialColor: Int,
        val defaultColor: Int,
        val showAlpha: Boolean,
        val onApply: (Int) -> Unit,
    )
    var activeColorPicker by remember { mutableStateOf<ColorPickerTarget?>(null) }

    fun openColorPicker(title: String, currentColor: Int, defaultColor: Int, showAlpha: Boolean, onColor: (Int) -> Unit) {
        activeColorPicker = ColorPickerTarget(
            title = title,
            initialColor = currentColor,
            defaultColor = defaultColor,
            showAlpha = showAlpha,
            onApply = onColor,
        )
    }

    // Option Definitions for BottomSheets
    val fpsDisplayOptions = listOf(
        SelectOption("basic", "Basic", "Shows current real-time FPS counter"),
        SelectOption("advanced", "Advanced", "Shows current FPS, 1% low, and 0.1% low averages"),
    )
    val fpsMethodOptions = listOf(
        SelectOption("new", "SurfaceFlinger API", "Modern low-overhead system composition listener"),
        SelectOption("legacy", "Legacy Sysfs Node", "Direct hardware display panel driver readout"),
    )
    val updateIntervalOptions = listOf(
        SelectOption("500", "500 milliseconds", "High frequency telemetry refresh"),
        SelectOption("1000", "1.0 second (Default)", "Balanced refresh rate and battery efficiency"),
        SelectOption("2000", "2.0 seconds", "Power conservative readout interval"),
        SelectOption("5000", "5.0 seconds", "Minimal periodic sampling"),
    )
    val overlayFormatOptions = listOf(
        SelectOption("full", "Full Layout", "All configured metrics displayed with stat labels"),
        SelectOption("minimal", "Minimal Layout", "Compact pill view showing values only"),
    )
    val splitModeOptions = listOf(
        SelectOption("side_by_side", "Side-by-Side", "Horizontal split multi-column columns"),
        SelectOption("stacked", "Stacked", "Vertical stacked multi-row layout"),
    )
    val gestureOptions = listOf(
        SelectOption("no_action", "No Action", "Disable gesture response"),
        SelectOption("toggle_fps_logging", "Start / Stop FPS Logging", "Toggle frametime recording session"),
        SelectOption("adjust_length", "Length Adjustment Mode", "Drag to resize overlay length interactively"),
        SelectOption("toggle_format", "Toggle Full / Minimal View", "Switch between detailed and compact layouts"),
        SelectOption("open_settings", "Open GameBar Settings", "Launch this configuration panel"),
        SelectOption("take_screenshot", "Capture Screenshot", "Save current display frame to gallery"),
        SelectOption("screen_record", "Screen Recording", "Start or finish screen recording"),
        SelectOption("load_preset", "Quick Preset Selector", "Pop up floating preset switcher"),
    )
    val longPressOptions = listOf(
        SelectOption("500", "0.5 seconds", "Fast gesture activation"),
        SelectOption("1000", "1.0 second (Default)", "Standard long press hold time"),
        SelectOption("2000", "2.0 seconds", "Deliberate extended hold"),
        SelectOption("3000", "3.0 seconds", "Maximum intentional delay"),
    )

    fun gestureLabel(action: String): String =
        gestureOptions.find { it.value == action }?.label ?: action

    BackHandler(enabled = (selectedTab != GameBarTab.GENERAL)) {
        selectedTab = GameBarTab.GENERAL
    }

    ExpressiveScaffold(
        title = when (selectedTab) {
            GameBarTab.GENERAL -> stringResource(R.string.game_bar_title)
            GameBarTab.MONITORS -> "Hardware Monitors"
            GameBarTab.STYLE -> "Visual Styling"
            GameBarTab.GESTURES -> "Gesture Controls"
            GameBarTab.PRESETS -> "Presets & Rules"
        },
        onBackClick = {
            if (selectedTab != GameBarTab.GENERAL) {
                selectedTab = GameBarTab.GENERAL
            } else {
                onBack()
            }
        },
        collapsedByDefault = false,
        containerColor = MaterialTheme.colorScheme.background,
        actions = {
            IconButton(onClick = {
                applyPrefs(rebuild = true)
                Toast.makeText(context, "Overlay configuration refreshed", Toast.LENGTH_SHORT).show()
            }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Overlay",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        modifier = modifier,
    ) { paddingValues ->
        val layoutDirection = LocalLayoutDirection.current
        val isImeVisible = WindowInsets.isImeVisible

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateStartPadding(layoutDirection),
                    end = paddingValues.calculateEndPadding(layoutDirection),
                    bottom = if (isImeVisible) paddingValues.calculateBottomPadding() else 0.dp,
                ),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds(),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "gamebarTabTransition",
                ) { currentTab ->
                    when (currentTab) {
                        GameBarTab.GENERAL -> GeneralTab(
                            gameBarEnabled = gameBarEnabled,
                            onGameBarEnabledChange = { checked ->
                                gameBarEnabled = checked
                                putBoolean("game_bar_enable", checked)
                                if (checked) {
                                    val gameBar = GameBar.getInstance(context)
                                    gameBar.hide()
                                    gameBar.applyPreferences()
                                    gameBar.show()
                                    context.startService(Intent(context, GameBarMonitorService::class.java))
                                } else {
                                    if (GameBar.isInstanceCreated()) {
                                        GameBar.getInstance(context).hide()
                                        GameBar.destroyInstance()
                                    }
                                    if (!autoEnable) context.stopService(Intent(context, GameBarMonitorService::class.java))
                                }
                            },
                            fpsRecordControlEnabled = fpsRecordControlEnabled,
                            onFpsRecordControlEnabledChange = { enabled ->
                                fpsRecordControlEnabled = enabled
                                putBoolean("game_bar_fps_record_control_enabled", enabled)
                                val svcIntent = Intent(context, FpsRecordControlOverlayService::class.java).apply {
                                    action = FpsRecordControlOverlayService.ACTION_SET_ENABLED
                                    putExtra(FpsRecordControlOverlayService.EXTRA_ENABLED, enabled)
                                }
                                context.startService(svcIntent)
                            },
                            overlayFormat = overlayFormat,
                            onOverlayFormatClick = { activeSheet = SheetType.OVERLAY_FORMAT },
                            splitMode = splitMode,
                            onSplitModeClick = { activeSheet = SheetType.SPLIT_MODE },
                            onOpenFpsRecord = onOpenFpsRecord,
                            onNavigateTab = { selectedTab = it },
                        )

                        GameBarTab.MONITORS -> MonitorsTab(
                            fpsEnable = fpsEnable,
                            onFpsEnableChange = { fpsEnable = it; putBoolean("game_bar_fps_enable", it); applyPrefs() },
                            fpsDisplayMode = fpsDisplayMode,
                            onFpsDisplayModeClick = { activeSheet = SheetType.FPS_MODE },
                            fpsMethod = fpsMethod,
                            onFpsMethodClick = { activeSheet = SheetType.FPS_METHOD },
                            frameTimeEnable = frameTimeEnable,
                            onFrameTimeEnableChange = { frameTimeEnable = it; putBoolean("game_bar_frame_time_enable", it); applyPrefs() },
                            tempEnable = tempEnable,
                            onTempEnableChange = { tempEnable = it; putBoolean("game_bar_temp_enable", it); applyPrefs() },
                            cpuUsageEnable = cpuUsageEnable,
                            onCpuUsageEnableChange = { cpuUsageEnable = it; putBoolean("game_bar_cpu_usage_enable", it); applyPrefs() },
                            cpuClockEnable = cpuClockEnable,
                            onCpuClockEnableChange = { cpuClockEnable = it; putBoolean("game_bar_cpu_clock_enable", it); applyPrefs() },
                            cpuTempEnable = cpuTempEnable,
                            onCpuTempEnableChange = { cpuTempEnable = it; putBoolean("game_bar_cpu_temp_enable", it); applyPrefs() },
                            ramEnable = ramEnable,
                            onRamEnableChange = { ramEnable = it; putBoolean("game_bar_ram_enable", it); applyPrefs() },
                            ramSpeedEnable = ramSpeedEnable,
                            onRamSpeedEnableChange = { ramSpeedEnable = it; putBoolean("game_bar_ram_speed_enable", it); applyPrefs() },
                            ramTempEnable = ramTempEnable,
                            onRamTempEnableChange = { ramTempEnable = it; putBoolean("game_bar_ram_temp_enable", it); applyPrefs() },
                            gpuUsageEnable = gpuUsageEnable,
                            onGpuUsageEnableChange = { gpuUsageEnable = it; putBoolean("game_bar_gpu_usage_enable", it); applyPrefs() },
                            gpuClockEnable = gpuClockEnable,
                            onGpuClockEnableChange = { gpuClockEnable = it; putBoolean("game_bar_gpu_clock_enable", it); applyPrefs() },
                            gpuTempEnable = gpuTempEnable,
                            onGpuTempEnableChange = { gpuTempEnable = it; putBoolean("game_bar_gpu_temp_enable", it); applyPrefs() },
                        )

                        GameBarTab.STYLE -> StyleTab(
                            textSize = textSize,
                            onTextSizeChange = { textSize = it; putInt("game_bar_text_size", it); applyPrefs() },
                            overlayWidthDp = overlayWidthDp,
                            onOverlayWidthChange = { overlayWidthDp = it; putInt("game_bar_overlay_width_dp", it); applyPrefs() },
                            paddingValue = paddingValue,
                            onPaddingValueChange = { paddingValue = it; putInt("game_bar_padding", it); applyPrefs() },
                            itemSpacing = itemSpacing,
                            onItemSpacingChange = { itemSpacing = it; putInt("game_bar_item_spacing", it); applyPrefs() },
                            cornerRadius = cornerRadius,
                            onCornerRadiusChange = { cornerRadius = it; putInt("game_bar_corner_radius", it); applyPrefs() },
                            bgAlpha = bgAlpha,
                            onBgAlphaChange = { bgAlpha = it; putInt("game_bar_background_alpha", it); applyPrefs() },
                            bgColor = bgColor,
                            onBgColorClick = {
                                openColorPicker("Background Color", currentColor = bgColor, defaultColor = 0xFF0D1117.toInt(), showAlpha = true) { picked ->
                                    bgColor = picked
                                    putInt("game_bar_background_color", picked)
                                    applyPrefs()
                                }
                            },
                            titleColor = titleColor,
                            onTitleColorClick = {
                                openColorPicker("Title Color", currentColor = titleColor, defaultColor = 0xFF9FCEDE.toInt(), showAlpha = false) { picked ->
                                    titleColor = picked
                                    putInt("game_bar_title_color", picked)
                                    applyPrefs()
                                }
                            },
                            valueColor = valueColor,
                            onValueColorClick = {
                                openColorPicker("Value Color", currentColor = valueColor, defaultColor = 0xFFFFB347.toInt(), showAlpha = false) { picked ->
                                    valueColor = picked
                                    putInt("game_bar_value_color", picked)
                                    applyPrefs()
                                }
                            },
                            onOpenFontSelector = onOpenFontSelector,
                            updateInterval = updateInterval,
                            onUpdateIntervalClick = { activeSheet = SheetType.UPDATE_INTERVAL },
                            overlayFormat = overlayFormat,
                            onOverlayFormatClick = { activeSheet = SheetType.OVERLAY_FORMAT },
                            splitMode = splitMode,
                            onSplitModeClick = { activeSheet = SheetType.SPLIT_MODE },
                        )

                        GameBarTab.GESTURES -> GesturesTab(
                            singleTapEnable = singleTapEnable,
                            onSingleTapEnableChange = { singleTapEnable = it; putBoolean("game_bar_single_tap_enable", it); applyPrefs() },
                            singleTapFunctionLabel = gestureLabel(singleTapFunction),
                            onSingleTapFunctionClick = { activeSheet = SheetType.SINGLE_TAP_ACTION },
                            doubleTapEnable = doubleTapEnable,
                            onDoubleTapEnableChange = { doubleTapEnable = it; putBoolean("game_bar_doubletap_enable", it); applyPrefs() },
                            doubleTapFunctionLabel = gestureLabel(doubleTapFunction),
                            onDoubleTapFunctionClick = { activeSheet = SheetType.DOUBLE_TAP_ACTION },
                            longPressEnable = longPressEnable,
                            onLongPressEnableChange = { longPressEnable = it; putBoolean("game_bar_longpress_enable", it); applyPrefs() },
                            longPressFunctionLabel = gestureLabel(longPressFunction),
                            onLongPressFunctionClick = { activeSheet = SheetType.LONG_PRESS_ACTION },
                            longPressTimeoutLabel = longPressOptions.find { it.value == longPressTimeout }?.label ?: "$longPressTimeout ms",
                            onLongPressTimeoutClick = { activeSheet = SheetType.LONG_PRESS_TIMEOUT },
                        )

                        GameBarTab.PRESETS -> PresetsTab(
                            autoEnable = autoEnable,
                            onAutoEnableChange = {
                                autoEnable = it
                                putBoolean("game_bar_auto_enable", it)
                                if (it || gameBarEnabled) {
                                    context.startService(Intent(context, GameBarMonitorService::class.java))
                                } else {
                                    context.stopService(Intent(context, GameBarMonitorService::class.java))
                                }
                            },
                            onOpenPerAppConfig = onOpenPerAppConfig,
                            showLauncherIcon = showLauncherIcon,
                            onShowLauncherIconChange = {
                                showLauncherIcon = it
                                context.getSharedPreferences(GameBarSettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
                                    .edit().putBoolean(GameBarSettingsActivity.KEY_SHOW_LAUNCHER_ICON, it).apply()
                                onToggleLauncherIcon(it)
                            },
                            onSavePresetClick = { showSavePresetDialog = true },
                            onImportPresetClick = { importPresetLauncher.launch("application/json") },
                            onResetDefaultsClick = { showResetDefaultsDialog = true },
                            onOpenPresetManager = onOpenPresetManager,
                        )
                    }
                }
            }

            ExpressiveBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )
        }
    }

    // Modal Bottom Sheet Option Pickers
    activeSheet?.let { sheet ->
        when (sheet) {
            SheetType.FPS_MODE -> SelectOptionBottomSheet(
                title = "FPS Display Mode",
                subtitle = "Select metric calculation style",
                selectedValue = fpsDisplayMode,
                options = fpsDisplayOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    fpsDisplayMode = it
                    putString("game_bar_fps_display_mode", it)
                    applyPrefs(rebuild = true)
                },
            )

            SheetType.FPS_METHOD -> SelectOptionBottomSheet(
                title = "FPS Measurement Method",
                subtitle = "Choose API telemetry provider",
                selectedValue = fpsMethod,
                options = fpsMethodOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    fpsMethod = it
                    putString("game_bar_fps_method", it)
                    applyPrefs(rebuild = true)
                },
            )

            SheetType.UPDATE_INTERVAL -> SelectOptionBottomSheet(
                title = "Telemetry Update Interval",
                subtitle = "Frequency of sensor updates",
                selectedValue = updateInterval,
                options = updateIntervalOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    updateInterval = it
                    putString("game_bar_update_interval", it)
                    applyPrefs()
                },
            )

            SheetType.OVERLAY_FORMAT -> SelectOptionBottomSheet(
                title = "Overlay View Format",
                subtitle = "Select layout density",
                selectedValue = overlayFormat,
                options = overlayFormatOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    overlayFormat = it
                    putString("game_bar_format", it)
                    applyPrefs()
                },
            )

            SheetType.SPLIT_MODE -> SelectOptionBottomSheet(
                title = "Split Layout Mode",
                subtitle = "Choose stats arrangement orientation",
                selectedValue = splitMode,
                options = splitModeOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    splitMode = it
                    putString("game_bar_split_mode", it)
                    applyPrefs()
                },
            )

            SheetType.SINGLE_TAP_ACTION -> SelectOptionBottomSheet(
                title = "Single Tap Action",
                subtitle = "Action triggered on single tap",
                selectedValue = singleTapFunction,
                options = gestureOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    singleTapFunction = it
                    putString("game_bar_single_tap_function", it)
                    applyPrefs()
                },
            )

            SheetType.DOUBLE_TAP_ACTION -> SelectOptionBottomSheet(
                title = "Double Tap Action",
                subtitle = "Action triggered on double tap",
                selectedValue = doubleTapFunction,
                options = gestureOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    doubleTapFunction = it
                    putString("game_bar_doubletap_function", it)
                    applyPrefs()
                },
            )

            SheetType.LONG_PRESS_ACTION -> SelectOptionBottomSheet(
                title = "Long Press Action",
                subtitle = "Action triggered on long press",
                selectedValue = longPressFunction,
                options = gestureOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    longPressFunction = it
                    putString("game_bar_longpress_function", it)
                    applyPrefs()
                },
            )

            SheetType.LONG_PRESS_TIMEOUT -> SelectOptionBottomSheet(
                title = "Long Press Hold Duration",
                subtitle = "Hold duration required before triggering",
                selectedValue = longPressTimeout,
                options = longPressOptions,
                onDismissRequest = { activeSheet = null },
                onOptionSelected = {
                    longPressTimeout = it
                    putString("game_bar_longpress_timeout", it)
                    applyPrefs()
                },
            )
        }
    }

    // Save Preset Dialog
    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text(stringResource(R.string.dialog_title_save_preset)) },
            text = {
                OutlinedTextField(
                    value = savePresetName,
                    onValueChange = { savePresetName = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.hint_preset_name)) },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = savePresetName.trim()
                    if (name.isEmpty()) {
                        Toast.makeText(context, R.string.toast_preset_name_empty, Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    val ok = presetManager.savePreset(name)
                    Toast.makeText(
                        context,
                        if (ok) context.getString(R.string.toast_preset_saved, name) else context.getString(R.string.toast_preset_save_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                    if (ok) {
                        savePresetName = ""
                        showSavePresetDialog = false
                    }
                }) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }

    // Reset Defaults Dialog
    if (showResetDefaultsDialog) {
        AlertDialog(
            onDismissRequest = { showResetDefaultsDialog = false },
            title = { Text(stringResource(R.string.preset_reset_default)) },
            text = { Text(stringResource(R.string.dialog_message_reset_default)) },
            confirmButton = {
                TextButton(onClick = {
                    val ok = presetManager.resetToDefaults()
                    Toast.makeText(
                        context,
                        if (ok) context.getString(R.string.toast_preset_reset_success) else context.getString(R.string.toast_preset_load_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                    showResetDefaultsDialog = false
                }) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDefaultsDialog = false }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }

    // Material 3 Expressive Color Picker Dialog
    activeColorPicker?.let { target ->
        ExpressiveColorPickerDialog(
            title = target.title,
            initialColor = target.initialColor,
            defaultColor = target.defaultColor,
            showAlpha = target.showAlpha,
            onDismiss = { activeColorPicker = null },
            onApply = {
                target.onApply(it)
                activeColorPicker = null
            },
        )
    }
}
