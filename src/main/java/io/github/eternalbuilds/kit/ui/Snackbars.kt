package io.github.eternalbuilds.kit.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.eternalbuilds.kit.R

/** What a short message reports: nothing in particular, something that worked, or a failure. */
enum class MessageTone {
  INFO,
  OK,
  ERROR,
}

/**
 * A Snackbar's text and [tone]. An error stays longer, since it often carries a server's reason
 * that takes a while to read.
 */
class ToneMessage(override val message: String, val tone: MessageTone = MessageTone.INFO) : SnackbarVisuals {
  override val actionLabel: String? = null
  override val withDismissAction: Boolean = false
  override val duration: SnackbarDuration = if (tone == MessageTone.ERROR) SnackbarDuration.Long else SnackbarDuration.Short
}

/**
 * Material's Snackbar host, with a tick before a message that worked and an error mark before a
 * failure, so the result never relies on the words alone. Show messages as [ToneMessage].
 */
@Composable
fun ToneSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
  SnackbarHost(state, modifier) { data ->
    val tone = (data.visuals as? ToneMessage)?.tone ?: MessageTone.INFO
    Snackbar {
      Row(verticalAlignment = Alignment.CenterVertically) {
        when (tone) {
          // The inverse colours are Material's own for text and marks on a Snackbar.
          MessageTone.OK -> Icon(Icons.Outlined.CheckCircle, stringResource(R.string.kit_done), Modifier.size(20.dp), MaterialTheme.colorScheme.inversePrimary)
          MessageTone.ERROR -> Icon(Icons.Outlined.ErrorOutline, stringResource(R.string.kit_error), Modifier.size(20.dp), MaterialTheme.colorScheme.errorContainer)
          MessageTone.INFO -> {}
        }
        if (tone != MessageTone.INFO) Spacer(Modifier.width(12.dp))
        Text(data.visuals.message)
      }
    }
  }
}
