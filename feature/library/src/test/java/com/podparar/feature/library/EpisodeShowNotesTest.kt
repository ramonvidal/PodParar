package com.podparar.feature.library

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.podparar.core.model.Episode
import com.podparar.core.ui.EpisodeRow
import com.podparar.core.ui.theme.PodPararTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * "Show notes" on an episode row: offered first in the long-press menu (and as the long-click label)
 * whenever the episode has a non-blank description, opening a sheet with the episode title and the
 * full notes; HTML notes are shown as text (no tags, links as their text); blank notes offer nothing.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en-w411dp-h1600dp")
class EpisodeShowNotesTest {
    @get:Rule
    val compose = createComposeRule()

    private val now = Instant.parse("2026-03-15T12:00:00Z").toEpochMilli()
    private val minute = 60 * 1000L
    private val feedUrl = "https://feeds.example.com/the-rest-is-history"
    private val title = "Alpha episode"

    private val lateSentence = "Finally, the archivist reveals the hidden ledger in the cellar."
    private val longNotes = "Tom and Dominic open the story in the frozen spring of 1812. " +
        "Napoleon gathers the largest army Europe has ever seen on the banks of the Niemen. " +
        "The march east begins in sweltering heat, and the supply wagons fall behind. " +
        "By Smolensk the Grande Armee has already lost a third of its men to disease. " +
        "Borodino follows, the bloodiest single day of the Napoleonic wars. " +
        lateSentence

    private fun episode(description: String) = Episode(
        id = "$feedUrl#ep-1",
        podcastUrl = feedUrl,
        title = title,
        description = description,
        audioUrl = "https://audio.example.com/ep-1.mp3",
        imageUrl = null,
        pubDate = now - 24 * 60 * minute,
        durationMs = 50 * minute,
        positionMs = 0L,
        played = false,
    )

    private fun show(episode: Episode, withOtherActions: Boolean = true) {
        compose.setContent {
            PodPararTheme(darkTheme = false) {
                Surface(Modifier.fillMaxSize()) {
                    EpisodeRow(
                        episode = episode,
                        now = now,
                        onClick = {},
                        podcastTitle = "The Rest Is History",
                        onPlayNext = if (withOtherActions) ({}) else null,
                        onOpenPodcast = if (withOtherActions) ({}) else null,
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun count(text: String, substring: Boolean = true): Int =
        compose.onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().size

    private fun longPress() {
        compose.onAllNodesWithText(title)[0].performTouchInput { longClick() }
        compose.waitForIdle()
    }

    private fun openNotes() {
        longPress()
        compose.onNodeWithText("Show notes").performClick()
        compose.waitForIdle()
    }

    @Test
    fun showNotesIsTheFirstMenuItem() {
        show(episode(longNotes))
        longPress()
        val notes = compose.onNodeWithText("Show notes").assertExists().fetchSemanticsNode()
        val playNext = compose.onNodeWithText("Play next").assertExists().fetchSemanticsNode()
        val goToShow = compose.onNodeWithText("Go to show").assertExists().fetchSemanticsNode()
        assertTrue(
            "Show notes should be above Play next",
            notes.boundsInRoot.top < playNext.boundsInRoot.top,
        )
        assertTrue(
            "Show notes should be above Go to show",
            notes.boundsInRoot.top < goToShow.boundsInRoot.top,
        )
    }

    @Test
    fun longClickLabelIsShowNotes() {
        show(episode(longNotes))
        val labels = compose.onAllNodesWithText(title, useUnmergedTree = false).fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsActions.OnLongClick)?.label }
        assertEquals(listOf("Show notes"), labels)
    }

    @Test
    fun showNotesOpensTheFullDescription() {
        show(episode(longNotes))
        val lateBefore = count(lateSentence)
        val titleBefore = count(title, substring = false)
        openNotes()
        assertEquals("The full notes should be shown in the sheet", lateBefore + 1, count(lateSentence))
        assertEquals("The episode title should be shown in the sheet", titleBefore + 1, count(title, substring = false))
        compose.onNodeWithText("Play next").assertDoesNotExist()
    }

    @Test
    fun showNotesIsOfferedEvenWithoutOtherActions() {
        show(episode(longNotes), withOtherActions = false)
        longPress()
        compose.onNodeWithText("Show notes").assertExists()
    }

    @Test
    fun htmlNotesShowLinkTextAndNoTags() {
        show(episode("<p>One <a href=\"https://example.com\">link</a></p><p>Two</p>"))
        val linkBefore = count("link")
        openNotes()
        assertEquals("The link text should be shown in the sheet", linkBefore + 1, count("link"))
        assertEquals("No raw tags should be shown", 0, count("<a"))
        assertEquals("No raw tags should be shown", 0, count("<p>"))
        assertEquals("No raw hrefs should be shown", 0, count("href"))
    }

    @Test
    fun plainTextNotesKeepTheirParagraphs() {
        show(episode("First paragraph here.\n\nSecond paragraph here."))
        val before = paragraphTexts()
        openNotes()
        val sheetTexts = paragraphTexts().toMutableList().apply { before.forEach { remove(it) } }
        assertTrue("The notes should be shown in the sheet", sheetTexts.any { it.contains("Second paragraph here.") })
        assertTrue("The notes should be shown in the sheet", sheetTexts.any { it.contains("First paragraph here.") })
        assertTrue(
            "The two paragraphs should not be run together on one line: $sheetTexts",
            sheetTexts.none { Regex("""First paragraph here\. *Second""").containsMatchIn(it) },
        )
    }

    /** The texts of every node mentioning the paragraphs, row and sheet alike. */
    private fun paragraphTexts(): List<String> =
        compose.onAllNodesWithText("paragraph here.", substring = true, useUnmergedTree = true)
            .fetchSemanticsNodes()
            .flatMap { node -> node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    @Test
    fun blankDescriptionOffersNoShowNotes() {
        show(episode("   "))
        longPress()
        compose.onNodeWithText("Play next").assertExists()
        compose.onNodeWithText("Show notes").assertDoesNotExist()
    }

    @Test
    fun blankDescriptionWithoutOtherActionsHasNoMenu() {
        show(episode(""), withOtherActions = false)
        val labels = compose.onAllNodesWithText(title).fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsActions.OnLongClick)?.label }
        assertEquals(emptyList<String>(), labels)
        longPress()
        compose.onNodeWithText("Show notes").assertDoesNotExist()
    }
}
