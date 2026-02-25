package com.vatra.content

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vatra.data.AppDatabase
import com.vatra.data.Lesson
import com.vatra.data.Noun
import com.vatra.data.Verb
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ContentLoader(private val context: Context) {

    fun loadInitialContent() {
        CoroutineScope(Dispatchers.IO).launch {
            loadNouns()
            loadVerbs()
            loadLessons()
        }
    }

    private suspend fun loadNouns() {
        val nounJson = context.assets.open("nouns.json").bufferedReader().use { it.readText() }
        val nounListType = object : TypeToken<List<Noun>>() {}.type
        val nouns: List<Noun> = Gson().fromJson(nounJson, nounListType)

        val database = AppDatabase.getDatabase(context)
        val nounDao = database.nounDao()
        nouns.forEach { noun ->
            nounDao.insert(noun)
        }
    }

    private suspend fun loadVerbs() {
        val verbJson = context.assets.open("verbs.json").bufferedReader().use { it.readText() }
        val verbListType = object : TypeToken<List<Verb>>() {}.type
        val verbs: List<Verb> = Gson().fromJson(verbJson, verbListType)

        val database = AppDatabase.getDatabase(context)
        val verbDao = database.verbDao()
        verbs.forEach { verb ->
            verbDao.insert(verb)
        }
    }

    private suspend fun loadLessons() {
        val lessonJson = context.assets.open("lessons.json").bufferedReader().use { it.readText() }
        val lessonListType = object : TypeToken<List<Lesson>>() {}.type
        val lessons: List<Lesson> = Gson().fromJson(lessonJson, lessonListType)

        val database = AppDatabase.getDatabase(context)
        val lessonDao = database.lessonDao()
        lessons.forEach { lesson ->
            lessonDao.insert(lesson)
        }
    }
}
