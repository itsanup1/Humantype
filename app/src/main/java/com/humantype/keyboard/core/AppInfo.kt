package com.humantype.keyboard.core

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat

/**
 * Read-only facts about the installed app, sourced from the package manager so
 * they always match the APK (no duplicated version strings in code).
 */
data class AppInfo(
    val versionName: String,
    val versionCode: Long,
    val packageName: String,
    val minSdk: Int,
    val targetSdk: Int,
) {
    /** Human-readable version, e.g. `0.1.0 (1)`. */
    val displayVersion: String
        get() = formatVersion(versionName, versionCode)

    companion object {
        const val UNKNOWN_VERSION = "Unknown"

        /** Pure formatting helper, kept free of Android types so it is unit-testable. */
        fun formatVersion(versionName: String?, versionCode: Long?): String {
            val name = versionName?.takeIf { it.isNotBlank() } ?: UNKNOWN_VERSION
            return if (versionCode == null) name else "$name ($versionCode)"
        }

        fun from(context: Context): AppInfo {
            val packageInfo = context.packageInfoOrNull()
            val applicationInfo = context.applicationInfo
            return AppInfo(
                versionName = packageInfo?.versionName ?: UNKNOWN_VERSION,
                versionCode = packageInfo?.let { PackageInfoCompat.getLongVersionCode(it) } ?: 0L,
                packageName = context.packageName,
                minSdk = applicationInfo.minSdkVersion,
                targetSdk = applicationInfo.targetSdkVersion,
            )
        }
    }
}

@Suppress("DEPRECATION")
private fun Context.packageInfoOrNull(): PackageInfo? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        packageManager.getPackageInfo(packageName, 0)
    }
} catch (e: PackageManager.NameNotFoundException) {
    null
}
