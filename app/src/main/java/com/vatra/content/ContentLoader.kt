package com.vatra.content

import android.content.Context
import com.vatra.data.AppDatabase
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
        val nouns = ContentMapper().mapNouns(nounJson).map { it.toEntity() }

        val database = AppDatabase.getDatabase(context)
        val nounDao = database.nounDao()
        nouns.forEach { noun ->
            nounDao.insert(noun)
        }
    }

    private suspend fun loadVerbs() {
        val verbJson = context.assets.open("verbs.json").bufferedReader().use { it.readText() }
        val verbs = ContentMapper().mapVerbs(verbJson).map { it.toEntity() }

        val database = AppDatabase.getDatabase(context)
        val verbDao = database.verbDao()
        verbs.forEach { verb ->
            verbDao.insert(verb)
        }
    }

    private suspend fun loadLessons() {
        val lessonJson = context.assets.open("lessons.json").bufferedReader().use { it.readText() }
        val lessons = ContentMapper().mapLessons(lessonJson).map { it.toEntity() }

        val database = AppDatabase.getDatabase(context)
        val lessonDao = database.lessonDao()
        lessons.forEach { lesson ->
            lessonDao.insert(lesson)
        }
    }
}
