package com.podparar.feature.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.podparar.core.model.Episode
import com.podparar.core.model.EpisodeWithPodcast
import com.podparar.core.ui.theme.PodPararTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * On Home, the Continue listening card and Up next row menus offer "Show notes" when the episode has
 * a description (and not when it is blank); choosing it opens the notes sheet with the full notes.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en-w411dp-h1600dp")
class HomeShowNotesTest {
    @get:Rule
    val compose = createComposeRule()

    private val now = Instant.parse("2026-03-15T12:00:00Z").toEpochMilli()
    private val day = 24 * 60 * 60 * 1000L
    private val minute = 60 * 1000L

    private val history = "https://feeds.example.com/the-rest-is-history"
    private val football = "https://feeds.example.com/football-daily"

    private val continueTitle = "Continue: The Retreat From Moscow"
    private val upNextTitle = "Queued: Title race special"
    private val continueNotes = "The winter of 1812. Half a million men marched east; few came back."
    private val upNextNotes = "Three clubs, two games left and one trophy to play for."

    private fun item(
        feedUrl: String,
        guid: String,
        title: String,
        podcastTitle: String,
        description: String,
        pubDate: Long,
        positionMs: Long = 0L,
        lastPlayedAt: Long = 0L,
    ) = EpisodeWithPodcast(
        episode = Episode(
            id = "$feedUrl#$guid",
            podcastUrl = feedUrl,
            title = title,
            description = description,
            audioUrl = "https://audio.example.com/$guid.mp3",
            imageUrl = null,
            pubDate = pubDate,
            durationMs = 50 * minute,
            positionMs = positionMs,
            played = false,
            lastPlayedAt = lastPlayedAt,
        ),
        podcastTitle = podcastTitle,
        podcastArtworkUrl = null,
    )

    private fun state(withNotes: Boolean) = HomeUiState(
        continueListening = listOf(
            item(
                history, "ep-500", continueTitle, "The Rest Is History",
                description = if (withNotes) continueNotes else "",
                pubDate = now - 3 * day, positionMs = 20 * minute, lastPlayedAt = now - 60 * minute,
            ),
        ),
        upNext = listOf(
            item(
                football, "fd-880", upNextTitle, "Football Daily",
                description = if (withNotes) upNextNotes else " ",
                pubDate = now - day,
            ),
        ),
        newEpisodes = emptyList(),
        hasSubscriptions = true,
        isLoading = false,
        now = now,
    )

    private fun show(withNotes: Boolean = true) {
        compose.setContent {
            PodPararTheme(darkTheme = false) {
                Surface(Modifier.fillMaxSize()) {
                    HomeContent(
                        state = state(withNotes),
                        onPlay = {},
                        onOpenPodcast = {},
                        onPlayNext = {},
                        onAddToQueue = {},
                        onRemoveFromQueue = {},
                        onMoveInQueue = { _, _ -> },
                        onTogglePlayed = {},
                        onFindShows = {},
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun longPress(title: String) {
        compose.onAllNodesWithText(title)[0].performTouchInput { longClick() }
        compose.waitForIdle()
    }

    private fun count(text: String): Int =
        compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    @Test
    fun continueListeningMenuOffersShowNotes() {
        show()
        longPress(continueTitle)
        compose.onNodeWithText("Show notes").assertExists()
        compose.onNodeWithText("Go to show").assertExists()
    }

    @Test
    fun upNextMenuOffersShowNotes() {
        show()
        longPress(upNextTitle)
        compose.onNodeWithText("Show notes").assertExists()
        compose.onNodeWithText("Remove from Up next").assertExists()
    }

    @Test
    fun showNotesFromContinueListeningOpensTheNotes() {
        show()
        val before = count("Half a million men marched east")
        longPress(continueTitle)
        compose.onNodeWithText("Show notes").performClick()
        compose.waitForIdle()
        assertEquals(before + 1, count("Half a million men marched east"))
        compose.onNodeWithText("Go to show").assertDoesNotExist()
    }

    @Test
    fun showNotesFromUpNextOpensTheNotes() {
        show()
        val before = count("one trophy to play for")
        longPress(upNextTitle)
        compose.onNodeWithText("Show notes").performClick()
        compose.waitForIdle()
        assertEquals(before + 1, count("one trophy to play for"))
    }

    @Test
    fun blankNotesOfferNoShowNotes() {
        show(withNotes = false)
        longPress(continueTitle)
        compose.onNodeWithText("Go to show").assertExists()
        compose.onNodeWithText("Show notes").assertDoesNotExist()
        compose.onNodeWithText("Go to show").performClick()
        compose.waitForIdle()
        longPress(upNextTitle)
        compose.onNodeWithText("Remove from Up next").assertExists()
        compose.onNodeWithText("Show notes").assertDoesNotExist()
    }
}
