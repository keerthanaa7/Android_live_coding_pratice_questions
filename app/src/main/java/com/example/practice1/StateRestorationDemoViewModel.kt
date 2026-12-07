package com.example.practice1

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

class StateRestorationDemoViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    companion object {
        private const val KEY_VM_TEXT = "vm_text"
    }

    val vmText: StateFlow<String> = savedStateHandle.getStateFlow(KEY_VM_TEXT, "")

    fun onVmTextChanged(newText: String) {
        savedStateHandle[KEY_VM_TEXT] = newText
    }
}

