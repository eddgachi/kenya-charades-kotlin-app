package com.kenyancharades.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kenyancharades.data.repository.MatchRepository
import com.kenyancharades.domain.model.Match
import com.kenyancharades.domain.model.RoundRecord
import com.kenyancharades.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    matchId: String,
    viewModel: MatchDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(matchId) {
        viewModel.loadMatch(matchId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Match Details", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightBase,
                    titleContentColor = OffWhite
                )
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = KenyaRed)
                }
            }
            state.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.error ?: "Unknown error", color = Color.White)
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    item {
                        Text(
                            text = "Match",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        state.match?.let { match ->
                            Text(
                                text = "${match.difficulty} · ${formatDate(match.startTime)}",
                                color = OffWhite.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                            if (match.winningTeam.isNotEmpty()) {
                                Text(
                                    text = "Winner: ${match.winningTeam}",
                                    color = ShillingGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Rounds",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (state.rounds.isEmpty()) {
                        item {
                            Text(
                                "No rounds recorded",
                                color = OffWhite.copy(alpha = 0.4f),
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    }

                    items(state.rounds) { round ->
                        RoundDetailCard(round)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundDetailCard(round: RoundRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(round.teamName, color = Color.White, fontWeight = FontWeight.Bold)
                Text("+${round.pointsEarned} pts", color = KenyaGreen, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("✅ ${round.correct}", color = KenyaGreen, fontSize = 12.sp)
                Text("❌ ${round.wrong}", color = HotRed, fontSize = 12.sp)
                Text("⏩ ${round.skipped}", color = ShillingGold, fontSize = 12.sp)
                if (round.stealEarned) {
                    Text("⚡ Steal", color = ShillingGold, fontSize = 12.sp)
                }
            }
            Text(
                text = "🔥 Streak: ${round.longestStreak} · ⏱ ${round.roundDurationSeconds}s",
                color = OffWhite.copy(alpha = 0.4f),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

data class MatchDetailState(
    val isLoading: Boolean = true,
    val match: Match? = null,
    val rounds: List<RoundRecord> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    private val matchRepository: MatchRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MatchDetailState())
    val state: StateFlow<MatchDetailState> = _state.asStateFlow()

    fun loadMatch(matchId: String) {
        viewModelScope.launch {
            _state.value = MatchDetailState(isLoading = true)
            try {
                // Load match from the flow
                matchRepository.getAllMatches().collect { matches ->
                    val match = matches.find { it.matchId == matchId }
                    if (match != null) {
                        val rounds = matchRepository.getRoundsForMatch(matchId)
                        _state.value = MatchDetailState(
                            isLoading = false,
                            match = match,
                            rounds = rounds
                        )
                    } else {
                        _state.value = MatchDetailState(
                            isLoading = false,
                            error = "Match not found"
                        )
                    }
                    return@collect
                }
            } catch (e: Exception) {
                _state.value = MatchDetailState(
                    isLoading = false,
                    error = e.message ?: "Error loading match"
                )
            }
        }
    }
}