package com.kenyancharades.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kenyancharades.utils.TiltDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CalibrationScreen(
    onCalibrated: () -> Unit,
    tiltDetector: TiltDetector
) {
    var calibrationState by remember { mutableStateOf("Press Calibrate and hold phone still on forehead") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Calibrate Head Position", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))
        Text(calibrationState)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = {
            tiltDetector.startCalibration()
            calibrationState = "Calibrating... hold still"
            // Auto-stop after 2 seconds for demo, but ideally use a timer
            CoroutineScope(Dispatchers.Main).launch {
                delay(2000)
                tiltDetector.stopCalibration()
                calibrationState = "Calibrated! Ready"
                onCalibrated()
            }
        }) {
            Text("Start Calibration")
        }
    }
}