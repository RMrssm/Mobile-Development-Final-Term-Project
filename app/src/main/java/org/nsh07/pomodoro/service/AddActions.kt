/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Fixed Notification Button Actions)
 */

package org.nsh07.pomodoro.service

import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import org.nsh07.pomodoro.R
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerAction // 【关键】引入正确的 Action 类

fun NotificationCompat.Builder.addTimerActions(
    context: Context,
    @DrawableRes playPauseIcon: Int,
    playPauseText: String
): NotificationCompat.Builder = this
    .addAction(
        playPauseIcon,
        playPauseText,
        PendingIntent.getService(
            context,
            0, // Request Code 0
            Intent(context, TimerService::class.java).also {
                // 【修复】使用 TimerAction.ToggleTimer，确保 Service 能识别
                it.action = TimerAction.ToggleTimer.toString()
            },
            FLAG_IMMUTABLE
        )
    )
    .addAction(
        R.drawable.restart,
        context.getString(R.string.exit), // 注意：这里的 exit 对应的是 ResetTimer (退出/重置)
        PendingIntent.getService(
            context,
            1, // Request Code 1
            Intent(context, TimerService::class.java).also {
                // 【修复】使用 TimerAction.ResetTimer
                it.action = TimerAction.ResetTimer.toString()
            },
            FLAG_IMMUTABLE
        )
    )
    .addAction(
        R.drawable.skip_next,
        context.getString(R.string.skip),
        PendingIntent.getService(
            context,
            2, // Request Code 2
            Intent(context, TimerService::class.java).also {
                // 【修复】使用 TimerAction.SkipTimer(true)，true 代表是从按钮点击的
                it.action = TimerAction.SkipTimer(true).toString()
            },
            FLAG_IMMUTABLE
        )
    )

fun NotificationCompat.Builder.addStopAlarmAction(
    context: Context
): NotificationCompat.Builder = this
    .addAction(
        R.drawable.alarm,
        context.getString(R.string.stop_alarm),
        PendingIntent.getService(
            context,
            3, // Request Code 3
            Intent(context, TimerService::class.java).also {
                // 【修复】使用 TimerAction.StopAlarm
                it.action = TimerAction.StopAlarm.toString()
            },
            FLAG_IMMUTABLE
        )
    )