package com.kenyancharades.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kenyancharades.ui.theme.*
import com.kenyancharades.ui.viewmodels.RoundViewModel
import kotlinx.coroutines.delay

@Composable
fun PreRoundBriefingScreen(
    navController: NavController,
    category: String,
    difficulty: String,
    viewModel: RoundViewModel = hiltViewModel()
) {
    var countdown by remember { mutableIntStateOf(3) }
    var showReadyButton by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        for (i in 3 downTo 1) {
            countdown = i
            delay(1000)
        }
        showReadyButton = true
        countdown = 0
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KenyaRed)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.1f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top: No Speaking banner
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(text = "🤫", fontSize = 72.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "NO SPEAKING",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Act Only!",
                    fontSize = 24.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.15f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = category.uppercase(),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            // Center: Countdown
            if (!showReadyButton) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(120.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$countdown",
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Bold,
                                color = KenyaRed
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Get ready to act!",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp
                    )
                }
            }

            // Bottom: Ready button
            if (showReadyButton) {
                Button(
                    onClick = {
                        // First start the round (loads words into viewmodel)
                        viewModel.startRound(
                            team = com.kenyancharades.domain.model.Team(
                                name = "Current Team",
                                color = 0xFF000000.toLong()
                            ),
                            category = category,
                            difficulty = try {
                                com.kenyancharades.domain.model.Difficulty.valueOf(difficulty)
                            } catch (e: IllegalArgumentException) {
                                com.kenyancharades.domain.model.Difficulty.EASY
                            }
                        )
                        // Navigate to game screen - it will see PreRound for 3s then auto-transition to Active
                        navController.navigate("round_game") {
                            popUpTo("match_dashboard")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkSurface
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "📱  Ready — Place Phone on Forehead",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
