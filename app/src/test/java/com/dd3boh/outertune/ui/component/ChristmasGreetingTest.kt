package com.dd3boh.outertune.ui.component

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ChristmasGreetingTest {
    private val christmas = LocalDate.of(2026, 12, 25)

    @Test
    fun `shown after an update until it is closed`() {
        assertTrue(christmasGreetingDue(seen = false, updated = true, today = christmas))
        assertFalse(christmasGreetingDue(seen = true, updated = true, today = christmas))
    }

    @Test
    fun `not on a first install, and not after the holidays`() {
        assertFalse(christmasGreetingDue(seen = false, updated = false, today = christmas))
        assertTrue(christmasGreetingDue(seen = false, updated = true, today = LocalDate.of(2027, 1, 6)))
        assertFalse(christmasGreetingDue(seen = false, updated = true, today = LocalDate.of(2027, 1, 7)))
    }
}
