package com.podparar.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Playback speed is per show (feed), never global. */
class PlaybackSpeedsForShowTest {
    private val delta = 0.0001f

    private fun show(feedUrl: String = "https://a.example/feed", speed: Float? = null) = Podcast(
        feedUrl = feedUrl,
        title = "Show",
        author = "Author",
        description = "About",
        artworkUrl = null,
        speed = speed,
    )

    @Test
    fun `no podcast plays at the default speed`() {
        assertEquals(1.0f, PlaybackSpeeds.forShow(null), delta)
        assertEquals(PlaybackSpeeds.DEFAULT, PlaybackSpeeds.forShow(null), delta)
    }

    @Test
    fun `a show without its own speed plays at the default speed`() {
        assertEquals(1.0f, PlaybackSpeeds.forShow(show(speed = null)), delta)
    }

    @Test
    fun `a show plays at its own speed`() {
        assertEquals(1.5f, PlaybackSpeeds.forShow(show(speed = 1.5f)), delta)
    }

    @Test
    fun `a speed below the minimum is clamped to 0_8`() {
        assertEquals(0.8f, PlaybackSpeeds.forShow(show(speed = 0.5f)), delta)
    }

    @Test
    fun `a speed above the maximum is clamped to 3`() {
        assertEquals(3.0f, PlaybackSpeeds.forShow(show(speed = 5.0f)), delta)
    }

    @Test
    fun `the range ends themselves are kept`() {
        assertEquals(0.8f, PlaybackSpeeds.forShow(show(speed = 0.8f)), delta)
        assertEquals(3.0f, PlaybackSpeeds.forShow(show(speed = 3.0f)), delta)
    }

    @Test
    fun `a NaN speed falls back to the default`() {
        assertEquals(1.0f, PlaybackSpeeds.forShow(show(speed = Float.NaN)), delta)
    }

    @Test
    fun `two shows have independent speeds`() {
        val fast = show(feedUrl = "https://fast.example/feed", speed = 2.0f)
        val plain = show(feedUrl = "https://plain.example/feed", speed = null)

        assertEquals(2.0f, PlaybackSpeeds.forShow(fast), delta)
        assertEquals(1.0f, PlaybackSpeeds.forShow(plain), delta)
        // Asking in the other order changes nothing: no speed carries over from a previous show.
        assertEquals(1.0f, PlaybackSpeeds.forShow(plain), delta)
        assertEquals(2.0f, PlaybackSpeeds.forShow(fast), delta)
        assertEquals(1.0f, PlaybackSpeeds.forShow(plain), delta)
    }
}
