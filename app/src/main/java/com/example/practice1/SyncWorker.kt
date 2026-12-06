package com.example.practice1

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        private const val TAG = "SyncWorker"
    }

    override suspend fun doWork(): Result {
        return try {
            Log.d(TAG, "Background sync started...")

            // Simulate network sync or call repository
            val repository = PostRepository()
            val posts = repository.getPosts()

            Log.d(TAG, "Background sync completed successfully! Fetched ${posts.size} posts.")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Background sync failed: ${e.message}, retrying...", e)
            // Return Result.retry() to let WorkManager schedule a retry with backoff criteria
            Result.retry()
        }
    }
}
