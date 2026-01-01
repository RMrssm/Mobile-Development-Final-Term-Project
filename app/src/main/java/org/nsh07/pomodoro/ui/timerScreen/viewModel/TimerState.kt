/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Added Flow Mode State)
 */

package org.nsh07.pomodoro.ui.timerScreen.viewModel

data class TimerState(
    val timerMode: TimerMode = TimerMode.FOCUS,
    val timeStr: String = "25:00",
    val totalTime: Long = 25 * 60,
    val timerRunning: Boolean = false,
    val nextTimerMode: TimerMode = TimerMode.SHORT_BREAK,
    val nextTimeStr: String = "5:00",
    val showBrandTitle: Boolean = true,
    val currentFocusCount: Int = 1,
    val totalFocusCount: Int = 4,
    val alarmRinging: Boolean = false,
    val serviceRunning: Boolean = false,
    // 【新增】标记当前是否为心流模式 (正计时)
    val isFlowMode: Boolean = false
)

enum class TimerMode {
    FOCUS, SHORT_BREAK, LONG_BREAK, BRAND
}