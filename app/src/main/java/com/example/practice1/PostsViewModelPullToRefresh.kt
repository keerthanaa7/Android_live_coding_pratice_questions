package com.example.practice1

import PostItem
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PostUIStatePullToRefresh {
    data object Loading : PostUIStatePullToRefresh
    data class Success(val posts: List<PostItem>, val isRefreshing: Boolean = false) : PostUIStatePullToRefresh
    data class Error(val message: String) : PostUIStatePullToRefresh
}

class PostsViewModelPullToRefresh(private val postRepository: PostRepository) : ViewModel() {

    companion object {
        private const val TAG = "PullToRefreshVM"
        private const val MIN_REFRESH_DURATION_MS = 1000L
    }

    private val uiStateMutable = MutableStateFlow<PostUIStatePullToRefresh>(PostUIStatePullToRefresh.Loading)
    val uistate = uiStateMutable.asStateFlow()

    init {
        fetchPosts()
    }

    fun fetchPosts() {
        viewModelScope.launch {
            uiStateMutable.value = PostUIStatePullToRefresh.Loading
            try {
                val postslist = postRepository.getPosts()
                Log.d(TAG, "Fetched ${postslist.size} posts")
                if (postslist.isEmpty()) {
                    uiStateMutable.value = PostUIStatePullToRefresh.Error("Post list is empty")
                } else {
                    uiStateMutable.value = PostUIStatePullToRefresh.Success(postslist)
                }
            } catch (e: Exception) {
                uiStateMutable.value = PostUIStatePullToRefresh.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

    // Pull-to-Refresh ViewModel Logic:
    // 1. Guard check: Returns early if not in Success state or if already refreshing (prevents rapid spammed requests).
    // 2. Turns ON spinner (isRefreshing = true), fetches fresh posts, and waits 1s (MIN_REFRESH_DURATION_MS) for a smooth UX.
    // 3. Updates the list with fresh data and turns OFF spinner (isRefreshing = false) upon completion or error.
    fun refresh() {
        val currentState = uiStateMutable.value as? PostUIStatePullToRefresh.Success ?: return
        if (currentState.isRefreshing) return

        viewModelScope.launch {
            // 1. Turn ON spinner
            uiStateMutable.value = currentState.copy(isRefreshing = true)

            try {
                // 2. Fetch fresh posts
                val fetchedPosts = postRepository.getPosts()
                delay(MIN_REFRESH_DURATION_MS) // Smooth 1-second spinner animation

                // 3. Prepend a new timestamped post to visually demonstrate live data updates
                val newPost = PostItem(
                    userId = 1,
                    id = (1000..99999).random(),
                    title = "⚡ REFRESHED POST #${(10..99).random()}",
                    body = "Fetched live at timestamp ${System.currentTimeMillis() % 100000}"
                )
                val updatedList = listOf(newPost) + fetchedPosts

                // 4. Update posts & turn OFF spinner
                uiStateMutable.value = PostUIStatePullToRefresh.Success(posts = updatedList, isRefreshing = false)
            } catch (e: Exception) {
                // 5. Turn OFF spinner on error
                uiStateMutable.value = currentState.copy(isRefreshing = false)
            }
        }
    }
}
