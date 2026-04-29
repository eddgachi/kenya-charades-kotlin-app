package com.kenyancharades.ui.viewmodels
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kenyancharades.data.repository.SettingsRepository
import com.kenyancharades.data.repository.WordRepository
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.domain.model.RoundState
import com.kenyancharades.domain.model.RoundSummary
import com.kenyancharades.domain.model.Team
import com.kenyancharades.domain.model.Word
import com.kenyancharades.domain.model.WordAttempt
import com.kenyancharades.domain.model.WordOutcome
import com.kenyancharades.domain.repository.TeamRepository
import com.kenyancharades.utils.TiltDetector
import com.kenyancharades.utils.TiltGesture
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class RoundViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val tiltDetector: TiltDetector,
    private val settingsRepository: SettingsRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _roundState = MutableStateFlow<RoundState>(RoundState.Idle)
    val roundState: StateFlow<RoundState> = _roundState.asStateFlow()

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

    fun startRound(team: Team, category: String, difficulty: Difficulty) {
        this.currentTeam = team
        this.category = category
        this.difficulty = difficulty
        _roundState.value = RoundState.PreRound

        // Load words asynchronously
        viewModelScope.launch {
            wordQueue = wordRepository.getRandomWords(category, difficulty, 30).toMutableList()
            currentWordIndex = 0
            resetCounters()
            // After pre-round delay (3 seconds), start active round
            delay(3000)
            startActiveRound()
        }
    }

    private fun startActiveRound() {
        timeLeft = settingsRepository.getTimerDuration() // default 60
        _roundState.value = RoundState.Active(
            currentWord = wordQueue[currentWordIndex],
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

    private fun handleGesture(gesture: TiltGesture) {
        val state = _roundState.value
        if (state !is RoundState.Active) return

        when (gesture) {
            TiltGesture.Up -> handleCorrect()
            TiltGesture.Down -> handleWrong()
            TiltGesture.Left -> handleSkip()
            is TiltGesture.NearHitCombo -> handleNearHit()
            else -> return
        }

        // Update UI with new word or counters
        val newState = (_roundState.value as RoundState.Active).copy(
            currentWord = wordQueue[currentWordIndex],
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

    private fun handleCorrect() {
        val word = wordQueue[currentWordIndex]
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

    private fun handleWrong() {
        val word = wordQueue[currentWordIndex]
        wordsAttempted.add(WordAttempt(word.text, WordOutcome.WRONG))
        viewModelScope.launch {
            wordRepository.recordWordOutcome(word.id, false)
        }
        wrongCount++
        currentStreak = 0
        moveToNextWord()
    }

    private fun handleSkip() {
        val word = wordQueue[currentWordIndex]
        wordsAttempted.add(WordAttempt(word.text, WordOutcome.SKIPPED))
        viewModelScope.launch {
            wordRepository.recordWordOutcome(word.id, false)
        }
        skippedCount++
        currentStreak = 0
        moveToNextWord()
    }

    private fun handleNearHit() {
        val word = wordQueue[currentWordIndex]
        wordsAttempted.add(WordAttempt(word.text, WordOutcome.NEAR_HIT))
        nearHitCount++
        // No score change, streak unaffected
        moveToNextWord()
    }

    private fun moveToNextWord() {
        currentWordIndex++
        if (currentWordIndex >= wordQueue.size) {
            // Ran out of words – end round early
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
    }

    private fun endRoundDueToTimeout() {
        tiltDetector.stopListening()
        // If steal mechanic enabled, transition to steal opportunity
        if (settingsRepository.isStealEnabled()) {
            // Show steal prompt – will be handled in UI
            _roundState.value = RoundState.StealOpportunity(
                stealingTeam = getNextTeam(), // need matchViewModel to provide next team
                lastWord = wordQueue[currentWordIndex],
                timeLeft = settingsRepository.getStealTimerDuration()
            )
        } else {
            endRoundNormally()
        }
    }

    private fun getNextTeam(): Team {
        // This should be passed from MatchViewModel – we'll handle via navigation arguments
        return Team("", "Opponent", 0)
    }

    fun confirmSteal(correct: Boolean) {
        if (correct) {
            // Award point to stealing team
            pointsThisRound++
            // Update summary accordingly
        }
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
        wordsAttempted.clear()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        tiltDetector.stopListening()
    }
}