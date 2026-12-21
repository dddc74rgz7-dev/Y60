package com.patrolos.launcher.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.patrolos.launcher.R
import com.patrolos.launcher.data.AppThemeDataStore
import com.patrolos.launcher.ui.LauncherActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import android.provider.Settings

@OptIn(ExperimentalCoroutinesApi::class)
class TaskbarOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var dataStore: AppThemeDataStore
    private var overlayView: View? = null

    private val layoutParams = WindowManager.LayoutParams().apply {
        type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }
        flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
        format = PixelFormat.TRANSLUCENT
        gravity = Gravity.TOP or Gravity.RIGHT
        width = 260
        height = WindowManager.LayoutParams.MATCH_PARENT
        x = 0
        y = 0
    }

    private val channelId = "patrolos_taskbar"
    private val notificationId = 1001

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        dataStore = AppThemeDataStore(applicationContext)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(notificationId, buildNotification())
        if (canDrawOverlays()) {
            showOverlay()
        }
        startCarPlayMonitoring()
        return START_STICKY
    }

    override fun onDestroy() {
        hideOverlay()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        val intent = Intent(this, LauncherActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("PatrolOS Launcher")
            .setContentText("Taskbar overlay active")
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "PatrolOS Taskbar",
                android.app.NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "PatrolOS Launcher taskbar overlay"
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun canDrawOverlays(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else true
    }

    private fun showOverlay() {
        if (overlayView != null) return
        val view = FrameLayout(this)
        view.setBackgroundColor(0xFF161A1E)
        val emblem = ImageView(this)
        emblem.setImageResource(R.drawable.ic_nissan_emblem)
        emblem.setColorFilter(0xFFB9C2CC)
        val params = FrameLayout.LayoutParams(96, 96)
        params.topMargin = 24
        params.gravity = Gravity.CENTER_HORIZONTAL
        view.addView(emblem, params)
        val label = TextView(this)
        label.text = "NISSAN"
        label.textSize = 10f
        label.setTextColor(0xFF7A858F)
        label.gravity = Gravity.CENTER
        val labelParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT)
        labelParams.topMargin = 128
        labelParams.gravity = Gravity.CENTER_HORIZONTAL
        view.addView(label, labelParams)
        overlayView = view
        windowManager.addView(view, layoutParams)
    }

    private fun hideOverlay() {
        overlayView?.let { windowManager.removeView(it) }
        overlayView = null
    }

    private fun startCarPlayMonitoring() {
        CoroutineScope(Dispatchers.Main).launch {
            dataStore.themeFlow.collect { theme ->
                val carPlayPkg = theme.carPlayPackage ?: "com.diplay.carplay"
                val isCarPlayForeground = isPackageInForeground(carPlayPkg)
                val shouldHide = isCarPlayForeground && !theme.carPlayFloatingBtn
                if (shouldHide) hideOverlay() else showOverlay()
            }
        }
    }

    private fun isPackageInForeground(packageName: String): Boolean {
        // Best-effort foreground check via usage stats / app ops
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val appOps = getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
            return appOps.checkOpNoThrow(
                android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                packageName
            ) == android.app.AppOpsManager.MODE_ALLOWED
        }
        return false
    }

    companion object {
        fun isOverlayPermissionGranted(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.canDrawOverlays(context)
            } else true
        }
    }
}
