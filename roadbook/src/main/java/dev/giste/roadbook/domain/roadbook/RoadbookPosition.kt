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

/**
 * Where the roadbook is: the part of it the rider is at.
 *
 * A roadbook starts with its header, the information about the roadbook ([HEADER], 0), followed
 * by its waypoints in order, each at its own number (waypoint 1 at 1, and so on). The header is
 * not a waypoint and has no number, but the rider can move to it, as to any waypoint.
 *
 * It does not know the roadbook, so it may be past its last waypoint: [Roadbook.coercePosition]
 * keeps it within one. Positions are ordered, so they can be compared with `<`, `>`, etc.
 *
 * @property value 0 for the header, or the number of the waypoint. Never negative.
 * @throws IllegalArgumentException if [value] is negative.
 */
@JvmInline
internal value class RoadbookPosition(val value: Int) : Comparable<RoadbookPosition> {

    init {
        require(value >= 0) { "A roadbook position cannot be negative, but was $value" }
    }

    /**
     * Compares where this position and [other] are in the roadbook.
     *
     * @param other the position to compare with.
     * @return a negative number, zero or a positive number when this position comes before, is
     * the same as, or comes after [other].
     */
    override fun compareTo(other: RoadbookPosition): Int = value.compareTo(other.value)

    /** Returns the value alone, e.g. `12`. Meant for logs, not for display. */
    override fun toString(): String = value.toString()

    /** Constants and factories for [RoadbookPosition]. */
    companion object {

        /** The header, with the information about the roadbook, before its first waypoint. */
        val HEADER: RoadbookPosition = RoadbookPosition(0)

        /**
         * The position of the waypoint [number].
         *
         * @param number the waypoint.
         * @return its position.
         */
        fun of(number: WaypointNumber): RoadbookPosition = RoadbookPosition(number.value)
    }
}
