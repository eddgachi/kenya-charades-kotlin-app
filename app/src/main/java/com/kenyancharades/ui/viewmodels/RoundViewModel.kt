package com.kenyancharades.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.kenyancharades.data.repository.SettingsRepository
import com.kenyancharades.data.repository.WordRepository
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.domain.model.RoundState
import com.kenyancharades.domain.model.RoundSummary
import com.kenyancharades.domain.model.Team
import com.kenyancharades.domain.model.Word
import com.kenyancharades.domain.model.WordAttempt
import com.kenyancharades.domain.model.WordOutcome
import com.kenyancharades.utils.TiltDetector
import com.kenyancharades.utils.TiltGesture
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoundViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val wordRepository: WordRepository,
    val tiltDetector: TiltDetector,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _roundState = MutableStateFlow<RoundState>(RoundState.Idle)
    val roundState: StateFlow<RoundState> = _roundState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    // Round result to be read after round ends
    private val _roundResult = MutableStateFlow<RoundResult?>(null)
    val roundResult: StateFlow<RoundResult?> = _roundResult.asStateFlow()

    private var currentTeam: Team? = null
    private var category: String? = null
    private var difficulty: Difficulty? = null
    private var wordQueue = mutableListOf<Word>()
    private var currentWordIndex = 0
    private var currentStreak = 0
    private var longestStreak = 0
    private var correctCount = 0
    private var wrongCount = 0
    private var skippedCount = 0
    private var nearHitCount = 0
    private var pointsThisRound = 0
    private val wordsAttempted = mutableListOf<WordAttempt>()

    private var timerJob: Job? = null
    private var timeLeft = 0
    private var totalDuration = 0
    private var stealEarnedThisRound = false

    private val timerDuration = settingsRepository.getTimerDuration()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 60)
    private val skipPenaltyEnabled = settingsRepository.isSkipPenaltyEnabled()
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    private val skipPenaltySeconds = settingsRepository.getSkipPenaltySeconds()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 5)
    private val stealEnabled = settingsRepository.isStealEnabled()
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)
    private val stealTimerDuration = settingsRepository.getStealTimerDuration()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 10)
    private val vibrationEnabled = settingsRepository.isVibrationEnabled()
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        tiltDetector.setScope(viewModelScope)
    }

    fun setCurrentTeam(team: Team) {
        this.currentTeam = team
    }

    fun startRound(team: Team, category: String, difficulty: Difficulty) {
        this.currentTeam = team
        this.category = category
        this.difficulty = difficulty
        _roundState.value = RoundState.PreRound

        viewModelScope.launch {
            wordQueue = wordRepository.getRandomWords(category, difficulty, 30).toMutableList()
            currentWordIndex = 0
            resetCounters()
            delay(3000)
            startActiveRound()
        }
    }

    private fun startActiveRound() {
        if (wordQueue.isEmpty()) {
            endRoundNormally()
            return
        }
        totalDuration = timerDuration.value
        timeLeft = totalDuration
        _roundState.value = RoundState.Active(
            currentWord = wordQueue.getOrElse(currentWordIndex) { wordQueue.last() },
            timeLeft = timeLeft,
            correctCount = correctCount,
            wrongCount = wrongCount,
            skippedCount = skippedCount,
            nearHitCount = nearHitCount,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            pointsThisRound = pointsThisRound
        )

        startTimer()
        startGestureListening()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (timeLeft > 0 && _roundState.value is RoundState.Active) {
                delay(1000)
                timeLeft--
                val currentState = _roundState.value
                if (currentState is RoundState.Active) {
                    _roundState.value = currentState.copy(timeLeft = timeLeft)
                }
            }
            if (timeLeft == 0 && _roundState.value is RoundState.Active) {
                endRoundDueToTimeout()
            }
        }
    }

    private fun startGestureListening() {
        viewModelScope.launch {
            tiltDetector.gestureEvents.collect { gesture ->
                handleGesture(gesture)
            }
        }
    }

    fun handleGesture(gesture: TiltGesture) {
        val state = _roundState.value
        if (state !is RoundState.Active) return

        when (gesture) {
            TiltGesture.Up -> handleCorrect()
            TiltGesture.Down -> handleWrong()
            TiltGesture.Left -> handleSkip()
            is TiltGesture.NearHitCombo -> handleNearHit()
            else -> return
        }
        vibrate()

        val newState = (_roundState.value as RoundState.Active).copy(
            currentWord = wordQueue.getOrElse(currentWordIndex) { wordQueue.last() },
            correctCount = correctCount,
            wrongCount = wrongCount,
            skippedCount = skippedCount,
            nearHitCount = nearHitCount,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            pointsThisRound = pointsThisRound
        )
        _roundState.value = newState
    }

    fun handleCorrect() {
        val word = wordQueue.getOrNull(currentWordIndex) ?: return
        wordsAttempted.add(WordAttempt(word.text, WordOutcome.CORRECT))
        viewModelScope.launch {
            wordRepository.recordWordOutcome(word.id, true)
        }
        correctCount++
        pointsThisRound++
        currentStreak++
        if (currentStreak > longestStreak) longestStreak = currentStreak
        moveToNextWord()
    }

    fun handleWrong() {
        val word = wordQueue.getOrNull(currentWordIndex) ?: return
        wordsAttempted.add(WordAttempt(word.text, WordOutcome.WRONG))
        viewModelScope.launch {
            wordRepository.recordWordOutcome(word.id, false)
        }
        wrongCount++
        currentStreak = 0
        moveToNextWord()
    }

    fun handleSkip() {
        val word = wordQueue.getOrNull(currentWordIndex) ?: return
        wordsAttempted.add(WordAttempt(word.text, WordOutcome.SKIPPED))
        viewModelScope.launch {
            wordRepository.recordWordOutcome(word.id, false)
        }
        skippedCount++
        currentStreak = 0
        if (skipPenaltyEnabled.value) {
            timeLeft = (timeLeft - skipPenaltySeconds.value).coerceAtLeast(0)
            if (timeLeft == 0) endRoundDueToTimeout()
        }
        moveToNextWord()
    }

    fun handleNearHit() {
        val word = wordQueue.getOrNull(currentWordIndex) ?: return
        wordsAttempted.add(WordAttempt(word.text, WordOutcome.NEAR_HIT))
        nearHitCount++
        moveToNextWord()
    }

    private fun moveToNextWord() {
        currentWordIndex++
        if (currentWordIndex >= wordQueue.size) {
            endRoundNormally()
        }
    }

    private fun endRoundNormally() {
        timerJob?.cancel()
        tiltDetector.stopListening()
        val summary = RoundSummary(
            teamName = currentTeam?.name ?: "",
            correct = correctCount,
            wrong = wrongCount,
            skipped = skippedCount,
            nearHits = nearHitCount,
            longestStreak = longestStreak,
            pointsEarned = pointsThisRound,
            wordsAttempted = wordsAttempted.toList()
        )
        _roundState.value = RoundState.Ended(summary)
        _roundResult.value = RoundResult(
            summary = summary,
            team = currentTeam,
            duration = totalDuration - timeLeft,
            stealEarned = stealEarnedThisRound
        )
    }

    private fun endRoundDueToTimeout() {
        tiltDetector.stopListening()
        if (stealEnabled.value) {
            _roundState.value = RoundState.StealOpportunity(
                stealingTeam = Team("", "Opponent", 0),
                lastWord = wordQueue.getOrNull(currentWordIndex) ?: Word(text = "", category = "", pack = "", difficulty = Difficulty.EASY, wordCount = 0),
                timeLeft = stealTimerDuration.value
            )
        } else {
            endRoundNormally()
        }
    }

    fun confirmSteal(correct: Boolean) {
        stealEarnedThisRound = correct
        if (correct) pointsThisRound++
        endRoundNormally()
    }

    fun endRoundManually() {
        timerJob?.cancel()
        tiltDetector.stopListening()
        endRoundNormally()
    }

    private fun resetCounters() {
        correctCount = 0
        wrongCount = 0
        skippedCount = 0
        nearHitCount = 0
        currentStreak = 0
        longestStreak = 0
        pointsThisRound = 0
        stealEarnedThisRound = false
        wordsAttempted.clear()
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        if (!vibrationEnabled.value) return
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(50)
        }
    }

    fun resetRound() {
        timerJob?.cancel()
        tiltDetector.stopListening()
        resetCounters()
        _roundState.value = RoundState.Idle
        _roundResult.value = null
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        tiltDetector.stopListening()
    }
}

data class RoundResult(
    val summary: RoundSummary,
    val team: Team?,
    val duration: Int,
    val stealEarned: Boolean
)