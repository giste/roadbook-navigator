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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScrollbarThumbTest {

    /** Computes a thumb on a 100 px track whose content is four viewports long (thumb 25 px). */
    private fun thumb(
        scrollOffset: Int = 0,
        contentSize: Int = 400,
        viewportSize: Int = 100,
        trackLength: Float = 100f,
        minLength: Float = 10f,
    ): ScrollbarThumb? = scrollbarThumb(scrollOffset, contentSize, viewportSize, trackLength, minLength)

    @Test
    fun scrollbarThumb_contentFitsViewport_isNull() {
        assertNull(thumb(contentSize = 80))
    }

    @Test
    fun scrollbarThumb_contentAsLongAsViewport_isNull() {
        assertNull(thumb(contentSize = 100))
    }

    @Test
    fun scrollbarThumb_viewportNotMeasured_isNull() {
        assertNull(thumb(viewportSize = 0))
    }

    @Test
    fun scrollbarThumb_emptyTrack_isNull() {
        assertNull(thumb(trackLength = 0f))
    }

    @Test
    fun scrollbarThumb_atTop_isAtTopWithProportionalLength() {
        assertEquals(ScrollbarThumb(top = 0f, length = 25f), thumb(scrollOffset = 0))
    }

    @Test
    fun scrollbarThumb_halfwayScrolled_isHalfwayAlongFreeTrack() {
        // The largest offset is 300 px; at 150 px the thumb is in the middle of the 75 px it can move.
        assertEquals(ScrollbarThumb(top = 37.5f, length = 25f), thumb(scrollOffset = 150))
    }

    @Test
    fun scrollbarThumb_atEnd_touchesBottomOfTrack() {
        assertEquals(ScrollbarThumb(top = 75f, length = 25f), thumb(scrollOffset = 300))
    }

    @Test
    fun scrollbarThumb_offsetBeyondEnd_staysAtBottom() {
        assertEquals(ScrollbarThumb(top = 75f, length = 25f), thumb(scrollOffset = 500))
    }

    @Test
    fun scrollbarThumb_negativeOffset_staysAtTop() {
        assertEquals(ScrollbarThumb(top = 0f, length = 25f), thumb(scrollOffset = -20))
    }

    @Test
    fun scrollbarThumb_veryLongContent_isMinLength() {
        // Proportionally 1 px long, so the thumb takes the minimum and moves along the other 90 px.
        val thumb = thumb(scrollOffset = 9_900, contentSize = 10_000, minLength = 10f)

        assertEquals(ScrollbarThumb(top = 90f, length = 10f), thumb)
    }

    @Test
    fun scrollbarThumb_minLengthLongerThanTrack_fillsTrack() {
        assertEquals(ScrollbarThumb(top = 0f, length = 100f), thumb(scrollOffset = 150, minLength = 150f))
    }

    @Test
    fun scrollbarThumb_trackLongerThanViewport_scalesToTrack() {
        // The viewport is a quarter of the content, so the thumb is a quarter of the 200 px track.
        assertEquals(ScrollbarThumb(top = 0f, length = 50f), thumb(trackLength = 200f))
    }
}
