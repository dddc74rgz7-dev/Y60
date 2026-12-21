package com.patrolos.launcher.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.patrolos.launcher.data.AppTheme
import com.patrolos.launcher.data.AppThemeDataStore
import com.patrolos.launcher.data.AccentColor
import com.patrolos.launcher.data.ThemeMode
import com.patrolos.launcher.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsSheet(
    theme: AppTheme,
    accent: Color,
    dataStore: AppThemeDataStore,
    onThemeChanged: (AppTheme) -> Unit,
    onDismiss: () -> Unit,
    onLaunchCarPlaySettings: () -> Unit,
    onLaunchSystemSettings: () -> Unit
) {
    val surface = if (theme.mode == ThemeMode.DARK) Color(0xFF161A1E) else Color(0xFFE7E5E4)
    val text = if (theme.mode == ThemeMode.DARK) Color(0xFFFFFFFF) else Color(0xFF1C1B1A)
    val textMuted = if (theme.mode == ThemeMode.DARK) Color(0xFFB9C2CC) else Color(0xFF57534E)
    val card = if (theme.mode == ThemeMode.DARK) Color(0xFF1E242A) else Color(0xFFD6D3D1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(surface)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(text = "SETTINGS", style = MaterialTheme.typography.titleLarge, color = text)
        Spacer(modifier = Modifier.height(8.dp))

        // Theme mode
        SettingRow(
            title = "Theme Mode",
            subtitle = when (theme.mode) {
                ThemeMode.DARK -> "Dark"
                ThemeMode.LIGHT -> "Light"
                ThemeMode.AUTO -> "Auto Night"
            },
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onClick = {
                val next = when (theme.mode) {
                    ThemeMode.DARK -> ThemeMode.LIGHT
                    ThemeMode.LIGHT -> ThemeMode.AUTO
                    ThemeMode.AUTO -> ThemeMode.DARK
                }
                rememberCoroutineScope().launch { dataStore.saveThemeMode(next) }
                onThemeChanged(theme.copy(mode = next))
            }
        )

        // Accent color
        SettingRow(
            title = "Accent Color",
            subtitle = when (theme.accent) {
                AccentColor.AMBER -> "Patrol Warm Amber"
                AccentColor.SAGE -> "Defender Sage"
                AccentColor.ICE -> "Ice Blue"
                AccentColor.RED -> "Heritage Red"
                AccentColor.TITANIUM -> "Titanium White"
            },
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onClick = {
                val next = when (theme.accent) {
                    AccentColor.AMBER -> AccentColor.SAGE
                    AccentColor.SAGE -> AccentColor.ICE
                    AccentColor.ICE -> AccentColor.RED
                    AccentColor.RED -> AccentColor.TITANIUM
                    AccentColor.TITANIUM -> AccentColor.AMBER
                }
                rememberCoroutineScope().launch { dataStore.saveAccentColor(next) }
                onThemeChanged(theme.copy(accent = next))
            }
        )

        Divider(color = Color(0xFF2A333A).copy(alpha = 0.3f), modifier = Modifier.fillMaxWidth())

        Text(text = "CARPLAY (di play)", style = MaterialTheme.typography.labelLarge, color = textMuted)
        SettingRow(
            title = "CarPlay Package",
            subtitle = theme.carPlayPackage ?: "com.diplay.carplay",
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onClick = onLaunchCarPlaySettings
        )
        SettingRow(
            title = "Floating Return Button",
            subtitle = if (theme.carPlayFloatingBtn) "On" else "Off",
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onClick = {
                rememberCoroutineScope().launch { dataStore.saveTheme(theme.copy(carPlayFloatingBtn = !theme.carPlayFloatingBtn)) }
                onThemeChanged(theme.copy(carPlayFloatingBtn = !theme.carPlayFloatingBtn))
            }
        )

        Divider(color = Color(0xFF2A333A).copy(alpha = 0.3f), modifier = Modifier.fillMaxWidth())

        Text(text = "SYSTEM & KIOSK", style = MaterialTheme.typography.labelLarge, color = textMuted)
        SettingRow(
            title = "Hide System UI",
            subtitle = "Status & navigation bars",
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onClick = {
                rememberCoroutineScope().launch { dataStore.saveHideSystemUi(!theme.hideSystemUi) }
                onThemeChanged(theme.copy(hideSystemUi = !theme.hideSystemUi))
            }
        )
        SettingRow(
            title = "Open Android Settings",
            subtitle = "System settings",
            accent = accent,
            card = card,
            text = text,
            textMuted = textMuted,
            onClick = onLaunchSystemSettings
        )

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth().height(44.dp)
        ) {
            Text(text = "DONE", color = accent)
        }
    }
}

@Composable
private fun SettingRow(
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
        androidx.compose.material3.Icon(
            imageVector = androidx.compose.material3.Icons.Default.NavigateNext,
            contentDescription = null,
            tint = textMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
