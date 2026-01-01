/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Simplified action dispatching)
 */

package org.nsh07.pomodoro.service

import android.content.Context
import android.content.Intent
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerAction

/**
 * Helper class that holds a reference to [Context] and helps call [Context.startService] in
 * [androidx.lifecycle.ViewModel]s.
 */
class ServiceHelper(private val context: Context) {
    fun startService(action: TimerAction) {
        // 【关键】直接使用 action.toString() 作为 Intent Action
        // 这样 TimerAction.ToggleFlowMode 就能正确传给后台
        Intent(context, TimerService::class.java).also { intent ->
            intent.action = action.toString()
            context.startService(intent)
        }
    }
}