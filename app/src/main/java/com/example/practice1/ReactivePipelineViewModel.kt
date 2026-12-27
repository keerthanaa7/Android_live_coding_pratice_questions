package com.example.practice1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class ConflateUiState(
    val lastProduced: Int = 0,
    val lastConsumed: Int = 0,
    val errorMessage: String? = null
)

class ReactivePipelineViewModel(
    private val repository: NumberRepository = NumberRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConflateUiState())
    val uiState: StateFlow<ConflateUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getRawNumbersFlow()
                // 1. Data Processing: track fast production
                .onEach { produced ->
                    _uiState.value = _uiState.value.copy(lastProduced = produced)
                }
                // 2. Backpressure: drop intermediate items during slow consumption
                .conflate()
                // 3. State Refinement: ignore duplicate emissions
                .distinctUntilChanged()
                // 4. Error Boundary: catch upstream errors safely
                .catch { e ->
                    _uiState.value = _uiState.value.copy(errorMessage = "Pipeline Error: ${e.localizedMessage}")
                }
                // 5. Thread Dispatching: run upstream production on IO thread
                .flowOn(Dispatchers.IO)
                .collect { consumed ->
                    delay(500) // Slow consumer delay (500ms)
                    _uiState.value = _uiState.value.copy(lastConsumed = consumed)
                }
        }
    }
}
