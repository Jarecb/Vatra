package com.vatra.data

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "word_progress",
    primaryKeys = ["userId", "nounId"],
    foreignKeys = [
        ForeignKey(
            entity = Noun::class,
            parentColumns = ["id"],
            childColumns = ["nounId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WordProgress(
    val userId: Long, // To support multiple users in the future
    val nounId: Long,
    val correctAnswers: Int = 0,
    val totalAnswers: Int = 0,
    val lastReviewed: Long = System.currentTimeMillis(),
    val nextReview: Long = System.currentTimeMillis(),
    val easeFactor: Float = 2.5f
)
