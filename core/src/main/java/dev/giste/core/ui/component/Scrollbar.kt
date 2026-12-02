/*
 * Copyright (C) 2026  Giste
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package dev.giste.core.ui.component

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.giste.core.ui.component.ui.scrollbarThumb

/**
 * Draws a vertical scrollbar over the end edge of a scrollable container, so the user can see
 * that there is more content and how far it is scrolled.
 *
 * The scrollbar only shows: it can't be dragged. Riders scroll with a swipe, and a draggable bar
 * would need a touch target along the whole edge that gloves would hit by accident. It is drawn
 * whenever the content is longer than the container, also while it is not being scrolled, and
 * not at all when everything fits. It redraws by itself as the content scrolls or changes size,
 * because its sizes and offset are snapshot state.
 *
 * The thumb lies along the end edge (the right one, or the left one in right-to-left layouts),
 * over the content, with rounded ends. Its length is the visible part of the content, but at
 * least [minThumbLength], and its position is how far the content is scrolled. In a
 * [LazyColumn] the content size is an estimate, so the thumb may change size slightly while
 * scrolling.
 *
 * Apply it to the scrollable container itself, so the track is the visible area:
 * - a [LazyColumn]: `LazyColumn(state = listState, modifier = Modifier.verticalScrollbar(listState, color))`,
 * - a scrolling column: `Column(Modifier.verticalScrollbar(scrollState, color).verticalScroll(scrollState))`,
 *   before [verticalScroll], so the scrollbar stays still while the content moves.
 *
 * @param state the scroll state of the container, such as a [ScrollState] or a [LazyListState].
 * Its [ScrollableState.scrollIndicatorState] gives the sizes and the offset. A state without one
 * draws no scrollbar.
 * @param color the color of the thumb, usually [ScrollbarDefaults.color].
 * @param thickness the width of the thumb.
 * @param minThumbLength the shortest the thumb may be, so a long list still has a visible thumb.
 * @return this modifier, followed by the drawing of the scrollbar.
 */
public fun Modifier.verticalScrollbar(
    state: ScrollableState,
    color: Color,
    thickness: Dp = ScrollbarDefaults.thickness,
    minThumbLength: Dp = ScrollbarDefaults.minThumbLength,
): Modifier = drawWithContent {
    drawContent()
    val indicator = state.scrollIndicatorState ?: return@drawWithContent
    val thumb = scrollbarThumb(
        scrollOffset = indicator.scrollOffset,
        contentSize = indicator.contentSize,
        viewportSize = indicator.viewportSize,
        trackLength = size.height,
        minLength = minThumbLength.toPx(),
    ) ?: return@drawWithContent
    val width = thickness.toPx().coerceAtMost(size.width)
    val left = if (layoutDirection == LayoutDirection.Ltr) size.width - width else 0f
    drawRoundRect(
        color = color,
        topLeft = Offset(left, thumb.top),
        size = Size(width, thumb.length),
        cornerRadius = CornerRadius(width / 2),
    )
}

/** Default values for [verticalScrollbar]. */
public object ScrollbarDefaults {

    /** The default width of the thumb: 6 dp, thin but still visible at a glance. */
    public val thickness: Dp = 6.dp

    /** The default shortest thumb: 32 dp, so it can still be seen at the end of a long list. */
    public val minThumbLength: Dp = 32.dp

    /**
     * The default color of the thumb: the theme's `outline` role, at full opacity so it stays
     * visible in sunlight over the surface in both the light and the dark theme.
     */
    public val color: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.outline
}
