package com.kenyancharades.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kenyancharades.ui.viewmodels.MatchViewModel
import com.kenyancharades.ui.theme.HotRed
import com.kenyancharades.ui.theme.KenyaRed


@Composable
fun TeamSetupScreen(
    navController: NavController,
    viewModel: MatchViewModel = hiltViewModel()
) {
    var teamNames by remember { mutableStateOf(listOf("Simba", "Chui")) }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Team Setup", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        teamNames.forEachIndexed { index, name ->
            OutlinedTextField(
                value = name,
                onValueChange = { newName ->
                    teamNames = teamNames.toMutableList().apply { set(index, newName) }
                },
                label = { Text("Team ${index + 1}") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (teamNames.size < 4) {
            Button(onClick = { teamNames = teamNames + "" }) {
                Text("+ Add Team")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (teamNames.size < 2) {
            Text("Need at least 2 teams", color = KenyaRed)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (teamNames.size >= 2 && teamNames.all { it.isNotBlank() }) {
                    viewModel.setupTeams(teamNames)
                    navController.navigate("match_dashboard")
                } else {
                    showError = true
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = KenyaRed)
        ) {
            Text("START GAME")
        }

        if (showError) {
            Text("Please enter at least 2 valid team names", color = HotRed)
        }
    }
}