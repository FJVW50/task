package com.example.mynative.ko.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mynative.ko.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class TaskViewModel : ViewModel() {
    
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()
    
    // 倒计时任务ID到协程Job的映射
    private val countdownJobs = mutableMapOf<String, kotlinx.coroutines.Job>()
    
    init {
        // 添加一些示例任务
        addSampleTasks()
    }
    
    private fun addSampleTasks() {
        _tasks.value = listOf(
            NormalTask(
                id = "1",
                title = "完成项目文档",
                isCompleted = false
            ),
            CountdownTask(
                id = "2",
                title = "工作25分钟",
                duration = 25 * 60 * 1000L, // 25分钟
                remainingTime = 25 * 60 * 1000L,
                state = CountdownState.IDLE
            ),
            NormalTask(
                id = "3",
                title = "回复邮件",
                isCompleted = true
            )
        )
    }
    
    // 添加普通待办
    fun addNormalTask(title: String) {
        val task = NormalTask(title = title)
        _tasks.value = _tasks.value + task
    }
    
    // 添加倒计时代办
    fun addCountdownTask(title: String, duration: Long) {
        val task = CountdownTask(
            title = title,
            duration = duration,
            remainingTime = duration,
            state = CountdownState.IDLE
        )
        _tasks.value = _tasks.value + task
    }
    
    // 切换普通待办完成状态
    fun toggleNormalTask(taskId: String) {
        _tasks.value = _tasks.value.map { task ->
            if (task is NormalTask && task.id == taskId) {
                task.copy(isCompleted = !task.isCompleted)
            } else {
                task
            }
        }
    }
    
    // 删除任务
    fun deleteTask(taskId: String) {
        // 如果是倒计时任务，停止计时
        countdownJobs[taskId]?.cancel()
        countdownJobs.remove(taskId)
        
        _tasks.value = _tasks.value.filter { it.id != taskId }
    }
    
    // 开始/暂停倒计时
    fun toggleCountdown(taskId: String) {
        val task = _tasks.value.find { it.id == taskId } as? CountdownTask ?: return
        
        when (task.state) {
            CountdownState.IDLE, CountdownState.PAUSED -> {
                startCountdown(task)
            }
            CountdownState.RUNNING -> {
                pauseCountdown(task)
            }
            CountdownState.FINISHED -> {
                resetCountdown(task)
            }
        }
    }
    
    // 开始倒计时
    private fun startCountdown(task: CountdownTask) {
        val job = viewModelScope.launch {
            var remaining = task.remainingTime
            val startTime = System.currentTimeMillis()
            
            while (remaining > 0) {
                delay(100)
                val elapsed = System.currentTimeMillis() - startTime
                remaining = task.duration - elapsed
                
                // 更新任务状态
                _tasks.value = _tasks.value.map { t ->
                    if (t.id == task.id) {
                        (t as CountdownTask).copy(
                            remainingTime = remaining.coerceAtLeast(0),
                            state = CountdownState.RUNNING
                        )
                    } else {
                        t
                    }
                }
            }
            
            // 倒计时完成
            _tasks.value = _tasks.value.map { t ->
                if (t.id == task.id) {
                    (t as CountdownTask).copy(
                        remainingTime = 0,
                        state = CountdownState.FINISHED
                    )
                } else {
                    t
                }
            }
            
            countdownJobs.remove(task.id)
        }
        
        countdownJobs[task.id] = job
    }
    
    // 暂停倒计时
    private fun pauseCountdown(task: CountdownTask) {
        countdownJobs[task.id]?.cancel()
        countdownJobs.remove(task.id)
        
        _tasks.value = _tasks.value.map { t ->
            if (t.id == task.id) {
                (t as CountdownTask).copy(state = CountdownState.PAUSED)
            } else {
                t
            }
        }
    }
    
    // 重置倒计时
    private fun resetCountdown(task: CountdownTask) {
        _tasks.value = _tasks.value.map { t ->
            if (t.id == task.id) {
                (t as CountdownTask).copy(
                    remainingTime = task.duration,
                    state = CountdownState.IDLE
                )
            } else {
                t
            }
        }
    }
    
    // 切换声音
    fun toggleSound(taskId: String) {
        _tasks.value = _tasks.value.map { task ->
            if (task is CountdownTask && task.id == taskId) {
                task.copy(soundEnabled = !task.soundEnabled)
            } else {
                task
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        countdownJobs.values.forEach { it.cancel() }
    }
}
