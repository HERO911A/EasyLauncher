package com.hero.easylauncher

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import org.json.JSONObject

/**
 * Scans installed launchable apps and buckets them into the folders
 * defined in assets/categories.json.
 *
 * Matching order:
 *  1. Exact/substring match against package_rules in categories.json
 *  2. Fallback to Android's own ApplicationInfo.category (API 26+),
 *     mapped through google_category_map
 *  3. Anything left over goes into "Other"
 *
 * To fine-tune results, edit app/src/main/assets/categories.json and
 * add more package name keywords under the relevant folder - no code
 * changes needed.
 */
class AppCategorizer(private val context: Context) {

    private val folderOrder: List<String>
    private val packageRules: Map<String, List<String>>
    private val googleCategoryMap: Map<String, String>

    init {
        val json = context.assets.open("categories.json").bufferedReader().use { it.readText() }
        val root = JSONObject(json)

        folderOrder = root.getJSONArray("folders").let { arr ->
            (0 until arr.length()).map { arr.getString(it) }
        }

        packageRules = root.getJSONObject("package_rules").let { rulesObj ->
            rulesObj.keys().asSequence().associateWith { folder ->
                val arr = rulesObj.getJSONArray(folder)
                (0 until arr.length()).map { arr.getString(it) }
            }
        }

        googleCategoryMap = root.getJSONObject("google_category_map").let { catObj ->
            catObj.keys().asSequence().associateWith { catObj.getString(it) }
        }
    }

    fun buildFolders(): List<FolderInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(mainIntent, 0)

        val folders = folderOrder.associateWith { FolderInfo(it) }.toMutableMap()
        // safety net in case json is missing a folder name
        if ("Other" !in folders) folders["Other"] = FolderInfo("Other")

        for (resolveInfo in resolved) {
            val pkg = resolveInfo.activityInfo.packageName
            if (pkg == context.packageName) continue // don't list ourselves

            val label = resolveInfo.loadLabel(pm).toString()
            val icon = resolveInfo.loadIcon(pm)
            val app = AppInfo(label, pkg, icon)

            val folderName = classify(pkg, pm)
            folders.getOrPut(folderName) { FolderInfo(folderName) }.apps.add(app)
        }

        folders.values.forEach { it.apps.sortBy { app -> app.label.lowercase() } }

        // return in the fixed order from json, dropping empty folders
        return folderOrder.mapNotNull { folders[it] }.filter { it.apps.isNotEmpty() } +
            folders.values.filter { it.name !in folderOrder && it.apps.isNotEmpty() }
    }

    private fun classify(pkg: String, pm: PackageManager): String {
        for ((folder, keywords) in packageRules) {
            if (keywords.any { pkg.contains(it, ignoreCase = true) }) return folder
        }

        // fallback: Android's own app category (API 26+)
        try {
            val info: ApplicationInfo = pm.getApplicationInfo(pkg, 0)
            if (info.category >= 0) {
                googleCategoryMap[info.category.toString()]?.let { return it }
            }
        } catch (_: Exception) {
            // ignore, fall through to Other
        }

        return "Other"
    }
}
