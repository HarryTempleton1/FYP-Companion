package com.example.fypcompanion.util

object UrlHelper {

    /**
     * Cleans up a link typed by the user. Returns null if it is blank or contains spaces.
     * Adds https:// when no scheme is given, so "example.com" still opens in a browser.
     */
    fun normalise(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return null
        val hasScheme = trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        return if (hasScheme) trimmed else "https://$trimmed"
    }
}
