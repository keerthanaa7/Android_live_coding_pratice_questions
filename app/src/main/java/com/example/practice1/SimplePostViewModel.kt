package com.example.practice1

import PostItem
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SimplePostUiState {
    data object Loading : SimplePostUiState
    data class Success(val posts: List<PostItem>) : SimplePostUiState
    data class Error(val message: String) : SimplePostUiState
}

@HiltViewModel
class SimplePostViewModel @Inject constructor(
    private val postRepository: PostRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<SimplePostUiState>(SimplePostUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        fetchPosts()
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _uiState.value = SimplePostUiState.Loading
            try {
                val posts = postRepository.getPosts()
                if (posts.isEmpty()) {
                    _uiState.value = SimplePostUiState.Error("No posts found")
                } else {
                    _uiState.value = SimplePostUiState.Success(posts)
                }
            } catch (e: Exception) {
                _uiState.value = SimplePostUiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}
