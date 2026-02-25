package com.vatra.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter

enum class CaseEnum {
    NOMINATIVE,
    GENITIVE,
    VOCATIVE
}

enum class NumberEnum {
    SINGULAR,
    PLURAL
}

enum class Gender {
    MASCULINE,
    FEMININE,
    NEUTER
}

@Entity(tableName = "nouns")
data class Noun(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val forms: Map<CaseEnum, Map<NumberEnum, String>>,
    val gender: Gender,
    val exampleSentences: List<String> // We will need a TypeConverter for this
)
