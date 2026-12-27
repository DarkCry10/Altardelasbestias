package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MusicUiState(
    val tracks: List<MusicTrack> = emptyList(),
    val currentTrack: MusicTrack? = null,
    val isPlaying: Boolean = false,
    val isMuted: Boolean = false,
    val volume: Float = 0.65f,
    val shuffleEnabled: Boolean = true,
) {
    val currentIndex: Int
        get() = currentTrack?.let { cur -> tracks.indexOf(cur) } ?: -1
}

class MusicManager(context: Context) {
    private val appContext: Context = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val tracks: List<MusicTrack> = listOf(
        MusicTrack(R.raw.track_give_you_more, "Give You More"),
        MusicTrack(R.raw.track_autumn, "Autumn"),
        MusicTrack(R.raw.track_black_licorice, "Black Licorice"),
        MusicTrack(R.raw.track_captivity_3_0, "Captivity 3.0"),
        MusicTrack(R.raw.track_hotel_bed_3_1, "Hotel Bed 3.1"),
        MusicTrack(R.raw.track_locked_door_2, "Locked Door 2"),
        MusicTrack(R.raw.track_ocean_abyss, "Ocean Abyss"),
        MusicTrack(R.raw.track_silk_sheets, "Silk Sheets"),
        MusicTrack(R.raw.track_substitute_milk, "Substitute Milk"),
        MusicTrack(R.raw.track_whispering_in_the_ear, "Whispering in the Ear"),
        MusicTrack(R.raw.track_a_hug_after_sex, "A Hug After Sex"),
    )

    private val queue = MusicRotationQueue(tracks)
    private var mediaPlayer: MediaPlayer? = null
    private var wantsPlayback: Boolean = true
    private var appInForeground: Boolean = false
    private var released: Boolean = false
    private var isPrepared: Boolean = false

    private val _uiState = MutableStateFlow(
        MusicUiState(
            tracks = tracks,
            currentTrack = null,
            isPlaying = false,
            isMuted = prefs.getBoolean(KEY_MUTED, false),
            volume = prefs.getFloat(KEY_VOLUME, DEFAULT_VOLUME).coerceIn(0f, 1f),
            shuffleEnabled = prefs.getBoolean(KEY_SHUFFLE, true),
        ),
    )
    val uiState: StateFlow<MusicUiState> = _uiState.asStateFlow()

    init {
        queue.shuffleEnabled = _uiState.value.shuffleEnabled
        val firstTrack = queue.next()
        _uiState.value = _uiState.value.copy(currentTrack = firstTrack)
    }

    fun onAppResume() {
        if (released) return
        appInForeground = true
        if (wantsPlayback) {
            val current = _uiState.value.currentTrack ?: queue.next()
            if (current != null) {
                if (mediaPlayer == null) {
                    prepareAndPlay(current, autoStart = true)
                } else if (isPrepared) {
                    safeStartPlayer()
                }
            }
        }
        emitState()
    }

    fun onAppPause() {
        appInForeground = false
        safePausePlayer()
        emitState()
    }

    fun togglePlayPause() {
        if (released) return
        wantsPlayback = !wantsPlayback
        if (wantsPlayback) {
            val current = _uiState.value.currentTrack ?: queue.next()
            if (current != null) {
                if (mediaPlayer == null) {
                    prepareAndPlay(current, autoStart = appInForeground)
                } else if (isPrepared && appInForeground) {
                    safeStartPlayer()
                }
            }
        } else {
            safePausePlayer()
        }
        emitState()
    }

    fun nextTrack() {
        if (released) return
        val next = queue.next() ?: return
        _uiState.value = _uiState.value.copy(currentTrack = next)
        prepareAndPlay(next, autoStart = wantsPlayback && appInForeground)
        emitState()
    }

    fun previousTrack() {
        if (released) return
        val prev = queue.previous() ?: return
        _uiState.value = _uiState.value.copy(currentTrack = prev)
        prepareAndPlay(prev, autoStart = wantsPlayback && appInForeground)
        emitState()
    }

    fun playTrack(track: MusicTrack) {
        if (released) return
        val selected = queue.select(track) ?: return
        wantsPlayback = true
        _uiState.value = _uiState.value.copy(currentTrack = selected)
        prepareAndPlay(selected, autoStart = appInForeground)
        emitState()
    }

