package com.example.practice1

import PostItem
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface NormalPostUiState {
    data object Loading : NormalPostUiState
    data class Success(val posts: List<PostItem>) : NormalPostUiState
    data class Error(val message: String) : NormalPostUiState
}

class NormalPostViewModel(private val postRepository: PostRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<NormalPostUiState>(NormalPostUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        fetchPosts()
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _uiState.value = NormalPostUiState.Loading
            try {
                val posts = postRepository.getPosts()
                if (posts.isEmpty()) {
                    _uiState.value = NormalPostUiState.Error("No posts found")
                } else {
                    _uiState.value = NormalPostUiState.Success(posts)
                }
            } catch (e: Exception) {
                _uiState.value = NormalPostUiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}
