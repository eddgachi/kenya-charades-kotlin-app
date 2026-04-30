package com.kenyancharades.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun StealPromptOverlay(
    navController: NavController,
    viewModel: RoundViewModel = hiltViewModel()
) {
    val roundState by viewModel.roundState.collectAsState()
    var stealTimeLeft by remember { mutableIntStateOf(10) }
    var answered by remember { mutableStateOf(false) }

    val stealState = roundState as? com.kenyancharades.domain.model.RoundState.StealOpportunity

    LaunchedEffect(stealState) {
        if (stealState != null) {
            for (i in 10 downTo 1) {
                stealTimeLeft = i
                delay(1000)
            }
            if (!answered) {
                // Time's up - end round
                viewModel.confirmSteal(false)
                navController.navigate("round_summary") {
                    popUpTo("match_dashboard")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            Surface(
                modifier = Modifier.size(80.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MidnightBase
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "⚡", fontSize = 40.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "STEAL",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = ShillingGold
            )

            Text(
                text = "Opportunity!",
                color = ShillingGold.copy(alpha = 0.8f),
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // The team name
            val teamName = stealState?.stealingTeam?.name ?: "Opponent"
            Text(
                text = teamName,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Text(
                text = "Can you name it?",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Last word
            val lastWord = stealState?.lastWord?.text ?: ""
            Surface(
                color = DarkSurface,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = lastWord,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Timer
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MidnightBase.copy(alpha = 0.8f)
                ) {}
                Text(
                    text = "%02d".format(stealTimeLeft),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (stealTimeLeft <= 3) HotRed else ShillingGold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Seconds Left",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Wrong button
                Button(
                    onClick = {
                        answered = true
                        viewModel.confirmSteal(false)
                        navController.navigate("round_summary") {
                            popUpTo("match_dashboard")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✕", fontSize = 28.sp, color = HotRed)
                        Text("WRONG", fontSize = 12.sp, color = HotRed)
                    }
                }

                // Correct button
                Button(
                    onClick = {
                        answered = true
                        viewModel.confirmSteal(true)
                        navController.navigate("round_summary") {
                            popUpTo("match_dashboard")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KenyaGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✓", fontSize = 28.sp, color = Color.White)
                        Text("CORRECT", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}
