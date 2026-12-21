package com.patrolos.launcher.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.windowInsetsController
import androidx.core.view.WindowInsetsControllerCompat
import androidx.datastore.preferences.core.createDataStore
import androidx.lifecycle.lifecycleScope
import com.patrolos.launcher.data.AppTheme
import com.patrolos.launcher.data.AppThemeDataStore
import com.patrolos.launcher.data.ThemeMode
import com.patrolos.launcher.service.TaskbarOverlayService
import com.patrolos.launcher.ui.theme.PatrolTheme
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch

class LauncherActivity : ComponentActivity() {

    private lateinit var dataStore: AppThemeDataStore

    @SuppressLint("ObsoleteSdkInt")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dataStore = AppThemeDataStore(applicationContext)

        val theme = runBlocking { dataStore.loadTheme() }
        applyNightMode(theme.mode)

        hideSystemUI()
        startTaskbarOverlayService()

        setContent {
            PatrolTheme(
                darkTheme = true,
                appTheme = theme,
                content = {
                    HomeScreen(
                        dataStore = dataStore,
                        onThemeChanged = { newTheme ->
                            lifecycleScope.launch { dataStore.saveTheme(newTheme) }
                            applyNightMode(newTheme.mode)
                        },
                        onReturnToHome = { /* already home */ }
                    )
                }
            )
        }
    }

    private fun applyNightMode(mode: ThemeMode) {
        when (mode) {
            ThemeMode.DARK -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            ThemeMode.LIGHT -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            ThemeMode.AUTO -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_AUTO_TIME)
        }
    }

    @SuppressLint("ObsoleteSdkInt")
    private fun hideSystemUI() {
        val window = window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = window.windowInsetsController
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
    }

    private fun startTaskbarOverlayService() {
        val intent = Intent(this, TaskbarOverlayService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(this, intent)
        } else {
            startService(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemUI()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUI()
    }

    fun isDefaultHome(): Boolean {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolve = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolve?.activityInfo?.packageName == packageName
    }

    fun requestDefaultHome() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        startActivity(intent)
    }
}
