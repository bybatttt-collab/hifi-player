package com.dd3boh.outertune.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dd3boh.outertune.R
import com.dd3boh.outertune.db.entities.AlbumWithSongs
import com.dd3boh.outertune.ui.theme.HifiPlayerTextFont
import com.dd3boh.outertune.utils.makeTimeString

/**
 * The length of a whole album in seconds, or null when a song's own is not known: a total that
 * leaves a song out would be a wrong one.
 */
internal fun albumLength(durations: List<Int>): Int? =
    if (durations.isEmpty() || durations.any { it <= 0 }) null else durations.sum()

/**
 * The back of an album's cover, as a hi-fi panel: its songs with their lengths, the year, how many
 * they are and how long it all lasts. One list, with no side A and side B: what the app knows of an
 * album does not say where a side ends, and it is never made up.
 */
@Composable
fun AlbumBack(album: AlbumWithSongs, onFlip: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(4.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainer)
            .border(1.dp, colors.outlineVariant, shape)
            .clickable(onClickLabel = stringResource(R.string.hifi_back_flip), role = Role.Button, onClick = onFlip)
            .padding(16.dp)
    ) {
        Text(album.album.title, color = colors.primary, fontFamily = HifiPlayerTextFont, fontSize = 26.sp, lineHeight = 32.sp)
        if (album.artists.isNotEmpty()) {
            Text(
                text = album.artists.joinToString { it.name },
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        HorizontalDivider(Modifier.padding(top = 16.dp, bottom = 8.dp), color = colors.outline)

        album.songs.forEachIndexed { index, song ->
            AlbumBackRow(index + 1, song.song.title, song.song.duration.takeIf { it > 0 }?.let { makeTimeString(it * 1000L) }.orEmpty())
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = colors.outline)
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            album.album.year?.let { AlbumBackFact(stringResource(R.string.hifi_back_year), it.toString()) }
            AlbumBackFact(stringResource(R.string.hifi_back_songs), album.songs.size.toString())
            albumLength(album.songs.map { it.song.duration })?.let {
                AlbumBackFact(stringResource(R.string.hifi_back_length), makeTimeString(it * 1000L))
            }
        }
    }
}

@Composable
private fun AlbumBackRow(number: Int, title: String, length: String) {
    val colors = MaterialTheme.colorScheme
    val line = colors.outline
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(number.toString(), color = colors.onSurface, fontFamily = HifiPlayerTextFont, fontSize = 14.sp, modifier = Modifier.width(30.dp))
        Text(
            text = title,
            color = colors.onSurface,
            style = MaterialTheme.typography.bodyLarge,
            onTextLayout = { layout = it },
            modifier = Modifier
                .weight(1f)
                // Dots from the end of the title's last line to the length.
                .drawBehind {
                    val text = layout ?: return@drawBehind
                    val last = text.lineCount - 1
                    val from = text.getLineRight(last) + 8.dp.toPx()
                    if (length.isNotEmpty() && from < size.width) {
                        val y = text.getLineBaseline(last)
                        drawLine(
                            line, Offset(from, y), Offset(size.width, y), 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.dp.toPx(), 2.dp.toPx())),
                        )
                    }
                }
        )
        Text(length, color = colors.onSurface, fontFamily = HifiPlayerTextFont, fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun AlbumBackFact(name: String, value: String) {
    Column {
        Text(name.uppercase(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = HifiPlayerTextFont, fontSize = 12.sp)
        Text(value, color = MaterialTheme.colorScheme.primary, fontFamily = HifiPlayerTextFont, fontSize = 20.sp)
    }
}
