/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Fixed Flow Mode Switch Bug)
 */

package org.nsh07.pomodoro.service

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import android.os.PowerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.nsh07.pomodoro.R
import org.nsh07.pomodoro.TomatoApplication
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerAction
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerMode
import org.nsh07.pomodoro.utils.millisecondsToStr
import kotlin.text.Typography.middleDot

// 【保留】专注结束后的鼓励语（劝休息）
private val FOCUS_COMPLETE_QUOTES = listOf(
    "辛苦啦～ 让眼睛和大脑轻轻歇一会儿吧",
    "认真的你超棒呀，喝杯温茶慢慢放松一下",
    "专注了这么久，该给身心充点温柔的能量啦",
    "做得真好呀～ 停下来感受下身边的小惬意吧",
    "累啦就歇歇呀，你的努力已经闪闪发光啦",
    "温柔片刻，让疲惫悄悄散掉，再继续发光呀",
    "超厉害的你！此刻适合慢慢呼吸，好好休息",
    "学习的节奏很棒呢，现在换个轻松的状态呀",
    "辛苦付出都被看见啦，快给自己一点休息时间",
    "温柔提醒：认真过后，休息也是很重要的呀",
    "你已经做得超好了～ 歇一歇，再出发更有力量",
    "让紧绷的神经慢慢放松，好好享受这片刻安宁呀",
    "专注的时光很珍贵，休息的时刻也很温柔呀",
    "真棒呀～ 喝口水，看看窗外，让大脑放个假",
    "努力的你值得被好好对待，先好好休息一会儿吧",
    "短暂的休息不是偷懒，是为了更好地向前呀",
    "你的坚持超动人～ 现在停下来，温柔犒劳自己",
    "慢慢休息，慢慢积攒能量，接下来也会超顺利呀",
    "认真过后的放松最惬意啦，好好享受这一刻呀",
    "你真的超棒！休息一下，带着好心情继续前行呀"
)

// 【保留】休息结束后的鼓励语（劝学习）
private val BREAK_COMPLETE_QUOTES = listOf(
    "休息得刚刚好～ 带着轻松的心情，慢慢回到学习节奏吧",
    "温柔蓄力结束啦～ 接下来的学习时光，你也会超顺利呀",
    "休息够啦，带着满满的能量，继续往前慢慢走呀",
    "短暂的放松后，再轻轻拾起书本吧，你一直都很棒呢",
    "休息得很惬意呀～ 现在可以慢慢投入学习，继续发光啦",
    "能量已经满格啦～ 温柔出发，接下来的内容也能轻松搞定",
    "休息结束啦，带着好心情，一步步扎实推进学习吧",
    "慢慢调整状态呀～ 休息后的你，只会更专注、更有力量",
    "惬意的休息时光结束啦，现在继续享受学习的小乐趣吧",
    "已经好好休息过啦～ 轻轻回归学习，每一步都算数呀",
    "休息充能完成～ 带着温柔的坚持，继续往下探索吧",
    "短暂歇脚后，再慢慢踏上学习之路呀，你超靠谱的",
    "休息得很充分呢～ 现在可以静下心来，继续攻克接下来的内容啦",
    "能量补给完毕～ 温柔提醒：继续学习的你，也超迷人呀",
    "休息结束啦，带着轻松的心态，慢慢沉浸到学习中吧",
    "已经攒够力气啦～ 接下来的学习，慢慢做就好，你一定可以",
    "温柔休整后，再继续往前呀，每一次坚持都值得肯定",
    "休息得刚刚好～ 现在回归学习，带着耐心，慢慢进步吧",
    "能量满满回归啦～ 继续学习的时光，也会很充实呀",
    "短暂放松后，再轻轻拿起书本吧，你已经做好准备啦"
)

class TimerService : Service() {
    private val appContainer by lazy { (application as TomatoApplication).container }
    private val stateRepository by lazy { appContainer.stateRepository }
    private val statRepository by lazy { appContainer.appStatRepository }
    private val notificationManager by lazy { appContainer.notificationManager }
    private val notificationManagerService by lazy { appContainer.notificationManagerService }
    private val notificationBuilder by lazy { appContainer.notificationBuilder }
    private val _timerState by lazy { stateRepository.timerState }
    private val _settingsState by lazy { stateRepository.settingsState }
    private val _time by lazy { appContainer.time }

    private var time: Long
        get() = _time.value
        set(value) = _time.update { value }

