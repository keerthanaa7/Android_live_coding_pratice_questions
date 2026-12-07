package com.example.practice1

import PostItem
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PostHomeScreen(postsViewModelNav: PostsViewModelNav, onPostClick:(String) -> Unit){
    // Navigation list source screen.
    // Observes list loading/success/error states, renders the list and row UI inline,
    // and delegates row clicks upward. Clicked item data is passed to detail route by parent NavHost.
    val uistate by postsViewModelNav.UIstate.collectAsStateWithLifecycle()
    Box(modifier = Modifier.fillMaxSize()){
        when(val state = uistate){
            is PostUIStateNav.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            is PostUIStateNav.Success-> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.posts, key = { it.id }) { post ->
                        Row(modifier = Modifier.fillMaxSize()) {
                            Column(modifier = Modifier.fillMaxSize().clickable { onPostClick(post.title) }) {
                                Text(text = "post ${post.title}")
                                Text(text = "post ${post.body}")
                            }
                        }
                        HorizontalDivider(thickness = 1.dp)
                    }
                }
            }
            is PostUIStateNav.Error -> Text(text = "error ${state.message}", modifier = Modifier.align(Alignment.Center))
        }

    }
}