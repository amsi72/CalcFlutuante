package com.cl0udly.calcflutuante

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat

fun Context.formatAppVersionNameAndCode(): String {
    val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(
            packageName,
            PackageManager.PackageInfoFlags.of(0L)
        )
    } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
    }

    val versionName = packageInfo.versionName ?: BuildConfig.VERSION_NAME
    val versionCode = PackageInfoCompat.getLongVersionCode(packageInfo)
    return "v$versionName ($versionCode)"
}
