package io.github.eternalbuilds.kit.ui

import android.app.TimePickerDialog
import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.eternalbuilds.kit.R
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

// ---------------------------------------------------------------------------------------------
// The filter row above a long list, the same in every EternalBuilds app: a search box, then a
// row of chips (sort first, then date range, time of day and any app-specific ones), then a
// centred count. Each chip clears with its own ✕, so there is no "Clear all".
//
// The date range uses Material 3's DateRangePicker, because Android's own date dialog picks
// one day only; the time of day uses Android's own clock dialog, twice (from, then to).
// ---------------------------------------------------------------------------------------------

/** The rounded search box. */
@Composable
fun SearchBox(text: String, onText: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
  OutlinedTextField(
      value = text,
      onValueChange = onText,
      modifier = modifier.fillMaxWidth(),
      placeholder = { Text(placeholder) },
      leadingIcon = { Icon(Icons.Default.Search, null) },
      trailingIcon = {
        if (text.isNotEmpty()) {
          IconButton(onClick = { onText("") }) { Icon(Icons.Default.Clear, stringResource(R.string.kit_clear_search)) }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(28.dp),
  )
}

// Fixed spacing for the filter area, so the gaps are the same whatever sits above or below:
// every chip row has ChipRowGap above and below it, and the count line is always CountLineHeight
// tall with its text (and pill, if any) centred, so nothing inside it changes its height.
private val ChipRowGap = 8.dp
private val CountLineHeight = 32.dp

/** The chips under the search box, scrolling sideways when they don't fit. */
@Composable
fun FilterChipRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
  Row(
      modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = ChipRowGap),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      content = content,
  )
}

/** A second row of chips, such as All, Failed and Sent, wrapping onto more lines when needed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterChipWrapRow(modifier: Modifier = Modifier, content: @Composable FlowRowScope.() -> Unit) {
  // The row above already leaves ChipRowGap under it, so this one only adds the gap below.
  FlowRow(
      modifier.fillMaxWidth().padding(bottom = ChipRowGap),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      content = content,
  )
}

/** The sort chip: shows the current order and opens a menu of [options]. */
@Composable
fun <T> SortChip(current: T, options: List<T>, label: @Composable (T) -> String, onPick: (T) -> Unit) {
  var open by remember { mutableStateOf(false) }
  Box {
    FilterChip(
        selected = false,
        onClick = { open = true },
        label = { Text(label(current)) },
        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Sort, null, Modifier.size(FilterChipDefaults.IconSize)) },
    )
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      for (option in options) {
        DropdownMenuItem(
            text = { Text(label(option)) },
            leadingIcon = { if (option == current) Icon(Icons.Default.Check, null) else Spacer(Modifier.size(24.dp)) },
            onClick = {
              open = false
              onPick(option)
            },
        )
      }
    }
  }
}

/** A date range chip; [from] and [to] are inclusive, and both null means no filter. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeChip(from: LocalDate?, to: LocalDate?, onChange: (LocalDate?, LocalDate?) -> Unit) {
  var picking by rememberSaveable { mutableStateOf(false) }
  val set = from != null || to != null
  FilterChip(
      selected = set,
      onClick = { picking = true },
      label = { Text(dateRangeLabel(from, to) ?: stringResource(R.string.kit_filter_date)) },
      leadingIcon = { Icon(Icons.Default.DateRange, null, Modifier.size(FilterChipDefaults.IconSize)) },
      trailingIcon = if (set) ({ ChipClear { onChange(null, null) } }) else null,
  )
  if (picking) {
    val picker =
        rememberDateRangePickerState(
            initialSelectedStartDateMillis = from?.toUtcMillis(),
            initialSelectedEndDateMillis = to?.toUtcMillis(),
        )
    DatePickerDialog(
        onDismissRequest = { picking = false },
        confirmButton = {
          TextButton(
              onClick = {
                picking = false
                val start = picker.selectedStartDateMillis?.toUtcDate()
                // A single day picked means just that day.
                onChange(start, picker.selectedEndDateMillis?.toUtcDate() ?: start)
              },
              enabled = picker.selectedStartDateMillis != null,
          ) { Text(stringResource(android.R.string.ok)) }
        },
        dismissButton = { TextButton(onClick = { picking = false }) { Text(stringResource(android.R.string.cancel)) } },
    ) {
      DateRangePicker(state = picker, modifier = Modifier.weight(1f))
    }
  }
}

/**
 * A time-of-day chip. Both ends are set together; when [from] is after [to] the range goes past
 * midnight, so 22:00 to 06:00 is the night. See [timeInRange].
 */
@Composable
fun TimeRangeChip(from: LocalTime?, to: LocalTime?, onChange: (LocalTime?, LocalTime?) -> Unit) {
  val context = LocalContext.current
  val set = from != null && to != null
  FilterChip(
      selected = set,
      onClick = { pickTimeRange(context, from, to) { f, t -> onChange(f, t) } },
      label = {
        Text(
            if (set) stringResource(R.string.kit_range, formatTimeOfDay(context, from), formatTimeOfDay(context, to))
            else stringResource(R.string.kit_filter_time))
      },
      leadingIcon = { Icon(Icons.Default.Schedule, null, Modifier.size(FilterChipDefaults.IconSize)) },
      trailingIcon = if (set) ({ ChipClear { onChange(null, null) } }) else null,
  )
}

/** One choice of a [MultiChoiceChip]: its [key], what it says, and an optional second line. */
data class ChipChoice<K>(val key: K, val label: String, val detail: String? = null)

