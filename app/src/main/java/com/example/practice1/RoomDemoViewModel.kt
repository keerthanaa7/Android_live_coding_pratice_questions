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

    // Reactively observe table changes as a StateFlow
    val posts: StateFlow<List<PostEntity>> = dao.getAllPostsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addSamplePost() {
        viewModelScope.launch {
            val randomId = (1..1000).random()
            val newPost = PostEntity(
                id = randomId,
                title = "Room Post #$randomId",
                body = "This is stored locally in Room database."
            )
            dao.insertPosts(listOf(newPost))
        }
    }

    fun clearAllPosts() {
        viewModelScope.launch {
            dao.clearPosts()
        }
    }
}
