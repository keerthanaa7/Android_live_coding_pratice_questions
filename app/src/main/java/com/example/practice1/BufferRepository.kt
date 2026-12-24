package com.example.practice1

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class BufferRepository {
    // Fast Producer: Emits numbers 1..20 every 100ms
    fun getBufferNumbersFlow(): Flow<Int> = flow {
        for (i in 1..200) {
            delay(100) // Fast producer (every 100ms)
            emit(i)
        }
    }
}
