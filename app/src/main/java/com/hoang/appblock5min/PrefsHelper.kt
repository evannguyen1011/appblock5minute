package com.hoang.appblock5min

import android.content.Context
import android.content.SharedPreferences

object PrefsHelper {
    const val PREFS_NAME = "app_block_prefs"
    const val KEY_BLOCKED = "blocked_packages"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getBlockedSet(context: Context): MutableSet<String> {
        val stored = prefs(context).getStringSet(KEY_BLOCKED, emptySet()) ?: emptySet()
        return HashSet(stored)
    }

    fun setBlocked(context: Context, packageName: String, blocked: Boolean) {
        val current = getBlockedSet(context)
        if (blocked) current.add(packageName) else current.remove(packageName)
        prefs(context).edit().putStringSet(KEY_BLOCKED, current).apply()
    }
}
