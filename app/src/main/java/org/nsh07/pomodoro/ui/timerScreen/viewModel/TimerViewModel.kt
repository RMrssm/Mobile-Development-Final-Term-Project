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
import org.nsh07.pomodoro.data.PreferenceRepository // 新增引用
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
    private val preferenceRepository: PreferenceRepository, // 【新增】
    private val _time: MutableStateFlow<Long>
) : ViewModel() {
    val timerState: StateFlow<TimerState> = stateRepository.timerState.asStateFlow()
    val time: StateFlow<Long> = _time.asStateFlow()

    // 标签状态流
    private val _selectedTag = MutableStateFlow(stateRepository.currentTag)
    val selectedTag: StateFlow<String> = _selectedTag.asStateFlow()

    // 【新增】标签列表状态流
    private val _tagList = MutableStateFlow<List<String>>(listOf("学习", "工作", "阅读", "运动", "冥想"))
    val tagList: StateFlow<List<String>> = _tagList.asStateFlow()

    // 更新选中标签
    fun updateTag(tag: String) {
        _selectedTag.value = tag
        stateRepository.currentTag = tag
    }

    // 【新增】添加标签并持久化
    fun addTag(tag: String) {
        val currentList = _tagList.value.toMutableList()
        if (!currentList.contains(tag)) {
            currentList.add(tag)
            _tagList.value = currentList
            saveTagsToPrefs(currentList)
        }
    }

    // 【新增】删除标签并持久化
    fun removeTag(tag: String) {
        val currentList = _tagList.value.toMutableList()
        if (currentList.contains(tag)) {
            currentList.remove(tag)
            _tagList.value = currentList
            saveTagsToPrefs(currentList)
            // 如果删除的是当前选中的，重置为第一个
            if (_selectedTag.value == tag) {
                updateTag(currentList.firstOrNull() ?: "默认")
            }
        }
    }

    // 【新增】保存标签列表到数据库 (以逗号分隔的字符串形式存储)
    private fun saveTagsToPrefs(tags: List<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            val tagString = tags.joinToString(",")
            preferenceRepository.saveStringPreference("custom_tag_list", tagString)
        }
    }

    // 进度条逻辑
    val progress = _time.combine(stateRepository.timerState) { remainingTime, uiState ->
        if (uiState.isFlowMode) {
            1.0f
        } else {
            if (uiState.totalTime > 0) {
                (uiState.totalTime.toFloat() - remainingTime) / uiState.totalTime
            } else 0f
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            // 【新增】初始化时读取保存的标签
            val savedTags = preferenceRepository.getStringPreference("custom_tag_list")
            if (!savedTags.isNullOrEmpty()) {
                _tagList.value = savedTags.split(",")
            }

            // 原有的日期检查逻辑
            var lastDate = statRepository.getLastDate()
            val today = LocalDate.now()

            if (lastDate != null) {
                while (ChronoUnit.DAYS.between(lastDate, today) > 0) {
                    lastDate = lastDate?.plusDays(1)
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
                // 【修改】获取 preferenceRepository
                val appPreferenceRepository = application.container.appPreferenceRepository

                TimerViewModel(
                    serviceHelper = serviceHelper,
                    stateRepository = stateRepository,
                    statRepository = appStatRepository,
                    preferenceRepository = appPreferenceRepository, // 【修改】传入
                    _time = time
                )
            }
        }
    }
}