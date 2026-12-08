package com.vatra.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class CulturalModule(val title: String, val description: String)

val culturalModules = listOf(
    CulturalModule("Navigating a Piață", "Learn how to buy fresh produce and interact with vendors at a Romanian market."),
    CulturalModule("Understanding Dor", "Explore the deep meaning of this untranslatable word for longing and yearning."),
    CulturalModule("The Art of Refusal", "Master the polite way to decline a third helping of sarmale from a Romanian grandmother.")
)

@Composable
fun CulturalModulesScreen(onModuleClick: (CulturalModule) -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Cultural Modules", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(32.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(culturalModules) { module ->
                CulturalModuleCard(module = module, onClick = { onModuleClick(module) })
            }
        }
    }
}

@Composable
fun CulturalModuleCard(module: CulturalModule, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = module.title, fontSize = 20.sp)
            Text(text = module.description, fontSize = 16.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CulturalModulesScreenPreview() {
    CulturalModulesScreen()
}
