package app.daypact

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator

/**
 * Plays the alarm ringtone and shows the big card (also over the lock screen).
 * Rings for up to 2 minutes per try. Alarms.kt rings it again if not tapped.
 */
class RingService : Service() {

    private var player: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val stopSound = Runnable { silence() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val id = intent?.getIntExtra(Alarms.EXTRA_ID, -1) ?: -1
        val day = intent?.getStringExtra(Alarms.EXTRA_DAY) ?: Store.today()
        val mode = intent?.getStringExtra(Alarms.EXTRA_MODE) ?: Alarms.MODE_TASK
        val spec = RingSpecs.of(this, id, mode)
        if (spec == null) { if (active(this).isEmpty()) stopSelf(); return START_NOT_STICKY }
        addActive(this, id, day, mode)
        showFor(id, day, mode)
        ring(spec.ringSeconds)
        return START_NOT_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    /** Done tapped for one routine. Keep ringing only if another one is waiting. */
    fun finishOne(id: Int) {
        removeActive(this, id)
        nm().cancel(NOTIF_BASE + id)
        val next = active(this).firstOrNull()
        if (next == null) {
            silence(); stopForegroundCompat(); stopSelf()
        } else {
            showFor(next.id, next.day, next.mode)
        }
    }

    private fun showFor(id: Int, day: String, mode: String) {
        val r = RingSpecs.of(this, id, mode) ?: return
        ensureChannel(this)
        val card = Intent(this, RingActivity::class.java).apply {
            putExtra(Alarms.EXTRA_ID, id); putExtra(Alarms.EXTRA_DAY, day); putExtra(Alarms.EXTRA_MODE, mode)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
        }
        val cardPi = PendingIntent.getActivity(this, id, card,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val doneI = Intent(this, AlarmReceiver::class.java).apply {
            action = Alarms.ACTION_DONE
            putExtra(Alarms.EXTRA_ID, id); putExtra(Alarms.EXTRA_DAY, day); putExtra(Alarms.EXTRA_MODE, mode)
        }
        val donePi = PendingIntent.getBroadcast(this, 50_000 + id, doneI,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val n = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(r.title)
            .setContentText("${r.timeText}  Tap to open")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(cardPi)
            .setFullScreenIntent(cardPi, true)
            .addAction(Notification.Action.Builder(null, r.primary, donePi).build())
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_BASE + id, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIF_BASE + id, n)
        }
        // If the app is open on screen, show the card straight away.
        if (MainActivity.visible) startActivity(card)
    }

    private fun ring(seconds: Int) {
        silence()
        try {
            val uri = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            player = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                setDataSource(this@RingService, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) { /* vibration still works */ }
        vibrator()?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 800, 600), 0))
        handler.removeCallbacks(stopSound)
        handler.postDelayed(stopSound, seconds * 1000L)
    }

    private fun silence() {
        handler.removeCallbacks(stopSound)
        player?.run { try { stop() } catch (_: Exception) {}; release() }
        player = null
        vibrator()?.cancel()
    }

    @Suppress("DEPRECATION")
    private fun vibrator(): Vibrator? = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    private fun nm() = getSystemService(NotificationManager::class.java)

    private fun stopForegroundCompat() {
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        silence()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL = "ring"
        const val NOTIF_BASE = 1000
        private var instance: RingService? = null

        fun start(ctx: Context, id: Int, day: String, mode: String = Alarms.MODE_TASK) {
            val i = Intent(ctx, RingService::class.java).apply {
                putExtra(Alarms.EXTRA_ID, id); putExtra(Alarms.EXTRA_DAY, day); putExtra(Alarms.EXTRA_MODE, mode)
            }
            try {
                ctx.startForegroundService(i)
            } catch (e: Exception) {
                // Phone refused to start the ringer: post a loud notice instead.
                fallbackNotice(ctx, id, day, mode)
            }
        }

        private fun fallbackNotice(ctx: Context, id: Int, day: String, mode: String) {
            val r = RingSpecs.of(ctx, id, mode) ?: return
            val nm = ctx.getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel("ring_fallback") == null) {
                nm.createNotificationChannel(NotificationChannel("ring_fallback", "Routine alarms (backup)", NotificationManager.IMPORTANCE_HIGH).apply {
                    setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                })
            }
            val card = Intent(ctx, RingActivity::class.java).apply {
                putExtra(Alarms.EXTRA_ID, id); putExtra(Alarms.EXTRA_DAY, day); putExtra(Alarms.EXTRA_MODE, mode)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val pi = PendingIntent.getActivity(ctx, id, card, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            nm.notify(NOTIF_BASE + id, Notification.Builder(ctx, "ring_fallback")
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(r.title).setContentText(r.timeText)
                .setCategory(Notification.CATEGORY_ALARM)
                .setContentIntent(pi).setFullScreenIntent(pi, true)
                .setAutoCancel(true).build())
        }

        /** Stop ringing for this routine (Done tapped). */
        fun finish(ctx: Context, id: Int) {
            val svc = instance
            if (svc != null) svc.finishOne(id) else {
                removeActive(ctx, id)
                ctx.getSystemService(NotificationManager::class.java).cancel(NOTIF_BASE + id)
            }
        }

        fun ensureChannel(ctx: Context) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CHANNEL) != null) return
            nm.createNotificationChannel(NotificationChannel(CHANNEL, "Routine alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Rings and shows the big card when it is time"
                setSound(null, null)   // the service plays the sound itself
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            })
        }

        // Routines ringing right now, saved so the card can find them.
        private fun prefs(ctx: Context) = ctx.getSharedPreferences("ringing", Context.MODE_PRIVATE)

        data class Active(val id: Int, val day: String, val mode: String)

        fun active(ctx: Context): List<Active> =
            (prefs(ctx).getStringSet("a", emptySet()) ?: emptySet()).mapNotNull {
                val p = it.split("|")
                p.getOrNull(0)?.toIntOrNull()?.let { id -> Active(id, p.getOrNull(1) ?: "", p.getOrNull(2) ?: Alarms.MODE_TASK) }
            }

        private fun addActive(ctx: Context, id: Int, day: String, mode: String) {
            val set = (prefs(ctx).getStringSet("a", emptySet()) ?: emptySet()).filterNot { it.startsWith("$id|") }.toMutableSet()
            set.add("$id|$day|$mode")
            prefs(ctx).edit().putStringSet("a", set).apply()
        }

        private fun removeActive(ctx: Context, id: Int) {
            val set = (prefs(ctx).getStringSet("a", emptySet()) ?: emptySet()).filterNot { it.startsWith("$id|") }.toSet()
            prefs(ctx).edit().putStringSet("a", set).apply()
        }
    }
}
