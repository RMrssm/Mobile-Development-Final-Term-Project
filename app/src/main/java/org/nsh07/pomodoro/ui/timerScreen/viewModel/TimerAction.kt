/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Fixed missing actions)
 */

package org.nsh07.pomodoro.ui.timerScreen.viewModel

sealed interface TimerAction {
    data class SkipTimer(val fromButton: Boolean) : TimerAction

    data object ResetTimer : TimerAction
    data object UndoReset : TimerAction
    data object StopAlarm : TimerAction
    data object ToggleTimer : TimerAction

    // 【修复】补全缺失的动作
    data object UpdateAlarmTone : TimerAction
    data object ToggleFlowMode : TimerAction
}