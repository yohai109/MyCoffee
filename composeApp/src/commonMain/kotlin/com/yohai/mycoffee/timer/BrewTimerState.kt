package com.yohai.mycoffee.timer

/**
 * Deadline-based timer state. [deadlineMillis] comes from a monotonic clock, so wall-clock
 * changes cannot make a running timer jump forwards or backwards.
 */
data class BrewTimerState(
    val durationMillis: Long = 0L,
    val deadlineMillis: Long? = null,
    val completed: Boolean = false,
) {
    val isRunning: Boolean get() = deadlineMillis != null

    fun start(
        nowMillis: Long,
        durationMillis: Long,
    ): BrewTimerState = if (durationMillis <= 0L) {
        this
    } else {
        BrewTimerState(durationMillis = durationMillis, deadlineMillis = nowMillis + durationMillis)
    }

    fun stop(): BrewTimerState = if (isRunning) copy(deadlineMillis = null) else this

    fun reset(durationMillis: Long = this.durationMillis): BrewTimerState = BrewTimerState(durationMillis = durationMillis)

    fun remainingAt(nowMillis: Long): Long = when {
        completed -> 0L
        deadlineMillis != null -> (deadlineMillis - nowMillis).coerceAtLeast(0L)
        else -> durationMillis
    }

    fun completeIfDue(nowMillis: Long): BrewTimerState = if (deadlineMillis != null && nowMillis >= deadlineMillis) {
        copy(deadlineMillis = null, completed = true)
    } else {
        this
    }

    fun dismissCompletion(): BrewTimerState = if (completed) copy(completed = false) else this
}
