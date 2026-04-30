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
import androidx.navigation.NavController
import com.kenyancharades.ui.navigation.Screen
import com.kenyancharades.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "KENYAN CHARADES",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        letterSpacing = 4.sp,
                        color = KenyaRed
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBase),
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Text("⚙️", fontSize = 20.sp)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MidnightBase),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Decorative flag colors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color.Black))
                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(KenyaRed))
                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(KenyaGreen))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Hero section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Head-Tilt Edition",
                    fontSize = 14.sp,
                    color = OffWhite.copy(alpha = 0.6f),
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Flag color accents
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(Color.Black, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(8.dp).background(KenyaRed, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(8.dp).background(KenyaGreen, RoundedCornerShape(4.dp)))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // New Game button (primary CTA)
            Button(
                onClick = { navController.navigate(Screen.TeamSetup.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KenyaRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "NEW GAME",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Secondary buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryNavButton(
                    icon = "📜",
                    text = "HISTORY",
                    onClick = { navController.navigate(Screen.History.route) }
                )
                SecondaryNavButton(
                    icon = "✏️",
                    text = "CUSTOM WORDS",
                    onClick = { navController.navigate("custom_words") }
                )
                SecondaryNavButton(
                    icon = "⚙️",
                    text = "SETTINGS",
                    onClick = { navController.navigate(Screen.Settings.route) }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Footer tagline
            Text(
                text = "One phone. Zero shame. All Kenyan.",
                color = OffWhite.copy(alpha = 0.4f),
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
}

@Composable
private fun SecondaryNavButton(
    icon: String,
    text: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = DarkSurface,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = icon, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = text,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Text(text = "›", color = OffWhite.copy(alpha = 0.3f), fontSize = 20.sp)
        }
    }
}