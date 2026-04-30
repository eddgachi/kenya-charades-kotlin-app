package com.kenyancharades.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.kenyancharades.utils.TiltDetector
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalibrationViewModel @Inject constructor(
    val tiltDetector: TiltDetector
) : ViewModel()

@Composable
fun CalibrationScreen(
    onCalibrated: () -> Unit,
    viewModel: CalibrationViewModel = hiltViewModel()
) {
    val tiltDetector = viewModel.tiltDetector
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