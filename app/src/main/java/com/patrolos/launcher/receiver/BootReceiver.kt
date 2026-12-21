package com.patrolos.launcher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.patrolos.launcher.ui.LauncherActivity

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        when (action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val launch = Intent(context, LauncherActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                context.startActivity(launch)
            }
        }
    }
}
