package com.dd3boh.outertune.utils

import android.content.Context
import java.net.URLEncoder

object RymLinks {
    fun searchUrl(title: String, artists: List<String>, album: Boolean): String? {
        if (title.isBlank()) return null
        val scope = if (album) "site:rateyourmusic.com/release/" else "site:rateyourmusic.com/song/"
        val query = (artists.filter { it.isNotBlank() } + title.trim() + scope).joinToString(" ")
        return "https://www.google.com/search?q=" + URLEncoder.encode(query, "UTF-8")
    }

    fun open(context: Context, title: String, artists: List<String>, album: Boolean) {
        val url = searchUrl(title, artists, album) ?: return
        RymBrowser.open(url, RymFirstResult.Wanted(title.trim(), album))
    }
}
