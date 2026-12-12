package tachiyomi.domain.readingqueue

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore

/**
 * SY-specific file
 */
@Inject
@SingleIn(AppScope::class)
class ReadingQueuePreferences(
    preferenceStore: PreferenceStore,
) {

    /** Queued chapter ids, in the order they are read. */
    val chapterIds: Preference<List<Long>> = preferenceStore.getObjectFromString(
        "reading_queue_chapter_ids",
        emptyList(),
        { ids -> ids.joinToString(",") },
        { value -> value.split(',').mapNotNull { it.toLongOrNull() } },
    )
}
