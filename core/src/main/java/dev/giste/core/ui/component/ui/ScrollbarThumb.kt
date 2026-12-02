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

package dev.giste.core.ui.component.ui

/**
 * Where the thumb of a scrollbar sits along its track, in pixels from the top of the track.
 *
 * @property top the distance from the top of the track to the top of the thumb.
 * @property length the length of the thumb along the track.
 */
internal data class ScrollbarThumb(val top: Float, val length: Float)

/**
 * Computes the thumb of a scrollbar, or `null` when there is nothing to scroll.
 *
 * The thumb is to the track what the viewport is to the content, so its length tells how much of
 * the content is visible, but it is never shorter than [minLength] (nor longer than the track),
 * so a long list still has a thumb that can be seen at a glance. Its position tells how far the
 * content is scrolled: at the top of the track at offset 0, and at the bottom at the largest
 * offset.
 *
 * The sizes of a lazy list are estimates that can change as items are measured, and overscroll
 * can report an offset beyond the content, so the scroll fraction is clamped to 0–1 and the thumb
 * never leaves the track.
 *
 * @param scrollOffset how far the content is scrolled, in pixels.
 * @param contentSize the size of all the content, in pixels.
 * @param viewportSize the size of the visible part of the content, in pixels.
 * @param trackLength the length of the track the thumb moves along, in pixels.
 * @param minLength the shortest the thumb may be, in pixels.
 * @return the thumb, or `null` when the content fits in the viewport or a size is not known yet
 * (zero or negative), so no scrollbar is drawn.
 */
internal fun scrollbarThumb(
    scrollOffset: Int,
    contentSize: Int,
    viewportSize: Int,
    trackLength: Float,
    minLength: Float,
): ScrollbarThumb? {
    if (viewportSize <= 0 || contentSize <= viewportSize || trackLength <= 0f) return null
    val length = (trackLength * viewportSize / contentSize)
        .coerceAtLeast(minLength)
        .coerceAtMost(trackLength)
    val maxOffset = contentSize - viewportSize
    val fraction = (scrollOffset.toFloat() / maxOffset).coerceIn(0f, 1f)
    return ScrollbarThumb(top = fraction * (trackLength - length), length = length)
}