    fun toggleMute() {
        if (released) return
        val nextMuted = !_uiState.value.isMuted
        prefs.edit().putBoolean(KEY_MUTED, nextMuted).apply()
        _uiState.value = _uiState.value.copy(isMuted = nextMuted)
        applyVolume()
    }

    fun setVolume(newVolume: Float) {
        if (released) return
        val clamped = newVolume.coerceIn(0f, 1f)
        val unmute = clamped > 0f && _uiState.value.isMuted
        prefs.edit()
            .putFloat(KEY_VOLUME, clamped)
            .apply { if (unmute) putBoolean(KEY_MUTED, false) }
            .apply()
        _uiState.value = _uiState.value.copy(
            volume = clamped,
            isMuted = if (unmute) false else _uiState.value.isMuted,
        )
        applyVolume()
    }

    fun toggleShuffle() {
        if (released) return
        val nextShuffle = !_uiState.value.shuffleEnabled
        queue.shuffleEnabled = nextShuffle
        prefs.edit().putBoolean(KEY_SHUFFLE, nextShuffle).apply()
        _uiState.value = _uiState.value.copy(shuffleEnabled = nextShuffle)
    }

    fun release() {
        released = true
        releasePlayer()
    }

    private fun prepareAndPlay(track: MusicTrack, autoStart: Boolean) {
        releasePlayer()
        try {
            val player = MediaPlayer()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            val afd = appContext.resources.openRawResourceFd(track.resId) ?: return
            afd.use {
                player.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            val effectiveVol = currentEffectiveVolume()
            player.setVolume(effectiveVol, effectiveVol)
            player.setOnCompletionListener {
                if (!released) {
                    val next = queue.next()
                    if (next != null) {
                        _uiState.value = _uiState.value.copy(currentTrack = next)
                        prepareAndPlay(next, autoStart = wantsPlayback && appInForeground)
                        emitState()
                    }
                }
            }
            player.setOnPreparedListener { mp ->
                if (released || mediaPlayer !== mp) return@setOnPreparedListener
                isPrepared = true
                if (autoStart && wantsPlayback && appInForeground) {
                    safeStartPlayer()
                }
                emitState()
            }
            player.setOnErrorListener { mp, _, _ ->
                if (mediaPlayer === mp) {
                    releasePlayer()
                    emitState()
                }
                true
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (_: Throwable) {
            releasePlayer()
        }
    }

    private fun safeStartPlayer() {
        try {
            val player = mediaPlayer ?: return
            applyVolume()
            if (!player.isPlaying) {
                player.start()
            }
        } catch (_: Throwable) {
            // Ignored on headless/Robolectric environments
        }
    }

    private fun safePausePlayer() {
        try {
            val player = mediaPlayer ?: return
            if (player.isPlaying) {
                player.pause()
            }
        } catch (_: Throwable) {
            // Ignored on headless/Robolectric environments
        }
    }

    private fun releasePlayer() {
        isPrepared = false
        val player = mediaPlayer
        mediaPlayer = null
        try {
            player?.setOnPreparedListener(null)
            player?.setOnCompletionListener(null)
            player?.setOnErrorListener(null)
            player?.release()
        } catch (_: Throwable) {
            // Ignored safely
        }
    }

    private fun currentEffectiveVolume(): Float {
        val state = _uiState.value
        return if (state.isMuted) 0f else state.volume
    }

    private fun applyVolume() {
        val vol = currentEffectiveVolume()
        try {
            mediaPlayer?.setVolume(vol, vol)
        } catch (_: Throwable) {
            // Ignored safely
        }
    }

    private fun emitState() {
        val active = try {
            wantsPlayback && appInForeground && (mediaPlayer != null && (!isPrepared || mediaPlayer?.isPlaying == true))
        } catch (_: Throwable) {
            false
        }
        _uiState.value = _uiState.value.copy(isPlaying = active)
    }

    companion object {
        private const val PREFS_NAME = "altar_music_prefs"
        private const val KEY_MUTED = "music_muted"
        private const val KEY_VOLUME = "music_volume"
        private const val KEY_SHUFFLE = "music_shuffle"
        private const val DEFAULT_VOLUME = 0.65f
    }
}
