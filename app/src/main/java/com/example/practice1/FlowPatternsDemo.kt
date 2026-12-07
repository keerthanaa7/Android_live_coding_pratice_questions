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

data class FlowPatternsUiState(
    val count: Int = 0,
    val lastAction: String = "No action yet"
)

sealed interface FlowPatternsEvent {
    data class Message(val value: String) : FlowPatternsEvent
}

class FlowPatternsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FlowPatternsUiState())
    val uiState: StateFlow<FlowPatternsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<FlowPatternsEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<FlowPatternsEvent> = _events.asSharedFlow()

    fun incrementWithUpdate() {
        _uiState.update { current ->
            current.copy(
                count = current.count + 1,
                lastAction = "StateFlow updated with .update"
            )
        }
    }

    fun sendWithEmit() {
        viewModelScope.launch {
            _events.emit(FlowPatternsEvent.Message("emit() sent event for count=${_uiState.value.count}"))
        }
    }

    fun sendWithTryEmit() {
        val accepted = _events.tryEmit(
            FlowPatternsEvent.Message("tryEmit() sent event for count=${_uiState.value.count}")
        )
        _uiState.update { current ->
            current.copy(lastAction = "tryEmit accepted=$accepted")
        }
    }
}
