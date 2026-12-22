package com.wanderwildwood.tsuyaku

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Keeps a language download going after Translate is left.
 * The work is not done here: this only stands, with a quiet notification, while there is some. An app
 * that has been left is paused within seconds otherwise (KompaktOS freezes it, DuraSpeed on MuditaOS
 * stops it).
 */
class KeepRunning : Service() {
    private var wake: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.keep_channel), NotificationManager.IMPORTANCE_LOW).apply { setShowBadge(false) },
        )
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        startForeground(
            NOTIFICATION,
            Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.keep_text))
                .setContentIntent(open)
                .setOngoing(true)
                .build(),
        )
        wake = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tsuyaku:keep").apply { acquire(LONGEST_MS) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_NOT_STICKY

    override fun onDestroy() {
        wake?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "working"
        private const val NOTIFICATION = 71
        /** The processor is not kept awake longer than this, whatever becomes of the work. */
        private const val LONGEST_MS = 60 * 60_000L
        /** A service stopped before it has shown its notification takes the app down with it. */
        private const val SHORTEST_MS = 2_000L

        /** Stands while [busy] is true; call once, for the life of the app. */
        fun whileBusy(context: Context, scope: CoroutineScope, busy: Flow<Boolean>) {
            val app = context.applicationContext
            val intent = Intent(app, KeepRunning::class.java)
            scope.launch(Dispatchers.Main) {
                var up = false
                busy.distinctUntilChanged().collectLatest { now ->
                    if (now && !up) {
                        try {
                            app.startForegroundService(intent)
                            up = true
                        } catch (e: IllegalStateException) {
                            // Not allowed from where the app is now: the work goes on for as long as Android lets it.
                            Log.w("KeepRunning", "not started", e)
                        }
                    } else if (!now && up) {
                        // Work that starts again meanwhile keeps it up.
                        delay(SHORTEST_MS)
                        app.stopService(intent)
                        up = false
                    }
                }
            }
        }
    }
}
