/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Fixed Legend Discrepancy)
 */

package org.nsh07.pomodoro.ui.statsScreen.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.nsh07.pomodoro.data.TagStat
import org.nsh07.pomodoro.ui.statsScreen.viewModel.StatsRange
import org.nsh07.pomodoro.utils.millisecondsToStr
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val VIVID_COLORS = listOf(
    Color(0xFF4CAF50), // 鲜绿
    Color(0xFF42A5F5), // 亮蓝
    Color(0xFFFFCA28), // 琥珀黄
    Color(0xFFFF7043), // 珊瑚红
    Color(0xFFAB47BC), // 紫色
    Color(0xFF26C6DA), // 青色
    Color(0xFFFF5252)  // 红色
)

@Composable
fun TagStatsCard(
    tagStats: List<TagStat>,
    currentRange: StatsRange,
    onRangeSelected: (StatsRange) -> Unit,
    modifier: Modifier = Modifier
) {
    // 过滤掉时间为0的，并按时间倒序排列
    val validStats = remember(tagStats) {
        tagStats.filter { it.totalTime > 0 }.sortedByDescending { it.totalTime }
    }

    val totalTime = remember(validStats) { validStats.sumOf { it.totalTime } }

    val dateRangeText = remember(currentRange) {
        val end = LocalDate.now()
        val start = end.minusDays(currentRange.days.toLong())
        val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd")
        if (currentRange == StatsRange.Day) {
            start.format(formatter)
        } else {
            "${start.format(formatter)} - ${end.format(formatter)}"
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // 顶部栏：标题 + 切换按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "专注分布",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatsRange.entries.forEach { range ->
                        RangeChip(
                            text = if(range == StatsRange.Day) "按日" else if(range == StatsRange.Week) "按周" else "按月",
                            selected = range == currentRange,
                            onClick = { onRangeSelected(range) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = dateRangeText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (validStats.isEmpty()) {
                Text(
                    text = "暂无数据",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // 左侧：甜甜圈图
                    Box(contentAlignment = Alignment.Center) {
                        TagDonutChart(
                            tagStats = validStats,
                            totalTime = totalTime,
                            modifier = Modifier.size(140.dp)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formatTotalTimeCompact(totalTime),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "总计",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // 右侧：排行榜
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 24.dp)
                    ) {
                        // 【修复】去掉了 .take(4)，现在会显示所有非 0 的标签
                        validStats.forEachIndexed { index, stat ->
                            TagLegendItem(
                                stat = stat,
                                color = getVividColor(index),
                                totalTime = totalTime
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RangeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TagDonutChart(
    tagStats: List<TagStat>,
    totalTime: Long,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 18.dp
) {
    if (totalTime == 0L) return

    val proportions = remember(tagStats, totalTime) {
        tagStats.map { it.totalTime.toFloat() / totalTime }
    }

    Canvas(modifier = modifier) {
        val diameter = size.minDimension
        val radius = diameter / 2
        val strokeWidthPx = strokeWidth.toPx()
        val center = Offset(size.width / 2, size.height / 2)

        var startAngle = -90f

        proportions.forEachIndexed { index, proportion ->
            if (proportion.isNaN()) return@forEachIndexed

            val sweepAngle = proportion * 360f
            val color = VIVID_COLORS[index % VIVID_COLORS.size]

            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle - 2f,
                useCenter = false,
                topLeft = Offset(center.x - radius + strokeWidthPx / 2, center.y - radius + strokeWidthPx / 2),
                size = Size(diameter - strokeWidthPx, diameter - strokeWidthPx),
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
            startAngle += sweepAngle
        }
    }
}

@Composable
fun TagLegendItem(
    stat: TagStat,
    color: Color,
    totalTime: Long
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.Surface(
            color = color,
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.size(12.dp)
        ) {}
        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stat.tag,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val percentage = if (totalTime > 0) (stat.totalTime * 100 / totalTime).toInt() else 0
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = millisecondsToStr(stat.totalTime),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

fun getVividColor(index: Int): Color {
    return VIVID_COLORS[index % VIVID_COLORS.size]
}

fun formatTotalTimeCompact(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    return if (hours > 0) {
        "${hours}h ${minutes}m"
    } else {
        "${minutes}m"
    }
}