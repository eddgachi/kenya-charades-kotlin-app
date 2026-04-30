package com.kenyancharades.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.kenyancharades.ui.theme.*

data class CategoryItem(
    val name: String,
    val emoji: String,
    val color: Color,
    val route: String
)

val categories = listOf(
    CategoryItem("Kenyan Celebrities", "🎬", Color(0xFFBF0000), "celebrities"),
    CategoryItem("Kenyan Foods", "🍖", Color(0xFF006B3C), "foods"),
    CategoryItem("Kenyan Slang & Sheng", "🗣️", Color(0xFF8E44AD), "slang"),
    CategoryItem("Kenyan Counties & Places", "📍", Color(0xFF1C1917), "places"),
    CategoryItem("Kenyan Music & Songs", "🎵", Color(0xFF0052CC), "music"),
    CategoryItem("Kenyan Football", "⚽", Color(0xFF008000), "football"),
    CategoryItem("Matatu Culture", "🚌", Color(0xFFF5A623), "matatu"),
    CategoryItem("Kenyan TV Shows", "📺", Color(0xFFCC0000), "tv"),
    CategoryItem("Movies & Series", "🎥", Color(0xFF333333), "movies"),
    CategoryItem("Animals & Nature", "🐾", Color(0xFF006B3C), "animals"),
    CategoryItem("Actions & Verbs", "🏃", Color(0xFF4A90D9), "actions"),
    CategoryItem("Random Mix", "🎲", Color(0xFFF5A623), "random"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySelectScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pick a Category", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightBase,
                    titleContentColor = OffWhite
                )
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { category ->
                CategoryCard(
                    name = category.name,
                    emoji = category.emoji,
                    color = category.color,
                    onClick = {
                        val encodedName = java.net.URLEncoder.encode(category.name, "UTF-8")
                        navController.navigate("pre_round_briefing/$encodedName/EASY")
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryCard(
    name: String,
    emoji: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, fontSize = 36.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
