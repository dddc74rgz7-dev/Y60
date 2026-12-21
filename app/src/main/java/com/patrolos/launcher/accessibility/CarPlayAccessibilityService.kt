package com.patrolos.launcher.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.patrolos.launcher.data.AppThemeDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class CarPlayAccessibilityService : AccessibilityService() {

    private lateinit var dataStore: AppThemeDataStore

    override fun onCreate() {
        super.onCreate()
        dataStore = AppThemeDataStore(applicationContext)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString()
        if (packageName == null || packageName.isEmpty()) return
        // Detect when the configured CarPlay package comes to foreground
        CoroutineScope(Dispatchers.Main).launch {
            val theme = dataStore.loadTheme()  // suspend in coroutine
            val carPlayPkg = theme.carPlayPackage ?: "com.diplay.carplay"
            if (packageName.contains(carPlayPkg, ignoreCase = true)) {
                // CarPlay is foreground; signal overlay service to hide
                val intent = Intent("com.patrolos.launcher.action.CARPLAY_FOREGROUND")
                intent.putExtra("show", false)
                sendBroadcast(intent)
            }
        }
    }

    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        return super.onUnbind(intent)
    }

    // Gestures not required
    override fun onGesture(gestureDescription: GestureDescription): Boolean = false
}
