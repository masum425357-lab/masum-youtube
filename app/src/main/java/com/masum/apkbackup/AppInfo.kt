package com.masum.apkbackup

import android.graphics.drawable.Drawable

data class AppInfo(
    val label: String,
    val packageName: String,
    val sourceDir: String,
    val splitSourceDirs: List<String>,
    val icon: Drawable,
    val isSplit: Boolean
)
