package com.dd3boh.outertune.ui.theme

import org.junit.Assert.assertSame
import org.junit.Test

class HifiTypographyTest {
    @Test fun latinNamesKeepDigitalTypefaceEvenWhenLong() {
        for (name in listOf("Cellophane", "Björk", "The Complete Science Fiction Sessions")) {
            assertSame(HifiTitleFont, hifiPlayerFont(name))
        }
    }

    @Test fun supportedNonLatinScriptsAreNotExcludedByLanguage() {
        assertSame(HifiTitleFont, hifiPlayerFont("無人テレビの設計図"))
        assertSame(HifiTitleFont, hifiPlayerFont("Привет Мир"))
    }

    @Test fun mixedScriptNamesAllowPerGlyphPlatformFallback() {
        // Requesting the face does not assert that it contains Arabic: rendering falls back
        // per glyph on Android rather than switching all the Latin characters to another face.
        assertSame(HifiTitleFont, hifiPlayerFont("Björk — موسيقى"))
    }
}
