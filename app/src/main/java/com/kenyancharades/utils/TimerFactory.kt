package com.kenyancharades.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerFactory {

    private var job: Job? = null
    private val _timeLeft = MutableStateFlow(0)
    val timeLeft: StateFlow<Int> = _timeLeft.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var onTimeUp: (() -> Unit)? = null

    fun start(scope: CoroutineScope, seconds: Int, onTimeUp: () -> Unit) {
        cancel()
        this.onTimeUp = onTimeUp
        _timeLeft.value = seconds
        _isRunning.value = true

        job = scope.launch {
            while (_timeLeft.value > 0) {
                delay(1000)
                _timeLeft.value = (_timeLeft.value - 1).coerceAtLeast(0)
            }
            _isRunning.value = false
            onTimeUp()
        }
    }

    fun stop() {
        job?.cancel()
        _isRunning.value = false
    }

    fun pause() {
        job?.cancel()
        _isRunning.value = false
    }

    fun resume(scope: CoroutineScope) {
        if (_timeLeft.value > 0) {
            _isRunning.value = true
            job = scope.launch {
                while (_timeLeft.value > 0) {
                    delay(1000)
                    _timeLeft.value = (_timeLeft.value - 1).coerceAtLeast(0)
                }
                _isRunning.value = false
                onTimeUp?.invoke()
            }
        }
    }

    fun addTime(seconds: Int) {
        _timeLeft.value = (_timeLeft.value + seconds).coerceAtLeast(0)
    }

    fun subtractTime(seconds: Int) {
        _timeLeft.value = (_timeLeft.value - seconds).coerceAtLeast(0)
    }

    fun cancel() {
        job?.cancel()
        job = null
        _isRunning.value = false
    }
}
