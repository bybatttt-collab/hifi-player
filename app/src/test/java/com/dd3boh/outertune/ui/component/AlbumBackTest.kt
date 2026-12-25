package com.dd3boh.outertune.ui.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlbumBackTest {
    @Test
    fun `the total is said only when every song's length is known`() {
        assertEquals(588, albumLength(listOf(252, 336)))
        assertNull(albumLength(listOf(252, -1)))
        assertNull(albumLength(emptyList()))
    }
}
