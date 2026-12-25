package com.dd3boh.outertune.playback.queues

import com.dd3boh.outertune.models.MediaMetadata
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** A song tapped in a search plays alone: no other results, no radio. */
class SearchTapQueueTest {
    private val song = MediaMetadata(
        id = "x", title = "Kid A", artists = listOf(MediaMetadata.Artist(id = null, name = "Radiohead")), duration = 284, genre = null,
    )

    @Test
    fun `the queue holds the song and has no next page`() = runBlocking {
        val queue = ListQueue.single(song)
        assertEquals(listOf("x"), queue.getInitialStatus().items.map { it.id })
        assertFalse(queue.hasNextPage())
        assertEquals("not the album's title, whose queue it would replace", "Kid A – Radiohead", queue.title)
    }

    @Test
    fun `every search screen uses it`() {
        for (name in listOf("OnlineSearchResult", "OnlineSearchScreen", "LocalSearchScreen")) {
            val source = File("src/main/java/com/dd3boh/outertune/ui/screens/search/$name.kt").readText()
            assertTrue(name, "ListQueue.single(item.toMediaMetadata())" in source)
            assertFalse(name, "isRadio = true" in source)
        }
    }
}
