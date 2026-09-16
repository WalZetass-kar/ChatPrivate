package com.duochat.app.media

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

class VoiceRecorderHelper(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    var isRecording: Boolean = false
        private set

    fun startRecording(): Result<File> {
        return try {
            val audioDir = File(context.cacheDir, "audio_notes")
            if (!audioDir.exists()) audioDir.mkdirs()

            val file = File(audioDir, "voice_${System.currentTimeMillis()}.m4a")
            currentOutputFile = file

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(44100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }

            mediaRecorder = recorder
            isRecording = true
            Result.success(file)
        } catch (e: Exception) {
            Log.e("VoiceRecorder", "Start failed: ${e.message}")
            cancelRecording()
            Result.failure(e)
        }
    }

    fun stopRecording(): File? {
        if (!isRecording) return null
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            isRecording = false
            currentOutputFile
        } catch (e: Exception) {
            Log.e("VoiceRecorder", "Stop failed: ${e.message}")
            cancelRecording()
            null
        }
    }

    fun cancelRecording() {
        try {
            mediaRecorder?.apply {
                try { stop() } catch (_: Exception) {}
                release()
            }
        } catch (_: Exception) {}
        mediaRecorder = null
        isRecording = false
        currentOutputFile?.delete()
        currentOutputFile = null
    }
}

class VoicePlayerHelper {
    private var mediaPlayer: MediaPlayer? = null
    var currentlyPlayingPath: String? = null
        private set

    fun play(
        path: String,
        onCompletion: () -> Unit = {}
    ) {
        stop()
        try {
            val player = MediaPlayer()
            player.setDataSource(path)
            player.prepare()
            player.setOnCompletionListener {
                stop()
                onCompletion()
            }
            player.start()
            mediaPlayer = player
            currentlyPlayingPath = path
        } catch (e: Exception) {
            Log.e("VoicePlayer", "Play failed: ${e.message}")
            stop()
            onCompletion()
        }
    }

    fun pause() {
        try {
            mediaPlayer?.pause()
        } catch (_: Exception) {}
    }

    fun stop() {
        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {}
        mediaPlayer = null
        currentlyPlayingPath = null
    }

    fun isPlaying(path: String? = null): Boolean {
        return try {
            if (path == null) {
                mediaPlayer?.isPlaying == true
            } else {
                mediaPlayer?.isPlaying == true && currentlyPlayingPath == path
            }
        } catch (_: Exception) {
            false
        }
    }
}
