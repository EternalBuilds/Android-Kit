package io.github.eternalbuilds.kit.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

// ---------------------------------------------------------------------------------------------
// A fast scroller for long lists, like the one in Android's Contacts and Files apps: a thumb at
// the right edge that can be dragged to move through the list, with a label beside it naming
// where you are, such as "M" or "29 Dec".
//
// Its position comes from the list's own ScrollIndicatorState, the same source Material 3's
// scrollbar reads, so the thumb always matches the list: after a finger scroll, a drag of the
// thumb, or a jump such as "scroll to top". Like a Material scrollbar, the thumb's length shows
// how much of the list is on screen, and it fades in whenever the list moves and out after a
// pause. Compose has no draggable scrollbar of its own, which is why this exists.
//
// It is an extra for touch users: the list still scrolls, and screen readers use the list as
// usual, so the scroller is hidden from them.
// ---------------------------------------------------------------------------------------------

private val ThumbWidth = 6.dp
private val ThumbWidthDragging = 8.dp
private val ThumbMinLength = 48.dp
private val TouchWidth = 32.dp

/**
 * Draws the scroller over the right edge of the list using [state]. Put it in a Box with the
 * list, aligned to the end. [label] gives the text for an item index, or null for none.
 */
@Composable
fun FastScroller(state: LazyListState, label: (Int) -> String?, modifier: Modifier = Modifier) {
  val indicator = state.scrollIndicatorState
  var dragging by remember { mutableStateOf(false) }

  // The share of the list on screen, and how far it is scrolled, from 0 to 1.
  val visibleFraction by remember {
    derivedStateOf {
      val i = indicator ?: return@derivedStateOf 1f
      if (i.contentSize <= 0) 1f else (i.viewportSize.toFloat() / i.contentSize).coerceIn(0f, 1f)
    }
  }
  val scrolled by remember {
    derivedStateOf {
      val i = indicator ?: return@derivedStateOf 0f
      val range = i.contentSize - i.viewportSize
      if (range <= 0) 0f else (i.scrollOffset.toFloat() / range).coerceIn(0f, 1f)
    }
  }
  val firstIndex by remember { derivedStateOf { state.firstVisibleItemIndex } }

  // Where the thumb is while dragged, from 0 to 1. The list jumps there with scrollToItem, so
  // only the rows that end up on screen are laid out. Scrolling by pixels instead would lay out
  // every row in between, which with thousands of rows makes the drag lag far behind the finger.
  var dragTo by remember { mutableStateOf<Float?>(null) }
  LaunchedEffect(state) {
    snapshotFlow { dragTo }.filterNotNull().collectLatest { f ->
      val total = state.layoutInfo.totalItemsCount
      val onScreen = state.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
      val last = (total - onScreen).coerceAtLeast(0)
      if (f >= 1f) {
        state.scrollToItem((total - 1).coerceAtLeast(0))
        return@collectLatest
      }
      val position = f * last
      val index = position.toInt().coerceIn(0, last)
      val rowSize = state.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0
      state.scrollToItem(index, ((position - index) * rowSize).roundToInt())
    }
  }
  if (visibleFraction >= 1f) return

  // Shown whenever the list moves, however it moved, and while dragging; hidden after a pause.
  var shown by remember { mutableStateOf(false) }
  LaunchedEffect(state) {
    snapshotFlow { indicator?.scrollOffset }.distinctUntilChanged().collectLatest {
      shown = true
      delay(1500)
      shown = false
    }
  }
  val visible = shown || dragging
  val alpha by animateFloatAsState(if (visible) 1f else 0f, label = "scroller")

  BoxWithConstraints(modifier.fillMaxHeight().width(TouchWidth + 140.dp)) {
    val density = LocalDensity.current
    val heightPx = with(density) { maxHeight.toPx() }
    val thumbPx = (heightPx * visibleFraction).coerceIn(with(density) { ThumbMinLength.toPx() }, heightPx)
    val trackPx = (heightPx - thumbPx).coerceAtLeast(1f)
    // While dragged the thumb stays under the finger; otherwise it follows the list.
    val thumbY = ((dragTo ?: scrolled) * trackPx).roundToInt()

    // The label, beside the thumb.
    val text = if (alpha > 0f) label(firstIndex) else null
    AnimatedVisibility(
        visible = visible && text != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier =
            Modifier.align(Alignment.TopEnd)
                .offset { IntOffset(-with(density) { (TouchWidth + 4.dp).roundToPx() }, thumbY) }
                .clearAndSetSemantics {},
    ) {
      Surface(
          shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 24.dp, bottomEnd = 4.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          shadowElevation = 2.dp,
      ) {
        Text(
            text ?: "",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
      }
    }

    // The thumb, in a wider touch area so it is easy to grab. Dragging it moves the list to the
    // same share of the list, so thumb and list move together.
    Box(
        Modifier.align(Alignment.TopEnd)
            .offset { IntOffset(0, thumbY) }
            .size(TouchWidth, with(density) { thumbPx.toDp() })
            .alpha(alpha)
            .clearAndSetSemantics {}
            .pointerInput(state) {
              detectVerticalDragGestures(
                  onDragStart = {
                    dragging = true
                    dragTo = scrolled
                  },
                  onDragEnd = {
                    dragging = false
                    dragTo = null
                  },
                  onDragCancel = {
                    dragging = false
                    dragTo = null
                  },
              ) { change, amount ->
                change.consume()
                dragTo = ((dragTo ?: scrolled) + amount / trackPx).coerceIn(0f, 1f)
              }
            },
        contentAlignment = Alignment.TopEnd,
    ) {
      Box(
          Modifier.padding(end = 4.dp)
              .width(if (dragging) ThumbWidthDragging else ThumbWidth)
              .height(with(density) { thumbPx.toDp() })
              .background(
                  if (dragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                  RoundedCornerShape(50),
              ))
    }
  }
}
