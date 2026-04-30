package com.kenyancharades.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kenyancharades.ui.theme.*
import com.kenyancharades.ui.viewmodels.MatchViewModel
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ConfettiParticle(
    var x: Float,
    var y: Float,
    val speed: Float,
    val angle: Float,
    val size: Float,
    val color: Color,
    var rotation: Float,
    val rotationSpeed: Float
)

@Composable
fun WinnerScreen(
    navController: NavController,
    viewModel: MatchViewModel = hiltViewModel()
) {
    val teams by viewModel.teams.collectAsState()
    val sortedTeams = teams.sortedByDescending { it.score }

    // Confetti animation
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val particles = remember {
        val colors = listOf(KenyaRed, KenyaGreen, Color.Black, ShillingGold, SkyBlue, KenyaRed.copy(alpha = 0.7f))
        List(50) {
            ConfettiParticle(
                x = Random.nextFloat() * 1000f,
                y = -Random.nextFloat() * 200f - 50f,
                speed = Random.nextFloat() * 3f + 1f,
                angle = Random.nextFloat() * 20f - 10f,
                size = Random.nextFloat() * 10f + 4f,
                color = colors[Random.nextInt(colors.size)],
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = Random.nextFloat() * 5f + 2f
            )
        }
    }
    val animValue by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )

    // Update particles each frame
    LaunchedEffect(animValue) {
        particles.forEach { p ->
            p.y += p.speed
            p.x += sin(p.angle) * 0.5f
            p.rotation += p.rotationSpeed
            if (p.y > 1200f) {
                p.y = -50f
                p.x = Random.nextFloat() * 1000f
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBase)
    ) {
        // Confetti Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                rotate(p.rotation, pivot = Offset(p.x, p.y)) {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(p.x, p.y),
                        size = androidx.compose.ui.geometry.Size(p.size, p.size * 0.6f)
                    )
                }
            }
        }

        // Background gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            KenyaRed.copy(alpha = 0.1f),
                            KenyaGreen.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Trophy
            Text(text = "🏆", fontSize = 100.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // Champion label
            Surface(
                color = ShillingGold.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "CHAMPIONS",
                    color = ShillingGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 4.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Winning team name
            val winner = sortedTeams.firstOrNull()
            Text(
                text = winner?.name?.uppercase() ?: "TEAM",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = ShillingGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Scoreboard
            Surface(
                color = DarkSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    sortedTeams.forEachIndexed { index, team ->
                        val isWinner = index == 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(32.dp),
                                    shape = MaterialTheme.shapes.extraLarge,
                                    color = if (isWinner) ShillingGold else MidnightBase
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            color = if (isWinner) MidnightBase else OffWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = team.name,
                                    color = if (isWinner) ShillingGold else OffWhite,
                                    fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 18.sp
                                )
                            }
                            Text(
                                text = "${team.score} pts",
                                color = if (isWinner) ShillingGold else OffWhite.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        if (index < sortedTeams.size - 1) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action buttons
            Button(
                onClick = {
                    viewModel.resetMatch()
                    navController.navigate("team_setup") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KenyaRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "NEW GAME",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    viewModel.resetMatch()
                    navController.navigate("team_setup") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = KenyaRed)
            ) {
                Text(
                    "REMATCH",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
