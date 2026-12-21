package com.patrolos.launcher.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.tint
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import com.patrolos.launcher.R
import com.patrolos.launcher.data.AppTheme
import com.patrolos.launcher.data.AppThemeDataStore
import com.patrolos.launcher.data.AccentColor
import com.patrolos.launcher.data.ThemeMode
import com.patrolos.launcher.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    dataStore: AppThemeDataStore,
    onThemeChanged: (AppTheme) -> Unit,
    onReturnToHome: () -> Unit
) {
    val context = LocalContext.current
    val theme = currentPatrolTheme()
    val accent = AccentColors.value(theme.accent)
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(initialPage = 0)

    var standbyActive by remember { mutableStateOf(false) }
    var showingSettings by remember { mutableStateOf(false) }

    val taskbarItems = listOf(
        TaskbarItem(id = "home", label = "Home", iconRes = R.drawable.ic_home),
        TaskbarItem(id = "carplay", label = "CarPlay", iconRes = R.drawable.ic_carplay),
        TaskbarItem(id = "offroad", label = "Off-Road", iconRes = R.drawable.ic_compass),
        TaskbarItem(id = "apps", label = "Apps", iconRes = R.drawable.ic_apps)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(if (theme.mode == ThemeMode.DARK) Color(0xFF0E1114) else Color(0xFFF5F5F4))
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .padding(
                            start = padding.start,
                            top = padding.top,
                            end = padding.end,
                            bottom = padding.bottom
                        )
                ) { page ->
                    when (page) {
                        0 -> HomePage(accent = accent, theme = theme)
                        1 -> OffRoadMonitorPage(accent = accent, theme = theme)
                        2 -> AppGridPage(accent = accent, theme = theme, context = context)
                    }
                }

                TaskbarRail(
                    modifier = Modifier
                        .width(100.dp)
                        .fillMaxHeight()
                        .padding(padding),
                    items = taskbarItems,
                    activeId = when (pagerState.currentPage) {
                        0 -> "home"
                        1 -> "offroad"
                        2 -> "apps"
                        else -> "home"
                    },
                    accent = accent,
                    theme = theme,
                    onItemClick = { id ->
                        when (id) {
                            "home" -> pagerState.animateScrollToPage(0)
                            "carplay" -> scope.launch { launchCarPlay(context, dataStore) }
                            "offroad" -> pagerState.animateScrollToPage(1)
                            "apps" -> pagerState.animateScrollToPage(2)
                        }
                    },
                    onHomeLongPress = { standbyActive = !standbyActive }
                )
            }
        }
    )

    if (standbyActive) {
        StandbyClockOverlay(
            theme = theme,
            accent = accent,
            onDismiss = { standbyActive = false },
            onWake = { standbyActive = false }
        )
    }

    if (showingSettings) {
        SettingsSheet(
            theme = theme,
            accent = accent,
            dataStore = dataStore,
            onThemeChanged = onThemeChanged,
            onDismiss = { showingSettings = false },
            onLaunchCarPlaySettings = {
                showingSettings = false
                launchCarPlaySettings(context)
            },
            onLaunchSystemSettings = {
                showingSettings = false
                launchSystemSettings(context)
            }
        )
    }
}

private suspend fun launchCarPlay(context: Context, dataStore: AppThemeDataStore) {
    val theme = dataStore.loadTheme()
    val pkg = theme.carPlayPackage
    val target = if (pkg != null && isPackageInstalled(context, pkg)) pkg else "com.diplay.carplay"
    val intent = context.packageManager.getLaunchIntentForPackage(target)
    if (intent != null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        context.startActivity(intent)
    } else {
        launchCarPlaySettings(context)
    }
}

private fun launchCarPlaySettings(context: Context) {
    val intent = Intent(context, SettingsScreen::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun launchSystemSettings(context: Context) {
    val intent = Intent(android.provider.Settings.ACTION_SETTINGS)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun isPackageInstalled(context: Context, packageName: String): Boolean {
    return try {
        context.packageManager.getPackageInfo(packageName, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}

data class TaskbarItem(
    val id: String,
    val label: String,
    val iconRes: Int
)

@Composable
private fun TaskbarRail(
    modifier: Modifier = Modifier,
    items: List<TaskbarItem>,
    activeId: String,
    accent: Color,
    theme: AppTheme,
    onItemClick: (String) -> Unit,
    onHomeLongPress: () -> Unit
) {
    val context = LocalContext.current
    val railSurface = if (theme.mode == ThemeMode.DARK) Color(0xFF161A1E) else Color(0xFFE7E5E4)
    val border = if (theme.mode == ThemeMode.DARK) Color(0xFF2A333A) else Color(0xFFCAC4C0)

    Column(
        modifier = modifier
            .background(railSurface)
            .border(BorderStroke(1.dp, border), shape = RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        items.forEach { item ->
            val isActive = item.id == activeId
            val itemColor = if (isActive) accent else Color(0xFFB9C2CC)
            val bg = if (isActive) Color(0xFF1E242A) else Color.Transparent

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(bg, shape = CircleShape)
                    .clickable(onClick = { onItemClick(item.id) })
                    .padding(4.dp)
                    .zIndex(if (isActive) 1f else 0f)
                ) {
                androidx.compose.material3.Icon(
                    imageVector = vectorResource(item.iconRes),
                    contentDescription = item.label,
                    tint = itemColor,
                    modifier = Modifier.size(32.dp).align(Alignment.Center)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.weight(1f))
        TaskbarReadout(theme = theme, accent = accent)
    }
}

@Composable
private fun TaskbarReadout(theme: AppTheme, accent: Color) {
    val surface = if (theme.mode == ThemeMode.DARK) Color(0xFF0E1114) else Color(0xFFF5F5F4)
    val text = if (theme.mode == ThemeMode.DARK) Color(0xFF7A858F) else Color(0xFF86827D)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).background(surface),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = java.time.LocalDateTime.now().toString().substring(11, 16),
            style = MaterialTheme.typography.labelLarge,
            color = text,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "--°C  •  Wi-Fi",
            style = MaterialTheme.typography.caption,
            color = text,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun HomePage(accent: Color, theme: AppTheme) {
    val surface = if (theme.mode == ThemeMode.DARK) Color(0xFF0E1114) else Color(0xFFF5F5F4)
    val text = if (theme.mode == ThemeMode.DARK) Color(0xFFFFFFFF) else Color(0xFF1C1B1A)
    val textMuted = if (theme.mode == ThemeMode.DARK) Color(0xFFB9C2CC) else Color(0xFF57534E)

    Column(
        modifier = Modifier.fillMaxSize().background(surface),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(96.dp).background(accent, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(
                imageVector = vectorResource(R.drawable.ic_nissan_emblem),
                contentDescription = "Nissan Patrol",
                tint = Color(0xFF0E1114),
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "PATROLOS",
            style = MaterialTheme.typography.headlineLarge,
            color = text
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "1996 Nissan Patrol Y60  •  Ultra-Wide Home Launcher",
            style = MaterialTheme.typography.bodyMedium,
            color = textMuted
        )
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = "Tap Off-Road for tilt / pitch / roll monitor",
            style = MaterialTheme.typography.caption,
            color = textMuted
        )
    }
}
