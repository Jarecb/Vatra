package com.vatra.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.gson.Gson
import com.vatra.composables.ConversationScreen
import com.vatra.composables.CourseScreen
import com.vatra.composables.CratimaScreen
import com.vatra.composables.DictionaryScreen
import com.vatra.composables.GrammarSentinelScreen
import com.vatra.composables.HomeScreen
import com.vatra.composables.LessonScreen
import com.vatra.composables.QuizScreen
import com.vatra.composables.SpeechRecognitionScreen
import com.vatra.data.LessonType

object NavGraph {
    const val HOME_SCREEN = "home"
    const val COURSE_SCREEN = "course"
    const val LESSON_SCREEN = "lesson/{lessonId}"
    const val QUIZ_SCREEN = LessonRouteBuilder.QUIZ_ROUTE_PATTERN
    const val GRAMMAR_SENTINEL_SCREEN = LessonRouteBuilder.GRAMMAR_SENTINEL_ROUTE_PATTERN
    const val PRONUNCIATION_SCREEN = "pronunciation"
    const val CRATIMA_LAB_SCREEN = "cratima_lab"
    const val DICTIONARY_SCREEN = "dictionary"
    const val CONVERSATION_SCREEN = "conversation"

    @Composable
    fun Build(navController: NavHostController) {
        NavHost(
            navController = navController,
            startDestination = HOME_SCREEN,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(HOME_SCREEN) {
                HomeScreen(navController = navController)
            }
            composable(COURSE_SCREEN) {
                CourseScreen(navController = navController)
            }
            composable(
                route = LESSON_SCREEN,
                arguments = listOf(navArgument("lessonId") { type = NavType.LongType })
            ) { backStackEntry ->
                val lessonId = backStackEntry.arguments?.getLong("lessonId") ?: 0L
                LessonScreen(navController = navController, lessonId = lessonId)
            }
            composable(
                route = QUIZ_SCREEN,
                arguments = listOf(
                    navArgument("lessonType") { type = NavType.StringType },
                    navArgument("wordIds") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val lessonType = LessonType.valueOf(backStackEntry.arguments?.getString("lessonType") ?: "NOUN")
                val wordIdsJson = backStackEntry.arguments?.getString("wordIds") ?: "[]"
                val wordIds = Gson().fromJson(wordIdsJson, Array<Long>::class.java).toList()
                QuizScreen(navController = navController, lessonType = lessonType, wordIds = wordIds)
            }
            composable(
                route = GRAMMAR_SENTINEL_SCREEN,
                arguments = listOf(navArgument("sentence") { nullable = true })
            ) { backStackEntry ->
                val sentence = backStackEntry.arguments?.getString("sentence")
                GrammarSentinelScreen(navController = navController, sentence = sentence)
            }
            composable(PRONUNCIATION_SCREEN) {
                SpeechRecognitionScreen(navController = navController)
            }
            composable(CRATIMA_LAB_SCREEN) {
                CratimaScreen(navController = navController)
            }
            composable(DICTIONARY_SCREEN) {
                DictionaryScreen(navController = navController)
            }
            composable(CONVERSATION_SCREEN) {
                ConversationScreen(navController = navController)
            }
        }
    }
}
