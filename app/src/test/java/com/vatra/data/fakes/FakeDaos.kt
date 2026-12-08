package com.vatra.data.fakes

import com.vatra.data.Lesson
import com.vatra.data.LessonDao
import com.vatra.data.Noun
import com.vatra.data.NounDao
import com.vatra.data.Verb
import com.vatra.data.VerbDao
import com.vatra.data.WordProgress
import com.vatra.data.WordProgressDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeNounDao : NounDao {
    private val nouns = MutableStateFlow<Map<Long, Noun>>(emptyMap())

    override suspend fun insert(noun: Noun) {
        nouns.value = nouns.value + (noun.id to noun)
    }

    override fun getNoun(id: Long): Flow<Noun> {
        return nouns.map { map -> map[id] ?: throw IllegalArgumentException("Noun not found: $id") }
    }

    override fun getNouns(ids: List<Long>): Flow<List<Noun>> {
        return nouns.map { map -> ids.mapNotNull { map[it] } }
    }

    override fun searchNouns(query: String): Flow<List<Noun>> {
        return nouns.map { map ->
            map.values.filter { noun ->
                noun.forms.values.any { innerMap ->
                    innerMap.values.any { form -> form.contains(query, ignoreCase = true) }
                }
            }
        }
    }
}

class FakeVerbDao : VerbDao {
    private val verbs = MutableStateFlow<Map<Long, Verb>>(emptyMap())

    override suspend fun insert(verb: Verb) {
        verbs.value = verbs.value + (verb.id to verb)
    }

    override fun getVerb(id: Long): Flow<Verb> {
        return verbs.map { map -> map[id] ?: throw IllegalArgumentException("Verb not found: $id") }
    }

    override fun getVerbs(ids: List<Long>): Flow<List<Verb>> {
        return verbs.map { map -> ids.mapNotNull { map[it] } }
    }

    override fun searchVerbs(query: String): Flow<List<Verb>> {
        return verbs.map { map ->
            map.values.filter { verb ->
                verb.infinitive.contains(query, ignoreCase = true)
            }
        }
    }
}

class FakeWordProgressDao : WordProgressDao {
    private val progressList = MutableStateFlow<List<WordProgress>>(emptyList())

    override suspend fun upsert(wordProgress: WordProgress) {
        val current = progressList.value.toMutableList()
        val index = current.indexOfFirst { it.userId == wordProgress.userId && it.nounId == wordProgress.nounId }
        if (index >= 0) {
            current[index] = wordProgress
        } else {
            current.add(wordProgress)
        }
        progressList.value = current
    }

    override fun getProgressForUser(userId: Long): Flow<List<WordProgress>> {
        return progressList.map { list -> list.filter { it.userId == userId } }
    }

    override fun getDueForReview(userId: Long, currentTime: Long): Flow<List<WordProgress>> {
        return progressList.map { list ->
            list.filter { it.userId == userId && it.nextReview <= currentTime }
        }
    }
}

class FakeLessonDao : LessonDao {
    private val lessons = MutableStateFlow<Map<Long, Lesson>>(emptyMap())

    override suspend fun insert(lesson: Lesson) {
        lessons.value = lessons.value + (lesson.id to lesson)
    }

    override fun getAllLessons(): Flow<List<Lesson>> {
        return lessons.map { map -> map.values.toList() }
    }

    override fun getLesson(lessonId: Long): Flow<Lesson> {
        return lessons.map { map -> map[lessonId] ?: throw IllegalArgumentException("Lesson not found: $lessonId") }
    }
}
