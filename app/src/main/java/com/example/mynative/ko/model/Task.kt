package com.example.mynative.ko.model

import androidx.compose.runtime.Immutable
import java.util.*

/**
 * 待办事项基类
 */
sealed class Task(
    open val id: String = UUID.randomUUID().toString(),
    open val title: String,
    open val createdAt: Long = System.currentTimeMillis()
)

/**
 * 普通待办
 */
@Immutable
data class NormalTask(
    override val id: String = UUID.randomUUID().toString(),
    override val title: String,
    val isCompleted: Boolean = false,
    override val createdAt: Long = System.currentTimeMillis()
) : Task(id, title, createdAt)

/**
 * 倒计时代办状态
 */
enum class CountdownState {
    IDLE,       // 闲置
    RUNNING,    // 运行中
    PAUSED,     // 暂停
    FINISHED    // 完成
}

/**
 * 倒计时代办
 */
@Immutable
data class CountdownTask(
    override val id: String = UUID.randomUUID().toString(),
    override val title: String,
    val duration: Long,           // 总时长（毫秒）
    val remainingTime: Long = duration,  // 剩余时间
    val state: CountdownState = CountdownState.IDLE,
    val soundEnabled: Boolean = true,
    override val createdAt: Long = System.currentTimeMillis()
) : Task(id, title, createdAt) {
    
    val progress: Float
        get() = 1f - (remainingTime.toFloat() / duration.toFloat())
    
    val formattedTime: String
        get() {
            val seconds = (remainingTime / 1000) % 60
            val minutes = (remainingTime / (1000 * 60)) % 60
            val hours = remainingTime / (1000 * 60 * 60)
            return if (hours > 0) {
                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%02d:%02d", minutes, seconds)
            }
        }
}
