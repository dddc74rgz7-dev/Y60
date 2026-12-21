package com.patrolos.launcher.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.windowInsetsController
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.createDataStore
import androidx.compose.runtime.rememberCoroutineScope
import com.patrolos.launcher.data.AppTheme
import com.patrolos.launcher.data.AppThemeDataStore
import com.patrolos.launcher.data.AccentColor
import com.patrolos.launcher.data.ThemeMode
import com.patrolos.launcher.ui.theme.PatrolTheme
import com.patrolos.launcher.ui.theme.currentPatrolTheme
import com.patrolos.launcher.ui.theme.AccentColors
import kotlinx.coroutines.launch

class SettingsScreen : ComponentActivity() {

    private lateinit var dataStore: AppThemeDataStore

    private val requestOverlay = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ -> }
    private val requestUsageStats = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ -> }
    private val requestWriteSettings = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ -> }
    private val requestAccessibility = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ -> }
    private val requestNotificationListener = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dataStore = AppThemeDataStore(applicationContext)

        val theme = runBlocking { dataStore.loadTheme() }
        applyNightMode(theme.mode)

        hideSystemUI()

        setContent {
            PatrolTheme(darkTheme = true, appTheme = theme, content = {
                SettingsScreenContent(
                    dataStore = dataStore,
                    theme = theme,
                    onThemeChanged = { newTheme ->
                        rememberCoroutineScope().launch { dataStore.saveTheme(newTheme) }
                        applyNightMode(newTheme.mode)
                    },
                    onRequestOverlay = {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${packageName}"))
                            requestOverlay.launch(intent)
                        }
                    },
                    onRequestUsageStats = {
                        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                        requestUsageStats.launch(intent)
                    },
                    onRequestWriteSettings = {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${packageName}"))
                            requestWriteSettings.launch(intent)
                        }
                    },
                    onRequestAccessibility = {
                        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        requestAccessibility.launch(intent)
                    },
                    onRequestNotificationListener = {
                        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        requestNotificationListener.launch(intent)
                    },
                    onRequestLocation = {
                        ActivityCompat.requestPermissions(this, arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_BACKGROUND_LOCATION
                        ), 1001)
                    },
                    onRequestStorage = {
                        ActivityCompat.requestPermissions(this, arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.READ_MEDIA_IMAGES,
                            Manifest.permission.READ_MEDIA_VIDEO,
                            Manifest.permission.READ_MEDIA_AUDIO
                        ), 1002)
                    }
                )
            })
        }
    }

    private fun applyNightMode(mode: ThemeMode) {
        when (mode) {
            ThemeMode.DARK -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            ThemeMode.LIGHT -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            ThemeMode.AUTO -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_AUTO_TIME)
        }
    }

    private fun hideSystemUI() {
        val window = window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = window.windowInsetsController
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun <T> runBlocking(block: suspend () -> T): T {
        return kotlinx.coroutines.runBlocking { block() }
    }
}

