package com.example.practice1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

// Persistent UI State (StateFlow)
data class FlowPatternsUiState(
    val count: Int = 0,
    val lastAction: String = "No action yet"
)

// One-time UI Events (SharedFlow) with multiple distinct actions
sealed interface FlowPatternsEvent {
    data class ShowToast(val message: String) : FlowPatternsEvent
    data class NavigateToDetail(val postId: String) : FlowPatternsEvent
    data class ShowSnackbar(val text: String) : FlowPatternsEvent
}

class FlowPatternsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FlowPatternsUiState())
    val uiState: StateFlow<FlowPatternsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<FlowPatternsEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<FlowPatternsEvent> = _events.asSharedFlow()

    // 1. Thread-safe atomic update using .update { }
    fun incrementWithUpdate() {
        _uiState.update { current ->
            current.copy(
                count = current.count + 1,
                lastAction = "StateFlow updated via .update { }"
            )
        }
    }

    // 2. Direct assignment using .value (Simple assignment, but prone to race conditions if modified concurrently)
    fun incrementWithValue() {
        val current = _uiState.value
        _uiState.value = current.copy(
            count = current.count + 1,
            lastAction = "StateFlow updated via direct .value ="
        )
    }

    // 3. Suspending emit() for critical one-time events (Navigation, Toast)
    fun triggerNavigationEvent(postId: String) {
        viewModelScope.launch {
            _events.emit(FlowPatternsEvent.NavigateToDetail(postId))
        }
    }

    fun triggerToastEvent(msg: String) {
        viewModelScope.launch {
            _events.emit(FlowPatternsEvent.ShowToast(msg))
        }
    }

    // 4. Non-blocking tryEmit() for fast/sensor events (returns false if buffer is full)
    fun triggerSnackbarEvent(msg: String) {
        val accepted = _events.tryEmit(FlowPatternsEvent.ShowSnackbar(msg))
        _uiState.update { current ->
            current.copy(lastAction = "tryEmit accepted=$accepted for Snackbar")
        }
    }

    // 5. Simulate buffer overflow: fills 1-slot buffer rapidly without yielding, so Event #2 drops (secondResult = false)
    fun simulateBufferOverflow() {
        val firstResult = _events.tryEmit(FlowPatternsEvent.ShowSnackbar("Event #1 (Buffer filled)"))
        val secondResult = _events.tryEmit(FlowPatternsEvent.ShowSnackbar("Event #2 (Overflow dropped)"))

        _uiState.update { current ->
            current.copy(lastAction = "Overflow Demo -> Event #1: $firstResult, Event #2: $secondResult")
        }
    }

    // 6. Simulate consumed events: sends Event #1, yields so UI consumes it, then Event #2 also succeeds (secondResult = true)!
    fun simulateConsumedEvents() {
        viewModelScope.launch {
            val firstResult = _events.tryEmit(FlowPatternsEvent.ShowSnackbar("Event #1 (Consumed)"))
            
            // Yield execution to allow UI collector to process Event #1 and free up buffer space
            yield()

            val secondResult = _events.tryEmit(FlowPatternsEvent.ShowSnackbar("Event #2 (Accepted!)"))

            _uiState.update { current ->
                current.copy(lastAction = "Consumed Demo -> Event #1: $firstResult, Event #2: $secondResult")
            }
        }
    }
}
