package com.yohai.mycoffee.timer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BrewTimerStateTest {
    @Test
    fun start_setsDeadlineAndRemainingTime() {
        val state = BrewTimerState().start(nowMillis = 1_000L, durationMillis = 30_000L)

        assertTrue(state.isRunning)
        assertEquals(30_000L, state.remainingAt(1_000L))
        assertEquals(20_000L, state.remainingAt(11_000L))
    }

    @Test
    fun remainingTime_neverDropsBelowZero() {
        val state = BrewTimerState().start(nowMillis = 1_000L, durationMillis = 30_000L)

        assertEquals(0L, state.remainingAt(31_000L))
    }

    @Test
    fun completeIfDue_beforeDeadline_keepsRunning() {
        val state = BrewTimerState().start(nowMillis = 1_000L, durationMillis = 30_000L)

        val updated = state.completeIfDue(30_999L)

        assertTrue(updated.isRunning)
        assertFalse(updated.completed)
        assertEquals(1L, updated.remainingAt(30_999L))
    }

    @Test
    fun completeIfDue_atDeadline_stopsAndMarksCompleted() {
        val state = BrewTimerState().start(nowMillis = 1_000L, durationMillis = 30_000L)

        val updated = state.completeIfDue(31_000L)

        assertFalse(updated.isRunning)
        assertTrue(updated.completed)
        assertEquals(0L, updated.remainingAt(31_000L))
    }

    @Test
    fun stop_clearsRunningStateAndKeepsDuration() {
        val state = BrewTimerState().start(nowMillis = 1_000L, durationMillis = 30_000L)

        val stopped = state.stop()

        assertFalse(stopped.isRunning)
        assertFalse(stopped.completed)
        assertEquals(30_000L, stopped.durationMillis)
        assertEquals(30_000L, stopped.remainingAt(31_000L))
    }

    @Test
    fun reset_restoresTheChosenDuration() {
        val completed = BrewTimerState().start(nowMillis = 1_000L, durationMillis = 30_000L).completeIfDue(31_000L)

        val reset = completed.reset(durationMillis = 60_000L)

        assertFalse(reset.isRunning)
        assertFalse(reset.completed)
        assertEquals(60_000L, reset.remainingAt(99_999L))
    }

    @Test
    fun start_withNonPositiveDuration_doesNotStart() {
        val state = BrewTimerState(durationMillis = 60_000L).start(nowMillis = 1_000L, durationMillis = 0L)

        assertFalse(state.isRunning)
        assertEquals(60_000L, state.durationMillis)
    }

    @Test
    fun dismissCompletion_clearsTheCompletionFlag() {
        val completed = BrewTimerState().start(nowMillis = 1_000L, durationMillis = 30_000L).completeIfDue(31_000L)

        assertFalse(completed.dismissCompletion().completed)
    }
}
