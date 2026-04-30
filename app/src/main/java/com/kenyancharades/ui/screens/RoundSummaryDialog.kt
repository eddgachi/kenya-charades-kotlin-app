package com.kenyancharades.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kenyancharades.domain.model.RoundState
import com.kenyancharades.domain.model.WordAttempt
import com.kenyancharades.domain.model.WordOutcome
import com.kenyancharades.ui.theme.*
import com.kenyancharades.ui.viewmodels.RoundViewModel

@Composable
fun RoundSummaryDialog(
    navController: NavController,
    viewModel: RoundViewModel = hiltViewModel()
) {
    val roundState by viewModel.roundState.collectAsState()
    val summary = (roundState as? RoundState.Ended)?.summary

    if (summary == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No summary available", color = Color.White)
        }
        LaunchedEffect(Unit) {
            navController.popBackStack()
        }
        return
    }

    var showWords by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = {}) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier.padding(0.dp)
            ) {
                // Header
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBase
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ROUND OVER",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = summary.teamName,
                            color = OffWhite.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    // Score highlight
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+${summary.pointsEarned}",
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = KenyaGreen
                            )
                            Text(
                                text = "Total Round Points",
                                color = OffWhite.copy(alpha = 0.5f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBox("✅", "${summary.correct}", "Correct", KenyaGreen, Modifier.weight(1f))
                        StatBox("❌", "${summary.wrong}", "Wrong", HotRed, Modifier.weight(1f))
                        StatBox("⏩", "${summary.skipped}", "Skipped", ShillingGold, Modifier.weight(1f))
                        StatBox("🔥", "${summary.longestStreak}", "Streak", KenyaRed, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // View words toggle
                    Surface(
                        onClick = { showWords = !showWords },
                        color = MidnightBase,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "VIEW WORDS",
                                color = OffWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                if (showWords) "▲" else "▼",
                                color = OffWhite.copy(alpha = 0.5f)
                            )
                        }
                    }

                    // Word list
                    if (showWords) {
                        Spacer(modifier = Modifier.height(8.dp))
                        summary.wordsAttempted.forEach { attempt ->
                            WordAttemptRow(attempt)
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Next team button
                    Button(
                        onClick = {
                            navController.navigate("match_dashboard") {
                                popUpTo("match_dashboard") { inclusive = true }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KenyaRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "NEXT TEAM →",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(emoji: String, value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(MidnightBase, RoundedCornerShape(8.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 20.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(label, color = color, fontSize = 9.sp)
        }
    }
}

@Composable
private fun WordAttemptRow(attempt: WordAttempt) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            attempt.word,
            color = OffWhite,
            fontSize = 14.sp
        )
        Text(
            when (attempt.outcome) {
                WordOutcome.CORRECT -> "✅"
                WordOutcome.WRONG -> "❌"
                WordOutcome.SKIPPED -> "⏩"
                WordOutcome.NEAR_HIT -> "💛"
            },
            fontSize = 16.sp
        )
    }
}
