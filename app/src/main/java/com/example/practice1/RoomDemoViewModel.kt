package com.example.practice1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RoomDemoViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).postDao()
    private val repository = PostRepository()

    init {
        // Show cached DB data immediately, then refresh it from network.
        refreshFromApi()
    }

    // Reactively observe table changes as a StateFlow
    val posts: StateFlow<List<PostEntity>> = dao.getAllPostsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun refreshFromApi() {
        viewModelScope.launch {
            runCatching { repository.getPosts() }
                .onSuccess { apiPosts ->
                    val entities = apiPosts.map { item ->
                        PostEntity(
                            id = item.id,
                            title = item.title,
                            body = item.body
                        )
                    }
                    dao.clearPosts()
                    dao.insertPosts(entities)
                }
                .onFailure {
                    // Keep existing cached rows if network fails.
                }
        }
    }

    fun clearAllPosts() {
        viewModelScope.launch {
            dao.clearPosts()
        }
    }
}
