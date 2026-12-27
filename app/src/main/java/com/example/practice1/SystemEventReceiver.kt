/**
 * BroadcastReceiver Demo
 * Test via ADB:
 * adb shell am broadcast -a com.example.practice1.CUSTOM_TEST_ACTION --es message "Hello from interview test!"
 */
package com.example.practice1

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class SystemEventReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "SystemEventReceiver"
        const val CUSTOM_ACTION = "com.example.practice1.CUSTOM_TEST_ACTION"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_POWER_CONNECTED -> {
                Log.d(TAG, "⚡ Power Connected! (Device plugged into charger/USB)")
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                Log.d(TAG, "🔌 Power Disconnected! (Device unplugged)")
            }
            CUSTOM_ACTION -> {
                val message = intent.getStringExtra("message") ?: "Default Custom Message"
                Log.d(TAG, "🚀 Custom Action Received! Message: $message")
            }
        }
    }
}
