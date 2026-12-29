/**
 * ViewModel managing transient state via SavedStateHandle (survives process death)
 * and persistent data via StateRepository (DataStore & SharedPreferences).
 */
package com.example.practice1

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StateRestorationViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: StateRepository
) : ViewModel() {

    companion object {
        private const val KEY_SAVED_STATE_TEXT = "saved_state_text"
    }

    val savedStateText: StateFlow<String> = savedStateHandle.getStateFlow(KEY_SAVED_STATE_TEXT, "")

    fun onSavedStateTextChanged(newText: String) {
        savedStateHandle[KEY_SAVED_STATE_TEXT] = newText
    }

    val persistentText: StateFlow<String> = repository.persistentTextFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    fun savePersistentText(newText: String) {
        viewModelScope.launch {
            repository.savePersistentText(newText)
        }
    }

    // SharedPreferences state managed via Repository
    private val _sharedPrefsText = MutableStateFlow(repository.getSharedPrefsText())
    val sharedPrefsText: StateFlow<String> = _sharedPrefsText.asStateFlow()

    fun saveSharedPrefsText(newText: String) {
        repository.saveSharedPrefsText(newText)
        _sharedPrefsText.value = newText
    }
}
