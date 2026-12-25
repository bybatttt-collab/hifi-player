package com.dd3boh.outertune.ui.menu

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dd3boh.outertune.R
import com.dd3boh.outertune.ui.dialog.DefaultDialog

/** What was typed in [EditSongDialog]. One artist a line: a comma can be part of a name. */
internal object SongEdit {
    fun artistsOf(text: String): List<String> = text.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()

    /** A song keeps a title, and an artist if it had one: without one Last.fm is sent nothing. */
    fun valid(title: String, typed: List<String>, before: List<String>): Boolean =
        title.isNotBlank() && (typed.isNotEmpty() || before.isEmpty())
}

/** Title and artists of a song. [onSave] is given null for artists that were left as they are. */
@Composable
fun EditSongDialog(
    title: String,
    artists: List<String>,
    onDismiss: () -> Unit,
    onSave: (title: String, artists: List<String>?) -> Unit,
) {
    var newTitle by rememberSaveable { mutableStateOf(title) }
    var newArtists by rememberSaveable { mutableStateOf(artists.joinToString("\n")) }
    val typed = SongEdit.artistsOf(newArtists)
    DefaultDialog(
        onDismiss = onDismiss,
        icon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
        title = { Text(stringResource(R.string.edit_song)) },
        scrollable = true,
        buttons = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
            TextButton(
                enabled = SongEdit.valid(newTitle, typed, artists),
                onClick = {
                    onDismiss()
                    onSave(newTitle.trim(), typed.takeIf { it != artists })
                },
            ) { Text(stringResource(android.R.string.ok)) }
        },
    ) {
        OutlinedTextField(
            value = newTitle,
            onValueChange = { newTitle = it },
            label = { Text(stringResource(R.string.hifi_edit_title)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        )
        OutlinedTextField(
            value = newArtists,
            onValueChange = { newArtists = it },
            label = { Text(stringResource(R.string.hifi_edit_artist)) },
            supportingText = { Text(stringResource(R.string.hifi_edit_artist_hint)) },
            maxLines = 4,
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp),
        )
    }
}
