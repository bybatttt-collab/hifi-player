package com.dd3boh.outertune.ui.component

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dd3boh.outertune.R
import com.dd3boh.outertune.constants.ChristmasGreetingSeenKey
import com.dd3boh.outertune.ui.dialog.DefaultDialog
import com.dd3boh.outertune.utils.rememberPreference
import java.time.LocalDate

/** The last day of the greeting: whoever updates after the holidays is not wished a merry Christmas. */
private val LAST_DAY: LocalDate = LocalDate.of(2027, 1, 6)

/** Once, after an update and not on a first install, and only over the holidays. */
internal fun christmasGreetingDue(seen: Boolean, updated: Boolean, today: LocalDate): Boolean =
    !seen && updated && !today.isAfter(LAST_DAY)

private fun Context.wasUpdated(): Boolean = runCatching {
    packageManager.getPackageInfo(packageName, 0).let { it.lastUpdateTime > it.firstInstallTime }
}.getOrDefault(false)

@Composable
fun ChristmasGreeting() {
    val context = LocalContext.current
    val updated = remember { context.wasUpdated() }
    var seen by rememberPreference(ChristmasGreetingSeenKey, defaultValue = false)
    if (!christmasGreetingDue(seen, updated, LocalDate.now())) return

    DefaultDialog(
        onDismiss = { seen = true },
        scrollable = true,
        buttons = {
            TextButton(onClick = { seen = true }) { Text(stringResource(R.string.hifi_christmas_close)) }
        },
    ) {
        Image(
            painter = painterResource(R.drawable.hifi_christmas),
            contentDescription = stringResource(R.string.hifi_christmas_image),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.hifi_christmas_news),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        )
    }
}
