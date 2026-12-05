package com.example.service_workmanager.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.service_workmanager.MainActivity
import com.example.service_workmanager.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.Locale


fun formatTime(seconds: Int): String =
    "%02d:%02d".format(Locale.US, seconds/60, seconds%60)
class CounterService: Service() {

    companion object {
        val secondsLeft = MutableStateFlow(0)

        private const val CHANNEL_ID = "timer"

        private const val EXTRA_SECOND = "second"

        private const val NOTIFICATION_ID = 1

        fun start(context: Context, seconds: Int) {
            val intent = Intent(context, CounterService::class.java).putExtra(EXTRA_SECOND, seconds)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, CounterService::class.java))
        }
    }

    val notificationManager by lazy {
        getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    }

    val scope = CoroutineScope(Dispatchers.IO)

    var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannel()
        secondsLeft.value = intent?.getIntExtra(EXTRA_SECOND, 0) ?: 0
        startForeground(NOTIFICATION_ID, createNotification())

        job?.cancel()

        job = scope.launch {
            while (secondsLeft.value > 0) {
                delay(1000)
                secondsLeft.value--
                notificationManager.notify(NOTIFICATION_ID, createNotification())
            }
            stopSelf()
        }

        return START_NOT_STICKY

    }

    override fun onDestroy() {
        scope.cancel()
        secondsLeft.value = 0
        super.onDestroy()
    }

    fun pendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java)
        return PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    fun createChannel() {
        val channel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel(CHANNEL_ID,"Timer", NotificationManager.IMPORTANCE_LOW)
        } else {
            TODO("VERSION.SDK_INT < O")
        }
        notificationManager.createNotificationChannel(channel)
    }

    fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_timer)
            .setContentTitle("Running")
            .setContentText(formatTime(secondsLeft.value))
            .setOnlyAlertOnce(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(pendingIntent())
            .build()
    }

}