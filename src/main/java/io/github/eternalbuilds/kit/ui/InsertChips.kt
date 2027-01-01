package io.github.eternalbuilds.kit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------------------------
// Chips under a text field that insert a part, such as {name} or {date:dd MMM}, at the cursor.
// The same in every EternalBuilds editor: they wrap onto more lines rather than scroll sideways,
// so no chip is hidden.
// ---------------------------------------------------------------------------------------------

/** Inserts [text] at the cursor of this value, replacing any selection. */
fun TextFieldValue.insertAtCursor(text: String): TextFieldValue {
  val start = selection.min
  val out = this.text.substring(0, start) + text + this.text.substring(selection.max)
  return TextFieldValue(out, TextRange(start + text.length))
}

/** The row the chips sit in, under their field. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsertChipRow(modifier: Modifier = Modifier, content: @Composable FlowRowScope.() -> Unit) {
  FlowRow(
      modifier.fillMaxWidth().padding(top = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      content = content,
  )
}

/** One chip that inserts something when tapped. */
@Composable
fun InsertChip(icon: ImageVector, label: String, onClick: () -> Unit) {
  AssistChip(onClick = onClick, label = { Text(label) }, leadingIcon = { Icon(icon, null, Modifier.size(AssistChipDefaults.IconSize)) })
}

/**
 * A chip that opens a menu of date or time [formats], each shown as written and, when [example]
 * is given, as it would come out.
 */
@Composable
fun FormatChip(
    icon: ImageVector,
    label: String,
    formats: List<String>,
    example: ((String) -> String)? = null,
    onPick: (String) -> Unit,
) {
  var open by remember { mutableStateOf(false) }
  Box {
    InsertChip(icon, label) { open = true }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      for (f in formats) {
        DropdownMenuItem(
            text = {
              Column {
                Text(f, fontFamily = FontFamily.Monospace)
                example?.let {
                  Text(it(f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            },
            onClick = {
              open = false
              onPick(f)
            },
        )
      }
    }
  }
}
