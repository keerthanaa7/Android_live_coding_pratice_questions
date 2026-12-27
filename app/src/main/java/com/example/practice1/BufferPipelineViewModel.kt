package com.example.practice1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class BufferUiState(
    val lastProduced: Int = 0,
    val lastConsumed: Int = 0,
    val errorMessage: String? = null
)

class BufferPipelineViewModel(
    private val repository: BufferRepository = BufferRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BufferUiState())
    val uiState: StateFlow<BufferUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getBufferNumbersFlow()
                // 1. Data Processing: track fast production
                .onEach { produced ->
                    _uiState.value = _uiState.value.copy(lastProduced = produced)
                }
                // 2. Backpressure: buffer emissions without dropping items (unlike conflate)
                .buffer(10)
                // 3. Error Boundary: catch upstream errors safely
                .catch { e ->
                    _uiState.value = _uiState.value.copy(errorMessage = "Pipeline Error: ${e.localizedMessage}")
                }
                // 4. Thread Dispatching: run upstream production/buffering on IO thread
                .flowOn(Dispatchers.IO)
                .collect { consumed ->
                    delay(300) // Slow consumer delay (300ms)
                    _uiState.value = _uiState.value.copy(lastConsumed = consumed)
                }
        }
    }
}