/**
 * A chip that opens a checklist, such as folders or SIM cards. [label] names the chip with
 * nothing picked; one pick shows its name, more show [manyLabel]. Empty [selected] means all.
 */
@Composable
fun <K> MultiChoiceChip(
    label: String,
    icon: ImageVector,
    choices: List<ChipChoice<K>>,
    selected: Set<K>,
    manyLabel: (Int) -> String,
    onChange: (Set<K>) -> Unit,
) {
  var open by remember { mutableStateOf(false) }
  Box {
    FilterChip(
        selected = selected.isNotEmpty(),
        onClick = { open = true },
        label = {
          Text(
              when (selected.size) {
                0 -> label
                1 -> choices.firstOrNull { it.key == selected.first() }?.label ?: label
                else -> manyLabel(selected.size)
              })
        },
        leadingIcon = { Icon(icon, null, Modifier.size(FilterChipDefaults.IconSize)) },
        trailingIcon = if (selected.isNotEmpty()) ({ ChipClear { onChange(emptySet()) } }) else null,
    )
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      for (choice in choices) {
        val on = choice.key in selected
        DropdownMenuItem(
            text = {
              Column {
                Text(choice.label)
                choice.detail?.let {
                  Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            },
            leadingIcon = { Checkbox(checked = on, onCheckedChange = null) },
            onClick = { onChange(if (on) selected - choice.key else selected + choice.key) },
        )
      }
    }
  }
}

/** The centred line under the chips, such as "12 of 40" with a size pill after it. */
@Composable
fun ResultCount(text: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
  // A fixed height, so a size pill or none gives the same space above and below.
  Box(modifier.fillMaxWidth().height(CountLineHeight)) {
    Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
      Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      // The gap only when there is something after the text, so plain text stays centred.
      if (trailing != null) {
        Spacer(Modifier.width(8.dp))
        trailing()
      }
    }
  }
}

/** Whether [time] is in the range [from]..[to], both inclusive, which may go past midnight. */
fun timeInRange(time: LocalTime, from: LocalTime, to: LocalTime): Boolean =
    if (from <= to) time >= from && time <= to else time >= from || time <= to

@Composable
private fun ChipClear(onClick: () -> Unit) {
  Icon(
      Icons.Default.Clear,
      stringResource(R.string.kit_clear),
      Modifier.size(FilterChipDefaults.IconSize).clickable(role = Role.Button, onClick = onClick),
  )
}

@Composable
private fun dateRangeLabel(from: LocalDate?, to: LocalDate?): String? =
    when {
      from == null && to == null -> null
      from == to -> formatMediumDate(from!!)
      else -> stringResource(R.string.kit_range, from?.let(::formatMediumDate) ?: "…", to?.let(::formatMediumDate) ?: "…")
    }

/** Asks for the start and then the end, with Android's own clock. */
private fun pickTimeRange(context: Context, from: LocalTime?, to: LocalTime?, onPicked: (LocalTime, LocalTime) -> Unit) {
  val is24 = DateFormat.is24HourFormat(context)
  val start = from ?: LocalTime.of(9, 0)
  TimePickerDialog(context, { _, h, m ->
    val picked = LocalTime.of(h, m)
    val end = to ?: picked.plusHours(1)
    TimePickerDialog(context, { _, h2, m2 -> onPicked(picked, LocalTime.of(h2, m2)) }, end.hour, end.minute, is24)
        .apply { setTitle(R.string.kit_time_to) }
        .show()
  }, start.hour, start.minute, is24)
      .apply { setTitle(R.string.kit_time_from) }
      .show()
}

private fun LocalDate.toUtcMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toUtcDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

// Building a formatter means looking up the locale's pattern, which is slow enough to drop
// frames when every row of a long list does it, so each is built once per locale and kept.
private val formatters = ConcurrentHashMap<String, DateTimeFormatter>()

private fun skeleton(skeleton: String): DateTimeFormatter {
  val locale = Locale.getDefault()
  return formatters.getOrPut("$locale|$skeleton") {
    DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
  }
}

/** A time of day in the phone's 12- or 24-hour setting. */
fun formatTimeOfDay(context: Context, time: LocalTime): String =
    time.format(skeleton(if (DateFormat.is24HourFormat(context)) "Hm" else "hma"))

/** A date in the phone's medium style, such as "29 Dec 2026". */
fun formatMediumDate(date: LocalDate): String {
  val locale = Locale.getDefault()
  return date.format(formatters.getOrPut("$locale|medium") { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) })
}

/**
 * A moment in short form, such as "31 Dec, 6:48 PM" in the phone's language and clock, with the
 * year when it isn't this year. Used for "Last backup …" in every EternalBuilds app.
 */
fun formatShortDateTime(context: Context, at: java.time.LocalDateTime, today: LocalDate = LocalDate.now()): String =
    // The year only when the date could be mistaken for one in the last year, so a backup made
    // on 31 Dec still reads "31 Dec" on 1 Jan, and the line stays short.
    at.toLocalDate().format(skeleton(if (at.toLocalDate().isAfter(today.minusMonths(11))) "dMMM" else "dMMMyyyy")) + ", " +
        formatTimeOfDay(context, at.toLocalTime())

/** Today, Yesterday, or a date such as "Mon, 29 Dec", with the year when it isn't this year. */
fun formatDayHeading(context: Context, date: LocalDate, today: LocalDate = LocalDate.now()): String =
    when (date) {
      today -> context.getString(R.string.kit_today)
      today.minusDays(1) -> context.getString(R.string.kit_yesterday)
      else -> date.format(skeleton(if (date.year == today.year) "EEEdMMM" else "EEEdMMMyyyy"))
    }
