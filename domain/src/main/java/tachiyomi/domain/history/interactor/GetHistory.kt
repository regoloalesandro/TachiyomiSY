package tachiyomi.domain.history.interactor

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import tachiyomi.domain.category.interactor.GetHiddenMangaIds
import tachiyomi.domain.history.model.History
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.history.repository.HistoryRepository

@Inject
class GetHistory(
    private val repository: HistoryRepository,
    // SY -->
    private val getHiddenMangaIds: GetHiddenMangaIds,
    // SY <--
) {

    suspend fun await(mangaId: Long): List<History> {
        return repository.getHistoryByMangaId(mangaId)
    }

    fun subscribe(query: String): Flow<List<HistoryWithRelations>> {
        return repository.getHistory(query)
            // SY -->
            .combine(getHiddenMangaIds.subscribe()) { history, hiddenMangaIds ->
                if (hiddenMangaIds.isEmpty()) history else history.filterNot { it.mangaId in hiddenMangaIds }
            }
        // SY <--
    }
}
