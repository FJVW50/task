package com.example.clockapp.viewmodel

import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clockapp.model.TimerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 计时器视图模型
 * 管理所有计时器状态和业务逻辑
 */
class TimerViewModel : ViewModel() {

    // 所有计时器状态的列表
    private val _timers = mutableStateListOf<TimerState>()
    val timers: SnapshotStateList<TimerState> = _timers

    // 当前正在播放的铃声
    private var currentRingtone: Ringtone? = null

    // 存储每个计时器的协程任务
    private val timerJobs = mutableMapOf<String, Job>()
    
    // 铃声播放协程任务
    private var ringtoneJob: Job? = null

    init {
        // 初始化时添加一个默认计时器
        addTimer()
    }

    /**
     * 添加一个新的计时器
     */
    fun addTimer() {
        val newTimer = TimerState.createDefault()
        _timers.add(newTimer)
    }

    /**
     * 删除指定的计时器
     */
    fun removeTimer(timerId: String) {
        // 先停止计时器
        stopTimer(timerId)
        // 停止对应的协程
        timerJobs[timerId]?.cancel()
        timerJobs.remove(timerId)
        // 从列表中移除
        _timers.removeAll { it.id == timerId }
    }

    /**
     * 启动或暂停计时器
     */
    fun toggleTimer(timerId: String) {
        val timer = _timers.find { it.id == timerId } ?: return

        if (timer.isRunning) {
            pauseTimer(timerId)
        } else {
            startTimer(timerId)
        }
    }

    /**
     * 启动计时器
     */
    private fun startTimer(timerId: String) {
        val timer = _timers.find { it.id == timerId } ?: return

        if (timer.remainingTimeMs <= 0) {
            return
        }

        // 更新计时器状态为运行中
        val timerIndex = _timers.indexOfFirst { it.id == timerId }
        if (timerIndex != -1) {
            _timers[timerIndex] = timer.copy(isRunning = true)
        }

        // 为每个计时器启动独立的协程
        timerJobs[timerId]?.cancel()
        timerJobs[timerId] = viewModelScope.launch {
            while (true) {
                // 每次迭代重新查找计时器，避免索引失效
                val currentTimer = _timers.find { it.id == timerId } ?: break
                if (!currentTimer.isRunning) break
                if (currentTimer.remainingTimeMs <= 0) break

                delay(1000) // 每秒更新一次

                // 创建不可变副本进行更新
                val updatedTimer = currentTimer.copy(
                    remainingTimeMs = currentTimer.remainingTimeMs - 1000
                )
                val index = _timers.indexOfFirst { it.id == timerId }
                if (index != -1) {
                    _timers[index] = updatedTimer
                }

                // 检查是否倒计时结束
                if (updatedTimer.remainingTimeMs <= 0) {
                    val finalTimer = updatedTimer.copy(
                        isRunning = false,
                        remainingTimeMs = 0
                    )
                    val finalIndex = _timers.indexOfFirst { it.id == timerId }
                    if (finalIndex != -1) {
                        _timers[finalIndex] = finalTimer
                    }

                    // 播放铃声
                    if (finalTimer.isRingtoneEnabled) {
                        playRingtone(finalTimer.ringtoneUri)
                    }
                    break
                }
            }
        }
    }

    /**
     * 暂停计时器
     */
    private fun pauseTimer(timerId: String) {
        val timerIndex = _timers.indexOfFirst { it.id == timerId }
        if (timerIndex == -1) return
        
        _timers[timerIndex] = _timers[timerIndex].copy(isRunning = false)
        timerJobs[timerId]?.cancel()
    }

    /**
     * 停止计时器（强制停止）
     */
    private fun stopTimer(timerId: String) {
        pauseTimer(timerId)
    }

    /**
     * 重置计时器
     */
    fun resetTimer(timerId: String) {
        val timerIndex = _timers.indexOfFirst { it.id == timerId }
        if (timerIndex == -1) return
        
        pauseTimer(timerId)
        _timers[timerIndex] = _timers[timerIndex].copy(
            remainingTimeMs = _timers[timerIndex].initialTargetTimeMs
        )
    }

    /**
     * 更新计时器名称
     */
    fun updateTimerName(timerId: String, newName: String) {
        val timerIndex = _timers.indexOfFirst { it.id == timerId }
        if (timerIndex == -1) return
        
        _timers[timerIndex] = _timers[timerIndex].copy(name = newName)
    }

    /**
     * 更新计时器时间
     */
    fun updateTimerTime(timerId: String, hours: Int, minutes: Int, seconds: Int) {
        val timerIndex = _timers.indexOfFirst { it.id == timerId }
        if (timerIndex == -1) return
        
        val timer = _timers[timerIndex]
        val totalMs = (hours * 3600L + minutes * 60L + seconds) * 1000L
        
        // 如果当前没有运行，则更新剩余时间和初始时间
        if (!timer.isRunning) {
            _timers[timerIndex] = timer.copy(
                initialTargetTimeMs = totalMs,
                remainingTimeMs = totalMs
            )
        } else {
            _timers[timerIndex] = timer.copy(
                initialTargetTimeMs = totalMs
            )
        }
    }

    /**
     * 更新铃声 URI
     */
    fun updateTimerRingtone(timerId: String, uri: Uri?) {
        val timerIndex = _timers.indexOfFirst { it.id == timerId }
        if (timerIndex == -1) return
        
        _timers[timerIndex] = _timers[timerIndex].copy(ringtoneUri = uri)
    }

    /**
     * 切换铃声启用状态
     */
    fun toggleRingtoneEnabled(timerId: String) {
        val timerIndex = _timers.indexOfFirst { it.id == timerId }
        if (timerIndex == -1) return
        
        _timers[timerIndex] = _timers[timerIndex].copy(
            isRingtoneEnabled = !_timers[timerIndex].isRingtoneEnabled
        )
    }

    /**
     * 播放铃声
     */
    private fun playRingtone(uri: Uri?) {
        stopRingtone()
        val ringtoneUri = uri ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        currentRingtone = RingtoneManager.getRingtone(null, ringtoneUri)
        currentRingtone?.play()

        // 30秒后自动停止铃声
        ringtoneJob?.cancel()
        ringtoneJob = viewModelScope.launch {
            delay(30000)
            stopRingtone()
        }
    }

    /**
     * 停止铃声
     */
    fun stopRingtone() {
        currentRingtone?.stop()
        currentRingtone = null
    }

    override fun onCleared() {
        super.onCleared()
        // 清理所有协程
        timerJobs.values.forEach { it.cancel() }
        timerJobs.clear()
        ringtoneJob?.cancel()
        ringtoneJob = null
        // 停止铃声
        stopRingtone()
    }
}