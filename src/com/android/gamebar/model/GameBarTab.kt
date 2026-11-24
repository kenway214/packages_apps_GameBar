/*
 * SPDX-FileCopyrightText: 2026 kenway214
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.gamebar.model

import androidx.annotation.DrawableRes
import com.android.gamebar.R

enum class GameBarTab(
    val title: String,
    @DrawableRes val iconRes: Int,
) {
    GENERAL("General", R.drawable.ic_nav_home),
    MONITORS("Monitors", R.drawable.ic_nav_features),
    STYLE("Style", R.drawable.ic_nav_customization),
    GESTURES("Gestures", R.drawable.gamebar_preset_checked),
    PRESETS("Presets", R.drawable.ic_nav_presets),
}
