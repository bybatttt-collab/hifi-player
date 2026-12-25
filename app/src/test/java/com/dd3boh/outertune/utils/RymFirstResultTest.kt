package com.dd3boh.outertune.utils

import java.net.URLEncoder
import org.junit.Assert.*
import org.junit.Test

class RymFirstResultTest {
    private val album = "https://rateyourmusic.com/release/album/autechre/tri-repetae/"

    @Test fun unwrapsGoogleLinkWithUnicodeAndScope() {
        assertEquals(album, RymFirstResult.resultUrl("/url?q=${URLEncoder.encode(album, "UTF-8")}&sa=U", true))
        assertNull(RymFirstResult.resultUrl(album, false))
    }

    @Test fun ignoresUnrelatedAndUnsafeTargets() {
        listOf("javascript:alert(1)", "https://example.com/release/album/test/", "https://rateyourmusic.com.evil.example/release/x/", "https://evil@rateyourmusic.com/release/x/", "http://rateyourmusic.com/release/x/", "https://rateyourmusic.com/artist/autechre").forEach { assertNull(it, RymFirstResult.resultUrl(it, true)) }
    }

    private fun result(link: String, heading: String) =
        RymFirstResult.Candidate(link, heading, heading + "Rate Your Musichttps://rateyourmusic.com › release")

    @Test fun opensTheFirstRymResultWhateverItsName() {
        val first = result("https://www.google.com/goto?url=CAESaaa", "Frauenlob by Sequentia (Album)")
        val second = result("https://www.google.com/goto?url=CAESbbb", "Edda by Sequentia (Album)")
        assertEquals(first.href, RymFirstResult.pick(listOf(first, second), RymFirstResult.Wanted(true)))
        assertNull(RymFirstResult.pick(emptyList(), RymFirstResult.Wanted(true)))
    }

    @Test fun prefersADirectLinkAndRefusesOtherSites() {
        val wanted = RymFirstResult.Wanted(true)
        assertEquals(album, RymFirstResult.pick(listOf(result(album, "Tri Repetae by Autechre")), wanted))
        val elsewhere = RymFirstResult.Candidate("https://www.google.com/goto?url=CAESccc", "Tri Repetae", "Tri Repetae https://example.com")
        assertNull(RymFirstResult.pick(listOf(elsewhere, result("https://evil.example/goto?url=x", "Tri Repetae")), wanted))
    }

    @Test fun onlyTheGoogleResultsPageIsRead() {
        assertTrue(RymFirstResult.isResultsPage("https://www.google.com/search?q=a+site%3Arateyourmusic.com%2Frelease%2F"))
        listOf("https://consent.google.com/m", "https://rateyourmusic.com/search?q=a", "http://www.google.com/search?q=a").forEach { assertFalse(it, RymFirstResult.isResultsPage(it)) }
    }
}
