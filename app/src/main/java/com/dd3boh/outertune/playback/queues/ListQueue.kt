package com.dd3boh.outertune.playback.queues

import com.dd3boh.outertune.models.MediaMetadata

class ListQueue(
    override val playlistId: String? = null,
    val title: String? = null,
    val items: List<MediaMetadata>,
    override val startShuffled: Boolean = false,
    val startIndex: Int = 0,
    val position: Long = 0L,
) : Queue {
    override val preloadItem: MediaMetadata? = null
    override suspend fun getInitialStatus() = Queue.Status(title, items, startIndex, position)
    override fun hasNextPage(): Boolean = false
    override suspend fun nextPage() = throw UnsupportedOperationException()

    companion object {
        /**
         * [song] and nothing after it, for a song tapped in a search: HiFi puts no song in the
         * queue that was not asked for. Named with the artist too, because the board tells queues
         * apart by title, and a song often has the title of its album, whose queue it would replace.
         */
        fun single(song: MediaMetadata) = ListQueue(
            title = (listOf(song.title) + song.artists.take(1).map { it.name }).joinToString(" – "),
            items = listOf(song),
        )
    }
}