package com.example.syncspace.audio

import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File

/** Pemutar voice note. Satu instance untuk seluruh layar chat. */
class VoicePlayer {
    private var player: MediaPlayer? = null

    var playingId by mutableStateOf<Long?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var positionMs by mutableIntStateOf(0)
        private set

    /** Putar / jeda voice note dengan id tertentu. Memutar yang lain menghentikan yang sedang jalan. */
    fun toggle(id: Long, file: File) {
        if (playingId == id) {
            val p = player ?: return
            if (p.isPlaying) {
                p.pause()
                isPlaying = false
            } else {
                p.start()
                isPlaying = true
            }
            return
        }
        stop()
        val p = MediaPlayer()
        try {
            p.setDataSource(file.absolutePath)
            p.prepare()
            p.setOnCompletionListener { stop() }
            p.start()
            player = p
            playingId = id
            isPlaying = true
            positionMs = 0
        } catch (e: Exception) {
            p.release()
            stop()
        }
    }

    /** Dipanggil berkala oleh UI saat memutar, untuk memperbarui progres. */
    fun refreshPosition() {
        val p = player ?: return
        if (isPlaying) positionMs = p.currentPosition
    }

    /** Lompat ke posisi (0..1) pada voice note yang sedang aktif. */
    fun seekTo(fraction: Float) {
        val p = player ?: return
        val target = (fraction.coerceIn(0f, 1f) * p.duration).toInt()
        p.seekTo(target)
        positionMs = target
    }

    fun stop() {
        player?.release()
        player = null
        playingId = null
        isPlaying = false
        positionMs = 0
    }
}