package com.kenyancharades.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import com.kenyancharades.ui.viewmodels.MatchViewModel
import com.kenyancharades.ui.theme.*

private val teamColors = listOf(Color(0xFFBF0000), Color(0xFF006B3C), Color(0xFFF5A623), Color(0xFF4A90D9))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamSetupScreen(
    navController: NavController,
    viewModel: MatchViewModel = hiltViewModel()
) {
    var teamNames by remember { mutableStateOf(listOf("Simba", "Chui")) }
    var showError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Team Setup", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightBase,
                    titleContentColor = OffWhite
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MidnightBase)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                item {
                    Text(
                        text = "Add your teams",
                        color = OffWhite.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                itemsIndexed(teamNames) { index, name ->
                    val color = teamColors[index % teamColors.size]
                    TeamInputField(
                        index = index,
                        name = name,
                        color = color,
                        canRemove = teamNames.size > 2,
                        onNameChange = { newName ->
                            teamNames = teamNames.toMutableList().apply { set(index, newName) }
                        },
                        onRemove = {
                            teamNames = teamNames.toMutableList().apply { removeAt(index) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    if (teamNames.size < 4) {
                        Surface(
                            onClick = { teamNames = teamNames + "" },
                            color = Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFAD8882).copy(alpha = 0.5f))
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("+", color = Color(0xFFAD8882), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Add Team",
                                    color = Color(0xFFAD8882),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    if (teamNames.size < 2) {
                        Text(
                            "Need at least 2 teams",
                            color = KenyaRed,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (showError) {
                        Text(
                            "Please enter at least 2 valid team names",
                            color = HotRed,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        )
                    }
                }

                // Bottom spacer for the fixed button
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }

            // Fixed bottom button
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = MidnightBase,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = {
                        if (teamNames.size >= 2 && teamNames.all { it.isNotBlank() }) {
                            viewModel.setupTeams(teamNames)
                            navController.navigate("difficulty_select")
                        } else {
                            showError = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KenyaRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "START GAME",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamInputField(
    index: Int,
    name: String,
    color: Color,
    canRemove: Boolean,
    onNameChange: (String) -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        color = DarkSurface,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Color dot
            Surface(
                modifier = Modifier.size(12.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = color
            ) {}

            Spacer(modifier = Modifier.width(12.dp))

            // Label + input
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Team ${index + 1}",
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                TextField(
                    value = name,
                    onValueChange = onNameChange,
                    textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        cursorColor = color,
                        focusedIndicatorColor = color.copy(alpha = 0.5f),
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Remove button
            AnimatedVisibility(
                visible = canRemove,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(onClick = onRemove) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Remove Team ${index + 1}",
                        tint = Color(0xFFAD8882)
                    )
                }
            }
        }
    }
}