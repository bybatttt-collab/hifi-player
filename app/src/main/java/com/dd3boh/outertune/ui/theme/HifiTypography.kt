package com.dd3boh.outertune.ui.theme

import androidx.compose.ui.text.font.FontFamily

/** The digital face selected from the earlier hardware-player reference. */
val HifiPlayerTextFont = HifiTitleFont

/**
 * Always request the digital face, including for long and non-Latin names. Android's font
 * fallback resolves missing glyphs individually, without replacing an entire mixed-script title.
 * Keep the text argument for callers that previously selected a typeface from the title.
 */
@Suppress("UNUSED_PARAMETER")
fun hifiPlayerFont(text: String): FontFamily = HifiPlayerTextFont
