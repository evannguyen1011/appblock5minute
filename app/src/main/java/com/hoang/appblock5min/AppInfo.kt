package com.hoang.appblock5min

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    var isBlocked: Boolean
)
