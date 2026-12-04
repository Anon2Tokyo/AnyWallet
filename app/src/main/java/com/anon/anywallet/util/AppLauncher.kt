package com.anon.anywallet.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri

data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable?
)

sealed interface LaunchResult {
    data object Success : LaunchResult
    data class Failure(val reason: String) : LaunchResult
}

object AppLauncher {

    fun launchTarget(
        context: Context,
        packageName: String?,
        deepLinkUri: String?
    ): LaunchResult {
        if (!deepLinkUri.isNullOrBlank()) {
            val uriIntent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLinkUri)).apply {
                if (!packageName.isNullOrBlank()) {
                    setPackage(packageName)
                }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = runCatching {
                context.startActivity(uriIntent)
                true
            }.getOrDefault(false)
            if (started) return LaunchResult.Success
        }

        if (!packageName.isNullOrBlank()) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return runCatching {
                    context.startActivity(launchIntent)
                    LaunchResult.Success
                }.getOrElse {
                    LaunchResult.Failure("无法打开目标应用: ${it.localizedMessage ?: packageName}")
                }
            }
            return LaunchResult.Failure("手机未安装该应用 ($packageName)")
        }

        return LaunchResult.Failure("未配置跳转目标，请先编辑卡片选择支付应用")
    }

    fun queryLaunchableApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
        val selfPkg = context.packageName
        return resolveInfos
            .asSequence()
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == selfPkg) return@mapNotNull null
                InstalledAppInfo(
                    label = info.loadLabel(pm).toString(),
                    packageName = pkg,
                    icon = runCatching { info.loadIcon(pm) }.getOrNull()
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }
}
