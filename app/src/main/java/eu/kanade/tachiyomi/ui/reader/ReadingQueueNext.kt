package eu.kanade.tachiyomi.ui.reader

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

/**
 * SY-specific file
 * Where the reading queue goes at the end of the chapter being read, when it leaves the chapter list.
 */
sealed interface ReadingQueueNext {

    /** The chapter was the last one left in the queue. */
    data object End : ReadingQueueNext

    /** The next queued chapter belongs to another manga, which the reader reopens on. */
    data class OtherManga(
        val mangaId: Long,
        val chapterId: Long,
        val mangaTitle: String,
        val chapterName: String,
    ) : ReadingQueueNext
}

/** The reading queue's next step for the reader this composable is shown in, if any. */
@Composable
fun readingQueueNext(): ReadingQueueNext? {
    val viewModel = (LocalActivity.current as? ReaderActivity)?.viewModel ?: return null
    val state by viewModel.state.collectAsState()
    return state.readingQueueNext
}
