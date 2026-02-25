package com.vatra.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Person {
    FIRST,
    SECOND,
    THIRD
}

@Entity(tableName = "verbs")
data class Verb(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val infinitive: String,
    // Person -> Number -> Form
    val presentIndicative: Map<Person, Map<NumberEnum, String>>,
    val exampleSentences: List<String>
)
