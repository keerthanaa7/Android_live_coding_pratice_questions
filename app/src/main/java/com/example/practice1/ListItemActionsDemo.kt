package com.example.practice1

import PostItem
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListItemUiModel(
    val id: Int,
    val title: String,
    val body: String,
    val isFavorite: Boolean = false,
    val isSelected: Boolean = false
)

sealed interface ListItemActionsUiState {
    data object Loading : ListItemActionsUiState
    data class Success(val items: List<ListItemUiModel>) : ListItemActionsUiState
    data class Error(val message: String) : ListItemActionsUiState
}

class ListItemActionsViewModel(private val postRepository: PostRepository) : ViewModel() {
    private val uiStateMutable = MutableStateFlow<ListItemActionsUiState>(ListItemActionsUiState.Loading)
    val uiState = uiStateMutable.asStateFlow()

    init {
        fetchPosts()
    }

    fun fetchPosts() {
        viewModelScope.launch {
            uiStateMutable.value = ListItemActionsUiState.Loading
            runCatching { postRepository.getPosts() }
                .onSuccess { posts ->
                    val items = posts.take(20).map { it.toUiModel() }
                    uiStateMutable.value = ListItemActionsUiState.Success(items)
                }
                .onFailure { error ->
                    uiStateMutable.value = ListItemActionsUiState.Error(error.message ?: "Unknown error")
                }
        }
    }

    fun toggleFavorite(id: Int) {
        updateItemById(id) { item -> item.copy(isFavorite = !item.isFavorite) }
    }

    fun toggleSelect(id: Int) {
        updateItemById(id) { item -> item.copy(isSelected = !item.isSelected) }
    }

    fun updateTitle(id: Int) {
        updateItemById(id) { item -> item.copy(title = "${item.title} (updated)") }
    }

    fun deleteItem(id: Int) {
        uiStateMutable.update { state ->
            if (state is ListItemActionsUiState.Success) {
                state.copy(items = state.items.filterNot { it.id == id })
            } else {
                state
            }
        }
    }

    private fun updateItemById(id: Int, transform: (ListItemUiModel) -> ListItemUiModel) {
        uiStateMutable.update { state ->
            if (state is ListItemActionsUiState.Success) {
                state.copy(items = state.items.map { item -> if (item.id == id) transform(item) else item })
            } else {
                state
            }
        }
    }

    private fun PostItem.toUiModel(): ListItemUiModel {
        return ListItemUiModel(id = id, title = title, body = body)
    }
}


