package com.patrolos.launcher.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patrolos.launcher.ui.theme.*

@Composable
fun AppGridPage(
    accent: Color,
    theme: com.patrolos.launcher.data.AppTheme,
    context: Context
) {
    val surface = if (theme.mode == com.patrolos.launcher.data.ThemeMode.DARK)
        Color(0xFF0E1114) else Color(0xFFF5F5F4)
    val text = if (theme.mode == com.patrolos.launcher.data.ThemeMode.DARK)
        Color(0xFFFFFFFF) else Color(0xFF1C1B1A)
    val textMuted = if (theme.mode == com.patrolos.launcher.data.ThemeMode.DARK)
        Color(0xFFB9C2CC) else Color(0xFF57534E)
    val card = if (theme.mode == com.patrolos.launcher.data.ThemeMode.DARK)
        Color(0xFF161A1E) else Color(0xFFE7E5E4)

    val apps = remember { loadApps(context) }

    Column(
        modifier = Modifier.fillMaxSize().background(surface).padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "APPS & SETTINGS",
            style = MaterialTheme.typography.titleLarge,
            color = text
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (apps.isEmpty()) {
            Text(text = "No apps installed", style = MaterialTheme.typography.bodyMedium, color = textMuted)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(6f),
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                items(apps) { app ->
                    AppGridItem(
                        app = app,
                        accent = accent,
                        card = card,
                        text = text,
                        textMuted = textMuted,
                        onClick = {
                            val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                            if (intent != null) {
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }
        }
    }
}

private data class AppItem(
    val label: String,
    val packageName: String
)

private fun loadApps(context: Context): List<AppItem> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN, null)
    intent.addCategory(Intent.CATEGORY_LAUNCHER)
    val list = pm.queryIntentActivities(intent, 0)
    return list.mapNotNull { info ->
        val label = info.loadLabel(pm)?.toString()
        val pkg = info.activityInfo?.packageName
        if (label != null && pkg != null && pkg != context.packageName) AppItem(label, pkg) else null
    }.sortedBy { it.label }
}

@Composable
private fun AppGridItem(
    app: AppItem,
    accent: Color,
    card: Color,
    text: Color,
    textMuted: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(110.dp)
            .clickable(onClick = onClick)
            .background(card, shape = RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF2A333A), shape = RoundedCornerShape(16.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(accent, shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material3.Icons.Default.Package,
                contentDescription = app.label,
                tint = Color(0xFF0E1114),
                modifier = androidx.compose.ui.Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodySmall,
            color = text,
            maxLines = 2,
            textAlign = androidx.compose.ui.text.TextAlign.Center,
            modifier = Modifier.width(88.dp)
        )
    }
}
