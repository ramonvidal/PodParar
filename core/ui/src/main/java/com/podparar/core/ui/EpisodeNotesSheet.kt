package com.podparar.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.podparar.core.model.HtmlText

/**
 * An episode's full show notes in a bottom sheet that opens fully expanded: the show's title
 * small and grey (when [podcastTitle] is set), the episode title, then [descriptionHtml]
 * rendered with its links tappable (they open in the browser). See [EpisodeNotesContent].
 */
@Composable
fun EpisodeNotesSheet(
    episodeTitle: String,
    podcastTitle: String?,
    descriptionHtml: String,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        EpisodeNotesContent(
            episodeTitle = episodeTitle,
            podcastTitle = podcastTitle,
            descriptionHtml = descriptionHtml,
        )
    }
}

/**
 * The body of [EpisodeNotesSheet], without the sheet: a scrolling column with the show title,
 * the episode title and the notes. HTML notes keep their formatting and get underlined links
 * in the primary colour; notes with no tags at all are shown as plain text, paragraphs kept.
 */
@Composable
fun EpisodeNotesContent(
    episodeTitle: String,
    podcastTitle: String?,
    descriptionHtml: String,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val notes = remember(descriptionHtml, primary) { notesText(descriptionHtml, primary) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (podcastTitle != null) {
            Text(
                podcastTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(episodeTitle, style = MaterialTheme.typography.titleMedium)
        Text(
            notes,
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private val HTML_TAG = Regex("""</?[A-Za-z][^>]*>""")

/** [html] as styled text with links, or as plain text when it has no tags. */
private fun notesText(html: String, linkColor: Color): AnnotatedString {
    if (!HTML_TAG.containsMatchIn(html)) return AnnotatedString(HtmlText.toPlain(html))
    val styled = AnnotatedString.fromHtml(
        html,
        linkStyles = TextLinkStyles(
            style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
        ),
    )
    // Block tags leave trailing newlines; drop them so the sheet ends at the text.
    val end = styled.text.trimEnd().length
    return if (end < styled.length) styled.subSequence(0, end) else styled
}
