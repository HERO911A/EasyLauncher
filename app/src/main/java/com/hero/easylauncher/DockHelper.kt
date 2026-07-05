package com.hero.easylauncher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.MediaStore

/**
 * iOS keeps Phone / Messages / Safari / Camera pinned in the dock by default.
 * We mirror that by resolving whichever apps the device actually has set as
 * defaults for calling, texting, browsing, and the camera - so this works
 * regardless of which specific apps are installed.
 */
object DockHelper {

    fun getDockApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val dock = mutableListOf<AppInfo>()

        resolveFirst(pm, Intent(Intent.ACTION_DIAL))?.let { dock.add(it) }
        resolveFirst(pm, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING))?.let { dock.add(it) }
        resolveFirst(pm, Intent(MediaStore.ACTION_IMAGE_CAPTURE))?.let { dock.add(it) }
        resolveFirst(pm, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER))?.let { dock.add(it) }

        return dock.distinctBy { it.packageName }
    }

    private fun resolveFirst(pm: PackageManager, intent: Intent): AppInfo? {
        val resolveInfo = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) ?: return null
        val pkg = resolveInfo.activityInfo.packageName
        val label = resolveInfo.loadLabel(pm).toString()
        val icon = resolveInfo.loadIcon(pm)
        return AppInfo(label, pkg, icon)
    }
}
