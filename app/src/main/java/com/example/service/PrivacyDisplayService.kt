package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.PrivacySettings
import com.example.data.PrivacySettingsRepository
import com.example.sensor.TiltMath
import com.example.sensor.TiltSensorMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PrivacyDisplayService : Service() {

    companion object {
        const val ACTION_START = "com.example.action.START_PRIVACY_DISPLAY"
        const val ACTION_STOP = "com.example.action.STOP_PRIVACY_DISPLAY"
        const val ACTION_TOGGLE_PAUSE = "com.example.action.TOGGLE_PAUSE_PRIVACY_DISPLAY"

        private const val CHANNEL_ID = "privacy_display_channel"
        private const val NOTIFICATION_ID = 2601

        fun start(context: Context) {
            val intent = Intent(context, PrivacyDisplayService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, PrivacyDisplayService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var repository: PrivacySettingsRepository
    private lateinit var sensorMonitor: TiltSensorMonitor
    private lateinit var windowManager: WindowManager

    private var overlayView: PrivacyOverlayView? = null
    private var isOverlayAttached = false
    private val isPausedFlow = MutableStateFlow(false)
    private var latestSettings = PrivacySettings()

    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    sensorMonitor.stop()
                    overlayView?.updateEffect(0f, 0f, latestSettings.filterMode, 0f)
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    if (!isPausedFlow.value) {
                        sensorMonitor.start()
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = PrivacySettingsRepository(applicationContext)
        sensorMonitor = TiltSensorMonitor(applicationContext)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        createNotificationChannel()
        registerScreenStateReceiver()

        PrivacyRuntimeState.updateServiceRunning(running = true, paused = false)
        startSensorPipeline()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_TOGGLE_PAUSE -> {
                val nextPaused = !isPausedFlow.value
                isPausedFlow.value = nextPaused
                PrivacyRuntimeState.updatePaused(nextPaused)
                if (nextPaused) {
                    sensorMonitor.stop()
                    overlayView?.updateEffect(0f, 0f, latestSettings.filterMode, 0f)
                } else {
                    sensorMonitor.start()
                }
                updateNotification()
            }
        }

        promoteToForeground()
        ensureOverlayAttached()
        if (!isPausedFlow.value) {
            sensorMonitor.start()
        }

        return START_STICKY
    }

    private fun promoteToForeground() {
        val notification = buildNotification(isPausedFlow.value, latestSettings)
        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
    }

    private fun startSensorPipeline() {
        serviceScope.launch {
            combine(
                sensorMonitor.rawAngles,
                repository.settingsFlow,
                isPausedFlow
            ) { raw, settings, paused ->
                Triple(raw, settings, paused)
            }.collect { (raw, settings, paused) ->
                val thresholdChanged = settings.tiltThresholdDegrees != latestSettings.tiltThresholdDegrees
                latestSettings = settings

                if (thresholdChanged) {
                    updateNotification()
                }

                ensureOverlayAttached()

                val effectiveTilt = TiltMath.computeEffectiveTilt(
                    pitchDegrees = raw.pitchDegrees,
                    rollDegrees = raw.rollDegrees,
                    settings = settings
                )
                val strength = if (paused || !settings.isProtectionEnabled) {
                    0f
                } else {
                    TiltMath.computePrivacyStrength(
                        effectiveTiltDegrees = effectiveTilt,
                        thresholdDegrees = settings.tiltThresholdDegrees
                    )
                }

                PrivacyRuntimeState.updateTelemetry(
                    pitchDegrees = raw.pitchDegrees,
                    rollDegrees = raw.rollDegrees,
                    effectiveTiltDegrees = effectiveTilt,
                    privacyStrength = strength,
                    hasHardwareSensor = raw.hasSensor
                )

                val rollDelta = TiltMath.angularDeltaDegrees(
                    raw.rollDegrees,
                    settings.neutralRollDegrees
                )
                overlayView?.updateEffect(
                    privacyStrength = strength,
                    maxIntensity = settings.maxDimIntensity,
                    mode = settings.filterMode,
                    rollDeltaDegrees = rollDelta
                )
            }
        }
    }

    private fun ensureOverlayAttached() {
        if (isOverlayAttached) return
        if (!Settings.canDrawOverlays(this)) return

        val view = PrivacyOverlayView(this)
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        try {
            windowManager.addView(view, params)
            overlayView = view
            isOverlayAttached = true
        } catch (_: Exception) {
            overlayView = null
            isOverlayAttached = false
        }
    }

    private fun detachOverlay() {
        if (!isOverlayAttached) return
        try {
            overlayView?.let { windowManager.removeViewImmediate(it) }
        } catch (_: Exception) {
        } finally {
            overlayView = null
            isOverlayAttached = false
        }
    }

    private fun registerScreenStateReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this,
            screenStateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun updateNotification() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, buildNotification(isPausedFlow.value, latestSettings))
    }

    private fun buildNotification(paused: Boolean, settings: PrivacySettings): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val togglePauseIntent = PendingIntent.getService(
            this,
            11,
            Intent(this, PrivacyDisplayService::class.java).apply {
                action = ACTION_TOGGLE_PAUSE
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            12,
            Intent(this, PrivacyDisplayService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val statusTitle = if (paused) {
            "Privacy Display Paused"
        } else {
            "Privacy Display Active"
        }
        val statusText = if (paused) {
            "Tilt sensing paused · Tap Resume to re-arm"
        } else {
            "${settings.filterMode.title} · Triggers above ${settings.tiltThresholdDegrees.toInt()}° tilt"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_privacy_tile)
            .setContentTitle(statusTitle)
            .setContentText(statusText)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppIntent)
            .addAction(
                0,
                if (paused) "Resume" else "Pause",
                togglePauseIntent
            )
            .addAction(0, "Stop", stopIntent)
            .build()
    }

    override fun onDestroy() {
        PrivacyRuntimeState.updateServiceRunning(running = false, paused = false)
        try {
            unregisterReceiver(screenStateReceiver)
        } catch (_: Exception) {
        }
        sensorMonitor.stop()
        detachOverlay()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
