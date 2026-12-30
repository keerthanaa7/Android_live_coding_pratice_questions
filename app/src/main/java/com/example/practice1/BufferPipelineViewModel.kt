package com.example.practice1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

data class BufferUiState(
    val lastConsumed: Int = 0,
    val errorMessage: String? = null
)

class BufferPipelineViewModel(
    private val repository: BufferRepository = BufferRepository()
) : ViewModel() {

    companion object {
        private const val TAG = "BufferPipelineDemo"
    }

    val uiState: StateFlow<BufferUiState> = repository.getBufferNumbersFlow()
        .onEach { produced ->
            Log.d(TAG, "⚡ Produced #$produced")
        }
        .buffer(10)
        .map { consumed ->
            delay(300)
            Log.d(TAG, "🐢 Consumed #$consumed")
            BufferUiState(lastConsumed = consumed)
        }
        .catch { e ->
            Log.e(TAG, "❌ Error: ${e.localizedMessage}")
            emit(BufferUiState(errorMessage = "Pipeline Error: ${e.localizedMessage}"))
        }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BufferUiState()
        )
}
