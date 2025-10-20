package com.libro.app.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.libro.app.MainActivity
import com.libro.app.R

/**
 * Foreground audio playback service with a basic media-style notification.
 * Accepts actions PLAY, PAUSE, TOGGLE, STOP with an audio URL.
 */
class AudioService : Service() {
    companion object {
    const val ACTION_PLAY = "com.libro.app.audio.PLAY"
    const val ACTION_PAUSE = "com.libro.app.audio.PAUSE"
    const val ACTION_TOGGLE = "com.libro.app.audio.TOGGLE"
    const val ACTION_STOP = "com.libro.app.audio.STOP"
        const val EXTRA_URL = "url"

        private const val CHANNEL_ID = "audio_playback"
        private const val NOTIFICATION_ID = 1001
    }

    private var mediaPlayer: MediaPlayer? = null
    private var currentUrl: String? = null
    private var isPrepared: Boolean = false
    private var bufferedPercent: Int = 0

    inner class LocalBinder : Binder() {
        fun getService(): AudioService = this@AudioService
    }

    private val binder = LocalBinder()

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val url = intent?.getStringExtra(EXTRA_URL)
        when (action) {
            ACTION_PLAY -> if (url != null) play(url) else resume()
            ACTION_TOGGLE -> if (isPlaying()) pause() else if (url != null) play(url) else resume()
            ACTION_PAUSE -> pause()
            ACTION_STOP -> stopSelfSafely()
        }
        return START_STICKY
    }

    private fun ensurePlayer(url: String) {
        android.util.Log.d("AudioService", "ensurePlayer() called with URL: $url, currentUrl: $currentUrl")
        if (mediaPlayer != null && currentUrl == url) {
            android.util.Log.d("AudioService", "Player already exists for this URL, returning")
            return
        }
        android.util.Log.d("AudioService", "Creating new MediaPlayer")
        mediaPlayer?.reset()
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            isPrepared = false
            bufferedPercent = 0
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(url)
            setOnPreparedListener { mp ->
                android.util.Log.d("AudioService", "MediaPlayer prepared, starting playback immediately")
                isPrepared = true
                mp.start()
                updateNotification(true)
                android.util.Log.d("AudioService", "MediaPlayer started - isPlaying: ${mp.isPlaying}")
            }
            setOnCompletionListener {
                android.util.Log.d("AudioService", "MediaPlayer completed")
                updateNotification(false)
            }
            setOnErrorListener { _, what, extra ->
                android.util.Log.e("AudioService", "MediaPlayer error: what=$what, extra=$extra")
                updateNotification(false)
                true
            }
            setOnBufferingUpdateListener { _, percent ->
                bufferedPercent = percent.coerceIn(0, 100)
            }
            prepareAsync()
        }
        currentUrl = url
        android.util.Log.d("AudioService", "MediaPlayer created and prepareAsync() called")
    }

    fun play(url: String) {
        android.util.Log.d("AudioService", "play() called with URL: $url")
        createChannel()
        ensurePlayer(url)
        startForeground(NOTIFICATION_ID, buildNotification(isPlaying = false))
        
        // If player is already prepared but not playing, start it
        if (isPrepared && mediaPlayer?.isPlaying == false) {
            android.util.Log.d("AudioService", "Player is prepared but not playing, starting playback")
            mediaPlayer?.start()
            updateNotification(true)
        }
        
        android.util.Log.d("AudioService", "play() completed - isPrepared: $isPrepared, isPlaying: ${mediaPlayer?.isPlaying}")
    }

    fun resume() {
        android.util.Log.d("AudioService", "resume() called - isPrepared: $isPrepared, isPlaying: ${mediaPlayer?.isPlaying}")
        mediaPlayer?.let {
            if (!it.isPlaying) it.start()
        }
        updateNotification(true)
        android.util.Log.d("AudioService", "resume() completed - isPlaying: ${mediaPlayer?.isPlaying}")
    }

    fun pause() {
        android.util.Log.d("AudioService", "pause() called - isPlaying: ${mediaPlayer?.isPlaying}")
        mediaPlayer?.pause()
        updateNotification(false)
        android.util.Log.d("AudioService", "pause() completed - isPlaying: ${mediaPlayer?.isPlaying}")
    }

    private fun isPlaying(): Boolean = mediaPlayer?.isPlaying == true
    fun getIsPlaying(): Boolean = mediaPlayer?.isPlaying == true

    fun stopSelfSafely() {
        mediaPlayer?.stop()
        mediaPlayer?.reset()
        mediaPlayer?.release()
        mediaPlayer = null
        isPrepared = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.seekTo(positionMs)
    }

    fun getDuration(): Int = if (isPrepared) (mediaPlayer?.duration ?: 0) else 0
    fun getCurrentPosition(): Int = try { mediaPlayer?.currentPosition ?: 0 } catch (_: Exception) { 0 }
    fun getCurrentUrl(): String? = currentUrl
    fun getIsPrepared(): Boolean = isPrepared
    fun getBufferedPercent(): Int = bufferedPercent

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Audio playback",
                NotificationManager.IMPORTANCE_LOW
            )
            // Make the channel silent: no sound, no vibration, no lights
            channel.setSound(null, null)
            channel.enableVibration(false)
            channel.enableLights(false)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(isPlaying: Boolean) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(isPlaying))
    }

    private fun buildNotification(isPlaying: Boolean): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val toggleIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, AudioService::class.java).setAction(ACTION_TOGGLE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, AudioService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("Playing audio")
            .setContentText(currentUrl ?: "")
            .setContentIntent(openAppIntent)
            .setOngoing(isPlaying)
            // Ensure updates don't re-alert with sound
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                toggleIntent
            )
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopIntent)
            .build()
    }
}



