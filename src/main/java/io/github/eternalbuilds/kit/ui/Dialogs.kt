package io.github.eternalbuilds.kit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Asks before something that can't be undone, such as removing a forward or a folder. The
 * confirm button is in the error colour.
 */
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
  AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text(title) },
      text = { Text(text) },
      confirmButton = {
        TextButton(
            onClick = {
              onDismiss()
              onConfirm()
            },
        ) {
          Text(confirmLabel, color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) } },
  )
}

/**
 * A page's bottom bar: its main buttons ([content], such as Save), then, when [removeLabel] is
 * set, a red text button across the page for removing what the page shows, such as "Remove
 * forward". Every EternalBuilds page that removes something puts it here, and asks first with
 * [ConfirmDialog].
 */
@Composable
fun BottomActions(
    modifier: Modifier = Modifier,
    removeLabel: String? = null,
    onRemove: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
  Column(
      modifier
          .fillMaxWidth()
          .background(pageBackground())
          .navigationBarsPadding()
          .imePadding()
          .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = if (removeLabel != null) 4.dp else 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    content()
    if (removeLabel != null) {
      TextButton(onClick = onRemove, modifier = Modifier.fillMaxWidth()) {
        Text(removeLabel, color = MaterialTheme.colorScheme.error)
      }
    }
  }
}

/** One secondary button for [BottomActions], such as "Send test SMS": tonal and full width. */
@Composable
fun SecondaryAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
  FilledTonalButton(onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth().heightIn(min = ActionHeight)) {
    Text(label, textAlign = TextAlign.Center)
  }
}

/**
 * Two secondary buttons side by side for [BottomActions], such as "Test connection" and "Send
 * test SMS", so a page with two checks keeps the same bar height as a page with one. Each is
 * [SecondaryAction]'s style; a label that doesn't fit wraps onto a second line.
 */
@Composable
fun SecondaryActionPair(
    first: String,
    onFirst: () -> Unit,
    second: String,
    onSecond: () -> Unit,
    firstEnabled: Boolean = true,
    secondEnabled: Boolean = true,
) {
  Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    SecondaryAction(first, onFirst, Modifier.weight(1f).fillMaxHeight(), firstEnabled)
    SecondaryAction(second, onSecond, Modifier.weight(1f).fillMaxHeight(), secondEnabled)
  }
}

/** The height of every full-width button at the bottom of a page. */
private val ActionHeight = 52.dp
