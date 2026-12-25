package com.masum.youtube

object VideoId {
    private val pattern = Regex("(?:v=|youtu\\.be/|/shorts/|/embed/|/live/)([A-Za-z0-9_-]{11})")
    private val rawId = Regex("^[A-Za-z0-9_-]{11}$")

    fun extract(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val value = url.trim()
        if (rawId.matches(value)) return value
        return pattern.find(value)?.groupValues?.get(1)
    }
}