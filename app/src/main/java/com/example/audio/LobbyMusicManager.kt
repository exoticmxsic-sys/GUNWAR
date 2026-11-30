package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.example.R

/**
 * Real Lobby Background Music Audio Engine.
 * Rotates between 3 provided soundtrack themes (lobby_music_1, lobby_music_2, lobby_music_3).
 *
 * Requirements fulfilled:
 * 1. "Jab tak kuj start nhi krte tab tak ye music chlta rhe lobby me":
 *    Plays continuously while in the Lobby; stops when game match starts.
 * 2. "Jab game open ho jaye turant background me play start ho jaye random teeno me se ek":
 *    Starts immediately on app open with a randomly chosen track.
 * 3. "than pura hone k baad NXT koi than dobara pura hone par agle bacha huaa":
 *    On track completion, advances to the next unplayed track from the remaining ones.
 * 4. "Ek game khel k aa gya than fir bhi switch ho jaye same hi play na ho":
 *    When returning to the Lobby after playing a game, forces a switch to a different track so
 *    the same track is not repeated.
 */
object LobbyMusicManager {
    private const val TAG = "LobbyMusicManager"

    val MUSIC_TRACKS = listOf(
        R.raw.lobby_music_1,
        R.raw.lobby_music_2,
        R.raw.lobby_music_3
    )

    private var mediaPlayer: MediaPlayer? = null
    private var appContext: Context? = null
    private var currentTrackResId: Int? = null
    private var isMusicEnabled: Boolean = true
    private var isInLobby: Boolean = true

    // Unplayed queue to cycle through all 3 tracks without immediate repetition
    private val unplayedQueue = mutableListOf<Int>()

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun isPlaying(): Boolean = runCatching { mediaPlayer?.isPlaying == true }.getOrDefault(false)

    fun getCurrentTrackRes(): Int? = currentTrackResId

    fun setMusicEnabled(enabled: Boolean) {
        isMusicEnabled = enabled
        if (!enabled) {
            pause()
        } else if (isInLobby) {
            if (mediaPlayer == null) {
                playNextTrack()
            } else {
                resume()
            }
        }
    }

    /**
     * Call when entering or returning to Lobby.
     * @param forceSwitchTrack if true, forces switching to another track (e.g. returning from gameplay).
     */
    fun onEnterLobby(forceSwitchTrack: Boolean = false) {
        isInLobby = true
        if (!isMusicEnabled) return

        if (forceSwitchTrack || mediaPlayer == null) {
            playNextTrack()
        } else {
            resume()
        }
    }

    /**
     * Call when exiting Lobby to start gameplay match.
     */
    fun onExitLobbyToGame() {
        isInLobby = false
        stop()
    }

    fun playNextTrack() {
        val context = appContext ?: return
        if (!isMusicEnabled || !isInLobby) return

        // Refill queue if empty, excluding current track so it doesn't repeat back-to-back
        if (unplayedQueue.isEmpty()) {
            val candidates = MUSIC_TRACKS.filter { it != currentTrackResId }.shuffled()
            unplayedQueue.addAll(candidates)
            // Current track added at the tail end of the rotation
            currentTrackResId?.let { unplayedQueue.add(it) }
        }

        val nextTrack = if (unplayedQueue.isNotEmpty()) {
            unplayedQueue.removeAt(0)
        } else {
            MUSIC_TRACKS.random()
        }

        playTrack(context, nextTrack)
    }

    private fun playTrack(context: Context, trackResId: Int) {
        runCatching {
            stop()
            currentTrackResId = trackResId

            val mp = MediaPlayer.create(context, trackResId) ?: return
            mp.isLooping = false
            mp.setVolume(0.70f, 0.70f)
            mp.setOnCompletionListener {
                // Song finished: play next from remaining tracks
                playNextTrack()
            }
            mp.setOnErrorListener { _, what, extra ->
                Log.w(TAG, "MediaPlayer error: $what, extra: $extra")
                stop()
                false
            }
            mp.start()
            mediaPlayer = mp
        }.onFailure {
            Log.e(TAG, "Failed to start lobby music for track $trackResId", it)
        }
    }

    fun pause() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun resume() {
        if (!isMusicEnabled || !isInLobby) return
        runCatching {
            if (mediaPlayer != null) {
                mediaPlayer?.start()
            } else {
                playNextTrack()
            }
        }
    }

    fun stop() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun onActivityPause() {
        pause()
    }

    fun onActivityResume() {
        if (isInLobby && isMusicEnabled) {
            resume()
        }
    }

    fun onDestroy() {
        stop()
        appContext = null
    }
}
