package com.masum.youtube

object VideoId {
    private val pattern = Regex("(?:v=|youtu\\.be/|/shorts/|/embed/|/live/)([A-Za-z0-9_-]{11})")

    fun extract(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return pattern.find(url)?.groupValues?.get(1)
    }
}
