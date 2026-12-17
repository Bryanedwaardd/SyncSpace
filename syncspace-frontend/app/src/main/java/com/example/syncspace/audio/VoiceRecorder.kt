package com.example.syncspace.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import java.io.File
import kotlin.math.sqrt

data class RecordedAudio(
    val file: File,
    val durationMs: Long,
    val waveform: List<Float> = emptyList()
)

/** Merekam suara ke file .m4a (AAC), format yang diterima ML service. */
class VoiceRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var file: File? = null
    private var startedAt = 0L

    @Suppress("DEPRECATION")
    private fun newRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()

    /** Mengembalikan true kalau rekaman berhasil dimulai. */
    fun start(): Boolean {
        cancel()
        val out = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
        val r = newRecorder()
        return try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioChannels(1)
            r.setAudioSamplingRate(16_000)
            r.setAudioEncodingBitRate(64_000)
            r.setOutputFile(out.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            file = out
            startedAt = SystemClock.elapsedRealtime()
            true
        } catch (e: Exception) {
            r.release()
            out.delete()
            false
        }
    }

    /** Menghentikan rekaman. Null kalau gagal atau terlalu pendek (< 0,8 detik). */
    fun stop(): RecordedAudio? {
        val r = recorder ?: return null
        val out = file
        val duration = SystemClock.elapsedRealtime() - startedAt
        recorder = null
        file = null
        return try {
            r.stop()
            r.release()
            if (out != null && duration >= 800) {
                RecordedAudio(out, duration)
            } else {
                out?.delete()
                null
            }
        } catch (e: RuntimeException) {
            r.release()
            out?.delete()
            null
        }
    }

    /** Membatalkan rekaman dan menghapus file-nya. */
    fun cancel() {
        val r = recorder
        val out = file
        recorder = null
        file = null
        if (r != null) {
            try {
                r.stop()
            } catch (e: RuntimeException) {
                // diabaikan: rekaman terlalu pendek untuk dihentikan
            }
            r.release()
        }
        out?.delete()
    }

    /** Level suara 0..1 untuk indikator gelombang. */
    fun amplitude(): Float {
        val raw = try {
            recorder?.maxAmplitude ?: 0
        } catch (e: Exception) {
            0
        }
        return sqrt(raw / 32767f).coerceIn(0f, 1f)
    }
}