package io.github.eternalbuilds.kit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
