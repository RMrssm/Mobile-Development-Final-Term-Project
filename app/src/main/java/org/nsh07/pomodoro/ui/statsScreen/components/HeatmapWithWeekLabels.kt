/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Fixed Preview for new Stat schema)
 */

package org.nsh07.pomodoro.ui.statsScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastMaxBy
import org.nsh07.pomodoro.data.Stat
import org.nsh07.pomodoro.ui.theme.TomatoTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

val HEATMAP_CELL_SIZE = 28.dp
val HEATMAP_CELL_GAP = 2.dp

/**
 * A horizontally scrollable heatmap with persistent week labels in the first column
 */
@Composable
fun HeatmapWithWeekLabels(
    data: List<Stat?>,
    averageRankList: List<Int>,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(Int.MAX_VALUE),
    size: Dp = HEATMAP_CELL_SIZE,
    gap: Dp = HEATMAP_CELL_GAP,
    contentPadding: PaddingValues = PaddingValues(),
    maxValue: Long = remember {
        data.fastMaxBy { it?.totalFocusTime() ?: 0 }?.totalFocusTime() ?: 0
    }
) {
    val locale = Locale.getDefault()
    val shapes = shapes

    val daysOfWeek = remember(locale) {
        DayOfWeek.entries.map {
            it.getDisplayName(
                TextStyle.NARROW,
                locale
            )
        }
    }

    val dateFormat = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale)
    }

    var activeTooltipIndex by remember { mutableIntStateOf(-1) }

    Row(modifier) {
        Column(
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            daysOfWeek.fastForEach {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(size)
                ) {
                    Text(
                        text = it,
                        style = typography.labelSmall
                    )
                }
            }
        }
        LazyHorizontalGrid(
            state = state,
            rows = GridCells.Fixed(7),
            modifier = Modifier
                .height(size * 7 + gap * 6)
                .clip(shapes.small.copy(topEnd = CornerSize(0), bottomEnd = CornerSize(0))),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(gap),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            itemsIndexed(
                items = data,
                key = { index, it -> it?.date?.toEpochDay() ?: index.toString() },
                contentType = { _, it -> if (it == null) "spacer" else "cell" }
            ) { index, it ->
                if (it == null) {
                    Spacer(Modifier.size(size))
                } else {
                    val sum = remember { it.totalFocusTime() }

                    val shape = remember(data, index) {
                        val top = data.getOrNull(index - 1) != null && index % 7 != 0
                        val end = data.getOrNull(index + 7) != null
                        val bottom = data.getOrNull(index + 1) != null && index % 7 != 6
                        val start = data.getOrNull(index - 7) != null

                        RoundedCornerShape(
                            topStart = if (top || start) shapes.extraSmall.topStart else shapes.small.topStart,
                            topEnd = if (top || end) shapes.extraSmall.topEnd else shapes.small.topEnd,
                            bottomStart = if (bottom || start) shapes.extraSmall.bottomStart else shapes.small.bottomStart,
                            bottomEnd = if (bottom || end) shapes.extraSmall.bottomEnd else shapes.small.bottomEnd
                        )
                    }

                    val isTooltipVisible = activeTooltipIndex == index

                    Box(
                        Modifier
                            .size(size)
                            .background(
                                if (sum > 0)
                                    colorScheme.primary.copy(0.4f + (0.6f * sum / maxValue))
                                else colorScheme.surfaceVariant,
                                if (!isTooltipVisible) shape else CircleShape
                            )
                            .clickable { activeTooltipIndex = index }
                    ) {
                        if (isTooltipVisible) {
                            FocusBreakdownTooltip(
                                it,
                                averageRankList,
                                dateFormat
                            ) { activeTooltipIndex = -1 }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun HeatmapWithWeekLabelsPreview() {
    val startDate = LocalDate.of(2024, 1, 1) // Monday
    val sampleData = remember {
        buildList {
            (0..93).forEach { index ->
                val date = startDate.plusDays(index.toLong())

                // 【修复】使用具名参数实例化 Stat，适配新的数据库结构（含 tag 和 id）
                val focusStat = Stat(
                    date = date,
                    tag = "Preview", // 补充 tag
                    focusTimeQ1 = index % 10L / 2,
                    focusTimeQ2 = 0,
                    focusTimeQ3 = 0,
                    focusTimeQ4 = 0,
                    breakTime = 0
                )

                if (date.month != date.minusDays(1).month && index > 0)
                    repeat(7) { add(null) }

                add(focusStat)
            }
        }
    }
    TomatoTheme(dynamicColor = false) {
        Surface {
            HeatmapWithWeekLabels(
                data = sampleData,
                averageRankList = listOf(3, 0, 1, 2),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .height(HEATMAP_CELL_SIZE * 7 + HEATMAP_CELL_GAP * 6)
            )
        }
    }
}