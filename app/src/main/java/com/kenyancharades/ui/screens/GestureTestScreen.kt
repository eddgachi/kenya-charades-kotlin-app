package com.kenyancharades.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kenyancharades.utils.TiltDetector
import com.kenyancharades.utils.TiltGesture

@Composable
fun GestureTestScreen(tiltDetector: TiltDetector) {
    var lastGesture by remember { mutableStateOf<TiltGesture?>(null) }
    LaunchedEffect(Unit) {
        tiltDetector.startListening()
        tiltDetector.gestureEvents.collect { gesture ->
            lastGesture = gesture
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Last Gesture: ${lastGesture?.javaClass?.simpleName ?: "None"}", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))
        Text("Tilt your head to test", style = MaterialTheme.typography.bodyLarge)
        Button(onClick = { tiltDetector.startCalibration() }) {
            Text("Recalibrate")
        }
    }
}
