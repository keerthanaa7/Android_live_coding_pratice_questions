package com.example.practice1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.launch

data class ConflateUiState(
    val lastProduced: Int = 0,
    val lastConsumed: Int = 0
)

class ReactivePipelineViewModel(
    private val repository: NumberRepository = NumberRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConflateUiState())
    val uiState: StateFlow<ConflateUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getRawNumbersFlow()
                .conflate()
                .collect { value ->
                    _uiState.value = _uiState.value.copy(lastProduced = value)
                    delay(500)
                    _uiState.value = _uiState.value.copy(lastConsumed = value)
                }
        }
    }
}
