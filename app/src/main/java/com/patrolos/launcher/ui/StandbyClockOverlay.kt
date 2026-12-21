package com.patrolos.launcher.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patrolos.launcher.data.AppTheme
import com.patrolos.launcher.ui.theme.*

@Composable
fun StandbyClockOverlay(
    theme: AppTheme,
    accent: Color,
    onDismiss: () -> Unit,
    onWake: () -> Unit
) {
    val surface = Color(0xFF0A0C0E)
    val clock = Color(0xFF4A5560)
    val nissan = Color(0xFF2A333A)

    Box(
        modifier = Modifier.fillMaxSize().background(surface).clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(64.dp).background(nissan, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material3.Icons.Default.DirectionsCar,
                    contentDescription = "Nissan",
                    tint = Color(0xFF0A0C0E),
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = java.time.LocalDateTime.now().toString().substring(11, 16),
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = 64.sp,
                    color = clock,
                    fontWeight = androidx.compose.ui.text.FontWeight.Medium
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "STANDBY  •  NISSAN PATROL Y60",
                style = MaterialTheme.typography.caption,
                color = Color(0xFF2A333A)
            )
            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = onWake,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E242A)),
                modifier = Modifier.size(120.dp, 44.dp)
            ) {
                Text(text = "WAKE", color = Color(0xFFB9C2CC))
            }
        }
    }
}
