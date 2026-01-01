/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User (Fixed getStat query)
 */

package org.nsh07.pomodoro.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface StatDao {
    @Insert(onConflict = REPLACE)
    suspend fun insertStat(stat: Stat)

    @Query("UPDATE stat SET focusTimeQ1 = focusTimeQ1 + :focusTime WHERE date = :date AND tag = :tag")
    suspend fun addFocusTimeQ1(date: LocalDate, tag: String, focusTime: Long)

    @Query("UPDATE stat SET focusTimeQ2 = focusTimeQ2 + :focusTime WHERE date = :date AND tag = :tag")
    suspend fun addFocusTimeQ2(date: LocalDate, tag: String, focusTime: Long)

    @Query("UPDATE stat SET focusTimeQ3 = focusTimeQ3 + :focusTime WHERE date = :date AND tag = :tag")
    suspend fun addFocusTimeQ3(date: LocalDate, tag: String, focusTime: Long)

    @Query("UPDATE stat SET focusTimeQ4 = focusTimeQ4 + :focusTime WHERE date = :date AND tag = :tag")
    suspend fun addFocusTimeQ4(date: LocalDate, tag: String, focusTime: Long)

    @Query("UPDATE stat SET breakTime = breakTime + :breakTime WHERE date = :date AND tag = :tag")
    suspend fun addBreakTime(date: LocalDate, tag: String, breakTime: Long)

    @Query("SELECT EXISTS (SELECT * FROM stat WHERE date = :date AND tag = :tag)")
    suspend fun statExists(date: LocalDate, tag: String): Boolean

    // 【新增修复】获取指定日期的统计（聚合所有标签）
    // 这解决了 Unresolved reference 'getStat' 错误
    @Query("""
        SELECT 
            0 as id,
            date, 
            'Total' as tag,
            SUM(focusTimeQ1) as focusTimeQ1, 
            SUM(focusTimeQ2) as focusTimeQ2, 
            SUM(focusTimeQ3) as focusTimeQ3, 
            SUM(focusTimeQ4) as focusTimeQ4, 
            SUM(breakTime) as breakTime 
        FROM stat 
        WHERE date = :date
        GROUP BY date
    """)
    fun getStat(date: LocalDate): Flow<Stat?>

    // 获取最近 N 天的统计（聚合每天的所有标签）
    @Query("""
        SELECT 
            0 as id, 
            date, 
            'Total' as tag,
            SUM(focusTimeQ1) as focusTimeQ1, 
            SUM(focusTimeQ2) as focusTimeQ2, 
            SUM(focusTimeQ3) as focusTimeQ3, 
            SUM(focusTimeQ4) as focusTimeQ4, 
            SUM(breakTime) as breakTime 
        FROM stat 
        GROUP BY date 
        ORDER BY date DESC 
        LIMIT :n
    """)
    fun getLastNDaysStats(n: Int): Flow<List<Stat>>

    @Query("""
        SELECT 
            AVG(totalQ1) AS focusTimeQ1, 
            AVG(totalQ2) AS focusTimeQ2, 
            AVG(totalQ3) AS focusTimeQ3, 
            AVG(totalQ4) AS focusTimeQ4, 
            AVG(totalBreak) AS breakTime 
        FROM (
            SELECT 
                SUM(focusTimeQ1) as totalQ1,
                SUM(focusTimeQ2) as totalQ2,
                SUM(focusTimeQ3) as totalQ3,
                SUM(focusTimeQ4) as totalQ4,
                SUM(breakTime) as totalBreak
            FROM stat 
            GROUP BY date
            ORDER BY date DESC LIMIT :n
        )
    """)
    fun getLastNDaysAvgStats(n: Int): Flow<StatTime?>

    // 获取标签分布统计
    @Query("""
        SELECT 
            tag, 
            SUM(focusTimeQ1 + focusTimeQ2 + focusTimeQ3 + focusTimeQ4) as totalTime
        FROM stat
        WHERE date >= :startDate
        GROUP BY tag
        ORDER BY totalTime DESC
    """)
    fun getTagStats(startDate: LocalDate): Flow<List<TagStat>>

    @Query("SELECT date FROM stat ORDER BY date DESC LIMIT 1")
    suspend fun getLastDate(): LocalDate?

    @Query("DELETE FROM stat")
    suspend fun clearAll()
}