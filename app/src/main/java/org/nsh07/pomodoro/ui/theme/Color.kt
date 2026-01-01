/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for CodeFocus (Geek Blue Theme)
 */

package org.nsh07.pomodoro.ui.theme // 注意：如果你的包名改了，请保留你原来的包名，比如 com.nsh07.tomato.ui.theme

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// --- 浅色模式 (Light Mode) - 科技蓝风格 ---
val primaryLight = Color(0xFF0061A4) // 核心极客蓝 (深一点，用于浅色背景)
val onPrimaryLight = Color(0xFFFFFFFF)
val primaryContainerLight = Color(0xFFD1E4FF) // 浅蓝底色
val onPrimaryContainerLight = Color(0xFF001D36)

val secondaryLight = Color(0xFF535F70)
val onSecondaryLight = Color(0xFFFFFFFF)
val secondaryContainerLight = Color(0xFFD7E3F7)
val onSecondaryContainerLight = Color(0xFF101C2B)

val tertiaryLight = Color(0xFF006874) // 第三配色：青色 (类似 Teal)
val onTertiaryLight = Color(0xFFFFFFFF)
val tertiaryContainerLight = Color(0xFF97F0FF)
val onTertiaryContainerLight = Color(0xFF001F24)

val errorLight = Color(0xFFBA1A1A)
val onErrorLight = Color(0xFFFFFFFF)
val errorContainerLight = Color(0xFFFFDAD6)
val onErrorContainerLight = Color(0xFF410002)

val backgroundLight = Color(0xFFF8F9FF) // 极淡的灰蓝色背景
val onBackgroundLight = Color(0xFF191C20)
val surfaceLight = Color(0xFFF8F9FF)
val onSurfaceLight = Color(0xFF191C20)
val surfaceVariantLight = Color(0xFFDFE2EB)
val onSurfaceVariantLight = Color(0xFF43474E)
val outlineLight = Color(0xFF73777F)
val outlineVariantLight = Color(0xFFC3C7CF)
val scrimLight = Color(0xFF000000)
val inverseSurfaceLight = Color(0xFF2E3135)
val inverseOnSurfaceLight = Color(0xFFF0F0F7)
val inversePrimaryLight = Color(0xFF9FCAFF)
val surfaceDimLight = Color(0xFFD9D9E0)
val surfaceBrightLight = Color(0xFFF8F9FF)
val surfaceContainerLowestLight = Color(0xFFFFFFFF)
val surfaceContainerLowLight = Color(0xFFF2F3FA)
val surfaceContainerLight = Color(0xFFBBBBDA)
val surfaceContainerHighLight = Color(0xFFE7E8EE)
val surfaceContainerHighestLight = Color(0xFFE1E2E8)

// --- 深色模式 (Dark Mode) - 淡蓝/发光风格 ---
val primaryDark = Color(0xFF9FCAFF) // 核心淡蓝 (Pale Blue)，你要的那种颜色！
val onPrimaryDark = Color(0xFF003258)
val primaryContainerDark = Color(0xFF00497D)
val onPrimaryContainerDark = Color(0xFFD1E4FF)

val secondaryDark = Color(0xFFBBC7DB)
val onSecondaryDark = Color(0xFF253140)
val secondaryContainerDark = Color(0xFF3B4858)
val onSecondaryContainerDark = Color(0xFFD7E3F7)

val tertiaryDark = Color(0xFF4FD8EB) // 第三配色：荧光青 (Cyberpunk Teal)
val onTertiaryDark = Color(0xFF00363D)
val tertiaryContainerDark = Color(0xFF004F58)
val onTertiaryContainerDark = Color(0xFF97F0FF)

val errorDark = Color(0xFFFFB4AB)
val onErrorDark = Color(0xFF690005)
val errorContainerDark = Color(0xFF93000A)
val onErrorContainerDark = Color(0xFFFFDAD6)

val backgroundDark = Color(0xFF111318) // 近似黑色的深蓝灰 (IDE 风格背景)
val onBackgroundDark = Color(0xFFE2E2E9)
val surfaceDark = Color(0xFF111318)
val onSurfaceDark = Color(0xFFE2E2E9)
val surfaceVariantDark = Color(0xFF43474E)
val onSurfaceVariantDark = Color(0xFFC3C7CF)
val outlineDark = Color(0xFF8D9199)
val outlineVariantDark = Color(0xFF43474E)
val scrimDark = Color(0xFF000000)
val inverseSurfaceDark = Color(0xFFE2E2E9)
val inverseOnSurfaceDark = Color(0xFF2E3135)
val inversePrimaryDark = Color(0xFF0061A4)
val surfaceDimDark = Color(0xFF111318)
val surfaceBrightDark = Color(0xFF37393E)
val surfaceContainerLowestDark = Color(0xFF0C0E13)
val surfaceContainerLowDark = Color(0xFF191C20)
val surfaceContainerDark = Color(0xFF1D2024)
val surfaceContainerHighDark = Color(0xFF282A2F)
val surfaceContainerHighestDark = Color(0xFF33353A)

object CustomColors {
    var black = false

    @OptIn(ExperimentalMaterial3Api::class)
    val topBarColors: TopAppBarColors
        @Composable get() =
            TopAppBarDefaults.topAppBarColors(
                containerColor = if (!black) colorScheme.surfaceContainer else colorScheme.surface,
                scrolledContainerColor = if (!black) colorScheme.surfaceContainer else colorScheme.surface
            )

    val listItemColors: ListItemColors
        @Composable get() =
            ListItemDefaults.colors(containerColor = if (!black) colorScheme.surfaceBright else colorScheme.surfaceContainerHigh)

    val selectedListItemColors: ListItemColors
        @Composable get() =
            ListItemDefaults.colors(
                containerColor = colorScheme.secondaryContainer, // 这里的次要容器会变成淡灰蓝
                headlineColor = colorScheme.secondary,
                leadingIconColor = colorScheme.onSecondaryContainer,
                supportingColor = colorScheme.onSecondaryFixedVariant,
                trailingIconColor = colorScheme.onSecondaryFixedVariant
            )

    val switchColors: SwitchColors
        @Composable get() = SwitchDefaults.colors(
            checkedIconColor = colorScheme.primary, // 开关打开时是淡蓝/极客蓝
        )
}