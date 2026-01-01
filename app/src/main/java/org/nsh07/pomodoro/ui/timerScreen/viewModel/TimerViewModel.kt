/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Updated Progress Logic for Flow Mode)
 */

package org.nsh07.pomodoro.ui.timerScreen.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.nsh07.pomodoro.TomatoApplication
import org.nsh07.pomodoro.data.Stat
import org.nsh07.pomodoro.data.StatRepository
import org.nsh07.pomodoro.data.StateRepository
import org.nsh07.pomodoro.service.ServiceHelper
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(FlowPreview::class)
class TimerViewModel(
    private val serviceHelper: ServiceHelper,
    private val stateRepository: StateRepository,
    private val statRepository: StatRepository,
    private val _time: MutableStateFlow<Long>
) : ViewModel() {
    val timerState: StateFlow<TimerState> = stateRepository.timerState.asStateFlow()
    val time: StateFlow<Long> = _time.asStateFlow()

    // 标签状态流
    private val _selectedTag = MutableStateFlow(stateRepository.currentTag)
    val selectedTag: StateFlow<String> = _selectedTag.asStateFlow()

    // 更新标签方法
    fun updateTag(tag: String) {
        _selectedTag.value = tag
        stateRepository.currentTag = tag
    }

    // 【修改】进度条逻辑：心流模式下进度条保持满格 (1.0)，否则按比例倒计时
    val progress = _time.combine(stateRepository.timerState) { remainingTime, uiState ->
        if (uiState.isFlowMode) {
            1.0f // 心流模式：进度条全满
        } else {
            // 番茄模式：计算倒计时比例
            if (uiState.totalTime > 0) {
                (uiState.totalTime.toFloat() - remainingTime) / uiState.totalTime
            } else 0f
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            var lastDate = statRepository.getLastDate()
            val today = LocalDate.now()

            if (lastDate != null) {
                while (ChronoUnit.DAYS.between(lastDate, today) > 0) {
                    lastDate = lastDate?.plusDays(1)
                    // 填充空白数据
                    statRepository.insertStat(Stat(date = lastDate!!, tag = "System", focusTimeQ1 = 0, focusTimeQ2 = 0, focusTimeQ3 = 0, focusTimeQ4 = 0, breakTime = 0))
                }
            } else {
                statRepository.insertStat(Stat(date = today, tag = "System", focusTimeQ1 = 0, focusTimeQ2 = 0, focusTimeQ3 = 0, focusTimeQ4 = 0, breakTime = 0))
            }

            delay(1500)

            stateRepository.timerState.update { currentState ->
                currentState.copy(showBrandTitle = false)
            }
        }
    }

    fun onAction(action: TimerAction) {
        serviceHelper.startService(action)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as TomatoApplication)
                val appStatRepository = application.container.appStatRepository
                val stateRepository = application.container.stateRepository
                val serviceHelper = application.container.serviceHelper
                val time = application.container.time

                TimerViewModel(
                    serviceHelper = serviceHelper,
                    stateRepository = stateRepository,
                    statRepository = appStatRepository,
                    _time = time
                )
            }
        }
    }
}