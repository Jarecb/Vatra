package com.vatra.navigation

import com.vatra.data.LessonType
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object LessonRouteBuilder {
    const val QUIZ_ROUTE_PATTERN = "quiz/{lessonType}/{wordIds}"
    const val GRAMMAR_SENTINEL_ROUTE_PATTERN = "grammar_sentinel?sentence={sentence}"

    fun quizRoute(lessonType: LessonType, wordIds: List<Long>): String {
        val encodedWordIds = encode("[${wordIds.joinToString(",")}]")
        return "quiz/${lessonType.name}/$encodedWordIds"
    }

    fun grammarSentinelRoute(sentence: String): String =
        "grammar_sentinel?sentence=${encode(sentence)}"

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20")
}
