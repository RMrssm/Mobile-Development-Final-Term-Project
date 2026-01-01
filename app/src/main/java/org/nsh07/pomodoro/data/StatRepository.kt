/*
 * Copyright (c) 2025 Nishant Mishra
 * Modified for FocusFlow by User
 */

package org.nsh07.pomodoro.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime

interface StatRepository {
    suspend fun insertStat(stat: Stat)
    suspend fun addFocusTime(focusTime: Long, tag: String)
    suspend fun addBreakTime(breakTime: Long, tag: String)
    fun getTodayStat(): Flow<Stat?>
    fun getLastNDaysStats(n: Int): Flow<List<Stat>>
    fun getLastNDaysAverageFocusTimes(n: Int): Flow<StatTime?>
    fun getTagStats(n: Int): Flow<List<TagStat>>
    suspend fun getLastDate(): LocalDate?
    suspend fun deleteAllStats()
}

class AppStatRepository(
    private val statDao: StatDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : StatRepository {
    override suspend fun insertStat(stat: Stat) = statDao.insertStat(stat)

    override suspend fun addFocusTime(focusTime: Long, tag: String) = withContext(ioDispatcher) {
        val currentDate = LocalDate.now()
        val currentTime = LocalTime.now().toSecondOfDay()
        val secondsInDay = 24 * 60 * 60

        // 确保今天有这个标签的记录
        if (!statDao.statExists(currentDate, tag)) {
            // 插入一条初始记录，注意根据当前时间段把 focusTime 放进去
            // 如果只是为了占位，可以全0，但这里我们直接把时间加上去更精准
            when (currentTime) {
                in 0..(secondsInDay / 4) ->
                    statDao.insertStat(Stat(date = currentDate, tag = tag, focusTimeQ1 = focusTime, focusTimeQ2 = 0, focusTimeQ3 = 0, focusTimeQ4 = 0, breakTime = 0))
                in (secondsInDay / 4)..(secondsInDay / 2) ->
                    statDao.insertStat(Stat(date = currentDate, tag = tag, focusTimeQ1 = 0, focusTimeQ2 = focusTime, focusTimeQ3 = 0, focusTimeQ4 = 0, breakTime = 0))
                in (secondsInDay / 2)..(3 * secondsInDay / 4) ->
                    statDao.insertStat(Stat(date = currentDate, tag = tag, focusTimeQ1 = 0, focusTimeQ2 = 0, focusTimeQ3 = focusTime, focusTimeQ4 = 0, breakTime = 0))
                else ->
                    statDao.insertStat(Stat(date = currentDate, tag = tag, focusTimeQ1 = 0, focusTimeQ2 = 0, focusTimeQ3 = 0, focusTimeQ4 = focusTime, breakTime = 0))
            }
        } else {
            // 记录已存在，执行更新
            when (currentTime) {
                in 0..(secondsInDay / 4) -> statDao.addFocusTimeQ1(currentDate, tag, focusTime)
                in (secondsInDay / 4)..(secondsInDay / 2) -> statDao.addFocusTimeQ2(currentDate, tag, focusTime)
                in (secondsInDay / 2)..(3 * secondsInDay / 4) -> statDao.addFocusTimeQ3(currentDate, tag, focusTime)
                else -> statDao.addFocusTimeQ4(currentDate, tag, focusTime)
            }
        }
    }

    override suspend fun addBreakTime(breakTime: Long, tag: String) = withContext(ioDispatcher) {
        val currentDate = LocalDate.now()
        if (statDao.statExists(currentDate, tag)) {
            statDao.addBreakTime(currentDate, tag, breakTime)
        } else {
            statDao.insertStat(Stat(date = currentDate, tag = tag, focusTimeQ1 = 0, focusTimeQ2 = 0, focusTimeQ3 = 0, focusTimeQ4 = 0, breakTime = breakTime))
        }
    }

    override fun getTodayStat(): Flow<Stat?> {
        val currentDate = LocalDate.now()
        return statDao.getStat(currentDate) // 这里现在可以正确调用 Dao 了
    }

    override fun getLastNDaysStats(n: Int): Flow<List<Stat>> =
        statDao.getLastNDaysStats(n)

    override fun getLastNDaysAverageFocusTimes(n: Int): Flow<StatTime?> =
        statDao.getLastNDaysAvgStats(n)

    override fun getTagStats(n: Int): Flow<List<TagStat>> {
        val startDate = LocalDate.now().minusDays(n.toLong())
        return statDao.getTagStats(startDate)
    }

    override suspend fun getLastDate(): LocalDate? = statDao.getLastDate()

    override suspend fun deleteAllStats() = statDao.clearAll()
}