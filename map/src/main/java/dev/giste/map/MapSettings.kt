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

package dev.giste.map

/**
 * How the map is shown.
 *
 * The map starts with these values, and goes back to them whenever they change. In between, the
 * user may zoom and tilt the map with gestures. Every value is valid: [MapZoomLevel] and
 * [MapTilt] already keep themselves within their ranges.
 *
 * @property zoomLevel how close the map is shown. Defaults to [MapZoomLevel.DEFAULT].
 * @property tilt how much the map is tilted towards the horizon. Defaults to [MapTilt.DEFAULT].
 * @property theme the colors the map is drawn with. Defaults to [MapTheme.APP], so it is light or
 * dark as the app around it. A change redraws the map with the new colors.
 */
public data class MapSettings(
    public val zoomLevel: MapZoomLevel = MapZoomLevel.DEFAULT,
    public val tilt: MapTilt = MapTilt.DEFAULT,
    public val theme: MapTheme = MapTheme.APP,
)
