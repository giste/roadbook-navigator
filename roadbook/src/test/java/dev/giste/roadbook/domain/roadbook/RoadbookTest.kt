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

import dev.giste.geo.Distance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RoadbookTest {

    @Test
    fun constructor_singleWaypoint_isAccepted() {
        val roadbook = Roadbook(waypoints = listOf(testWaypoint(1)))

        assertEquals(1, roadbook.waypoints.size)
    }

    @Test
    fun constructor_consecutiveWaypoints_keepsThemInOrder() {
        val waypoints = listOf(testWaypoint(1), testWaypoint(2), testWaypoint(3))

        val roadbook = Roadbook(waypoints = waypoints)

        assertEquals(waypoints, roadbook.waypoints)
    }

    @Test
    fun constructor_metadataOmitted_isEmpty() {
        val roadbook = Roadbook(waypoints = listOf(testWaypoint(1)))

        assertEquals("", roadbook.name)
        assertEquals("", roadbook.description)
        assertEquals("", roadbook.startLocation)
        assertEquals("", roadbook.endLocation)
    }

    @Test
    fun constructor_metadata_isKept() {
        val roadbook = Roadbook(
            name = "Stage 1",
            description = "Desert loop",
            startLocation = "Erfoud",
            endLocation = "Merzouga",
            waypoints = listOf(testWaypoint(1)),
        )

        assertEquals("Stage 1", roadbook.name)
        assertEquals("Desert loop", roadbook.description)
        assertEquals("Erfoud", roadbook.startLocation)
        assertEquals("Merzouga", roadbook.endLocation)
    }

    @Test
    fun constructor_noWaypoints_throws() {
        assertThrows(IllegalArgumentException::class.java) { Roadbook(waypoints = emptyList()) }
    }

    @Test
    fun constructor_firstWaypointNotNumberedOne_throws() {
        assertThrows(IllegalArgumentException::class.java) {
            Roadbook(waypoints = listOf(testWaypoint(2, distanceFromPrevious = Distance.ZERO)))
        }
    }

    @Test
    fun constructor_gapInNumbers_throws() {
        assertThrows(IllegalArgumentException::class.java) {
            Roadbook(waypoints = listOf(testWaypoint(1), testWaypoint(2), testWaypoint(4)))
        }
    }

    @Test
    fun constructor_numbersOutOfOrder_throws() {
        assertThrows(IllegalArgumentException::class.java) {
            Roadbook(
                waypoints = listOf(
                    testWaypoint(1),
                    testWaypoint(3),
                    testWaypoint(2),
                ),
            )
        }
    }

    @Test
    fun constructor_repeatedNumber_throws() {
        assertThrows(IllegalArgumentException::class.java) {
            Roadbook(waypoints = listOf(testWaypoint(1), testWaypoint(2), testWaypoint(2)))
        }
    }

    @Test
    fun constructor_firstWaypointWithDistanceFromPrevious_throws() {
        assertThrows(IllegalArgumentException::class.java) {
            Roadbook(waypoints = listOf(testWaypoint(1, distanceFromPrevious = Distance.meters(5.0))))
        }
    }

    @Test
    fun constructor_firstWaypointWithPartial_isAccepted() {
        // Waypoints that are not shown before the first one still add distance to its partial.
        val first = testWaypoint(1, partial = Distance.meters(300.0))

        val roadbook = Roadbook(waypoints = listOf(first))

        assertEquals(Distance.meters(300.0), roadbook.waypoints.first().partial)
    }

    @Test
    fun constructor_laterWaypointAtZeroDistance_isAccepted() {
        // Two waypoints can be at the same place, e.g. a junction and a sign right after it.
        val waypoints = listOf(testWaypoint(1), testWaypoint(2, distanceFromPrevious = Distance.ZERO))

        val roadbook = Roadbook(waypoints = waypoints)

        assertEquals(Distance.ZERO, roadbook.waypoints[1].distanceFromPrevious)
    }

    private val threeWaypoints = Roadbook(
        waypoints = listOf(testWaypoint(1), testWaypoint(2), testWaypoint(3)),
    )

    @Test
    fun lastWaypointNumber_isNumberOfLastWaypoint() {
        assertEquals(WaypointNumber(3), threeWaypoints.lastWaypointNumber)
    }

    @Test
    fun lastPosition_isLastWaypoint() {
        assertEquals(RoadbookPosition(3), threeWaypoints.lastPosition)
    }

    @Test
    fun coercePosition_header_isUnchanged() {
        val coerced = threeWaypoints.coercePosition(RoadbookPosition.HEADER)

        assertEquals(RoadbookPosition.HEADER, coerced)
    }

    @Test
    fun coercePosition_withinRoadbook_isUnchanged() {
        assertEquals(RoadbookPosition(2), threeWaypoints.coercePosition(RoadbookPosition(2)))
    }

    @Test
    fun coercePosition_lastWaypoint_isUnchanged() {
        assertEquals(RoadbookPosition(3), threeWaypoints.coercePosition(RoadbookPosition(3)))
    }

    @Test
    fun coercePosition_pastLastWaypoint_isLastWaypoint() {
        assertEquals(RoadbookPosition(3), threeWaypoints.coercePosition(RoadbookPosition(50)))
    }

    @Test
    fun positionAfter_header_isFirstWaypoint() {
        assertEquals(RoadbookPosition(1), threeWaypoints.positionAfter(RoadbookPosition.HEADER))
    }

    @Test
    fun positionAfter_middleWaypoint_isNextOne() {
        assertEquals(RoadbookPosition(3), threeWaypoints.positionAfter(RoadbookPosition(2)))
    }

    @Test
    fun positionAfter_lastWaypoint_staysAtLastOne() {
        assertEquals(RoadbookPosition(3), threeWaypoints.positionAfter(RoadbookPosition(3)))
    }

    @Test
    fun positionAfter_pastLastWaypoint_isLastOne() {
        assertEquals(RoadbookPosition(3), threeWaypoints.positionAfter(RoadbookPosition(50)))
    }

    @Test
    fun positionBefore_middleWaypoint_isPreviousOne() {
        assertEquals(RoadbookPosition(1), threeWaypoints.positionBefore(RoadbookPosition(2)))
    }

    @Test
    fun positionBefore_firstWaypoint_isHeader() {
        assertEquals(RoadbookPosition.HEADER, threeWaypoints.positionBefore(RoadbookPosition(1)))
    }

    @Test
    fun positionBefore_header_staysAtHeader() {
        val before = threeWaypoints.positionBefore(RoadbookPosition.HEADER)

        assertEquals(RoadbookPosition.HEADER, before)
    }

    @Test
    fun positionBefore_pastLastWaypoint_isOneBeforeLast() {
        assertEquals(RoadbookPosition(2), threeWaypoints.positionBefore(RoadbookPosition(50)))
    }

    @Test
    fun positionAfter_singleWaypoint_staysAtIt() {
        val roadbook = Roadbook(waypoints = listOf(testWaypoint(1)))

        assertEquals(RoadbookPosition(1), roadbook.positionAfter(RoadbookPosition(1)))
    }

    @Test
    fun totalDistance_singleWaypoint_isZero() {
        val roadbook = Roadbook(waypoints = listOf(testWaypoint(1)))

        assertEquals(Distance.ZERO, roadbook.totalDistance)
    }

    @Test
    fun totalDistance_isSumOfDistancesFromPrevious() {
        val roadbook = Roadbook(
            waypoints = listOf(
                testWaypoint(1),
                testWaypoint(2, distanceFromPrevious = Distance.meters(1_250.0)),
                testWaypoint(3, distanceFromPrevious = Distance.meters(300.5)),
            ),
        )

        assertEquals(Distance.meters(1_550.5), roadbook.totalDistance)
    }

    @Test
    fun totalDistance_partialReset_stillCountsFromFirstWaypoint() {
        val roadbook = Roadbook(
            waypoints = listOf(
                testWaypoint(1),
                testWaypoint(
                    number = 2,
                    distanceFromPrevious = Distance.meters(1_000.0),
                    resetsPartial = true,
                ),
                // Its partial counts from waypoint 2, but the total does not.
                testWaypoint(
                    number = 3,
                    partial = Distance.meters(500.0),
                    distanceFromPrevious = Distance.meters(500.0),
                ),
            ),
        )

        assertEquals(Distance.meters(1_500.0), roadbook.totalDistance)
    }
}
