package eu.kanade.tachiyomi.ui.readingqueue

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import tachiyomi.domain.chapter.interactor.GetChapter
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.readingqueue.ReadingQueue
import kotlin.time.Duration.Companion.seconds

/**
 * SY-specific file
 */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class ReadingQueueViewModel(
    private val readingQueue: ReadingQueue,
    private val getChapter: GetChapter,
    private val getManga: GetManga,
) : ViewModel() {

    // Chapters marked read outside the reader leave the queue the next time the screen is shown
    private val refreshes = MutableStateFlow(0)

    val state: StateFlow<ReadingQueueScreenState> = combine(readingQueue.subscribeIds(), refreshes) { ids, _ -> ids }
        .mapLatest { ids ->
            val items = ids.mapNotNull { id ->
                val chapter = getChapter.await(id)?.takeUnless { it.read } ?: return@mapNotNull null
                val manga = getManga.await(chapter.mangaId) ?: return@mapNotNull null
                ReadingQueueItem(chapter, manga)
            }
            val stale = ids - items.mapTo(HashSet()) { it.chapter.id }
            readingQueue.remove(stale)
            ReadingQueueScreenState.Success(items)
        }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ReadingQueueScreenState.Loading)

    fun refresh() {
        refreshes.update { it + 1 }
    }

    fun move(item: ReadingQueueItem, toIndex: Int) {
        readingQueue.move(item.chapter.id, toIndex)
    }

    fun remove(item: ReadingQueueItem) {
        readingQueue.remove(listOf(item.chapter.id))
    }

    fun clear() {
        readingQueue.clear()
    }
}

@Immutable
data class ReadingQueueItem(
    val chapter: Chapter,
    val manga: Manga,
)

sealed interface ReadingQueueScreenState {

    @Immutable
    data object Loading : ReadingQueueScreenState

    @Immutable
    data class Success(val items: List<ReadingQueueItem>) : ReadingQueueScreenState
}
