package com.kenyancharades.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.navigation.NavController
import com.kenyancharades.data.repository.SettingsRepository
import com.kenyancharades.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TutorialViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _isFirstLaunch = MutableStateFlow(true)
    val isFirstLaunch: StateFlow<Boolean> = _isFirstLaunch.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.hasCompletedTutorial().collect { completed ->
                _isFirstLaunch.value = !completed
            }
        }
    }

    fun markTutorialComplete() {
        viewModelScope.launch {
            settingsRepository.setTutorialCompleted(true)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialScreen(
    navController: NavController,
    viewModel: TutorialViewModel = hiltViewModel()
) {
    val isFirstLaunch by viewModel.isFirstLaunch.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Signal Guide", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightBase,
                    titleContentColor = OffWhite
                ),
                navigationIcon = {
                    if (!isFirstLaunch) (@androidx.compose.runtime.Composable {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Text("←", color = OffWhite, fontSize = 20.sp)
                        }
                    }) else null
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MidnightBase)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                item {
                    Text(
                        "Master the Signals",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Use these signals to help your team guess the word without speaking",
                        color = OffWhite.copy(alpha = 0.6f),
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                signalItems.forEach { signal ->
                    item {
                        SignalCard(signal)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            if (isFirstLaunch) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBase,
                    shadowElevation = 8.dp
                ) {
                    Button(
                        onClick = {
                            viewModel.markTutorialComplete()
                            navController.navigate("home") {
                                popUpTo("tutorial") { inclusive = true }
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
                            "GOT IT! LET'S PLAY",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

data class Signal(val icon: String, val title: String, val description: String)

val signalItems = listOf(
    Signal("✌️", "Number of Words", "Hold up fingers to indicate how many words are in the answer."),
    Signal("📏", "Longer Word", "Stretch hands apart to signal 'make it longer'."),
    Signal("🤏", "Shorter Word", "Bring thumb and index finger close together for 'shorter'."),
    Signal("👂", "Sounds Like", "Tug your earlobe to indicate the word sounds like what you're acting out."),
    Signal("🔄", "Keep Going", "Roll your hands in a circular motion to say 'you are close.'"),
    Signal("🎬", "Movie / Film", "Pretend to crank an old-fashioned movie camera."),
    Signal("🎵", "Song / Music", "Pretend to sing into a microphone or play a guitar."),
    Signal("🔢", "Syllables", "Tap fingers on your wrist to show how many syllables."),
    Signal("💡", "Think Different", "Tap your temple to suggest thinking of another word."),
    Signal("🖐️", "How Many Words?", "Hold up fingers for each word in the answer.")
)

@Composable
fun SignalCard(signal: Signal) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = signal.icon, fontSize = 36.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = signal.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = signal.description,
                    color = OffWhite.copy(alpha = 0.6f),
                    fontSize = 13.sp
                )
            }
        }
    }
}