package com.example.practice1

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    // Reactive observation via a cold Flow (automatically emits updates when table changes)
    @Query("SELECT * FROM posts_table")
    fun getAllPostsFlow(): Flow<List<PostEntity>>

    // Insert or replace posts
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    // Clear table
    @Query("DELETE FROM posts_table")
    suspend fun clearPosts()
}
