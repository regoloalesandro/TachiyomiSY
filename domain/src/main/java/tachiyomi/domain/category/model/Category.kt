package tachiyomi.domain.category.model

import java.io.Serializable

data class Category(
    val id: Long,
    val name: String,
    val order: Long,
    val flags: Long,
    // SY -->
    val version: Long = 0,
    val uid: Long = 0,
    val lastModifiedAt: Long = 0,
    // SY <--
) : Serializable {

    val isSystemCategory: Boolean = id == UNCATEGORIZED_ID

    // SY -->

    /** A hidden category, and every manga in it, is left out of the library unless the user shows hidden categories. */
    val isHidden: Boolean
        get() = !isSystemCategory && (flags and HIDDEN_FLAG) != 0L
    // SY <--

    companion object {
        const val UNCATEGORIZED_ID = 0L

        // SY -->

        /** Stored in [flags] beside the library sort bits (0b0111_1100), so it is backed up and synced with them. */
        const val HIDDEN_FLAG = 0b1000_0000L
        // SY <--
    }
}
