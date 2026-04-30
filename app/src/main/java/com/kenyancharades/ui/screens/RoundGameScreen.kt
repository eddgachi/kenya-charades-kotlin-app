package com.kenyancharades.ui.screens

import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.kenyancharades.domain.model.RoundState
import com.kenyancharades.domain.model.Word
import com.kenyancharades.ui.theme.*
import com.kenyancharades.ui.viewmodels.RoundViewModel
import kotlinx.coroutines.delay

@Composable
fun RoundGameScreen(
    navController: NavController,
    viewModel: RoundViewModel = hiltViewModel()
) {
    val roundState by viewModel.roundState.collectAsState()
    val context = LocalContext.current
    var showFeedback by remember { mutableStateOf<String?>(null) }
    var showSignalGuide by remember { mutableStateOf(false) }

    // Keep screen on during round and force landscape
    LaunchedEffect(Unit) {
        val activity = context as? android.app.Activity
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
    }

    DisposableEffect(Unit) {
        onDispose {
            val activity = context as? android.app.Activity
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Listen for tilt gestures
    LaunchedEffect(Unit) {
        viewModel.tiltDetector
    }

    // Auto-check round state changes to handle Ended state without LaunchedEffect in composable
    val roundEnded = roundState is RoundState.Ended
    LaunchedEffect(roundEnded) {
        if (roundEnded) {
            navController.navigate("round_summary") {
                popUpTo("match_dashboard")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBase)
    ) {
        when (val state = roundState) {
            is RoundState.Idle -> {
                // If idle but we navigated here, start the round from briefing data
                Text("Loading round...", color = Color.White,
                    modifier = Modifier.align(Alignment.Center))
            }
            is RoundState.PreRound -> {
                PreRoundContent()
            }
            is RoundState.Active -> {
                ActiveRoundContent(
                    state = state,
                    onCorrect = { viewModel.handleCorrect() },
                    onWrong = { viewModel.handleWrong() },
                    onSkip = { viewModel.handleSkip() },
                    onEndRound = { viewModel.endRoundManually() },
                    onShowSignalGuide = { showSignalGuide = true },
                    feedback = showFeedback
                )
            }
            is RoundState.StealOpportunity -> {
                // Auto-navigate to steal prompt
                LaunchedEffect(Unit) {
                    navController.navigate("steal_prompt")
                }
            }
            is RoundState.Ended -> {
                // Navigate handled by LaunchedEffect above
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = KenyaRed)
                }
            }
        }

        // Feedback overlay
        showFeedback?.let { feedback ->
            FeedbackOverlay(feedback = feedback) {
                showFeedback = null
            }
        }

        // Signal guide overlay
        if (showSignalGuide) {
            SignalGuideOverlay(onDismiss = { showSignalGuide = false })
        }
    }
}

@Composable
private fun PreRoundContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KenyaRed)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🤫",
            fontSize = 72.sp
        )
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
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            text = "Getting ready...",
            fontSize = 18.sp,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun ActiveRoundContent(
    state: RoundState.Active,
    onCorrect: () -> Unit,
    onWrong: () -> Unit,
    onSkip: () -> Unit,
    onEndRound: () -> Unit,
    onShowSignalGuide: () -> Unit,
    feedback: String?
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Top HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .statusBarsPadding()
        ) {
            // Category badge and help button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Category badge
                Surface(
                    color = DarkSurface.copy(alpha = 0.8f),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Text(
                        text = " Kenyan Foods ",
                        color = OffWhite,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Help button
                IconButton(onClick = onShowSignalGuide) {
                    Icon(
                        Icons.Default.HelpOutline,
                        contentDescription = "Signal Guide",
                        tint = OffWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Timer
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularTimer(
                    timeLeft = state.timeLeft,
                    totalTime = 60,
                    modifier = Modifier.size(100.dp)
                )
            }
        }

        // Main word display
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            WordDisplay(word = state.currentWord)

            // Streak indicator
            if (state.currentStreak >= 3) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = ShillingGold.copy(alpha = 0.2f),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Text(
                        text = "🔥 ${state.currentStreak} in a row!",
                        color = ShillingGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mini score display
            Text(
                text = "✅ ${state.correctCount}  ❌ ${state.wrongCount}  ⏩ ${state.skippedCount}",
                color = OffWhite.copy(alpha = 0.5f),
                fontSize = 14.sp
            )
        }

        // Bottom controls - used by the phone operator (not the actor)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .navigationBarsPadding()
        ) {
            // Main action buttons: Correct / Wrong
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Correct
                Button(
                    onClick = onCorrect,
                    colors = ButtonDefaults.buttonColors(containerColor = KenyaGreen),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) {
                    Text("✅ CORRECT", color = Color.White, fontWeight = FontWeight.Bold)
                }
                // Wrong
                Button(
                    onClick = onWrong,
                    colors = ButtonDefaults.buttonColors(containerColor = HotRed),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) {
                    Text("❌ WRONG", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Secondary row: Pass and End Round
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSkip,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ShillingGold),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("⏩ SKIP", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onEndRound,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OffWhite),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("END ROUND", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WordDisplay(word: Word) {
    Text(
        text = word.text,
        fontSize = 48.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = TextAlign.Center,
        lineHeight = 56.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    )
}

@Composable
fun CircularTimer(
    timeLeft: Int,
    totalTime: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Progress circle
        val progress = timeLeft.toFloat() / totalTime.toFloat()
        val strokeWidth = 6.dp
        
        // Background circle
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = MaterialTheme.shapes.extraLarge,
            color = Color.Transparent
        ) {}

        Text(
            text = "%02d".format(timeLeft),
            color = if (timeLeft <= 10) HotRed else Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FeedbackOverlay(
    feedback: String,
    onDismiss: () -> Unit
) {
    LaunchedEffect(feedback) {
        delay(600)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = when (feedback) {
                "CORRECT" -> KenyaGreen
                "WRONG" -> HotRed
                "SKIPPED" -> ShillingGold
                else -> DarkSurface
            },
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text(
                text = feedback,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
fun SignalGuideOverlay(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Signal Guide",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDismiss) {
                    Text("Close", color = KenyaRed)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val signals = listOf(
                "🖐" to "How many words?" to "Hold up N fingers",
                "💪" to "Sounds like" to "Tap forearm",
                "✂️" to "Shorter" to "Rub fingers together",
                "↔️" to "Longer" to "Stretch hands apart",
                "🔄" to "Repeat" to "Circle wrist",
                "👂" to "Sounds like word" to "Touch ear",
                "🔢" to "Syllables" to "Tap N fingers on wrist",
                "💡" to "Think different" to "Tap temple"
            )

            signals.forEach { (iconAndTitle, description) ->
                val (icon, title) = iconAndTitle
                SignalItem(icon = icon, title = title, description = description)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SignalItem(icon: String, title: String, description: String) {
    Surface(
        color = DarkSurface,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, color = OffWhite, fontWeight = FontWeight.Bold)
                Text(description, color = OffWhite.copy(alpha = 0.6f), fontSize = 12.sp)
            }
        }
    }
}
