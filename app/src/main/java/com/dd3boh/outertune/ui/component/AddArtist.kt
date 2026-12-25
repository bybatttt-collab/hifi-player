package com.dd3boh.outertune.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dd3boh.outertune.LocalDatabase
import com.dd3boh.outertune.R
import com.dd3boh.outertune.ui.dialog.TextFieldDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Where a song's artist would be, when it has none: types one in. Last.fm takes no song without an
 * artist, so until then the song is not scrobbled.
 */
@Composable
fun AddArtist(songId: String, enabled: Boolean) {
    var open by rememberSaveable(songId) { mutableStateOf(false) }
    Text(
        text = stringResource(R.string.hifi_artist_add),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodySmall,
        maxLines = 1,
        modifier = Modifier
            .clickable(enabled = enabled, role = Role.Button) { open = true }
            .padding(top = 6.dp, bottom = 6.dp, end = 4.dp)
    )
    if (open) AddArtistDialog(songId, onDismiss = { open = false })
}

@Composable
private fun AddArtistDialog(songId: String, onDismiss: () -> Unit) {
    val database = LocalDatabase.current
    val others by produceState(emptyList<String>(), songId) {
        value = withContext(Dispatchers.IO) { database.albumSongsWithoutArtist(songId) }
    }
    // Off to begin with: on a compilation the other songs may be by someone else.
    var wholeAlbum by rememberSaveable { mutableStateOf(false) }
    TextFieldDialog(
        title = { Text(stringResource(R.string.hifi_artist_missing)) },
        placeholder = { Text(stringResource(R.string.hifi_artist_name)) },
        isInputValid = { it.isNotBlank() },
        onDone = { name ->
            val songs = if (wholeAlbum) others + songId else listOf(songId)
            database.transaction { nameMissingArtist(songs, name) }
        },
        onDismiss = onDismiss,
        extraContent = if (others.isEmpty()) null else {
            {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(wholeAlbum, role = Role.Checkbox) { wholeAlbum = it }
                        .padding(vertical = 8.dp)
                ) {
                    Checkbox(checked = wholeAlbum, onCheckedChange = null, modifier = Modifier.padding(end = 12.dp))
                    Text(stringResource(R.string.hifi_artist_album, others.size), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
    )
}
