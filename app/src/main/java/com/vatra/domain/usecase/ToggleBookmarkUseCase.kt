package com.vatra.domain.usecase

interface BookmarkRepository {
    suspend fun isBookmarked(wordId: Long): Boolean

    suspend fun setBookmarked(wordId: Long, bookmarked: Boolean)
}

class ToggleBookmarkUseCase(private val repository: BookmarkRepository) {
    suspend operator fun invoke(wordId: Long): Boolean {
        val bookmarked = !repository.isBookmarked(wordId)
        repository.setBookmarked(wordId, bookmarked)
        return bookmarked
    }
}
