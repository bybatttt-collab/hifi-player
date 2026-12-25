package com.dd3boh.outertune.ui.menu

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongEditTest {
    @Test
    fun `one artist a line, and a comma stays in the name`() {
        assertEquals(listOf("Earth, Wind & Fire", "Guest"), SongEdit.artistsOf(" Earth, Wind & Fire \n\nGuest\nGuest"))
    }

    @Test
    fun `a song cannot lose its title or its last artist`() {
        assertTrue(SongEdit.valid("Title", listOf("New"), listOf("Old")))
        assertFalse(SongEdit.valid(" ", listOf("New"), listOf("Old")))
        assertFalse(SongEdit.valid("Title", emptyList(), listOf("Old")))
        assertTrue(SongEdit.valid("Title", emptyList(), emptyList()))
    }
}
