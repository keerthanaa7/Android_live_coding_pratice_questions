/**
 * Conflate Pipeline Demo (Background Processor)
 * - Operator: .conflate()
 * - What it does: Overwrites unconsumed buffered values with the newest emission so a slow consumer always
 *   receives only the latest value, dropping intermediate old emissions.
 */
package com.example.practice1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class ReactivePipelineViewModel(
    private val repository: NumberRepository = NumberRepository()
) : ViewModel() {

    companion object {
        private const val TAG = "ConflatePipelineDemo"
    }

    init {
        // Pure background pipeline: Producer -> Conflate -> Slow Consumer -> Logcat
        repository.getRawNumbersFlow()
            .onEach { produced ->
                Log.d(TAG, "⚡ Fast Producer Emitted: #$produced")
            }
            .conflate() // Drops intermediate items, keeps latest
            .distinctUntilChanged()
            .onEach { consumed ->
                delay(500) // Simulate slow consumer
                Log.d(TAG, "🐢 Slow Consumer Processed (Latest): #$consumed")
            }
            .catch { e ->
                Log.e(TAG, "❌ Pipeline Error: ${e.localizedMessage}")
            }
            .flowOn(Dispatchers.IO)
            .launchIn(viewModelScope) // Runs silently in the background without exposing UI state
    }
}
