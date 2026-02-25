package com.vatra.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LessonType {
    NOUN,
    VERB
}

@Entity(tableName = "lessons")
data class Lesson(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val lessonType: LessonType,
    val wordIds: List<Long>
)
