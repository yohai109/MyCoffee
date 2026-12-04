package com.yohai.mycoffee.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.SystemClock
import com.yohai.mycoffee.compose.R
import com.yohai.mycoffee.ui.screens.formatBrewTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Foreground service that keeps a brew timer alive while the app is backgrounded or the screen
 * is locked. Timing is deadline-based on the monotonic clock; the service stops itself when the
 * timer finishes or the user stops the timer.
 */
class BrewTimerService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var countdown: Job? = null
    private var deadlineMillis = 0L
    private val notificationManager by lazy { getSystemService(NotificationManager::class.java) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        if (intent?.action != ACTION_START) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val durationMillis = intent.getLongExtra(EXTRA_DURATION_MILLIS, 0L)
        if (durationMillis <= 0L) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        begin(durationMillis)
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        countdown?.cancel()
        notificationManager.cancel(ACTIVE_NOTIFICATION_ID)
        super.onDestroy()
    }

    private fun begin(durationMillis: Long) {
        countdown?.cancel()
        deadlineMillis = SystemClock.elapsedRealtime() + durationMillis
        startForeground(ACTIVE_NOTIFICATION_ID, activeNotification(durationMillis))
        countdown =
            scope.launch {
                while (isActive) {
                    val remainingMillis = (deadlineMillis - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                    if (remainingMillis == 0L) {
                        complete()
                        return@launch
                    }
                    notificationManager.notify(ACTIVE_NOTIFICATION_ID, activeNotification(remainingMillis))
                    delay(minOf(remainingMillis, notificationInterval(remainingMillis)))
                }
            }
    }

    private fun complete() {
        notificationManager.cancel(ACTIVE_NOTIFICATION_ID)
        stopForeground(STOP_FOREGROUND_REMOVE)
        notificationManager.notify(COMPLETE_NOTIFICATION_ID, completionNotification())
        stopSelf()
    }

    private fun notificationInterval(remainingMillis: Long): Long = when {
        remainingMillis <= 60_000L -> 1_000L
        remainingMillis <= 3_600_000L -> 10_000L
        else -> 60_000L
    }

    private fun activeNotification(remainingMillis: Long): Notification = Notification
        .Builder(this, ACTIVE_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle(getString(R.string.timer_notification_active_title))
        .setContentText(
            getString(
                R.string.timer_notification_remaining,
                formatBrewTime((remainingMillis / 1000L).toInt()),
            ),
        ).setOngoing(true)
        .setOnlyAlertOnce(true)
        .setCategory(Notification.CATEGORY_STOPWATCH)
        .setContentIntent(openAppPendingIntent())
        .build()

    private fun completionNotification(): Notification = Notification
        .Builder(this, COMPLETE_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle(getString(R.string.timer_notification_complete_title))
        .setContentText(getString(R.string.timer_notification_complete_text))
        .setAutoCancel(true)
        .setCategory(Notification.CATEGORY_REMINDER)
        .setContentIntent(openAppPendingIntent())
        .build()

    private fun openAppPendingIntent(): PendingIntent {
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)
                ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName)
        launchIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        return PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createNotificationChannels() {
        val activeChannel =
            NotificationChannel(
                ACTIVE_CHANNEL_ID,
                getString(R.string.timer_notification_active_channel),
                NotificationManager.IMPORTANCE_LOW,
            )
        val completeChannel =
            NotificationChannel(
                COMPLETE_CHANNEL_ID,
                getString(R.string.timer_notification_complete_channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        notificationManager.createNotificationChannels(listOf(activeChannel, completeChannel))
    }

    companion object {
        const val ACTIVE_CHANNEL_ID = "brew_timer_active"
        const val COMPLETE_CHANNEL_ID = "brew_timer_complete"
        private const val ACTION_START = "com.yohai.mycoffee.timer.START"
        private const val EXTRA_DURATION_MILLIS = "com.yohai.mycoffee.timer.DURATION_MILLIS"
        private const val ACTIVE_NOTIFICATION_ID = 149
        private const val COMPLETE_NOTIFICATION_ID = 150

        fun start(
            context: Context,
            durationMillis: Long,
        ) {
            if (durationMillis <= 0L) return
            val intent =
                Intent(context, BrewTimerService::class.java)
                    .setAction(ACTION_START)
                    .putExtra(EXTRA_DURATION_MILLIS, durationMillis)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, BrewTimerService::class.java))
        }
    }
}
