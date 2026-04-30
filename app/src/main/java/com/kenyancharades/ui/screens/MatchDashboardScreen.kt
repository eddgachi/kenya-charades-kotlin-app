package com.kenyancharades.ui.screens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.domain.model.Team
import com.kenyancharades.ui.theme.DarkSurface
import com.kenyancharades.ui.theme.KenyaGreen
import com.kenyancharades.ui.theme.KenyaRed
import com.kenyancharades.ui.theme.MidnightBase
import com.kenyancharades.ui.viewmodels.MatchViewModel

@Composable
fun MatchDashboardScreen(
    navController: NavController,
    difficulty: String = "MEDIUM",
    viewModel: MatchViewModel = hiltViewModel()
) {
    val teams by viewModel.teams.collectAsState()
    val currentTeam by viewModel.currentTeam.collectAsState()
    val selectedDifficulty = remember { Difficulty.valueOf(difficulty) }

    Scaffold(topBar = { KenyanCharadesTopBar() }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Turn indicator
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = KenyaGreen.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "🎯 ${currentTeam?.name?.uppercase()}'s TURN TO ACT",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Score cards
            teams.forEach { team ->
                ScoreCard(team = team, onScoreChange = { delta ->
                    viewModel.adjustScore(team.id, delta)
                })
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action buttons
            Button(
                onClick = { navController.navigate("category_select") },
                colors = ButtonDefaults.buttonColors(containerColor = KenyaRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("START ROUND", style = MaterialTheme.typography.titleLarge)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { navController.navigate("team_setup") }, modifier = Modifier.weight(1f)) {
                    Text("EDIT TEAMS")
                }
                OutlinedButton(onClick = { navController.navigate("settings") }, modifier = Modifier.weight(1f)) {
                    Text("SETTINGS")
                }
            }
        }
    }
}

@Composable
fun ScoreCard(team: Team, onScoreChange: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(team.name, style = MaterialTheme.typography.titleMedium)
                Text("Score", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onScoreChange(-1) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }
                Text("${team.score}", style = MaterialTheme.typography.displaySmall)
                IconButton(onClick = { onScoreChange(1) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KenyanCharadesTopBar() {
    TopAppBar(
        title = { Text("KENYAN CHARADES", style = MaterialTheme.typography.titleLarge) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBase)
    )
}