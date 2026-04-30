package com.kenyancharades.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.ui.theme.*

data class DifficultyConfig(
    val name: String,
    val description: String,
    val timer: Int,
    val stealEnabled: Boolean,
    val wrongPenalty: Boolean,
    val wordTypes: String,
    val emoji: String,
    val color: Color,
    val difficulty: Difficulty
)

val difficultyModes = listOf(
    DifficultyConfig(
        "Kids", "Easy & fun for all ages", 90, false, false,
        "Easy words only", "🧒", Color(0xFF81D99F), Difficulty.EASY
    ),
    DifficultyConfig(
        "Family", "Great for mixed company", 60, false, false,
        "Easy + Medium words", "👨‍👩‍👧‍👦", Color(0xFFFFB955), Difficulty.MEDIUM
    ),
    DifficultyConfig(
        "Party", "Standard charades rules", 60, true, true,
        "All words", "🎉", Color(0xFFBF0000), Difficulty.MEDIUM
    ),
    DifficultyConfig(
        "Savage", "For the brave", 30, true, true,
        "Hard words only", "🔥", Color(0xFF1C1917), Difficulty.HARD
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultySelectScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Difficulty", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightBase,
                    titleContentColor = OffWhite
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Choose your challenge level",
                color = OffWhite.copy(alpha = 0.6f),
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            difficultyModes.forEach { mode ->
                DifficultyCard(
                    config = mode,
                    onClick = {
                        navController.navigate("match_dashboard/${mode.difficulty.name}") {
                            popUpTo("team_setup") { inclusive = true }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun DifficultyCard(
    config: DifficultyConfig,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = config.color.copy(alpha = 0.15f)),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(config.color.copy(alpha = 0.3f))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = config.color
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = config.emoji, fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = config.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Badge(text = "${config.timer}s", color = config.color)
                    Badge(text = if (config.stealEnabled) "Steal ON" else "No Steal", color = config.color)
                    if (config.wrongPenalty) {
                        Badge(text = "Penalty", color = HotRed)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = config.wordTypes,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }

            Text(text = "›", color = Color.White, fontSize = 24.sp)
        }
    }
}

@Composable
fun Badge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
