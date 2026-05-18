package com.example.app_de_ejercicios.training

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.app_de_ejercicios.MainActivity
import com.example.app_de_ejercicios.R

class TrainingSessionNotificationService : Service() {
    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_ALERT -> {
                val message = intent.getStringExtra(EXTRA_MESSAGE).orEmpty().ifBlank { "La sesion cambio de etapa." }
                notifyAlert(message)
            }
            else -> {
                val routineName = intent?.getStringExtra(EXTRA_ROUTINE).orEmpty().ifBlank { "Sesion activa" }
                val startedAt = intent?.getLongExtra(EXTRA_STARTED_AT, System.currentTimeMillis()) ?: System.currentTimeMillis()
                val phase = intent?.getStringExtra(EXTRA_PHASE).orEmpty().ifBlank { "Entrenando" }
                val remaining = intent?.getIntExtra(EXTRA_REMAINING, 0) ?: 0
                startForeground(NOTIFICATION_ID, buildOngoingNotification(routineName, startedAt, phase, remaining))
            }
        }
        return START_STICKY
    }

    private fun buildOngoingNotification(
        routineName: String,
        startedAt: Long,
        phase: String,
        remaining: Int,
    ) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle(routineName)
        .setContentText(if (remaining > 0) "$phase · ${formatSeconds(remaining)}" else phase)
        .setStyle(NotificationCompat.BigTextStyle().bigText(if (remaining > 0) "$phase · ${formatSeconds(remaining)} restantes" else phase))
        .setContentIntent(mainPendingIntent())
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setWhen(startedAt)
        .setUsesChronometer(true)
        .setShowWhen(true)
        .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    private fun notifyAlert(message: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Entrenamiento")
            .setContentText(message)
            .setContentIntent(mainPendingIntent())
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching {
            NotificationManagerCompat.from(this).notify(ALERT_NOTIFICATION_ID, notification)
        }
    }

    private fun mainPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java)
        return PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Sesion de entrenamiento",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Cronometro y avisos de la sesion activa."
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "ethos_training_session"
        private const val NOTIFICATION_ID = 4101
        private const val ALERT_NOTIFICATION_ID = 4102
        private const val ACTION_START_OR_UPDATE = "com.example.app_de_ejercicios.training.START_OR_UPDATE"
        private const val ACTION_STOP = "com.example.app_de_ejercicios.training.STOP"
        private const val ACTION_ALERT = "com.example.app_de_ejercicios.training.ALERT"
        private const val EXTRA_ROUTINE = "routine"
        private const val EXTRA_STARTED_AT = "started_at"
        private const val EXTRA_PHASE = "phase"
        private const val EXTRA_REMAINING = "remaining"
        private const val EXTRA_MESSAGE = "message"

        fun startOrUpdate(
            context: Context,
            routineName: String,
            startedAt: Long,
            phase: String,
            remaining: Int = 0,
        ) {
            val intent = Intent(context, TrainingSessionNotificationService::class.java).apply {
                action = ACTION_START_OR_UPDATE
                putExtra(EXTRA_ROUTINE, routineName)
                putExtra(EXTRA_STARTED_AT, startedAt)
                putExtra(EXTRA_PHASE, phase)
                putExtra(EXTRA_REMAINING, remaining)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun alert(context: Context, message: String) {
            val intent = Intent(context, TrainingSessionNotificationService::class.java).apply {
                action = ACTION_ALERT
                putExtra(EXTRA_MESSAGE, message)
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, TrainingSessionNotificationService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}

private fun formatSeconds(total: Int): String {
    val minutes = total.coerceAtLeast(0) / 60
    val seconds = total.coerceAtLeast(0) % 60
    return "%02d:%02d".format(minutes, seconds)
}
