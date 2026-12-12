package tachiyomi.domain.readingqueue

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import tachiyomi.core.common.preference.getAndSet
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.chapter.repository.ChapterRepository

/**
 * SY-specific file
 * An ordered list of chapters, from any manga, to read one after another.
 * A chapter leaves the queue once it is read.
 */
@Inject
class ReadingQueue(
    private val preferences: ReadingQueuePreferences,
    private val chapterRepository: ChapterRepository,
) {

    fun subscribeIds(): Flow<List<Long>> = preferences.chapterIds.changes()

    fun ids(): List<Long> = preferences.chapterIds.get()

    /** Appends the chapters that are not queued yet, keeping their order. */
    fun add(chapterIds: List<Long>) {
        preferences.chapterIds.getAndSet { queued ->
            queued + chapterIds.distinct().filterNot { it in queued }
        }
    }

    fun remove(chapterIds: Collection<Long>) {
        if (chapterIds.isEmpty()) return
        preferences.chapterIds.getAndSet { queued -> queued.filterNot { it in chapterIds } }
    }

    /** Moves [chapterId] to [toIndex] of the queue. */
    fun move(chapterId: Long, toIndex: Int) {
        preferences.chapterIds.getAndSet { queued ->
            if (chapterId !in queued) return@getAndSet queued
            val reordered = queued.toMutableList()
            reordered.remove(chapterId)
            reordered.add(toIndex.coerceIn(0, reordered.size), chapterId)
            reordered
        }
    }

    fun clear() {
        preferences.chapterIds.delete()
    }

    /** The first queued chapter that is still unread, where reading the queue starts. */
    suspend fun first(): Chapter? {
        return ids().firstNotNullOfOrNull { id -> chapterRepository.getChapterById(id)?.takeUnless { it.read } }
    }

    /** What the reader goes to after [chapterId]. */
    suspend fun nextAfter(chapterId: Long): Next {
        val queued = ids()
        val index = queued.indexOf(chapterId)
        if (index == -1) return Next.NotQueued
        val next = queued.drop(index + 1)
            .firstNotNullOfOrNull { id -> chapterRepository.getChapterById(id)?.takeUnless { it.read } }
        return if (next != null) Next.Queued(next) else Next.End
    }

    sealed interface Next {
        /** The chapter is not in the queue, so the reader goes on as usual. */
        data object NotQueued : Next

        /** The chapter is the last unread one in the queue. */
        data object End : Next

        data class Queued(val chapter: Chapter) : Next
    }
}
