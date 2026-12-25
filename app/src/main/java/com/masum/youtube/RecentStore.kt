package com.masum.youtube

import android.content.Context

object RecentStore {
    private const val PREFS = "yt_recent"
    private const val KEY = "videos"
    private const val MAX = 20

    fun list(ctx: Context): List<String> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "") ?: ""
        return raw.split(",").filter { it.isNotBlank() }
    }

    fun add(ctx: Context, id: String) {
        if (id.isBlank()) return
        val items = list(ctx).toMutableList()
        items.remove(id)
        items.add(0, id)
        while (items.size > MAX) items.removeAt(items.size - 1)
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, items.joinToString(",")).apply()
    }
}
