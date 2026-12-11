package com.podparar.core.settings

import kotlinx.coroutines.flow.Flow

/** This phone's playback choices. */
interface PlaybackSettings {
    /**
     * Legacy and unused: playback never reads it. Speed is per show (Podcast.speed, 1x when
     * unset). Kept so the stored key and existing callers still compile.
     */
    @Deprecated("Speed is per show: Podcast.speed")
    val speed: Flow<Float>

    /** Skip silent parts of episodes; false until set. */
    val skipSilence: Flow<Boolean>

    /** How far skip back jumps; SkipLengths.DEFAULT_BACK_MS until set. */
    val skipBackMs: Flow<Long>

    /** How far skip forward jumps; SkipLengths.DEFAULT_FORWARD_MS until set. */
    val skipForwardMs: Flow<Long>

    /** Shake the phone to add time to a running sleep timer; true until set. */
    val shakeToExtend: Flow<Boolean>

    /**
     * Next/previous media buttons (car, Bluetooth, headphones) skip forward/back instead of
     * changing episode; true until set.
     */
    val nextPreviousSkip: Flow<Boolean>

    /** Legacy and unused: stores PlaybackSpeeds.clamp(speed), but playback never reads it. */
    @Deprecated("Speed is per show: Podcast.speed")
    suspend fun setSpeed(speed: Float)

    suspend fun setSkipSilence(enabled: Boolean)

    /** Stores SkipLengths.nearestBack(ms). */
    suspend fun setSkipBackMs(ms: Long)

    /** Stores SkipLengths.nearestForward(ms). */
    suspend fun setSkipForwardMs(ms: Long)

    suspend fun setShakeToExtend(enabled: Boolean)

    suspend fun setNextPreviousSkip(enabled: Boolean)
}
