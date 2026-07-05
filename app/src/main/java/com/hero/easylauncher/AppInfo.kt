package com.hero.easylauncher

import android.graphics.drawable.Drawable

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

data class FolderInfo(
    val name: String,
    val apps: MutableList<AppInfo> = mutableListOf()
)
