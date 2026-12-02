package com.podparar.feature.library

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.podparar.core.ui.EpisodeNotesContent
import com.podparar.core.ui.theme.PodPararTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The show notes sheet body ([EpisodeNotesContent]) with a long HTML description (paragraphs, a list,
 * bold text and links), light and dark; saved to build/outputs/roborazzi.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en-w411dp-h1600dp")
class EpisodeNotesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val notes =
        "<p>In the spring of 1812 Napoleon gathers the largest army Europe has ever seen on the banks " +
            "of the Niemen. Tom and Dominic follow the <b>Grande Armée</b> east, through the heat of " +
            "summer, the fever camps of Vitebsk and the burning of Smolensk.</p>" +
            "<p>In this episode:</p>" +
            "<ul><li>Why the Tsar refused to negotiate</li>" +
            "<li>Borodino, the bloodiest single day of the Napoleonic wars</li>" +
            "<li>The fire of Moscow &#8212; and who started it</li></ul>" +
            "<p>Read more in <a href=\"https://example.com/books/1812\">Adam Zamoyski's <i>1812</i></a>, " +
            "and join the club at <a href=\"https://example.com/club\">example.com/club</a>.</p>" +
            "<p>Producer: Theo Young-Smith. Executive producer: Tony Pastor.</p>"

    private fun shoot(name: String, dark: Boolean) {
        compose.setContent {
            PodPararTheme(darkTheme = dark) {
                Surface(Modifier.fillMaxSize()) {
                    EpisodeNotesContent(
                        episodeTitle = "The Retreat From Moscow (Part 1)",
                        podcastTitle = "The Rest Is History",
                        descriptionHtml = notes,
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    @Test
    fun episodeNotes() = shoot("episode-notes", dark = false)

    @Test
    fun episodeNotesDark() = shoot("episode-notes-dark", dark = true)
}
