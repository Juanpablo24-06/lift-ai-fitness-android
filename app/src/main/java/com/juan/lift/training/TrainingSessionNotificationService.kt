package com.juan.lift.training

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.juan.lift.MainActivity
import com.juan.lift.R
import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.WorkoutSetKey
import com.juan.lift.data.WorkoutSetDraft
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.app.LiftApplication

private const val EXTRA_TARGET_EXERCISE_INDEX = "target_exercise_index"
private const val EXTRA_TARGET_SET_INDEX = "target_set_index"

class TrainingSessionNotificationService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var countdownRunnable: Runnable? = null
    private var countdownRoutineName = ""
    private var countdownRoutineId = ""
    private var countdownTargetKey: WorkoutSetKey? = null
    private var countdownStartedAt = 0L
    private var countdownPhase = ""
    private var countdownRemaining = 0
    private var countdownBackground = false
    private var countdownCountUp = false

    override fun onCreate() {
        super.onCreate()
        ensureChannels()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                NotificationManagerCompat.from(this).cancel(NOTIFICATION_ID)
                NotificationManagerCompat.from(this).cancel(ALERT_NOTIFICATION_ID)
                stopSelf()
            }
            ACTION_COMPLETE_SET,
            ACTION_TOGGLE_TIMER,
            ACTION_TOGGLE_SESSION_PAUSE,
            ACTION_SUBTRACT_REST_15,
            ACTION_ADD_REST_15,
            ACTION_SKIP_REST,
            ACTION_NEXT_EXERCISE,
            ACTION_NEXT_STAGE,
            -> handleNotificationAction(intent)
            ACTION_ALERT -> {
                val message = intent.getStringExtra(EXTRA_MESSAGE).orEmpty().ifBlank { "La sesion cambio de etapa." }
                notifyAlert(message, audible = intent.getBooleanExtra(EXTRA_AUDIBLE, true))
            }
            else -> {
                val routineName = intent?.getStringExtra(EXTRA_ROUTINE).orEmpty().ifBlank { "Sesion activa" }
                val startedAt = intent?.getLongExtra(EXTRA_STARTED_AT, System.currentTimeMillis()) ?: System.currentTimeMillis()
                val phase = intent?.getStringExtra(EXTRA_PHASE).orEmpty().ifBlank { "Entrenando" }
                val remaining = intent?.getIntExtra(EXTRA_REMAINING, 0) ?: 0
                val routineId = intent?.getStringExtra(EXTRA_SESSION_ROUTINE_ID).orEmpty()
                val explicitTarget = intent?.targetSetOrNull()
                val persisted = (application as LiftApplication).container.activeSessions.current().snapshot
                if (persisted == null || persisted.startedAtMillis != startedAt ||
                    (routineId.isNotBlank() && persisted.routineId != routineId)) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    NotificationManagerCompat.from(this).cancel(NOTIFICATION_ID)
                    stopSelf()
                    return START_NOT_STICKY
                }
                val targetKey = explicitTarget ?: persisted
                    ?.takeIf {
                        it.startedAtMillis == startedAt &&
                            (routineId.isBlank() || it.routineId == routineId)
                    }
                    ?.let { snapshot -> snapshot.activeTimedSetId ?: snapshot.expandedSet }
                val backgroundCountdown = intent?.getBooleanExtra(EXTRA_BACKGROUND_COUNTDOWN, false) == true
                countdownRoutineName = routineName
                countdownRoutineId = routineId
                countdownTargetKey = targetKey
                countdownStartedAt = startedAt
                countdownPhase = phase
                countdownRemaining = remaining.coerceAtLeast(0)
                countdownCountUp = intent?.getBooleanExtra(EXTRA_COUNT_UP, false) == true &&
                    !(persisted.restWasRunning && persisted.restRemaining > 0)
                countdownBackground = backgroundCountdown && (countdownRemaining > 0 || countdownCountUp)
                startForeground(
                    NOTIFICATION_ID,
                    buildOngoingNotification(
                        routineName = routineName,
                        startedAt = startedAt,
                        phase = phase,
                        remaining = remaining,
                        routineId = routineId,
                        targetKey = targetKey,
                    ),
                )
                if (countdownBackground) startBackgroundCountdown() else stopBackgroundCountdown()
            }
        }
        // Session state lives in the shared repository. Never resurrect a timer without recoverable state.
        return START_NOT_STICKY
    }

    private fun handleNotificationAction(intent: Intent) {
        val sessions = (application as LiftApplication).container.activeSessions
        val snapshot = sessions.current().snapshot ?: run {
            stopForeground(STOP_FOREGROUND_REMOVE)
            NotificationManagerCompat.from(this).cancel(NOTIFICATION_ID)
            stopSelf()
            return
        }
        val expectedRoutineId = intent.getStringExtra(EXTRA_SESSION_ROUTINE_ID).orEmpty()
        val expectedStartedAt = intent.getLongExtra(EXTRA_SESSION_STARTED_AT, 0L)
        val expectedExerciseIndex = intent.getIntExtra(EXTRA_TARGET_EXERCISE_INDEX, -1)
        val expectedSetIndex = intent.getIntExtra(EXTRA_TARGET_SET_INDEX, -1)
        val expectedTarget = if (expectedExerciseIndex >= 0 && expectedSetIndex >= 0) {
            WorkoutSetKey(expectedExerciseIndex, expectedSetIndex)
        } else {
            null
        }
        if (
            (expectedRoutineId.isNotBlank() && expectedRoutineId != snapshot.routineId) ||
            (expectedStartedAt > 0L && expectedStartedAt != snapshot.startedAtMillis) ||
            (expectedTarget != null && expectedTarget != (snapshot.activeTimedSetId ?: snapshot.expandedSet))
        ) {
            // A stale notification must never mutate a newer workout.
            refreshOngoingNotification(snapshot)
            return
        }

        val routine = loadRoutine(snapshot.routineId)
        val action = when (intent.action) {
            ACTION_COMPLETE_SET -> TrainingNotificationAction.COMPLETE_CURRENT_SET
            ACTION_TOGGLE_TIMER -> TrainingNotificationAction.TOGGLE_TIMER
            ACTION_TOGGLE_SESSION_PAUSE -> TrainingNotificationAction.TOGGLE_SESSION_PAUSE
            ACTION_SUBTRACT_REST_15 -> TrainingNotificationAction.SUBTRACT_REST_15
            ACTION_ADD_REST_15 -> TrainingNotificationAction.ADD_REST_15
            ACTION_SKIP_REST -> TrainingNotificationAction.SKIP_REST
            ACTION_NEXT_EXERCISE -> TrainingNotificationAction.NEXT_EXERCISE
            ACTION_NEXT_STAGE -> TrainingNotificationAction.NEXT_STAGE
            else -> return
        }
        var mutation: TrainingNotificationMutation? = null
        val result = sessions.mutate(snapshot) { latest ->
            if (expectedTarget != null && expectedTarget != (latest.activeTimedSetId ?: latest.expandedSet)) return@mutate latest
            TrainingNotificationActions.apply(
                action = action, snapshot = latest, routine = routine,
                restSource = restSource(latest, routine),
            ).also { mutation = it }.snapshot
        }
        val current = result.snapshot ?: return
        if (mutation?.changed == true) broadcastSessionChanged(current)
        refreshOngoingNotification(current, routine)
    }

    private fun broadcastSessionChanged(snapshot: ActiveWorkoutSessionSnapshot) {
        sendBroadcast(
            Intent(ACTION_SESSION_CHANGED)
                .setPackage(packageName)
                .putExtra(EXTRA_SESSION_ROUTINE_ID, snapshot.routineId)
                .putExtra(EXTRA_SESSION_STARTED_AT, snapshot.startedAtMillis),
        )
    }

    private fun loadRoutine(routineId: String): SavedRoutine? =
        (application as LiftApplication).container.repository.state.value.routines
            .firstOrNull { it.id == routineId }

    private fun restSource(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
    ): String {
        if (snapshot.restSource.isNotBlank()) return snapshot.restSource
        val exerciseIndex = snapshot.expandedSet?.exerciseIndex ?: return ""
        val exerciseId = snapshot
            .exercisesOr(routine?.exercises.orEmpty())
            .getOrNull(exerciseIndex)
            ?.exerciseId
            ?: return ""
        val appState = (application as LiftApplication).container.repository.state.value
        return exerciseCatalogSnapshot(appState.customExercises)
            .find(exerciseId)
            ?.name
            .orEmpty()
    }

    private fun refreshOngoingNotification(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine? = loadRoutine(snapshot.routineId),
    ) {
        val routineName = routine?.name ?: countdownRoutineName.ifBlank { "Sesión activa" }
        countdownRoutineName = routineName
        countdownRoutineId = snapshot.routineId
        countdownTargetKey = snapshot.activeTimedSetId ?: snapshot.expandedSet
        countdownStartedAt = snapshot.startedAtMillis
        countdownPhase = notificationPhase(snapshot, routine)
        countdownRemaining = notificationRemaining(snapshot)
        countdownCountUp = snapshot.timerCountUp && !(snapshot.restWasRunning && snapshot.restRemaining > 0)
        val countdownActive = notificationCountdownActive(snapshot)
        startForeground(
            NOTIFICATION_ID,
            buildOngoingNotification(
                routineName = routineName,
                startedAt = snapshot.startedAtMillis,
                phase = countdownPhase,
                remaining = countdownRemaining,
                routineId = snapshot.routineId,
                targetKey = countdownTargetKey,
            ),
        )
        if (countdownActive) startBackgroundCountdown() else stopBackgroundCountdown()
    }

    private fun notificationPhase(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
    ): String = when {
        snapshot.restRemaining > 0 && snapshot.restWasRunning -> {
            if (snapshot.sessionPaused || snapshot.restPaused) "Descanso en pausa" else "Descanso"
        }
        snapshot.sessionPaused -> "Rutina en pausa"
        snapshot.timerStarted && snapshot.timerSeconds > 0 -> {
            if (snapshot.timerRunning) "Temporizador" else "Temporizador en pausa"
        }
        else -> currentExerciseName(snapshot, routine)?.let { "Serie · $it" } ?: "Entrenando"
    }

    private fun currentExerciseName(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
    ): String? {
        val items = snapshot.exercisesOr(routine?.exercises.orEmpty())
        val currentKey = snapshot.activeTimedSetId ?: snapshot.expandedSet
            ?: snapshot.drafts.entries
                .asSequence()
                .filterNot { it.value.completed }
                .minWithOrNull(
                    compareBy<Map.Entry<WorkoutSetKey, WorkoutSetDraft>> { it.key.exerciseIndex }
                        .thenBy { it.key.setIndex },
                )
                ?.key
        val exerciseId = currentKey?.let { items.getOrNull(it.exerciseIndex)?.exerciseId } ?: return null
        val appState = (application as LiftApplication).container.repository.state.value
        return exerciseCatalogSnapshot(appState.customExercises).find(exerciseId)?.name
    }

    private fun notificationRemaining(
        snapshot: ActiveWorkoutSessionSnapshot,
    ): Int = when {
        snapshot.restRemaining > 0 && snapshot.restWasRunning -> snapshot.restRemaining
        snapshot.timerStarted && snapshot.timerSeconds > 0 -> snapshot.timerSeconds
        else -> 0
    }

    private fun notificationCountdownActive(
        snapshot: com.juan.lift.data.ActiveWorkoutSessionSnapshot,
    ): Boolean =
        !snapshot.sessionPaused && (
            (snapshot.restRemaining > 0 && snapshot.restWasRunning && !snapshot.restPaused) ||
                (snapshot.timerRunning && (snapshot.timerCountUp || snapshot.timerSeconds > 0))
            )

    override fun onDestroy() {
        stopBackgroundCountdown()
        super.onDestroy()
    }

    private fun startBackgroundCountdown() {
        stopBackgroundCountdown()
        // stopBackgroundCountdown clears the flag as part of cleanup. Restore
        // it before posting the runnable; otherwise the first callback exits
        // immediately and the notification remains frozen at its initial value.
        countdownBackground = true
        val initialRemaining = countdownRemaining
        val countdownStartedElapsed = SystemClock.elapsedRealtime()
        val runnable = object : Runnable {
            override fun run() {
                if (!countdownBackground) return
                val elapsedSeconds = ((SystemClock.elapsedRealtime() - countdownStartedElapsed) / 1_000L).toInt()
                // El conteo ascendente (series manuales) crece desde el valor
                // inicial; la cuenta regresiva (descansos, Enfoque) baja a cero.
                // El ascendente nunca "termina" solo: se detiene al pausar.
                val remaining = if (countdownCountUp) {
                    initialRemaining + elapsedSeconds
                } else {
                    (initialRemaining - elapsedSeconds).coerceAtLeast(0)
                }
                if (remaining != countdownRemaining) {
                    countdownRemaining = remaining
                    // Solo pixeles: el estado del temporizador lo escribe la UI.
                    // Persistir aqui compite con ella (doble conteo, ecos viejos
                    // que resucitan pausas o mueven el objetivo en Xiaomi).
                    try {
                        NotificationManagerCompat.from(this@TrainingSessionNotificationService).notify(
                            NOTIFICATION_ID,
                            buildOngoingNotification(
                                routineName = countdownRoutineName,
                                startedAt = countdownStartedAt,
                                phase = countdownPhase,
                                remaining = remaining,
                                routineId = countdownRoutineId,
                                targetKey = countdownTargetKey,
                            ),
                        )
                    } catch (_: SecurityException) {
                        // Notification permission may be revoked while a countdown is running.
                    }
                }
                if (!countdownCountUp && remaining == 0) {
                    countdownBackground = false
                    val completedMessage = completionMessage(countdownPhase)
                    countdownPhase = if (countdownPhase.startsWith("Descanso")) {
                        "Listo para la siguiente serie"
                    } else {
                        "Temporizador terminado"
                    }
                    try {
                        NotificationManagerCompat.from(this@TrainingSessionNotificationService).notify(
                            NOTIFICATION_ID,
                            buildOngoingNotification(
                                routineName = countdownRoutineName,
                                startedAt = countdownStartedAt,
                                phase = countdownPhase,
                                remaining = 0,
                                routineId = countdownRoutineId,
                                targetKey = countdownTargetKey,
                            ),
                        )
                    } catch (_: SecurityException) {
                        // Notification permission may be revoked while a countdown is running.
                    }
                    notifyAlert(completedMessage, audible = true)
                    return
                }
                val elapsedMillis = SystemClock.elapsedRealtime() - countdownStartedElapsed
                handler.postDelayed(this, (1_000L - (elapsedMillis % 1_000L)).coerceAtLeast(250L))
            }
        }
        countdownRunnable = runnable
        handler.post(runnable)
    }

    private fun stopBackgroundCountdown() {
        countdownRunnable?.let(handler::removeCallbacks)
        countdownRunnable = null
        countdownBackground = false
    }

    private fun completionMessage(phase: String): String = when {
        phase.startsWith("Descanso") -> "Descanso terminado. La siguiente serie está lista."
        phase.startsWith("Temporizador") -> "Tiempo terminado. Registra la serie para continuar."
        else -> "Temporizador terminado."
    }

    private fun buildOngoingNotification(
        routineName: String,
        startedAt: Long,
        phase: String,
        remaining: Int,
        routineId: String = "",
        targetKey: WorkoutSetKey? = null,
    ) = NotificationCompat.Builder(this, ONGOING_CHANNEL_ID)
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
        .also { builder ->
            addContextualActions(
                builder = builder,
                phase = phase,
                remaining = remaining,
                routineId = routineId,
                startedAt = startedAt,
                targetKey = targetKey,
            )
        }
        .build()

    /**
     * This is a regular ongoing notification with explicit service actions.
     * It deliberately does not use MediaStyle/MediaSession, so an existing
     * music player keeps ownership of playback and audio focus.
     */
    private fun addContextualActions(
        builder: NotificationCompat.Builder,
        phase: String,
        remaining: Int,
        routineId: String,
        startedAt: Long,
        targetKey: WorkoutSetKey?,
    ) {
        when {
            phase.startsWith("Descanso") && remaining > 0 -> {
                builder.addAction(
                    NotificationCompat.Action.Builder(
                        if (phase == "Descanso en pausa") android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause,
                        if (phase == "Descanso en pausa") "Reanudar descanso" else "Pausar descanso",
                        actionPendingIntent(ACTION_TOGGLE_SESSION_PAUSE, routineId, startedAt, targetKey, TOGGLE_SESSION_PAUSE_REQUEST_CODE),
                    ).build(),
                )
                builder.addAction(
                    NotificationCompat.Action.Builder(
                        android.R.drawable.ic_menu_close_clear_cancel,
                        "Saltar descanso",
                        actionPendingIntent(ACTION_SKIP_REST, routineId, startedAt, targetKey, SKIP_REST_REQUEST_CODE),
                    ).build(),
                )
            }
            phase.startsWith("Temporizador") && remaining > 0 -> {
                val paused = phase.contains("pausa", ignoreCase = true)
                builder.addAction(
                    NotificationCompat.Action.Builder(
                        if (paused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause,
                        if (paused) "Reanudar temporizador" else "Pausar temporizador",
                        actionPendingIntent(ACTION_TOGGLE_TIMER, routineId, startedAt, targetKey, TOGGLE_TIMER_REQUEST_CODE),
                    ).build(),
                )
            }
            else -> {
                builder.addAction(
                    NotificationCompat.Action.Builder(
                        android.R.drawable.ic_menu_add,
                        "Completar serie",
                        actionPendingIntent(ACTION_COMPLETE_SET, routineId, startedAt, targetKey, COMPLETE_SET_REQUEST_CODE),
                    ).build(),
                )
            }
        }
        builder.addAction(
            NotificationCompat.Action.Builder(
                android.R.drawable.ic_menu_view,
                "Abrir sesión",
                mainPendingIntent(),
            ).build(),
        )
    }

    private fun actionPendingIntent(
        action: String,
        routineId: String,
        startedAt: Long,
        targetKey: WorkoutSetKey?,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(this, TrainingSessionNotificationService::class.java).apply {
            this.action = action
            putExtra(EXTRA_SESSION_ROUTINE_ID, routineId)
            putExtra(EXTRA_SESSION_STARTED_AT, startedAt)
            targetKey?.let { key ->
                putExtra(EXTRA_TARGET_EXERCISE_INDEX, key.exerciseIndex)
                putExtra(EXTRA_TARGET_SET_INDEX, key.setIndex)
            }
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun notifyAlert(message: String, audible: Boolean) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val notification = NotificationCompat.Builder(
            this,
            if (audible) ALERT_CHANNEL_ID else ONGOING_CHANNEL_ID,
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Entrenamiento")
            .setContentText(message)
            .setContentIntent(mainPendingIntent())
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setSilent(!audible)
            .build()
        try {
            NotificationManagerCompat.from(this).notify(ALERT_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // The permission can be revoked between the check and the notification call.
        }
    }

    private fun mainPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java)
            .setAction(ACTION_OPEN_ACTIVE_SESSION)
            .putExtra(MainActivity.EXTRA_OPEN_ACTIVE_SESSION, true)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(
            this,
            OPEN_ACTIVE_SESSION_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val ongoingChannel = NotificationChannel(
            ONGOING_CHANNEL_ID,
            "Sesión en curso",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Cronómetro y estado de la sesión activa."
            setSound(null, null)
            enableVibration(false)
        }
        val alertChannel = NotificationChannel(
            ALERT_CHANNEL_ID,
            "Cambios del entrenamiento",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Avisos de temporizador, descanso y finalización."
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 80, 90, 80)
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
        }
        getSystemService(NotificationManager::class.java).createNotificationChannels(
            listOf(ongoingChannel, alertChannel),
        )
    }

    companion object {
        private const val ONGOING_CHANNEL_ID = "lift_training_session_v2"
        private const val ALERT_CHANNEL_ID = "lift_training_alerts_v2"
        private const val NOTIFICATION_ID = 4101
        private const val ALERT_NOTIFICATION_ID = 4102
        private const val ACTION_START_OR_UPDATE = "com.juan.lift.training.START_OR_UPDATE"
        private const val ACTION_STOP = "com.juan.lift.training.STOP"
        private const val ACTION_ALERT = "com.juan.lift.training.ALERT"
        private const val ACTION_COMPLETE_SET = "com.juan.lift.training.COMPLETE_SET"
        private const val ACTION_TOGGLE_TIMER = "com.juan.lift.training.TOGGLE_TIMER"
        private const val ACTION_TOGGLE_SESSION_PAUSE = "com.juan.lift.training.TOGGLE_SESSION_PAUSE"
        private const val ACTION_SUBTRACT_REST_15 = "com.juan.lift.training.SUBTRACT_REST_15"
        private const val ACTION_ADD_REST_15 = "com.juan.lift.training.ADD_REST_15"
        private const val ACTION_SKIP_REST = "com.juan.lift.training.SKIP_REST"
        private const val ACTION_NEXT_EXERCISE = "com.juan.lift.training.NEXT_EXERCISE"
        private const val ACTION_NEXT_STAGE = "com.juan.lift.training.NEXT_STAGE"
        const val ACTION_SESSION_CHANGED = "com.juan.lift.training.SESSION_CHANGED"
        private const val ACTION_OPEN_ACTIVE_SESSION = "com.juan.lift.action.OPEN_ACTIVE_SESSION"
        private const val OPEN_ACTIVE_SESSION_REQUEST_CODE = 4101
        private const val COMPLETE_SET_REQUEST_CODE = 4102
        private const val TOGGLE_TIMER_REQUEST_CODE = 4103
        private const val SKIP_REST_REQUEST_CODE = 4104
        private const val TOGGLE_SESSION_PAUSE_REQUEST_CODE = 4105
        private const val SUBTRACT_REST_REQUEST_CODE = 4106
        private const val ADD_REST_REQUEST_CODE = 4107
        private const val EXTRA_ROUTINE = "routine"
        private const val EXTRA_STARTED_AT = "started_at"
        private const val EXTRA_PHASE = "phase"
        private const val EXTRA_REMAINING = "remaining"
        private const val EXTRA_BACKGROUND_COUNTDOWN = "background_countdown"
        private const val EXTRA_COUNT_UP = "count_up"
        private const val EXTRA_SESSION_ROUTINE_ID = "session_routine_id"
        private const val EXTRA_SESSION_STARTED_AT = "session_started_at"
        private const val EXTRA_MESSAGE = "message"
        private const val EXTRA_AUDIBLE = "audible"

        fun startOrUpdate(
            context: Context,
            routineName: String,
            startedAt: Long,
            phase: String,
            remaining: Int = 0,
            backgroundCountdown: Boolean = false,
            routineId: String = "",
            targetKey: WorkoutSetKey? = null,
            countUp: Boolean = false,
        ) {
            val intent = Intent(context, TrainingSessionNotificationService::class.java).apply {
                action = ACTION_START_OR_UPDATE
                putExtra(EXTRA_ROUTINE, routineName)
                putExtra(EXTRA_STARTED_AT, startedAt)
                putExtra(EXTRA_PHASE, phase)
                putExtra(EXTRA_REMAINING, remaining)
                putExtra(EXTRA_BACKGROUND_COUNTDOWN, backgroundCountdown)
                putExtra(EXTRA_COUNT_UP, countUp)
                putExtra(EXTRA_SESSION_ROUTINE_ID, routineId)
                putExtra(EXTRA_SESSION_STARTED_AT, startedAt)
                targetKey?.let { key ->
                    putExtra(EXTRA_TARGET_EXERCISE_INDEX, key.exerciseIndex)
                    putExtra(EXTRA_TARGET_SET_INDEX, key.setIndex)
                }
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun alert(context: Context, message: String, audible: Boolean = true) {
            val intent = Intent(context, TrainingSessionNotificationService::class.java).apply {
                action = ACTION_ALERT
                putExtra(EXTRA_MESSAGE, message)
                putExtra(EXTRA_AUDIBLE, audible)
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, TrainingSessionNotificationService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }

        /**
         * Sends the same command used by notification action buttons. The
         * snapshot identity is copied into the intent so a delayed dock tap
         * cannot mutate a different session or series.
         */
        fun performAction(
            context: Context,
            action: TrainingNotificationAction,
            snapshot: ActiveWorkoutSessionSnapshot,
        ) {
            val serviceAction = when (action) {
                TrainingNotificationAction.COMPLETE_CURRENT_SET -> ACTION_COMPLETE_SET
                TrainingNotificationAction.TOGGLE_TIMER -> ACTION_TOGGLE_TIMER
                TrainingNotificationAction.TOGGLE_SESSION_PAUSE -> ACTION_TOGGLE_SESSION_PAUSE
                TrainingNotificationAction.SUBTRACT_REST_15 -> ACTION_SUBTRACT_REST_15
                TrainingNotificationAction.ADD_REST_15 -> ACTION_ADD_REST_15
                TrainingNotificationAction.SKIP_REST -> ACTION_SKIP_REST
                TrainingNotificationAction.NEXT_EXERCISE -> ACTION_NEXT_EXERCISE
                TrainingNotificationAction.NEXT_STAGE -> ACTION_NEXT_STAGE
            }
            val intent = Intent(context, TrainingSessionNotificationService::class.java).apply {
                this.action = serviceAction
                putExtra(EXTRA_SESSION_ROUTINE_ID, snapshot.routineId)
                putExtra(EXTRA_SESSION_STARTED_AT, snapshot.startedAtMillis)
                notificationActionTarget(action, snapshot)?.let { key ->
                    putExtra(EXTRA_TARGET_EXERCISE_INDEX, key.exerciseIndex)
                    putExtra(EXTRA_TARGET_SET_INDEX, key.setIndex)
                }
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}

internal fun notificationActionTarget(
    action: TrainingNotificationAction,
    snapshot: ActiveWorkoutSessionSnapshot,
): WorkoutSetKey? = when (action) {
    TrainingNotificationAction.COMPLETE_CURRENT_SET,
    TrainingNotificationAction.TOGGLE_TIMER,
    -> snapshot.activeTimedSetId ?: snapshot.expandedSet
    TrainingNotificationAction.TOGGLE_SESSION_PAUSE,
    TrainingNotificationAction.SUBTRACT_REST_15,
    TrainingNotificationAction.ADD_REST_15,
    TrainingNotificationAction.SKIP_REST,
    TrainingNotificationAction.NEXT_EXERCISE,
    TrainingNotificationAction.NEXT_STAGE,
    -> null
}

private fun Intent.targetSetOrNull(): WorkoutSetKey? {
    val exerciseIndex = getIntExtra(EXTRA_TARGET_EXERCISE_INDEX, -1)
    val setIndex = getIntExtra(EXTRA_TARGET_SET_INDEX, -1)
    return if (exerciseIndex >= 0 && setIndex >= 0) {
        WorkoutSetKey(exerciseIndex, setIndex)
    } else {
        null
    }
}

private fun formatSeconds(total: Int): String {
    val minutes = total.coerceAtLeast(0) / 60
    val seconds = total.coerceAtLeast(0) % 60
    return "%02d:%02d".format(minutes, seconds)
}
