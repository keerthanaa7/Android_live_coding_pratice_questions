package com.example.practice1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

data class ConflateUiState(
    val lastConsumed: Int = 0,
    val errorMessage: String? = null
)

class ReactivePipelineViewModel(
    private val repository: NumberRepository = NumberRepository()
) : ViewModel() {

    companion object {
        private const val TAG = "ConflatePipelineDemo"
    }

    val uiState: StateFlow<ConflateUiState> = repository.getRawNumbersFlow()
        .onEach { produced ->
            Log.d(TAG, "⚡ Produced #$produced")
        }
        .conflate()
        .distinctUntilChanged()
        .map { consumed ->
            delay(500)
            Log.d(TAG, "🐢 Consumed (Latest) #$consumed")
            ConflateUiState(lastConsumed = consumed)
        }
        .catch { e ->
            Log.e(TAG, "❌ Error: ${e.localizedMessage}")
            emit(ConflateUiState(errorMessage = "Pipeline Error: ${e.localizedMessage}"))
        }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ConflateUiState()
        )
}
