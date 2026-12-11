package com.vatra.navigation

import com.vatra.data.LessonType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class LessonRouteBuilderTest {
    @Test
    fun `builds noun quiz route with encoded word ids`() {
        assertEquals(
            "quiz/NOUN/%5B1%2C2%5D",
            LessonRouteBuilder.quizRoute(LessonType.NOUN, listOf(1L, 2L))
        )
    }

    @Test
    fun `builds verb quiz route with encoded word ids`() {
        assertEquals(
            "quiz/VERB/%5B3%5D",
            LessonRouteBuilder.quizRoute(LessonType.VERB, listOf(3L))
        )
    }

    @Test
    fun `grammar route safely encodes and round trips punctuation and Romanian diacritics`() {
        val sentence = "Știu că țestoasa merge? #2 & 50%!"
        val route = LessonRouteBuilder.grammarSentinelRoute(sentence)

        assertEquals(
            "grammar_sentinel?sentence=%C8%98tiu%20c%C4%83%20%C8%9Bestoasa%20merge%3F%20%232%20%26%2050%25%21",
            route
        )
        val encodedSentence = route.substringAfter("sentence=")
        assertEquals(sentence, URLDecoder.decode(encodedSentence, StandardCharsets.UTF_8))
    }
}