    private var cycles = 0
    private var startTime = 0L
    private var pauseTime = 0L
    private var pauseDuration = 0L
    private var lastSavedDuration = 0L

    private val timerStateSnapshot by lazy { stateRepository.timerStateSnapshot }
    private val saveLock = Mutex()
    private var job = SupervisorJob()
    private val timerScope = CoroutineScope(Dispatchers.IO + job)
    private val skipScope = CoroutineScope(Dispatchers.IO + job)
    private var autoAlarmStopScope: Job? = null
    private var alarm: MediaPlayer? = null
    private val vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION") getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }
    // 【新增】WakeLock 定义
    private val wakeLock by lazy {
        (getSystemService(POWER_SERVICE) as PowerManager).newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "FocusFlow:TimerLock"
        )
    }
    private val cs by lazy { stateRepository.colorScheme }
    private lateinit var notificationStyle: NotificationCompat.ProgressStyle

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        stateRepository.timerState.update { it.copy(serviceRunning = true) }
        alarm = initializeMediaPlayer()
    }

    override fun onDestroy() {
        stateRepository.timerState.update { it.copy(serviceRunning = false) }
        if (wakeLock.isHeld) wakeLock.release()
        runBlocking {
            job.cancel()
            saveTimeToDb()
            lastSavedDuration = 0
            setDoNotDisturb(false)
            notificationManager.cancel(1)
            alarm?.release()
        }
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            TimerAction.ToggleTimer.toString() -> { startForegroundService(); toggleTimer() }
            TimerAction.ResetTimer.toString() -> {
                if (_timerState.value.timerRunning) toggleTimer()
                skipScope.launch { resetTimer(); stopForegroundService() }
            }
            TimerAction.UndoReset.toString() -> undoReset()
            TimerAction.SkipTimer(true).toString() -> skipScope.launch { skipTimer(true) }
            TimerAction.SkipTimer(false).toString() -> skipScope.launch { skipTimer(false) }
            TimerAction.StopAlarm.toString() -> stopAlarm()
            TimerAction.UpdateAlarmTone.toString() -> updateAlarmTone()
            TimerAction.ToggleFlowMode.toString() -> toggleFlowMode()
        }
        return super.onStartCommand(intent, flags, startId)
    }

    private fun toggleFlowMode() {
        if (_timerState.value.timerRunning) toggleTimer()

        runBlocking { saveTimeToDb() } // 1. 先保存旧模式的进度

        lastSavedDuration = 0
        pauseDuration = 0
        startTime = 0
        pauseTime = 0

        // 2. 准备新模式的数据
        val newMode = !_timerState.value.isFlowMode
        val settings = _settingsState.value

        // 如果切到心流 (newMode=true)，时间从 0 开始
        // 如果切回番茄 (newMode=false)，时间重置为设定的专注时长 (例如 25min)
        val initialTime = if (newMode) 0L else settings.focusTime

        time = initialTime
        _timerState.update { current ->
            current.copy(
                isFlowMode = newMode,
                timerMode = TimerMode.FOCUS,
                timeStr = millisecondsToStr(initialTime),
                totalTime = initialTime,
                nextTimeStr = if (newMode) "∞" else millisecondsToStr(if (settings.sessionLength > 1) settings.shortBreakTime else settings.longBreakTime)
            )
        }
        updateProgressSegments()
    }

    private fun toggleTimer() {
        updateProgressSegments()

        if (_timerState.value.timerRunning) {
            // 暂停逻辑
            setDoNotDisturb(false)
            notificationBuilder.clearActions().addTimerActions(this, R.drawable.play, getString(R.string.start))
            showTimerNotification(time.toInt(), paused = true)
            _timerState.update { it.copy(timerRunning = false) }
            pauseTime = SystemClock.elapsedRealtime()

            // 【新增】暂停时释放锁，允许手机休眠省电
            if (wakeLock.isHeld) wakeLock.release()

        } else {
            // 开始逻辑
            if (_timerState.value.timerMode == TimerMode.FOCUS) setDoNotDisturb(true) else setDoNotDisturb(false)
            notificationBuilder.clearActions().addTimerActions(this, R.drawable.pause, getString(R.string.stop))
            _timerState.update { it.copy(timerRunning = true) }
            if (pauseTime != 0L) pauseDuration += SystemClock.elapsedRealtime() - pauseTime

            // 【新增】开始计时时获取锁，防止 CPU 休眠
            if (!wakeLock.isHeld) {
                wakeLock.acquire(4 * 60 * 60 * 1000L) // 设置个超时时间(比如4小时)防止意外死锁
            }

            var iterations = -1

            timerScope.launch {
                while (true) {
                    if (!_timerState.value.timerRunning) break
                    if (startTime == 0L) startTime = SystemClock.elapsedRealtime()

                    val settingsState = _settingsState.value
                    val elapsed = SystemClock.elapsedRealtime() - startTime - pauseDuration

                    if (_timerState.value.isFlowMode) {
                        time = elapsed
                    } else {
                        time = when (_timerState.value.timerMode) {
                            TimerMode.FOCUS -> settingsState.focusTime - elapsed
                            TimerMode.SHORT_BREAK -> settingsState.shortBreakTime - elapsed
                            else -> settingsState.longBreakTime - elapsed
                        }
                    }

                    iterations = (iterations + 1) % stateRepository.timerFrequency.toInt().coerceAtLeast(1)
                    if (iterations == 0) showTimerNotification(time.toInt())

                    if (!_timerState.value.isFlowMode && time < 0) {
                        skipTimer()
                        _timerState.update { it.copy(timerRunning = false) }
                        break
                    } else {
                        _timerState.update { it.copy(timeStr = millisecondsToStr(time)) }
                        val currentProgress = if (_timerState.value.isFlowMode) time else (_timerState.value.totalTime - time)
                        if (currentProgress < lastSavedDuration) lastSavedDuration = 0
                        if (currentProgress - lastSavedDuration > 60000) saveTimeToDb()
                    }
                    delay((1000f / stateRepository.timerFrequency).toLong())
                }
            }
        }
    }

    @SuppressLint("MissingPermission", "StringFormatInvalid")
    fun showTimerNotification(remainingTime: Int, paused: Boolean = false, complete: Boolean = false) {
        val settingsState = _settingsState.value
        val isFlow = _timerState.value.isFlowMode

        if (complete) notificationBuilder.clearActions().addStopAlarmAction(this)

        val totalTime = when (_timerState.value.timerMode) {
            TimerMode.FOCUS -> settingsState.focusTime.toInt()
            TimerMode.SHORT_BREAK -> settingsState.shortBreakTime.toInt()
            else -> settingsState.longBreakTime.toInt()
        }

        val currentTimer = if (isFlow) "心流模式" else when (_timerState.value.timerMode) {
            TimerMode.FOCUS -> getString(R.string.focus)
            TimerMode.SHORT_BREAK -> getString(R.string.short_break)
            else -> getString(R.string.long_break)
        }

        val nextTimer = when (_timerState.value.nextTimerMode) {
            TimerMode.FOCUS -> getString(R.string.focus)
            TimerMode.SHORT_BREAK -> getString(R.string.short_break)
            else -> getString(R.string.long_break)
        }

        val remainingTimeString = if ((remainingTime.toFloat() / 60000f) < 1.0f) "< 1" else (remainingTime.toFloat() / 60000f).toInt()

        val contentText = if (complete) {
            if (_timerState.value.timerMode == TimerMode.FOCUS) FOCUS_COMPLETE_QUOTES.random() else BREAK_COMPLETE_QUOTES.random()
        } else if (isFlow) {
            "保持专注，进入心流状态..."
        } else {
            getString(R.string.up_next_notification, nextTimer, _timerState.value.nextTimeStr)
        }

        val titleText = if (complete) {
            "$currentTimer $middleDot ${getString(R.string.completed)}"
        } else if (isFlow) {
            "$currentTimer $middleDot 已专注 ${millisecondsToStr(remainingTime.toLong())}" + if (paused) " (暂停)" else ""
        } else {
            "$currentTimer $middleDot ${getString(R.string.min_remaining_notification, remainingTimeString)}" + if (paused) " $middleDot ${getString(R.string.paused)}" else ""
        }

        val progressValue = if (isFlow) 100 else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA && !settingsState.singleProgressBar) {
                (totalTime - remainingTime) + ((cycles + 1) / 2) * settingsState.focusTime.toInt() + (cycles / 2) * settingsState.shortBreakTime.toInt()
            } else {
                (totalTime - remainingTime)
            }
        }

        notificationManager.notify(
            1,
            notificationBuilder
                .setContentTitle(titleText)
                .setContentText(contentText)
                .setStyle(notificationStyle.setProgress(progressValue))
                .setWhen(System.currentTimeMillis() + if(isFlow) 0 else remainingTime)
                .setShortCriticalText(millisecondsToStr(time.coerceAtLeast(0)))
                .build()
        )

        if (complete) {
            startAlarm()
            _timerState.update { it.copy(alarmRinging = true) }
        }
    }

    private fun updateProgressSegments() {
        val settingsState = _settingsState.value
        notificationStyle = NotificationCompat.ProgressStyle().also {
            if (_timerState.value.isFlowMode) {
                it.addProgressSegment(NotificationCompat.ProgressStyle.Segment(100).setColor(cs.primary.toArgb()))
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA && !settingsState.singleProgressBar) {
                    for (i in 0..<settingsState.sessionLength * 2) {
                        if (i % 2 == 0) it.addProgressSegment(NotificationCompat.ProgressStyle.Segment(settingsState.focusTime.toInt()).setColor(cs.primary.toArgb()))
                        else if (i != (settingsState.sessionLength * 2 - 1)) it.addProgressSegment(NotificationCompat.ProgressStyle.Segment(settingsState.shortBreakTime.toInt()).setColor(cs.tertiary.toArgb()))
                        else it.addProgressSegment(NotificationCompat.ProgressStyle.Segment(settingsState.longBreakTime.toInt()).setColor(cs.tertiary.toArgb()))
                    }
                } else {
                    it.addProgressSegment(NotificationCompat.ProgressStyle.Segment(
                        when (_timerState.value.timerMode) {
                            TimerMode.FOCUS -> settingsState.focusTime.toInt()
                            TimerMode.SHORT_BREAK -> settingsState.shortBreakTime.toInt()
                            else -> settingsState.longBreakTime.toInt()
                        }
                    ))
                }
            }
        }
    }

    private suspend fun resetTimer() {
        val settingsState = _settingsState.value
        timerStateSnapshot.save(lastSavedDuration, time, cycles, startTime, pauseTime, pauseDuration, _timerState.value)
        saveTimeToDb()
        lastSavedDuration = 0
        time = if(_timerState.value.isFlowMode) 0L else settingsState.focusTime
        cycles = 0
        startTime = 0L
        pauseTime = 0L
        pauseDuration = 0L

        _timerState.update { currentState ->
            currentState.copy(
                timerMode = TimerMode.FOCUS,
                timeStr = millisecondsToStr(time),
                totalTime = time,
                nextTimerMode = if (settingsState.sessionLength > 1) TimerMode.SHORT_BREAK else TimerMode.LONG_BREAK,
                nextTimeStr = millisecondsToStr(if (settingsState.sessionLength > 1) settingsState.shortBreakTime else settingsState.longBreakTime),
                currentFocusCount = 1,
                totalFocusCount = settingsState.sessionLength
            )
        }
        updateProgressSegments()
    }

    private fun undoReset() {
        lastSavedDuration = timerStateSnapshot.lastSavedDuration
        time = timerStateSnapshot.time
        cycles = timerStateSnapshot.cycles
        startTime = timerStateSnapshot.startTime
        pauseTime = timerStateSnapshot.pauseTime
        pauseDuration = timerStateSnapshot.pauseDuration
        _timerState.update { timerStateSnapshot.timerState }
    }

    private suspend fun skipTimer(fromButton: Boolean = false) {
        val settingsState = _settingsState.value
        saveTimeToDb()
        updateProgressSegments()

        if (_timerState.value.isFlowMode) {
            showTimerNotification(time.toInt(), paused = true, complete = true)
            _timerState.update { it.copy(timerRunning = false) }
            // 【新增】心流模式结束，释放锁
            if (wakeLock.isHeld) wakeLock.release()
            return
        }

        showTimerNotification(0, paused = true, complete = !fromButton)
        lastSavedDuration = 0
        startTime = 0L
        pauseTime = 0L
        pauseDuration = 0L

        cycles = (cycles + 1) % (settingsState.sessionLength * 2)

        if (cycles % 2 == 0) {
            if (_timerState.value.timerRunning) setDoNotDisturb(true)
            time = settingsState.focusTime
            _timerState.update { currentState ->
                currentState.copy(
                    timerMode = TimerMode.FOCUS,
                    timeStr = millisecondsToStr(time),
                    totalTime = time,
                    nextTimerMode = if (cycles == (settingsState.sessionLength - 1) * 2) TimerMode.LONG_BREAK else TimerMode.SHORT_BREAK,
                    nextTimeStr = if (cycles == (settingsState.sessionLength - 1) * 2) millisecondsToStr(settingsState.longBreakTime) else millisecondsToStr(settingsState.shortBreakTime),
                    currentFocusCount = cycles / 2 + 1,
                    totalFocusCount = settingsState.sessionLength
                )
            }
        } else {
            if (_timerState.value.timerRunning) setDoNotDisturb(false)
            val long = cycles == (settingsState.sessionLength * 2) - 1
            time = if (long) settingsState.longBreakTime else settingsState.shortBreakTime

            _timerState.update { currentState ->
                currentState.copy(
                    timerMode = if (long) TimerMode.LONG_BREAK else TimerMode.SHORT_BREAK,
                    timeStr = millisecondsToStr(time),
                    totalTime = time,
                    nextTimerMode = TimerMode.FOCUS,
                    nextTimeStr = millisecondsToStr(settingsState.focusTime)
                )
            }
        }
        updateProgressSegments()
    }

    fun startAlarm() {
        val settingsState = _settingsState.value
        if (settingsState.alarmEnabled) alarm?.start()
        appContainer.activityTurnScreenOn(true)
        autoAlarmStopScope = CoroutineScope(Dispatchers.IO).launch {
            delay(1 * 60 * 1000)
            stopAlarm(fromAutoStop = true)
        }
        if (settingsState.vibrateEnabled) {
            if (!vibrator.hasVibrator()) return
            val vibrationPattern = longArrayOf(0, 1000, 1000, 1000)
            vibrator.vibrate(VibrationEffect.createWaveform(vibrationPattern, 2))
        }
    }

    fun stopAlarm(fromAutoStop: Boolean = false) {
        val settingsState = _settingsState.value
        autoAlarmStopScope?.cancel()
        if (settingsState.alarmEnabled) { alarm?.pause(); alarm?.seekTo(0) }
        if (settingsState.vibrateEnabled) { vibrator.cancel() }
        appContainer.activityTurnScreenOn(false)

        _timerState.update { it.copy(alarmRinging = false) }
        notificationBuilder.clearActions().addTimerActions(this, R.drawable.play, getString(R.string.start_next))

        val showTime = if (_timerState.value.isFlowMode) 0 else when (_timerState.value.timerMode) {
            TimerMode.FOCUS -> settingsState.focusTime.toInt()
            TimerMode.SHORT_BREAK -> settingsState.shortBreakTime.toInt()
            else -> settingsState.longBreakTime.toInt()
        }
        showTimerNotification(showTime, paused = true, complete = false)

        if (settingsState.autostartNextSession && !fromAutoStop && !_timerState.value.isFlowMode) toggleTimer()
    }

    private fun initializeMediaPlayer(): MediaPlayer? {
        val settingsState = _settingsState.value
        return try {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(if (settingsState.mediaVolumeForAlarm) AudioAttributes.USAGE_MEDIA else AudioAttributes.USAGE_ALARM).build()
                )
                settingsState.alarmSoundUri?.let { setDataSource(applicationContext, it); prepare() }
            }
        } catch (e: Exception) { e.printStackTrace(); null }
    }

    private fun setDoNotDisturb(doNotDisturb: Boolean) {
        if (_settingsState.value.dndEnabled && notificationManagerService.isNotificationPolicyAccessGranted()) {
            if (doNotDisturb) notificationManagerService.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS)
            else notificationManagerService.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
        }
    }

    private fun updateAlarmTone() { alarm?.release(); alarm = initializeMediaPlayer() }

    suspend fun saveTimeToDb() {
        saveLock.withLock {
            val currentProgress = if (_timerState.value.isFlowMode) time else (_timerState.value.totalTime - time)
            val delta = (currentProgress - lastSavedDuration).coerceAtLeast(0L)
            val currentTag = stateRepository.currentTag
            when (_timerState.value.timerMode) {
                TimerMode.FOCUS -> statRepository.addFocusTime(delta, currentTag)
                else -> statRepository.addBreakTime(delta, currentTag)
            }
            lastSavedDuration = currentProgress
        }
    }

    private fun startForegroundService() { startForeground(1, notificationBuilder.build()) }
    private fun stopForegroundService() { notificationManager.cancel(1); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }

    enum class Actions { TOGGLE, SKIP, RESET, UNDO_RESET, STOP_ALARM, UPDATE_ALARM_TONE }
}