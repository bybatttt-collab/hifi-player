package com.zionhuang.innertube

import com.zionhuang.innertube.models.getItems
import com.zionhuang.innertube.models.response.BrowseResponse
import com.zionhuang.innertube.pages.AlbumPage
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Sequentia's "Edda", saved 25 Dec 2026, signed out in Italian: Elizabeth Gaver has no page on
 * YouTube Music, so her name is plain text. Her songs were stored with no artist and not scrobbled.
 */
@OptIn(ExperimentalSerializationApi::class)
class AlbumUnlinkedArtistTest {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    @Test
    fun `an artist without a page of their own is still named`() {
        val response = json.decodeFromString<BrowseResponse>(javaClass.getResource("/album/VLOLAK5uy_msmRNe-VJEqfCcVdhPeYOkEM_RzfvZSBE.json")!!.readText())
        val songs = AlbumPage.playlistShelf(response)!!.contents.getItems().mapNotNull { AlbumPage.getSong(it) }
        assertEquals(
            listOf(
                "EDDA: Leikur elds og isa" to listOf("Elizabeth Gaver"),
                "EDDA: Veit ek at ek hekk" to listOf("Benjamin Bagby"),
                "EDDA: Nu ero komnar til konungs husa" to listOf("Susanne Norin", "Barbara Thornton", "Elizabeth Gaver"),
            ),
            songs.map { it.title to it.artists.map { artist -> artist.name } },
        )
        assertEquals(null, songs[0].artists.single().id)
        assertTrue(songs[1].artists.single().id!!.startsWith("UC"))
    }

    @Test
    fun `every song of the album names somebody, live`() = runBlocking {
        assumeTrue(System.getenv("HIFI_LIVE_TESTS") == "1")
        val page = YouTube.album("MPREb_MwqhCAbZHMv").getOrThrow()
        assertTrue(page.songs.isNotEmpty())
        assertEquals(emptyList<String>(), page.songs.filter { it.artists.isEmpty() }.map { it.title })
    }
}
