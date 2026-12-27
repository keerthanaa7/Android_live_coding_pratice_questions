/**
 * Started Service Demo
 * Test via ADB:
 * adb shell am start-service -n com.example.practice1/.SampleBackgroundService
 */
package com.example.practice1

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class SampleBackgroundService : Service() {
    companion object {
        private const val TAG = "SampleBackgroundService"
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate()")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand() - performing background work")

        // Simulate background task off main thread
        Thread {
            try {
                Thread.sleep(2000)
                Log.d(TAG, "Service background work finished successfully!")
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            } finally {
                // Stop service once task is complete
                stopSelf(startId)
            }
        }.start()

        // START_NOT_STICKY: If OS kills service, do not recreate it automatically
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        // Not a bound service
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy()")
    }
}
