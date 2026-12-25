package com.dd3boh.outertune.utils

import java.net.URI
import java.net.URLDecoder

/**
 * Picks the RYM page out of the Google results shown in the built-in browser.
 *
 * Google answers a request made outside a browser with a page asking for JavaScript, and its
 * results no longer name their target: each is an opaque google.com/goto?url= link, which
 * redirects to the page. So the results are read from the page once the browser has drawn it.
 */
object RymFirstResult {
    /** What to look for on the results page. */
    data class Wanted(val album: Boolean)
    data class Candidate(val href: String, val heading: String, val text: String)

    private val GOOGLE = setOf("www.google.com", "google.com", "www.google.it", "google.it")

    fun isResultsPage(raw: String): Boolean = runCatching {
        URI(raw).let { it.scheme == "https" && it.host in GOOGLE && it.path == "/search" }
    }.getOrDefault(false)

    fun resultUrl(raw: String, album: Boolean): String? = runCatching {
        var uri = URI("https://www.google.com").resolve(raw)
        if (uri.host in GOOGLE && uri.path == "/url") {
            val query = uri.rawQuery.orEmpty().split('&').map { it.substringBefore('=') to URLDecoder.decode(it.substringAfter('=', ""), "UTF-8") }.toMap()
            uri = URI(query["q"] ?: query["url"] ?: return null)
        }
        val prefix = if (album) "/release/" else "/song/"
        if (uri.scheme != "https" || uri.host !in setOf("rateyourmusic.com", "www.rateyourmusic.com") || uri.userInfo != null || uri.port !in setOf(-1, 443) || !uri.path.orEmpty().startsWith(prefix)) null else uri.toString()
    }.getOrNull()

    private fun opaqueLink(candidate: Candidate): String? = runCatching {
        val uri = URI("https://www.google.com").resolve(candidate.href)
        if (uri.scheme == "https" && uri.host in GOOGLE && uri.path == "/goto" && uri.userInfo == null &&
            candidate.text.contains("https://rateyourmusic.com")) uri.toString() else null
    }.getOrNull()

    /** The first RYM page among the results, whatever its name: Mattia's choice, 25 December 2026. */
    fun pick(candidates: List<Candidate>, wanted: Wanted): String? =
        candidates.firstNotNullOfOrNull { resultUrl(it.href, wanted.album) ?: opaqueLink(it) }

    /** Lists the results as JSON: their link, their heading and all their text. */
    const val READ_RESULTS = """(function(){return JSON.stringify([...document.querySelectorAll('a[href]')]
        .map(function(a){var h=a.querySelector('h3,[role=heading]');return h&&{href:a.href.slice(0,4000),heading:h.textContent.slice(0,300),text:a.textContent.slice(0,600)};})
        .filter(Boolean).slice(0,20));})()"""
}
