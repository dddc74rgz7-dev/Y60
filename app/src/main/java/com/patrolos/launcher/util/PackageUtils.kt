package com.patrolos.launcher.util

import android.content.Context
import android.content.pm.PackageManager
import java.util.*

object PackageUtils {
    /** Returns all packages with a MAIN + LAUNCHER activity, excluding the launcher itself. */
    fun getLauncherApps(context: Context): List<String> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        val list = pm.queryIntentActivities(intent, 0)
        val myPkg = context.packageName
        return list.mapNotNull { it.activityInfo?.packageName }
            .filter { it != myPkg }
            .distinct()
            .sorted()
    }

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun launchPackage(context: Context, packageName: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            context.startActivity(intent)
        }
    }

    /** Resolve a friendly label for a package. */
    fun getPackageLabel(context: Context, packageName: String): String {
        return try {
            context.packageManager.getApplicationInfo(packageName, 0).loadLabel(context.packageManager).toString()
        } catch (e: Exception) {
            packageName
        }
    }
}

import android.content.Intent
