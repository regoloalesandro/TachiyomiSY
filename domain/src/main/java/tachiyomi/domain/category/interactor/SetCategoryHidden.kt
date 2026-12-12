package tachiyomi.domain.category.interactor

import dev.zacsweers.metro.Inject
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.category.repository.CategoryRepository

/**
 * SY-specific file
 */
@Inject
class SetCategoryHidden(
    private val categoryRepository: CategoryRepository,
) {

    suspend fun await(categoryId: Long, hidden: Boolean): Result {
        return try {
            // Read the stored flags so a sort change made meanwhile is not lost
            val category = categoryRepository.get(categoryId) ?: return Result.NotFound
            if (category.isSystemCategory) return Result.NotFound
            val flags = if (hidden) {
                category.flags or Category.HIDDEN_FLAG
            } else {
                category.flags and Category.HIDDEN_FLAG.inv()
            }
            if (flags != category.flags) {
                categoryRepository.updateFlags(categoryId = categoryId, flags = flags)
            }
            Result.Success
        } catch (e: Exception) {
            logcat(LogPriority.ERROR, e)
            Result.InternalError(e)
        }
    }

    sealed interface Result {
        data object Success : Result
        data object NotFound : Result
        data class InternalError(val error: Throwable) : Result
    }
}
