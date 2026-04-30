package com.kenyancharades.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.kenyancharades.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settingsState by viewModel.settingsState.collectAsState()

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("Gameplay", style = MaterialTheme.typography.headlineSmall) }
        item {
            SliderSetting(
                label = "Tilt Sensitivity",
                value = settingsState.tiltThreshold,
                valueRange = 15f..35f,
                onValueChange = { viewModel.updateTiltThreshold(it) },
                valueText = "${settingsState.tiltThreshold.toInt()}°"
            )
        }
        item {
            SwitchSetting(
                label = "Wrong Penalty (-1 point)",
                checked = settingsState.wrongPenaltyEnabled,
                onCheckedChange = { viewModel.updateWrongPenalty(it) }
            )
        }
        item {
            SwitchSetting(
                label = "Skip Penalty",
                checked = settingsState.skipPenaltyEnabled,
                onCheckedChange = { viewModel.updateSkipPenalty(it) }
            )
        }
        if (settingsState.skipPenaltyEnabled) {
            item {
                SliderSetting(
                    label = "Skip Penalty Seconds",
                    value = settingsState.skipPenaltySeconds.toFloat(),
                    valueRange = 5f..15f,
                    onValueChange = { viewModel.updateSkipPenaltySeconds(it.toInt()) },
                    valueText = "${settingsState.skipPenaltySeconds}s"
                )
            }
        }
        item {
            SwitchSetting(
                label = "Steal Mechanic",
                checked = settingsState.stealEnabled,
                onCheckedChange = { viewModel.updateStealEnabled(it) }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item { Text("Audio & Haptics", style = MaterialTheme.typography.headlineSmall) }
        item {
            SwitchSetting(
                label = "Sound Effects",
                checked = settingsState.soundEnabled,
                onCheckedChange = { viewModel.updateSoundEnabled(it) }
            )
        }
        if (settingsState.soundEnabled) {
            item {
                SliderSetting(
                    label = "Volume",
                    value = settingsState.soundVolume.toFloat(),
                    valueRange = 0f..100f,
                    onValueChange = { viewModel.updateSoundVolume(it.toInt()) },
                    valueText = "${settingsState.soundVolume}%"
                )
            }
        }
        item {
            SwitchSetting(
                label = "Vibration on Tilt",
                checked = settingsState.vibrationEnabled,
                onCheckedChange = { viewModel.updateVibrationEnabled(it) }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item { Text("Display", style = MaterialTheme.typography.headlineSmall) }
        item {
            SliderSetting(
                label = "Word Font Size",
                value = settingsState.wordFontSize.toFloat(),
                valueRange = 32f..64f,
                onValueChange = { viewModel.updateWordFontSize(it.toInt()) },
                valueText = "${settingsState.wordFontSize}sp"
            )
        }
        item {
            SwitchSetting(
                label = "Keep Screen On (during rounds)",
                checked = settingsState.keepScreenOn,
                onCheckedChange = { viewModel.updateKeepScreenOn(it) }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item {
            Button(onClick = { navController.navigate("tutorial") }) {
                Text("How to Play / Signal Guide")
            }
        }
    }
}

@Composable
private fun SliderSetting(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    valueText: String
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(valueText, style = MaterialTheme.typography.bodyMedium)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SwitchSetting(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

data class SettingsState(
    val tiltThreshold: Float = 22f,
    val wrongPenaltyEnabled: Boolean = false,
    val skipPenaltyEnabled: Boolean = true,
    val skipPenaltySeconds: Int = 5,
    val stealEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val soundVolume: Int = 80,
    val vibrationEnabled: Boolean = true,
    val wordFontSize: Int = 48,
    val keepScreenOn: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository
) : ViewModel() {

    val settingsState: StateFlow<SettingsState> = combine(
        combine(
            settingsRepo.getTiltThreshold(),
            settingsRepo.isWrongPenaltyEnabled(),
            settingsRepo.isSkipPenaltyEnabled(),
            settingsRepo.getSkipPenaltySeconds(),
            settingsRepo.isStealEnabled()
        ) { threshold: Float, wrongPenalty: Boolean, skipPenalty: Boolean, skipSec: Int, steal: Boolean ->
            SettingsState(
                tiltThreshold = threshold,
                wrongPenaltyEnabled = wrongPenalty,
                skipPenaltyEnabled = skipPenalty,
                skipPenaltySeconds = skipSec,
                stealEnabled = steal
            )
        },
        combine(
            settingsRepo.isSoundEnabled(),
            settingsRepo.getSoundVolume(),
            settingsRepo.isVibrationEnabled(),
            settingsRepo.getWordFontSize(),
            settingsRepo.isKeepScreenOn()
        ) { sound: Boolean, volume: Int, vibe: Boolean, fontSize: Int, keepScreen: Boolean ->
            SettingsState(
                soundEnabled = sound,
                soundVolume = volume,
                vibrationEnabled = vibe,
                wordFontSize = fontSize,
                keepScreenOn = keepScreen
            )
        }
    ) { gameplay: SettingsState, audioDisplay: SettingsState ->
        gameplay.copy(
            soundEnabled = audioDisplay.soundEnabled,
            soundVolume = audioDisplay.soundVolume,
            vibrationEnabled = audioDisplay.vibrationEnabled,
            wordFontSize = audioDisplay.wordFontSize,
            keepScreenOn = audioDisplay.keepScreenOn
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsState())

    fun updateTiltThreshold(value: Float) = viewModelScope.launch { settingsRepo.setTiltThreshold(value) }
    fun updateWrongPenalty(enabled: Boolean) = viewModelScope.launch { settingsRepo.setWrongPenaltyEnabled(enabled) }
    fun updateSkipPenalty(enabled: Boolean) = viewModelScope.launch { settingsRepo.setSkipPenaltyEnabled(enabled) }
    fun updateSkipPenaltySeconds(seconds: Int) = viewModelScope.launch { settingsRepo.setSkipPenaltySeconds(seconds) }
    fun updateStealEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.setStealEnabled(enabled) }
    fun updateSoundEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.setSoundEnabled(enabled) }
    fun updateSoundVolume(volume: Int) = viewModelScope.launch { settingsRepo.setSoundVolume(volume) }
    fun updateVibrationEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.setVibrationEnabled(enabled) }
    fun updateWordFontSize(size: Int) = viewModelScope.launch { settingsRepo.setWordFontSize(size) }
    fun updateKeepScreenOn(enabled: Boolean) = viewModelScope.launch { settingsRepo.setKeepScreenOn(enabled) }
}
