package org.nsh07.pomodoro.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Immutable
@Entity(tableName = "stat")
data class Stat(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0, // 升级为自增 ID，允许一天多条记录
    val date: LocalDate,
    val tag: String,  // 新增：标签字段
    val focusTimeQ1: Long,
    val focusTimeQ2: Long,
    val focusTimeQ3: Long,
    val focusTimeQ4: Long,
    val breakTime: Long
) {
    fun totalFocusTime() = focusTimeQ1 + focusTimeQ2 + focusTimeQ3 + focusTimeQ4
}

// 兼容旧图表的汇总数据
data class StatTime(
    val focusTimeQ1: Long,
    val focusTimeQ2: Long,
    val focusTimeQ3: Long,
    val focusTimeQ4: Long,
    val breakTime: Long,
)

// 【新增】专门用于标签统计的数据结构
data class TagStat(
    val tag: String,
    val totalTime: Long
)