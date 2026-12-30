/**
 * Buffer Pipeline Demo (Background Processor)
 * - Operator: .buffer(10)
 * - What it does: Queues emitted values in a concurrent coroutine so a slow consumer doesn't block the fast producer,
 *   delivering all items sequentially without dropping data.
 */
package com.example.practice1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class BufferPipelineViewModel(
    private val repository: BufferRepository = BufferRepository()
) : ViewModel() {

    companion object {
        private const val TAG = "BufferPipelineDemo"
    }

    init {
        // Pure background pipeline: Producer -> Buffer -> Slow Consumer (Logger / DB) -> Logcat
        repository.getBufferNumbersFlow()
            .onEach { produced ->
                Log.d(TAG, "⚡ Fast Producer Emitted: #$produced")
            }
            .buffer(10) // Safety net for backpressure
            .onEach { consumed ->
                delay(300) // Simulate slow consumer (Room DB / Server sync)
                Log.d(TAG, "🐢 Slow Consumer Processed: #$consumed")
            }
            .catch { e ->
                Log.e(TAG, "❌ Pipeline Error: ${e.localizedMessage}")
            }
            .flowOn(Dispatchers.IO)
            .launchIn(viewModelScope) // Runs silently in the background without exposing UI state
    }
}
