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
 * The colors the map is drawn with: the same as the app, light or dark.
 *
 * A dark map keeps a dark screen dark, e.g. at night, instead of a bright map in the middle of it.
 */
public enum class MapTheme {

    /**
     * Light or dark as the app around the map: dark when the Material colors it is drawn with are
     * dark, so it follows however the app chooses its own theme. The default.
     */
    APP,

    /** Always light, with a light background. */
    LIGHT,

    /** Always dark, with a dark background. */
    DARK,
}
