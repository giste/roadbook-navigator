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

package dev.giste.roadbook.domain.roadbook

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadbookPositionTest {

    @Test
    fun constructor_zero_isAccepted() {
        assertEquals(0, RoadbookPosition(0).value)
    }

    @Test
    fun constructor_largeValue_isAccepted() {
        assertEquals(1_000, RoadbookPosition(1_000).value)
    }

    @Test
    fun constructor_negative_throws() {
        assertThrows(IllegalArgumentException::class.java) { RoadbookPosition(-1) }
    }

    @Test
    fun header_isZero() {
        assertEquals(RoadbookPosition(0), RoadbookPosition.HEADER)
    }

    @Test
    fun of_waypointNumber_hasItsValue() {
        assertEquals(RoadbookPosition(7), RoadbookPosition.of(WaypointNumber(7)))
    }

    @Test
    fun compareTo_orderedByValue() {
        assertTrue(RoadbookPosition.HEADER < RoadbookPosition(1))
        assertTrue(RoadbookPosition(3) > RoadbookPosition(2))
        assertEquals(0, RoadbookPosition(2).compareTo(RoadbookPosition(2)))
    }

    @Test
    fun toString_returnsTheValue() {
        assertEquals("12", RoadbookPosition(12).toString())
    }
}
