package com.allahhafiz.quran.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.allahhafiz.quran.data.local.dao.QuranDao
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

sealed class WordAudioState {
    data object Idle : WordAudioState()
    data object Loading : WordAudioState()
    data class Playing(val wordKey: String) : WordAudioState()
    data class Paused(val wordKey: String) : WordAudioState()
    data class Downloading(val wordKey: String) : WordAudioState()
    data object Unavailable : WordAudioState()
    data class Error(val message: String) : WordAudioState()
}

@Singleton
class WordAudioManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val quranDao: QuranDao
) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentWordKey: String? = null

    private val _state = MutableStateFlow<WordAudioState>(WordAudioState.Idle)
    val state: StateFlow<WordAudioState> = _state

    private val audioDir: File
        get() = File(context.filesDir, "word_audio").apply { if (!exists()) mkdirs() }

    fun playWord(wordKey: String, localAudioPath: String?, remoteAudioUrl: String?) {
        val localFile = localAudioPath?.let { File(it) }?.takeIf { it.exists() }
        val source = localFile?.absolutePath ?: remoteAudioUrl

        if (source.isNullOrBlank()) {
            _state.value = WordAudioState.Unavailable
            return
        }

        if (currentWordKey == wordKey && _state.value is WordAudioState.Paused) {
            mediaPlayer?.start()
            _state.value = WordAudioState.Playing(wordKey)
            return
        }

        releasePlayer()
        currentWordKey = wordKey
        _state.value = WordAudioState.Loading

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener {
                    it.start()
                    _state.value = WordAudioState.Playing(wordKey)
                }
                setOnCompletionListener {
                    _state.value = WordAudioState.Idle
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = WordAudioState.Error("Failed to play individual word audio.")
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            _state.value = WordAudioState.Error(e.message ?: "Audio playback error")
        }
    }

    fun pause() {
        val key = currentWordKey ?: return
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            _state.value = WordAudioState.Paused(key)
        }
    }

    fun replay(wordKey: String, localAudioPath: String?, remoteAudioUrl: String?) {
        if (currentWordKey == wordKey && mediaPlayer != null) {
            mediaPlayer?.seekTo(0)
            mediaPlayer?.start()
            _state.value = WordAudioState.Playing(wordKey)
        } else {
            playWord(wordKey, localAudioPath, remoteAudioUrl)
        }
    }

    suspend fun downloadWordAudio(wordKey: String, remoteAudioUrl: String): Result<String> =
        withContext(Dispatchers.IO) {
            _state.value = WordAudioState.Downloading(wordKey)
            try {
                val safeName = wordKey.replace(":", "_") + ".mp3"
                val outFile = File(audioDir, safeName)
                val conn = (URL(remoteAudioUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 15000
                }
                conn.inputStream.use { input ->
                    outFile.outputStream().use { output -> input.copyTo(output) }
                }
                quranDao.updateWordAudioDownloaded(wordKey, outFile.absolutePath)
                _state.value = WordAudioState.Idle
                Result.success(outFile.absolutePath)
            } catch (e: Exception) {
                _state.value = WordAudioState.Error(e.message ?: "Download failed")
                Result.failure(e)
            }
        }

    fun releasePlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
        currentWordKey = null
        _state.value = WordAudioState.Idle
    }
}
