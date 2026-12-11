package tachiyomi.domain.category.interactor

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import tachiyomi.domain.category.repository.CategoryRepository
import tachiyomi.domain.library.service.LibraryPreferences

// SY -->
/**
 * Ids of the manga in any hidden category, which every screen outside the library leaves out too.
 * Empty while the user shows hidden categories.
 */
@Inject
class GetHiddenMangaIds(
    private val categoryRepository: CategoryRepository,
    private val libraryPreferences: LibraryPreferences,
) {

    fun subscribe(): Flow<Set<Long>> {
        return combine(
            categoryRepository.getAllAsFlow(),
            libraryPreferences.showHiddenCategories.changes(),
        ) { categories, showHidden ->
            if (showHidden) emptyList() else categories.filter { it.isHidden }.map { it.id }
        }
            .distinctUntilChanged()
            .flatMapLatest { hiddenCategoryIds ->
                if (hiddenCategoryIds.isEmpty()) {
                    flowOf(emptySet())
                } else {
                    categoryRepository.getMangaIdsByCategoryIdsAsFlow(hiddenCategoryIds).map { it.toSet() }
                }
            }
            .distinctUntilChanged()
    }

    suspend fun await(): Set<Long> = subscribe().first()
}
// SY <--
