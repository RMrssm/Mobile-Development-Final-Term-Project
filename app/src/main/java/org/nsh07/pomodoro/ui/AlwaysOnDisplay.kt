/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Added Alarm Dialog & Interactions)
 */

package org.nsh07.pomodoro.ui.timerScreen // 注意：你的截图显示它在 ui/timerScreen 下

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.motionScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import kotlinx.coroutines.delay
import org.nsh07.pomodoro.R
import org.nsh07.pomodoro.ui.theme.AppFonts.googleFlex400
import org.nsh07.pomodoro.ui.theme.TomatoTheme
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerAction
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerMode
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerState
import kotlin.random.Random

// 鼓励语 - 保持一致性
private val FOCUS_COMPLETE_QUOTES = listOf(
    "辛苦啦～ 让眼睛和大脑轻轻歇一会儿吧",
    "认真的你超棒呀，喝杯温茶慢慢放松一下",
    "专注了这么久，该给身心充点温柔的能量啦",
    "做得真好呀～ 停下来感受下身边的小惬意吧",
    "累啦就歇歇呀，你的努力已经闪闪发光啦"
)

private val BREAK_COMPLETE_QUOTES = listOf(
    "休息得刚刚好～ 带着轻松的心情，慢慢回到学习节奏吧",
    "温柔蓄力结束啦～ 接下来的学习时光，你也会超顺利呀",
    "休息够啦，带着满满的能量，继续往前慢慢走呀",
    "短暂的放松后，再轻轻拾起书本吧，你一直都很棒呢",
    "休息得很惬意呀～ 现在可以慢慢投入学习，继续发光啦"
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SharedTransitionScope.AlwaysOnDisplay(
    timerState: TimerState,
    secureAod: Boolean,
    progress: () -> Float,
    setTimerFrequency: (Float) -> Unit,
    onAction: (TimerAction) -> Unit, // 【新增】回调函数
    modifier: Modifier = Modifier
) {
    var sharedElementTransitionComplete by remember { mutableStateOf(false) }

    val activity = LocalActivity.current
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val view = LocalView.current

    val window = remember { (view.context as Activity).window }
    val insetsController = remember { WindowCompat.getInsetsController(window, view) }

    // 处理鼓励语逻辑
    var currentEncouragement by remember { mutableStateOf("") }
    LaunchedEffect(timerState.alarmRinging) {
        if (timerState.alarmRinging) {
            if (timerState.isFlowMode) {
                currentEncouragement = FOCUS_COMPLETE_QUOTES.random()
            } else {
                if (timerState.timerMode == TimerMode.SHORT_BREAK || timerState.timerMode == TimerMode.LONG_BREAK) {
                    currentEncouragement = FOCUS_COMPLETE_QUOTES.random()
                } else {
                    currentEncouragement = BREAK_COMPLETE_QUOTES.random()
                }
            }
        } else {
            currentEncouragement = ""
        }
    }

    DisposableEffect(Unit) {
        setTimerFrequency(1f)
        window.addFlags(
            if (secureAod) {
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
            } else WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )
        activity?.setShowWhenLocked(true)
        insetsController.apply {
            hide(WindowInsetsCompat.Type.statusBars())
            hide(WindowInsetsCompat.Type.navigationBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        onDispose {
            setTimerFrequency(60f)
            window.clearFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
            )
            activity?.setShowWhenLocked(false)
            insetsController.apply {
                show(WindowInsetsCompat.Type.statusBars())
                show(WindowInsetsCompat.Type.navigationBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(300)
        sharedElementTransitionComplete = true
    }

    val primary by animateColorAsState(
        if (sharedElementTransitionComplete) Color(0xFFA2A2A2)
        else {
            if (timerState.timerMode == TimerMode.FOCUS) colorScheme.primary
            else colorScheme.tertiary
        },
        animationSpec = motionScheme.slowEffectsSpec()
    )
    val secondaryContainer by animateColorAsState(
        if (sharedElementTransitionComplete) Color(0xFF1D1D1D)
        else {
            if (timerState.timerMode == TimerMode.FOCUS) colorScheme.secondaryContainer
            else colorScheme.tertiaryContainer
        },
        animationSpec = motionScheme.slowEffectsSpec()
    )
    val surface by animateColorAsState(
        if (sharedElementTransitionComplete) Color.Black
        else colorScheme.surface,
        animationSpec = motionScheme.slowEffectsSpec()
    )
    val onSurface by animateColorAsState(
        if (sharedElementTransitionComplete) Color(0xFFE3E3E3)
        else colorScheme.onSurface,
        animationSpec = motionScheme.slowEffectsSpec()
    )

    var x by remember {
        mutableIntStateOf(
            Random.nextInt(
                16.dp.toIntPx(density),
                windowInfo.containerSize.width - 266.dp.toIntPx(density)
            )
        )
    }
    var y by remember {
        mutableIntStateOf(
            Random.nextInt(
                16.dp.toIntPx(density),
                windowInfo.containerSize.height - 266.dp.toIntPx(density)
            )
        )
    }

    var xIncrement by remember { mutableIntStateOf(1) }
    var yIncrement by remember { mutableIntStateOf(1) }

    LaunchedEffect(timerState.timeStr) {
        if (sharedElementTransitionComplete) {
            val elementSize = 266.dp.toIntPx(density)
            if (windowInfo.containerSize.width - elementSize < x + xIncrement || x + xIncrement < 16)
                xIncrement = -xIncrement
            if (windowInfo.containerSize.height - elementSize < y + yIncrement || y + yIncrement < 16)
                yIncrement = -yIncrement
            x += xIncrement
            y += yIncrement
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surface)
    ) {
        // 【新增】闹钟弹窗
        if (timerState.alarmRinging && currentEncouragement.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = {
                    onAction(TimerAction.StopAlarm)
                },
                title = {
                    Text(
                        if (timerState.timerMode == TimerMode.FOCUS || timerState.isFlowMode) "休息结束" else "专注完成",
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Text(
                        text = currentEncouragement,
                        style = typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            // 【关键修复】点击按钮调用 Action
                            onAction(TimerAction.StopAlarm)
                        }
                    ) {
                        Text("我知道了")
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.play),
                        contentDescription = null
                    )
                }
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.offset {
                IntOffset(x, y)
            }
        ) {
            if (timerState.timerMode == TimerMode.FOCUS) {
                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .sharedBounds(
                            sharedContentState = this@AlwaysOnDisplay.rememberSharedContentState("focus progress"),
                            animatedVisibilityScope = LocalNavAnimatedContentScope.current
                        )
                        .size(250.dp),
                    color = primary,
                    trackColor = secondaryContainer,
                    strokeWidth = 12.dp,
                    gapSize = 8.dp,
                )
            } else {
                CircularWavyProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .sharedBounds(
                            sharedContentState = this@AlwaysOnDisplay.rememberSharedContentState("break progress"),
                            animatedVisibilityScope = LocalNavAnimatedContentScope.current
                        )
                        .size(250.dp),
                    color = primary,
                    trackColor = secondaryContainer,
                    stroke = Stroke(
                        width = with(LocalDensity.current) {
                            12.dp.toPx()
                        },
                        cap = StrokeCap.Round,
                    ),
                    trackStroke = Stroke(
                        width = with(LocalDensity.current) {
                            12.dp.toPx()
                        },
                        cap = StrokeCap.Round,
                    ),
                    wavelength = 42.dp,
                    gapSize = 8.dp
                )
            }

            Text(
                text = timerState.timeStr,
                style = TextStyle(
                    fontFamily = googleFlex400,
                    fontSize = if (timerState.timeStr.length < 6) 56.sp else 52.sp,
                    letterSpacing = (-2).sp,
                    fontFeatureSettings = "tnum"
                ),
                textAlign = TextAlign.Center,
                color = onSurface,
                maxLines = 1,
                modifier = Modifier.sharedBounds(
                    sharedContentState = this@AlwaysOnDisplay.rememberSharedContentState("clock"),
                    animatedVisibilityScope = LocalNavAnimatedContentScope.current
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Preview
@Composable
private fun AlwaysOnDisplayPreview() {
    val timerState = TimerState()
    val progress = { 0.5f }
    TomatoTheme {
        SharedTransitionLayout {
            AlwaysOnDisplay(
                timerState = timerState,
                secureAod = true,
                progress = progress,
                setTimerFrequency = {},
                onAction = {} // Preview 传入空实现
            )
        }
    }
}

fun Dp.toIntPx(density: Density) = with(density) { toPx().toInt() }