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
    data class Wanted(val title: String, val album: Boolean)
    data class Candidate(val href: String, val heading: String, val text: String)

    private val GOOGLE = setOf("www.google.com", "google.com", "www.google.it", "google.it")
    private val BRACKETED = Regex("[(\\[][^)\\]]*[)\\]]")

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

    /** Punctuation differs between the two sites, "EDDA: ..." and "Edda - ...". */
    private fun words(text: String) = text.replace(Regex("[^\\p{L}\\p{M}\\p{N}]+"), " ").trim()

    private fun opaqueLink(candidate: Candidate): String? = runCatching {
        val uri = URI("https://www.google.com").resolve(candidate.href)
        if (uri.scheme == "https" && uri.host in GOOGLE && uri.path == "/goto" && uri.userInfo == null &&
            candidate.text.contains("https://rateyourmusic.com")) uri.toString() else null
    }.getOrNull()

    /**
     * The first result whose heading names the title, or null, which leaves the results on
     * screen: opening the first one regardless could show another record by the same artist.
     * An edition in brackets, "(Remastered)", is not part of the name to find.
     */
    fun pick(candidates: List<Candidate>, wanted: Wanted): String? {
        val name = words(wanted.title.replace(BRACKETED, " ")).ifBlank { words(wanted.title) }
        return candidates.firstNotNullOfOrNull { candidate ->
            if (!LibrarySearch.matches(name, words(candidate.heading))) null
            else resultUrl(candidate.href, wanted.album) ?: opaqueLink(candidate)
        }
    }

    /** Lists the results as JSON: their link, their heading and all their text. */
    const val READ_RESULTS = """(function(){return JSON.stringify([...document.querySelectorAll('a[href]')]
        .map(function(a){var h=a.querySelector('h3,[role=heading]');return h&&{href:a.href.slice(0,4000),heading:h.textContent.slice(0,300),text:a.textContent.slice(0,600)};})
        .filter(Boolean).slice(0,20));})()"""
}
