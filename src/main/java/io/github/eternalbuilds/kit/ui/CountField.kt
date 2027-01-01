package io.github.eternalbuilds.kit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.eternalbuilds.kit.R

/**
 * A count the user can type or step with − and +, such as "Keep last 5 backups". [text] is what
 * is typed, so a half-typed value is kept as it is; read it with toIntOrNull and check the range.
 * [unit] is the word after the number, such as "backups"; null when the context already
 * says it. The control is centred in its row. [error], when not null, shows under it; nothing is
 * reserved for it otherwise, so the field is evenly spaced inside its card.
 */
@Composable
fun CountField(
    text: String,
    onTextChange: (String) -> Unit,
    range: IntRange,
    unit: String? = null,
    error: String? = null,
) {
  val n = text.toIntOrNull()
  val isError = error != null
  Column(Modifier.fillMaxWidth()) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
      FilledTonalIconButton(onClick = { onTextChange(((n ?: (range.first + 1)) - 1).coerceIn(range).toString()) }) {
        Icon(Icons.Outlined.Remove, contentDescription = stringResource(R.string.kit_fewer))
      }
      Spacer(Modifier.size(12.dp))
      OutlinedTextField(
          value = text,
          onValueChange = { t -> onTextChange(t.filter { it.isDigit() }.take(range.last.toString().length)) },
          singleLine = true,
          isError = isError,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
          modifier = Modifier.width(96.dp),
      )
      Spacer(Modifier.size(12.dp))
      FilledTonalIconButton(onClick = { onTextChange(((n ?: (range.first - 1)) + 1).coerceIn(range).toString()) }) {
        Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.kit_more))
      }
      if (unit != null) {
        Spacer(Modifier.size(12.dp))
        Text(unit)
      }
    }
    error?.let { ErrorText(it, topPadding = 6.dp) }
  }
}
