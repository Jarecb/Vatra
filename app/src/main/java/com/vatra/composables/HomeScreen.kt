package com.vatra.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vatra.navigation.NavGraph

@Composable
fun HomeScreen(navController: NavController) {
    LazyColumn(modifier = Modifier.padding(8.dp)) {
        item {
            FeatureCard(
                navController = navController,
                title = "Courses",
                description = "Learn new words and concepts.",
                icon = Icons.Default.MenuBook,
                route = NavGraph.COURSE_SCREEN
            )
        }
        item {
            FeatureCard(
                navController = navController,
                title = "Grammar Sentinel",
                description = "Check your grammar with AI.",
                icon = Icons.Default.Chat,
                route = "grammar_sentinel" // We will define this route later
            )
        }
        item {
            FeatureCard(
                navController = navController,
                title = "Pronunciation",
                description = "Practice your pronunciation.",
                icon = Icons.Default.RecordVoiceOver,
                route = "pronunciation" // We will define this route later
            )
        }
        item {
            FeatureCard(
                navController = navController,
                title = "Cratimă Lab",
                description = "Practice hyphenation.",
                icon = Icons.Default.Spellcheck,
                route = "cratima_lab" // We will define this route later
            )
        }
    }
}

@Composable
fun FeatureCard(
    navController: NavController,
    title: String,
    description: String,
    icon: ImageVector,
    route: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { navController.navigate(route) }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
