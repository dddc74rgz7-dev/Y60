package com.patrolos.launcher.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patrolos.launcher.ui.theme.*

@Composable
fun OffRoadMonitorPage(accent: Color, theme: com.patrolos.launcher.data.AppTheme) {
    val context = LocalContext.current
    val surface = if (theme.mode == com.patrolos.launcher.data.ThemeMode.DARK)
        Color(0xFF0E1114) else Color(0xFFF5F5F4)
    val text = if (theme.mode == com.patrolos.launcher.data.ThemeMode.DARK)
        Color(0xFFFFFFFF) else Color(0xFF1C1B1A)
    val textMuted = if (theme.mode == com.patrolos.launcher.data.ThemeMode.DARK)
        Color(0xFFB9C2CC) else Color(0xFF57534E)
    val card = if (theme.mode == com.patrolos.launcher.data.ThemeMode.DARK)
        Color(0xFF161A1E) else Color(0xFFE7E5E4)

    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    val (orientation, setOrientation) = remember { mutableStateOf(OrientationData()) }
    val monitoring by remember { mutableStateOf(false) }

    SensorMonitor(
        sensorManager = sensorManager,
        accelerometer = accelerometer,
        magnetometer = magnetometer,
        enabled = monitoring,
        onOrientation = { setOrientation(it) }
    )

    Column(
        modifier = Modifier.fillMaxSize().background(surface).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "OFF-ROAD MONITOR",
            style = MaterialTheme.typography.titleLarge,
            color = text
        )
        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.size(320.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GaugeCard(
                title = "PITCH",
                value = "${orientation.pitch.toInt()}${'\u00B0'}",
                accent = accent,
                card = card,
                text = text,
                textMuted = textMuted
            )
            GaugeCard(
                title = "ROLL",
                value = "${orientation.roll.toInt()}${'\u00B0'}",
                accent = accent,
                card = card,
                text = text,
                textMuted = textMuted
            )
            GaugeCard(
                title = "TILT",
                value = "${orientation.tilt.toInt()}${'\u00B0'}",
                accent = accent,
                card = card,
                text = text,
                textMuted = textMuted
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "COMPASS HEADING: ${orientation.heading.toInt()}${'\u00B0'}",
            style = MaterialTheme.typography.bodyLarge,
            color = textMuted
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { monitoring = !monitoring },
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            modifier = Modifier.size(120.dp, 48.dp)
        ) {
            Text(text = if (monitoring) "STOP" else "START", color = Color(0xFF0E1114))
        }
    }
}

data class OrientationData(
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val tilt: Float = 0f,
    val heading: Float = 0f
)

@Composable
private fun GaugeCard(
    title: String,
    value: String,
    accent: Color,
    card: Color,
    text: Color,
    textMuted: Color
) {
    Column(
        modifier = Modifier
            .size(100.dp)
            .background(card, shape = RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF2A333A), shape = RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.caption, color = textMuted)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = value, style = MaterialTheme.typography.headlineLarge, color = text)
    }
}

/** Reads accelerometer + magnetometer and computes pitch/roll/tilt/heading. */
class SensorMonitor(
    private val sensorManager: SensorManager,
    private val accelerometer: Sensor?,
    private val magnetometer: Sensor?,
    private val enabled: Boolean,
    private val onOrientation: (OrientationData) -> Unit
) {
    init {
        val listener = object : SensorEventListener {
            private val accelerometerValues = FloatArray(3)
            private val magnetometerValues = FloatArray(3)
            private val rotationMatrix = FloatArray(9)
            private val orientation = FloatArray(3)

            override fun onSensorChanged(event: SensorEvent) {
                if (!enabled) return
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> System.arraycopy(event.values, 0, accelerometerValues, 0, 3)
                    Sensor.TYPE_MAGNETIC_FIELD -> System.arraycopy(event.values, 0, magnetometerValues, 0, 3)
                }
                if (SensorManager.getRotationMatrix(rotationMatrix, null, accelerometerValues, magnetometerValues)) {
                    SensorManager.getOrientation(rotationMatrix, orientation)
                    // orientation[0] = azimuth (heading), [1] = pitch, [2] = roll
                    val heading = (orientation[0] * 180f / java.lang.Math.PI).toFloat() + 360f
                    val pitch = (orientation[1] * 180f / java.lang.Math.PI).toFloat()
                    val roll = (orientation[2] * 180f / java.lang.Math.PI).toFloat()
                    val tilt = kotlin.math.sqrt(pitch * pitch + roll * roll)
                    onOrientation(OrientationData(pitch, roll, tilt, ((heading % 360f) + 360f) % 360f))
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (enabled) {
            accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magnetometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        } else {
            sensorManager.unregisterListener(listener)
        }
    }
}
