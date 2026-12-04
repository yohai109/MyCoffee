package com.yohai.mycoffee

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yohai.mycoffee.timer.BrewTimerService
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BrewTimerServiceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val notificationManager by lazy { context.getSystemService(NotificationManager::class.java) }
    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        grantNotificationPermission()
        notificationManager.cancelAll()
        val intent =
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_DATABASE_NAME, MainActivity.E2E_DATABASE_NAME)
        scenario = ActivityScenario.launch(intent)
    }

    @After
    fun tearDown() {
        BrewTimerService.stop(context)
        notificationManager.cancelAll()
        if (::scenario.isInitialized) scenario.close()
    }

    @Test
    fun timerCompletion_postsCompletionNotificationAndStops() {
        BrewTimerService.start(context, 1_000L)

        assertNotNull(
            "Completion notification was not posted",
            waitForChannel(BrewTimerService.COMPLETE_CHANNEL_ID),
        )
        assertTrue("Active notification stayed after completion", waitForChannelGone(BrewTimerService.ACTIVE_CHANNEL_ID))
    }

    @Test
    fun runningTimer_usesLowImportanceChannelAndStopRemovesNotification() {
        BrewTimerService.start(context, 60_000L)

        assertNotNull("Active notification was not posted", waitForChannel(BrewTimerService.ACTIVE_CHANNEL_ID))
        assertEquals(
            NotificationManager.IMPORTANCE_LOW,
            notificationManager.getNotificationChannel(BrewTimerService.ACTIVE_CHANNEL_ID).importance,
        )

        BrewTimerService.stop(context)

        assertTrue("Active notification stayed after stop", waitForChannelGone(BrewTimerService.ACTIVE_CHANNEL_ID))
    }

    private fun grantNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        InstrumentationRegistry
            .getInstrumentation()
            .uiAutomation
            .grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun waitForChannel(channelId: String, timeoutMillis: Long = 15_000L) = waitUntil(timeoutMillis) {
        notificationManager.activeNotifications.firstOrNull { it.notification.channelId == channelId }
    }

    private fun waitForChannelGone(channelId: String, timeoutMillis: Long = 15_000L): Boolean {
        val deadline = SystemClock.elapsedRealtime() + timeoutMillis
        while (SystemClock.elapsedRealtime() < deadline) {
            if (notificationManager.activeNotifications.none { it.notification.channelId == channelId }) return true
            Thread.sleep(100L)
        }
        return notificationManager.activeNotifications.none { it.notification.channelId == channelId }
    }

    private fun <T> waitUntil(timeoutMillis: Long, condition: () -> T?): T? {
        val deadline = SystemClock.elapsedRealtime() + timeoutMillis
        while (SystemClock.elapsedRealtime() < deadline) {
            condition()?.let { return it }
            Thread.sleep(100L)
        }
        return condition()
    }
}
