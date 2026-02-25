package com.vatra.data

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@ProvidedTypeConverter
class Converters {
    @TypeConverter
    fun fromGender(gender: Gender): String = gender.name

    @TypeConverter
    fun toGender(gender: String): Gender = Gender.valueOf(gender)

    @TypeConverter
    fun fromForms(forms: Map<CaseEnum, Map<NumberEnum, String>>): String {
        return Gson().toJson(forms)
    }

    @TypeConverter
    fun toForms(formsJson: String): Map<CaseEnum, Map<NumberEnum, String>> {
        val type = object : TypeToken<Map<CaseEnum, Map<NumberEnum, String>>>() {}.type
        return Gson().fromJson(formsJson, type)
    }

    @TypeConverter
    fun fromLongList(list: List<Long>): String {
        return Gson().toJson(list)
    }

    @TypeConverter
    fun toLongList(listJson: String): List<Long> {
        val type = object : TypeToken<List<Long>>() {}.type
        return Gson().fromJson(listJson, type)
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String {
        return Gson().toJson(list)
    }

    @TypeConverter
    fun toStringList(listJson: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(listJson, type)
    }

    @TypeConverter
    fun fromConjugations(conjugations: Map<Person, Map<NumberEnum, String>>): String {
        return Gson().toJson(conjugations)
    }

    @TypeConverter
    fun toConjugations(conjugationsJson: String): Map<Person, Map<NumberEnum, String>> {
        val type = object : TypeToken<Map<Person, Map<NumberEnum, String>>>() {}.type
        return Gson().fromJson(conjugationsJson, type)
    }
}
