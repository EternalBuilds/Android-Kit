package io.github.eternalbuilds.kit.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------------------------
// Rows of a long, selectable list, the same in every EternalBuilds app (AudioRecords' library,
// SMS2Email+'s SMS log): a sticky group heading, and rows straight on the page with a thin
// divider, no cards. A long press selects; while selecting, a tap selects too, and a selected
// row is filled with the selection colour and shows a tick in its circle.
// ---------------------------------------------------------------------------------------------

/** A group's heading, such as "Today" and "5 · 27 MB"; for a LazyColumn's stickyHeader. */
@Composable
fun ListGroupHeader(title: String, detail: String? = null, background: Color = MaterialTheme.colorScheme.surface) {
  Row(
      Modifier.fillMaxWidth().background(background).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    if (detail != null) {
      Spacer(Modifier.width(8.dp))
      Text(detail, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

/**
 * A list row. [icon] sits in a circle of [iconBackground] and [iconTint]; selected, the circle
 * turns primary with a tick. [onClick] runs when not selecting; [onToggle] selects.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SelectableRow(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    selected: Boolean,
    selecting: Boolean,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    headline: @Composable () -> Unit,
    supporting: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    clickLabel: String? = null,
    selectLabel: String? = null,
) {
  val haptics = LocalHapticFeedback.current
  ListItem(
      modifier =
          Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
              .clip(RoundedCornerShape(16.dp))
              .combinedClickable(
                  onClick = { if (selecting) onToggle() else onClick() },
                  onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggle()
                  },
                  onClickLabel = if (selecting) selectLabel else clickLabel,
                  onLongClickLabel = selectLabel,
              ),
      colors =
          ListItemDefaults.colors(
              containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent),
      leadingContent = {
        Box(
            Modifier.size(44.dp).background(if (selected) MaterialTheme.colorScheme.primary else iconBackground, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
          Icon(
              if (selected) Icons.Default.Check else icon,
              contentDescription = null,
              tint = if (selected) MaterialTheme.colorScheme.onPrimary else iconTint,
          )
        }
      },
      headlineContent = headline,
      supportingContent = supporting,
      trailingContent = trailing,
  )
  HorizontalDivider(Modifier.padding(start = 76.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
}
