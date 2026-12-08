package com.vatra.ui

import android.appwidget.AppWidgetManager
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vatra.data.CaseEnum
import java.io.InputStreamReader

// Data class to represent a word and its case variations
data class WordEntry(val word: String, val variations: Map<CaseEnum, String>)

// The Glance App Widget
object WordOfTheDayWidget : GlanceAppWidget() {

    private const val TAG = "WordOfTheDayWidget"

    override suspend fun provideGlance(context: Context, appWidgetId: GlanceId) {
        val wordOfTheDay = getRandomWord(context)
        provideContent {
            WordOfTheDayContent(wordOfTheDay)
        }
    }
    
    // Helper function to load words from JSON
    private fun loadWordsFromJson(context: Context): List<WordEntry> {
        return try {
            val inputStream = context.assets.open("words.json")
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<List<WordEntry>>() {}.type
            Gson().fromJson(reader, type)
        } catch (e: Exception) {
            Log.e(TAG, "Error loading words from JSON: ${e.message}", e)
            emptyList()
        }
    }

    // Function to get a random word of the day
    fun getRandomWord(context: Context): WordEntry? {
        val words = loadWordsFromJson(context)
        return if (words.isNotEmpty()) {
            words.random()
        } else {
            null
        }
    }
}

// Define the Widget Receiver which is the entry point for the widget
class WordOfTheDayWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = WordOfTheDayWidget

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)

        // TODO: This is not how you update a Glance widget. You need to use a Worker.
    }
}

@Composable
fun WordOfTheDayContent(wordEntry: WordEntry?) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        if (wordEntry != null) {
            Text(text = "Word of the Day", fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = wordEntry.word, fontSize = 32.sp, color = androidx.compose.ui.graphics.Color.Blue)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Case Variations:", fontSize = 18.sp)
            wordEntry.variations.forEach { (case, variation) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "${case.name}: ", fontSize = 16.sp)
                    Text(text = variation, fontSize = 16.sp, color = androidx.compose.ui.graphics.Color.Gray)
                }
            }
        } else {
            Text("Loading word...", fontSize = 20.sp)
        }
    }
}

// Preview function for the Composable content
@Composable
fun PreviewWordOfTheDayContent() {
    val sampleWord = WordEntry("fată", mapOf(
        CaseEnum.NOMINATIVE to "fată",
        CaseEnum.GENITIVE to "fetei",
        CaseEnum.VOCATIVE to "fată"
    ))
    WordOfTheDayContent(wordEntry = sampleWord)
}
