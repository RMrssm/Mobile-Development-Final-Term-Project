/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Added Flow Mode UI & Gentle Quotes)
 */

package org.nsh07.pomodoro.ui.timerScreen

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.motionScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import kotlinx.coroutines.launch
import org.nsh07.pomodoro.R
import org.nsh07.pomodoro.ui.theme.AppFonts.googleFlex600
import org.nsh07.pomodoro.ui.theme.AppFonts.robotoFlexTopBar
import org.nsh07.pomodoro.ui.theme.TomatoTheme
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerAction
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerMode
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerState
import org.nsh07.pomodoro.ui.timerScreen.viewModel.TimerViewModel

// 鼓励语 - 你的定制版本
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SharedTransitionScope.TimerScreen(
    timerState: TimerState,
    isPlus: Boolean,
    contentPadding: PaddingValues,
    progress: () -> Float,
    onAction: (TimerAction) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TimerViewModel = viewModel(factory = TimerViewModel.Factory)
) {
    val motionScheme = motionScheme
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    val selectedTag by viewModel.selectedTag.collectAsStateWithLifecycle()
    val focusTags = remember { mutableStateListOf("学习", "工作", "阅读", "运动", "冥想") }

    var showAddDialog by remember { mutableStateOf(false) }
    var newTagName by remember { mutableStateOf("") }

    // 【新增】鼓励语弹窗状态
    var currentEncouragement by remember { mutableStateOf("") }

    // 监听铃声响起状态 (代表倒计时结束)
    LaunchedEffect(timerState.alarmRinging) {
        if (timerState.alarmRinging) {
            // 注意：此时 timerMode 已经切换到了下一个状态
            if (timerState.isFlowMode) {
                // 心流模式结束，一定是去休息
                currentEncouragement = FOCUS_COMPLETE_QUOTES.random()
            } else {
                // 如果现在是休息模式(SHORT_BREAK/LONG_BREAK)，说明刚刚完成的是专注(FOCUS) -> 显示休息鼓励语
                // 如果现在是专注模式(FOCUS)，说明刚刚完成的是休息 -> 显示专注鼓励语
                if (timerState.timerMode == TimerMode.SHORT_BREAK || timerState.timerMode == TimerMode.LONG_BREAK) {
                    currentEncouragement = FOCUS_COMPLETE_QUOTES.random()
                } else {
                    currentEncouragement = BREAK_COMPLETE_QUOTES.random()
                }
            }
        } else {
            currentEncouragement = "" // 铃声停止，清空鼓励语
        }
    }

    val dailyQuotes = listOf(
        "种一棵树最好的时间是十年前，其次是现在。",
        "流水不争先，争的是滔滔不绝。",
        "知行合一，止于至善。",
        "星光不问赶路人，时光不负有心人。",
        "每一个不曾起舞的日子，都是对生命的辜负。",
        "既然选择了远方，便只顾风雨兼程。",
        "Stay hungry, stay foolish."
    )
    val currentQuote = remember { dailyQuotes.random() }

    val color by animateColorAsState(
        if (timerState.timerMode == TimerMode.FOCUS) colorScheme.primary
        else colorScheme.tertiary,
        animationSpec = motionScheme.slowEffectsSpec()
    )
    val onColor by animateColorAsState(
        if (timerState.timerMode == TimerMode.FOCUS) colorScheme.onPrimary
        else colorScheme.onTertiary,
        animationSpec = motionScheme.slowEffectsSpec()
    )
    val colorContainer by animateColorAsState(
        if (timerState.timerMode == TimerMode.FOCUS) colorScheme.secondaryContainer
        else colorScheme.tertiaryContainer,
        animationSpec = motionScheme.slowEffectsSpec()
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }

    // 标签添加弹窗
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("新建专注标签") },
            text = {
                OutlinedTextField(
                    value = newTagName,
                    onValueChange = { newTagName = it },
                    label = { Text("输入标签名称") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTagName.isNotBlank() && !focusTags.contains(newTagName)) {
                            focusTags.add(newTagName)
                            viewModel.updateTag(newTagName)
                        }
                        newTagName = ""
                        showAddDialog = false
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 【新增】鼓励语弹窗 (当铃声响起时显示)
    if (timerState.alarmRinging && currentEncouragement.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = {
                onAction(TimerAction.StopAlarm) // 点击外部关闭也停止闹钟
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
                        onAction(TimerAction.StopAlarm)
                    }
                ) {
                    Text("我知道了")
                }
            },
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.play), // 使用现有资源作为图标
                    contentDescription = null
                )
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // 1. 左侧切换按钮 (心流模式/番茄模式)
                        IconButton(
                            onClick = { onAction(TimerAction.ToggleFlowMode) },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (timerState.isFlowMode) Icons.Filled.Timer else Icons.Filled.AllInclusive,
                                contentDescription = "Switch Mode",
                                tint = if (timerState.isFlowMode) colorScheme.primary else colorScheme.outline
                            )
                        }

                        // 2. 中间标题区域
                        AnimatedContent(
                            if (!timerState.showBrandTitle) timerState.timerMode else TimerMode.BRAND,
                            transitionSpec = {
                                slideInVertically(
                                    animationSpec = motionScheme.defaultSpatialSpec(),
                                    initialOffsetY = { (-it * 1.25).toInt() }
                                ).togetherWith(
                                    slideOutVertically(
                                        animationSpec = motionScheme.defaultSpatialSpec(),
                                        targetOffsetY = { (it * 1.25).toInt() }
                                    )
                                )
                            },
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            if (timerState.isFlowMode && !timerState.showBrandTitle) {
                                Text(
                                    "心流模式",
                                    style = TextStyle(
                                        fontFamily = robotoFlexTopBar,
                                        fontSize = 32.sp,
                                        lineHeight = 32.sp,
                                        color = colorScheme.primary
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                when (it) {
                                    TimerMode.BRAND ->
                                        Text(
                                            if (!isPlus) stringResource(R.string.app_name)
                                            else stringResource(R.string.app_name_plus),
                                            style = TextStyle(
                                                fontFamily = robotoFlexTopBar,
                                                fontSize = 32.sp,
                                                lineHeight = 32.sp,
                                                color = colorScheme.error
                                            ),
                                            textAlign = TextAlign.Center
                                        )

                                    TimerMode.FOCUS ->
                                        Text(
                                            stringResource(R.string.focus),
                                            style = TextStyle(
                                                fontFamily = robotoFlexTopBar,
                                                fontSize = 32.sp,
                                                lineHeight = 32.sp,
                                                color = colorScheme.primary
                                            ),
                                            textAlign = TextAlign.Center
                                        )

                                    TimerMode.SHORT_BREAK -> Text(
                                        stringResource(R.string.short_break),
                                        style = TextStyle(
                                            fontFamily = robotoFlexTopBar,
                                            fontSize = 32.sp,
                                            lineHeight = 32.sp,
                                            color = colorScheme.tertiary
                                        ),
                                        textAlign = TextAlign.Center
                                    )

                                    TimerMode.LONG_BREAK -> Text(
                                        stringResource(R.string.long_break),
                                        style = TextStyle(
                                            fontFamily = robotoFlexTopBar,
                                            fontSize = 32.sp,
                                            lineHeight = 32.sp,
                                            color = colorScheme.tertiary
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                },
                subtitle = {},
                titleHorizontalAlignment = CenterHorizontally,
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = { Spacer(Modifier.height(contentPadding.calculateBottomPadding())) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { innerPadding ->
        LazyColumn(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = CenterHorizontally,
            contentPadding = innerPadding,
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Column(horizontalAlignment = CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        if (timerState.timerMode == TimerMode.FOCUS) {
                            CircularProgressIndicator(
                                progress = progress,
                                modifier = Modifier
                                    .sharedBounds(
                                        sharedContentState = this@TimerScreen.rememberSharedContentState(
                                            "focus progress"
                                        ),
                                        animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                    )
                                    .widthIn(max = 350.dp)
                                    .fillMaxWidth(0.9f)
                                    .aspectRatio(1f),
                                color = color,
                                trackColor = colorContainer,
                                strokeWidth = 16.dp,
                                gapSize = 8.dp
                            )
                        } else {
                            CircularWavyProgressIndicator(
                                progress = progress,
                                modifier = Modifier
                                    .sharedBounds(
                                        sharedContentState = this@TimerScreen.rememberSharedContentState(
                                            "break progress"
                                        ),
                                        animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                    )
                                    .widthIn(max = 350.dp)
                                    .fillMaxWidth(0.9f)
                                    .aspectRatio(1f),
                                color = color,
                                trackColor = colorContainer,
                                stroke = Stroke(
                                    width = with(LocalDensity.current) {
                                        16.dp.toPx()
                                    },
                                    cap = StrokeCap.Round,
                                ),
                                trackStroke = Stroke(
                                    width = with(LocalDensity.current) {
                                        16.dp.toPx()
                                    },
                                    cap = StrokeCap.Round,
                                ),
                                wavelength = 60.dp,
                                gapSize = 8.dp
                            )
                        }
                        var expanded by remember { mutableStateOf(timerState.showBrandTitle) }
                        Column(
                            horizontalAlignment = CenterHorizontally,
                            modifier = Modifier
                                .clip(shapes.largeIncreased)
                                .clickable(onClick = { expanded = !expanded })
                        ) {
                            LaunchedEffect(timerState.showBrandTitle) {
                                expanded = timerState.showBrandTitle
                            }
                            Text(
                                text = timerState.timeStr,
                                style = TextStyle(
                                    fontFamily = googleFlex600,
                                    fontSize = if (timerState.timeStr.length < 6) 72.sp else 64.sp,
                                    letterSpacing = (-2.6).sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.sharedBounds(
                                    sharedContentState = this@TimerScreen.rememberSharedContentState(
                                        "clock"
                                    ),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                )
                            )
                            AnimatedVisibility(
                                // 心流模式不显示计数 1/4
                                expanded && !timerState.isFlowMode,
                                enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                                        expandVertically(motionScheme.defaultSpatialSpec()),
                                exit = fadeOut(motionScheme.defaultEffectsSpec()) +
                                        shrinkVertically(motionScheme.defaultSpatialSpec())
                            ) {
                                Text(
                                    stringResource(
                                        R.string.timer_session_count,
                                        timerState.currentFocusCount,
                                        timerState.totalFocusCount
                                    ),
                                    fontFamily = googleFlex600,
                                    style = typography.titleLarge,
                                    color = colorScheme.outline
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(focusTags) { tag ->
                            FilterChip(
                                selected = (tag == selectedTag),
                                onClick = {
                                    viewModel.updateTag(tag)
                                },
                                label = { Text(tag) },
                                leadingIcon = if (tag == selectedTag) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                                        )
                                    }
                                } else {
                                    null
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Delete Tag",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                focusTags.remove(tag)
                                                if (selectedTag == tag) {
                                                    val next = focusTags.firstOrNull() ?: "默认"
                                                    viewModel.updateTag(next)
                                                }
                                            }
                                    )
                                }
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { showAddDialog = true },
                                label = { Text("添加") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Add Tag",
                                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                                    )
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    val interactionSources = remember { List(3) { MutableInteractionSource() } }
                    ButtonGroup(
                        overflowIndicator = { state ->
                            ButtonGroupDefaults.OverflowIndicator(
                                state,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(),
                                modifier = Modifier.size(64.dp, 96.dp)
                            )
                        },
                        modifier = Modifier.padding(16.dp)
                    ) {
                        customItem(
                            {
                                FilledIconToggleButton(
                                    onCheckedChange = { checked ->
                                        onAction(TimerAction.ToggleTimer)

                                        if (checked) haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                                        else haptic.performHapticFeedback(HapticFeedbackType.ToggleOff)

                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && checked) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    },
                                    checked = timerState.timerRunning,
                                    colors = IconButtonDefaults.filledIconToggleButtonColors(
                                        checkedContainerColor = color,
                                        checkedContentColor = onColor
                                    ),
                                    shapes = IconButtonDefaults.toggleableShapes(),
                                    interactionSource = interactionSources[0],
                                    modifier = Modifier
                                        .size(width = 128.dp, height = 96.dp)
                                        .animateWidth(interactionSources[0])
                                ) {
                                    if (timerState.timerRunning) {
                                        Icon(
                                            painterResource(R.drawable.pause_large),
                                            contentDescription = stringResource(R.string.pause),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    } else {
                                        Icon(
                                            painterResource(R.drawable.play_large),
                                            contentDescription = stringResource(R.string.play),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            },
                            { state ->
                                DropdownMenuItem(
                                    leadingIcon = {
                                        if (timerState.timerRunning) {
                                            Icon(
                                                painterResource(R.drawable.pause),
                                                contentDescription = stringResource(R.string.pause)
                                            )
                                        } else {
                                            Icon(
                                                painterResource(R.drawable.play),
                                                contentDescription = stringResource(R.string.play)
                                            )
                                        }
                                    },
                                    text = {
                                        Text(
                                            if (timerState.timerRunning) stringResource(R.string.pause) else stringResource(
                                                R.string.play
                                            )
                                        )
                                    },
                                    onClick = {
                                        onAction(TimerAction.ToggleTimer)
                                        state.dismiss()
                                    }
                                )
                            }
                        )

                        customItem(
                            {
                                FilledTonalIconButton(
                                    onClick = {
                                        onAction(TimerAction.ResetTimer)
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)

                                        @SuppressLint("LocalContextGetResourceValueCall")
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                context.getString(R.string.timer_reset_message),
                                                actionLabel = context.getString(R.string.undo),
                                                withDismissAction = true,
                                                duration = SnackbarDuration.Long
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                onAction(TimerAction.UndoReset)
                                            }
                                        }
                                    },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = colorContainer
                                    ),
                                    shapes = IconButtonDefaults.shapes(),
                                    interactionSource = interactionSources[1],
                                    modifier = Modifier
                                        .size(96.dp)
                                        .animateWidth(interactionSources[1])
                                ) {
                                    Icon(
                                        painterResource(R.drawable.restart_large),
                                        contentDescription = stringResource(R.string.restart),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            },
                            { state ->
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            painterResource(R.drawable.restart),
                                            stringResource(R.string.restart)
                                        )
                                    },
                                    text = { Text(stringResource(R.string.restart)) },
                                    onClick = {
                                        onAction(TimerAction.ResetTimer)
                                        state.dismiss()
                                    }
                                )
                            }
                        )

                        customItem(
                            {
                                FilledTonalIconButton(
                                    onClick = {
                                        onAction(TimerAction.SkipTimer(fromButton = true))
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = colorContainer
                                    ),
                                    shapes = IconButtonDefaults.shapes(),
                                    interactionSource = interactionSources[2],
                                    modifier = Modifier
                                        .size(64.dp, 96.dp)
                                        .animateWidth(interactionSources[2])
                                ) {
                                    if (timerState.isFlowMode) {
                                        // 心流模式：打钩
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = "Complete",
                                            modifier = Modifier.size(32.dp)
                                        )
                                    } else {
                                        // 番茄模式：跳过
                                        Icon(
                                            painterResource(R.drawable.skip_next_large),
                                            contentDescription = stringResource(R.string.skip_to_next),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            },
                            { state ->
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            painterResource(R.drawable.skip_next),
                                            stringResource(R.string.skip_to_next)
                                        )
                                    },
                                    text = { Text(stringResource(R.string.skip_to_next)) },
                                    onClick = {
                                        onAction(TimerAction.SkipTimer(fromButton = true))
                                        state.dismiss()
                                    }
                                )
                            }
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "“$currentQuote”",
                        style = typography.bodyMedium.copy(
                            fontStyle = FontStyle.Italic
                        ),
                        color = colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }

            item { Spacer(Modifier.height(32.dp)) }

            // 底部“接下来” (心流模式隐藏)
            if (!timerState.isFlowMode) {
                item {
                    Column(horizontalAlignment = CenterHorizontally) {
                        Text(stringResource(R.string.up_next), style = typography.titleSmall)
                        AnimatedContent(
                            timerState.nextTimeStr,
                            transitionSpec = {
                                slideInVertically(
                                    animationSpec = motionScheme.defaultSpatialSpec(),
                                    initialOffsetY = { (-it * 1.25).toInt() }
                                ).togetherWith(
                                    slideOutVertically(
                                        animationSpec = motionScheme.defaultSpatialSpec(),
                                        targetOffsetY = { (it * 1.25).toInt() }
                                    )
                                )
                            }
                        ) {
                            Text(
                                it,
                                style = TextStyle(
                                    fontFamily = googleFlex600,
                                    fontSize = 22.sp,
                                    lineHeight = 28.sp,
                                    color = if (timerState.nextTimerMode == TimerMode.FOCUS) colorScheme.primary else colorScheme.tertiary,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.width(200.dp)
                            )
                        }
                        AnimatedContent(
                            timerState.nextTimerMode,
                            transitionSpec = {
                                slideInVertically(
                                    animationSpec = motionScheme.defaultSpatialSpec(),
                                    initialOffsetY = { (-it * 1.25).toInt() }
                                ).togetherWith(
                                    slideOutVertically(
                                        animationSpec = motionScheme.defaultSpatialSpec(),
                                        targetOffsetY = { (it * 1.25).toInt() }
                                    )
                                )
                            }
                        ) {
                            Text(
                                when (it) {
                                    TimerMode.FOCUS -> stringResource(R.string.focus)
                                    TimerMode.SHORT_BREAK -> stringResource(R.string.short_break)
                                    else -> stringResource(R.string.long_break)
                                },
                                style = typography.titleMediumEmphasized,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(200.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Preview(
    showSystemUi = true,
    device = Devices.PIXEL_9_PRO
)
@Composable
fun TimerScreenPreview() {
    val timerState = TimerState(
        timeStr = "03:34", nextTimeStr = "5:00", timerMode = TimerMode.FOCUS, timerRunning = true
    )
    TomatoTheme {
        Surface {
            SharedTransitionLayout {
                TimerScreen(
                    timerState,
                    isPlus = true,
                    contentPadding = PaddingValues(),
                    { 0.3f },
                    {}
                )
            }
        }
    }
}