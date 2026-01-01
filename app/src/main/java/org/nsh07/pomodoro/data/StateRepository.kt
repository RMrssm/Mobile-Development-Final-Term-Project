/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User
 */

package org.nsh07.pomodoro.data

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.nsh07.pomodoro.service.TimerStateSnapshot
import org.nsh07.pomodoro.ui.settingsScreen.viewModel.SettingsState
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerState

class StateRepository {
    val timerState = MutableStateFlow(TimerState())
    val settingsState = MutableStateFlow(SettingsState())
    var timerFrequency: Float = 60f
    var colorScheme: ColorScheme = lightColorScheme()

    // 【新增】全局唯一的标签状态，默认为"学习"
    var currentTag: String = "学习"

    var timerStateSnapshot: TimerStateSnapshot =
        TimerStateSnapshot(time = 0, timerState = TimerState())
}