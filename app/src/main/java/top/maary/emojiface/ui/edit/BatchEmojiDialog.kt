package top.maary.emojiface.ui.edit

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.maary.emojiface.R

enum class BatchResult { SAVED, NO_FACE, FAILED }

data class BatchState(
    val photos: List<Uri>,
    val saved: Int = 0,
    val skipped: Int = 0,
    val failed: Int = 0,
    val running: Boolean = false,
    val stopRequested: Boolean = false,
    val finished: Boolean = false
) {
    val completed get() = saved + skipped + failed

    fun record(result: BatchResult) = when (result) {
        BatchResult.SAVED -> copy(saved = saved + 1)
        BatchResult.NO_FACE -> copy(skipped = skipped + 1)
        BatchResult.FAILED -> copy(failed = failed + 1)
    }
}

@Composable
internal fun BatchEmojiDialog(
    batch: BatchState,
    options: List<String>,
    fontFamily: FontFamily?,
    onStart: (String?) -> Unit,
    onStop: () -> Unit,
    onDismiss: () -> Unit
) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val total = batch.photos.size
    AlertDialog(
        onDismissRequest = { if (!batch.running) onDismiss() },
        title = { Text(stringResource(R.string.batch_emoji)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (batch.running || batch.finished) {
                    Text(stringResource(R.string.batch_progress, batch.completed, total))
                    LinearProgressIndicator(
                        progress = { batch.completed.toFloat() / total },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(stringResource(R.string.batch_stats, batch.saved, batch.skipped, batch.failed))
                    if (batch.saved > 0) Text(stringResource(R.string.batch_folder))
                } else {
                    Text(stringResource(R.string.batch_intro, total))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selected == null,
                                onClick = { selected = null },
                                label = { Text(stringResource(R.string.batch_random)) }
                            )
                        }
                        items(options.distinct()) { emoji ->
                            FilterChip(
                                selected = selected == emoji,
                                onClick = { selected = emoji },
                                label = { Text(emoji, fontFamily = fontFamily, fontSize = 22.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            when {
                batch.finished -> TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) }
                batch.running -> TextButton(onClick = onStop, enabled = !batch.stopRequested) {
                    Text(stringResource(if (batch.stopRequested) R.string.batch_stopping else R.string.batch_stop))
                }
                else -> TextButton(onClick = { onStart(selected) }) {
                    Text(stringResource(R.string.batch_start))
                }
            }
        },
        dismissButton = {
            if (!batch.running && !batch.finished) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            }
        }
    )
}
