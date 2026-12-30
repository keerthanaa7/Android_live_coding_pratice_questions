package com.example.practice1

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class NumberRepository {
    // Fast Producer: Emits numbers 1..100 every 150ms
    fun getRawNumbersFlow(): Flow<Int> = flow {
        for (i in 1..100) {
            delay(150) // Fast producer (every 150ms)
            emit(i)
        }
    }
}