@Composable
fun SettingsScreenContent(
    dataStore: AppThemeDataStore,
    theme: AppTheme,
    onThemeChanged: (AppTheme) -> Unit,
    onRequestOverlay: () -> Unit,
    onRequestUsageStats: () -> Unit,
    onRequestWriteSettings: () -> Unit,
    onRequestAccessibility: () -> Unit,
    onRequestNotificationListener: () -> Unit,
    onRequestLocation: () -> Unit,
    onRequestStorage: () -> Unit
) {
    val context = LocalContext.current
    val surface = if (theme.mode == ThemeMode.DARK) Color(0xFF0E1114) else Color(0xFFF5F5F4)
    val text = if (theme.mode == ThemeMode.DARK) Color(0xFFFFFFFF) else Color(0xFF1C1B1A)
    val textMuted = if (theme.mode == ThemeMode.DARK) Color(0xFFB9C2CC) else Color(0xFF57534E)
    val card = if (theme.mode == ThemeMode.DARK) Color(0xFF161A1E) else Color(0xFFE7E5E4)
    val accent = AccentColors.value(theme.accent)

    Column(
        modifier = Modifier.fillMaxSize().background(surface).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TopAppBar(
            title = { Text(text = "System & Kiosk Controls", color = text) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth(),
            elevation = 0.dp
        )
        Spacer(modifier = Modifier.height(16.dp))

        PermissionRow(
            title = "Draw over other apps (Overlay)",
            subtitle = "Required for the right-side taskbar",
            granted = isOverlayGranted(context),
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onRequest = onRequestOverlay
        )
        PermissionRow(
            title = "Usage stats access",
            subtitle = "Required to detect CarPlay foreground",
            granted = isUsageStatsGranted(context),
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onRequest = onRequestUsageStats
        )
        PermissionRow(
            title = "Modify system settings",
            subtitle = "Required to hide status/navigation bars",
            granted = isWriteSettingsGranted(context),
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onRequest = onRequestWriteSettings
        )
        PermissionRow(
            title = "Location",
            subtitle = "Required for off-road compass and tilt monitor",
            granted = isLocationGranted(context),
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onRequest = onRequestLocation
        )
        PermissionRow(
            title = "Storage and media",
            subtitle = "Required for app grid and local assets",
            granted = isStorageGranted(context),
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onRequest = onRequestStorage
        )
        PermissionRow(
            title = "Notification listener",
            subtitle = "Required for signal/temp readouts",
            granted = isNotificationListenerGranted(context),
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onRequest = onRequestNotificationListener
        )
        PermissionRow(
            title = "Accessibility service",
            subtitle = "Optional: CarPlay foreground detection and hiding",
            granted = isAccessibilityGranted(context),
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onRequest = onRequestAccessibility
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "CARPLAY (di play)", style = MaterialTheme.typography.labelLarge, color = textMuted)
        SettingRow2(
            title = "CarPlay package",
            subtitle = theme.carPlayPackage ?: "com.diplay.carplay",
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onClick = { /* open package picker */ }
        )
        SettingRow2(
            title = "Floating Nissan return button",
            subtitle = if (theme.carPlayFloatingBtn) "Enabled" else "Disabled",
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onClick = {
                rememberCoroutineScope().launch {
                    dataStore.saveTheme(theme.copy(carPlayFloatingBtn = !theme.carPlayFloatingBtn))
                }
                onThemeChanged(theme.copy(carPlayFloatingBtn = !theme.carPlayFloatingBtn))
            }
        )
    }
}

private fun isOverlayGranted(context: Context): Boolean {
    return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
        Settings.canDrawOverlays(context)
    } else true
}
private fun isUsageStatsGranted(context: Context): Boolean {
    return try {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        appOps.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName) == android.app.AppOpsManager.MODE_ALLOWED
    } catch (e: Exception) { false }
}
private fun isWriteSettingsGranted(context: Context): Boolean {
    return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
        Settings.System.canWrite(context)
    } else true
}
private fun isLocationGranted(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
}
private fun isStorageGranted(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
}
private fun isNotificationListenerGranted(context: Context): Boolean {
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    return flat != null && flat.contains(context.packageName)
}
private fun isAccessibilityGranted(context: Context): Boolean {
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_accessibility_services")
    return flat != null && flat.contains(context.packageName)
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    accent: Color,
    card: Color,
    text: Color,
    textMuted: Color,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRequest)
            .background(card, shape = RoundedCornerShape(12.dp))
            .padding(16.dp)
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = text)
            Text(text = subtitle, style = MaterialTheme.typography.caption, color = textMuted)
        }
        if (granted) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = textMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingRow2(
    title: String,
    subtitle: String,
    accent: Color,
    card: Color,
    text: Color,
    textMuted: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(card, shape = RoundedCornerShape(12.dp))
            .padding(16.dp)
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = text)
            Text(text = subtitle, style = MaterialTheme.typography.caption, color = textMuted)
        }
        Icon(
            imageVector = Icons.Default.NavigateNext,
            contentDescription = null,
            tint = textMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
