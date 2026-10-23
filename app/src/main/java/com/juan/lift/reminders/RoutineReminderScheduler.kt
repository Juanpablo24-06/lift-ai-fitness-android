package com.juan.lift.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.juan.lift.MainActivity
import com.juan.lift.R
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.local.SharedPreferencesLiftStateStore
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/** Keeps one future alarm per routine. Profile notifications act as the master switch. */
object RoutineReminderScheduler {
    private const val ACTION_ROUTINE_REMINDER = "com.juan.lift.action.ROUTINE_REMINDER"
    private const val EXTRA_ROUTINE_ID = "routine_id"
    private const val EXTRA_ROUTINE_NAME = "routine_name"
    private const val SCHEDULE_STORE = "lift_routine_reminders"
    private const val SCHEDULED_IDS = "scheduled_ids"

    fun sync(context: Context, state: LiftAppState, now: ZonedDateTime = ZonedDateTime.now()) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(SCHEDULE_STORE, Context.MODE_PRIVATE)
        val previousIds = prefs.getStringSet(SCHEDULED_IDS, emptySet()).orEmpty()
        val routines = if (state.onboardingCompleted && state.profile.notificationsEnabled) {
            state.routines.filter { it.isEnabled && it.hasTrainingDays && it.suggestedTime.isNotBlank() }
        } else {
            emptyList()
        }
        val nextIds = mutableSetOf<String>()
        routines.forEach { routine ->
            val triggerAt = nextRoutineReminderAt(routine, now)
            if (triggerAt == null) {
                cancel(appContext, routine.id)
                return@forEach
            }
            nextIds += routine.id
            alarmManager(appContext).setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt.toInstant().toEpochMilli(),
                reminderPendingIntent(appContext, routine.id, routine.name),
            )
        }
        (previousIds - nextIds).forEach { cancel(appContext, it) }
        prefs.edit().putStringSet(SCHEDULED_IDS, nextIds).apply()
    }

    private fun cancel(context: Context, routineId: String) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            routineId.hashCode(),
            reminderIntent(context, routineId, ""),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        alarmManager(context).cancel(pendingIntent)
        pendingIntent.cancel()
    }

    internal fun reminderIntent(context: Context, routineId: String, routineName: String): Intent =
        Intent(context, RoutineReminderReceiver::class.java).apply {
            action = ACTION_ROUTINE_REMINDER
            data = Uri.parse("lift://routine-reminder/${Uri.encode(routineId)}")
            putExtra(EXTRA_ROUTINE_ID, routineId)
            putExtra(EXTRA_ROUTINE_NAME, routineName)
        }

    private fun reminderPendingIntent(
        context: Context,
        routineId: String,
        routineName: String,
    ): PendingIntent = PendingIntent.getBroadcast(
        context,
        routineId.hashCode(),
        reminderIntent(context, routineId, routineName),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun alarmManager(context: Context): AlarmManager =
        context.getSystemService(AlarmManager::class.java)

    internal fun routineId(intent: Intent): String? = intent.getStringExtra(EXTRA_ROUTINE_ID)
    internal fun routineName(intent: Intent): String = intent.getStringExtra(EXTRA_ROUTINE_NAME).orEmpty()
}

internal fun nextRoutineReminderAt(
    routine: SavedRoutine,
    now: ZonedDateTime,
): ZonedDateTime? {
    val reminderTime = runCatching { LocalTime.parse(routine.suggestedTime) }.getOrNull() ?: return null
    for (daysAhead in 0L..7L) {
        val date = now.toLocalDate().plusDays(daysAhead)
        if (date.dayOfWeek.value !in routine.trainingDays || !routine.isActiveOn(date)) continue
        val candidate = date.atTime(reminderTime).atZone(now.zone)
        if (candidate.isAfter(now)) return candidate
    }
    return null
}

class RoutineReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val routineId = RoutineReminderScheduler.routineId(intent) ?: return
        val state = SharedPreferencesLiftStateStore(context).load()
        val routine = state.routines.firstOrNull { it.id == routineId }
        if (!shouldDeliverRoutineReminder(state, routine, LocalDate.now())) {
            RoutineReminderScheduler.sync(context, state)
            return
        }
        val activeRoutine = routine ?: return

        showRoutineReminder(
            context = context,
            routineId = activeRoutine.id,
            routineName = activeRoutine.name.ifBlank { RoutineReminderScheduler.routineName(intent) },
        )
        RoutineReminderScheduler.sync(context, state, ZonedDateTime.now().plusSeconds(1))
    }
}

internal fun shouldDeliverRoutineReminder(
    state: LiftAppState,
    routine: SavedRoutine?,
    today: LocalDate,
): Boolean = state.onboardingCompleted &&
    state.profile.notificationsEnabled &&
    routine != null &&
    routine.isEnabled &&
    routine.hasTrainingDays &&
    routine.isActiveOn(today) &&
    today.dayOfWeek.value in routine.trainingDays &&
    routine.suggestedTime.isNotBlank()

class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        RoutineReminderScheduler.sync(context, SharedPreferencesLiftStateStore(context).load())
    }
}

private fun showRoutineReminder(context: Context, routineId: String, routineName: String) {
    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(
        NotificationChannel(
            "lift_routine_reminders",
            "Recordatorios de rutinas",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Avisos de las rutinas programadas en Lift"
        },
    )
    val openApp = PendingIntent.getActivity(
        context,
        routineId.hashCode(),
        Intent(context, MainActivity::class.java)
            .setAction("com.juan.lift.action.OPEN_ROUTINE_REMINDER")
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val title = routineName.ifBlank { "Tu entrenamiento" }
    val notification = NotificationCompat.Builder(context, "lift_routine_reminders")
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle(title)
        .setContentText("Tu rutina está lista cuando tú lo estés.")
        .setStyle(NotificationCompat.BigTextStyle().bigText("Es hora de $title. Abre Lift para comenzar o elige otro momento sin perder tu plan."))
        .setContentIntent(openApp)
        .setAutoCancel(true)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()
    runCatching {
        NotificationManagerCompat.from(context).notify(routineId.hashCode(), notification)
    }
}
