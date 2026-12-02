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

package dev.giste.map.ui.viewer

import dev.giste.map.MapTheme
import org.oscim.theme.ThemeFile
import org.oscim.theme.internal.VtmThemes

/*
 * Which colors the map is drawn with. Plain functions on VTM's pure-Java themes, so they are tested
 * on the JVM, unlike the OpenGL view that uses them.
 */

/**
 * Whether this theme draws the map dark.
 *
 * @param appInDarkTheme whether the app around the map is dark, for [MapTheme.APP].
 * @return `true` for a dark map, `false` for a light one.
 */
internal fun MapTheme.isDark(appInDarkTheme: Boolean): Boolean = when (this) {
    MapTheme.APP -> appInDarkTheme
    MapTheme.LIGHT -> false
    MapTheme.DARK -> true
}

/**
 * The VTM theme that draws a light or a dark map.
 *
 * The light map is VTM's default theme. The dark one is VTM's `DARK` theme, chosen on a device
 * over the other dark themes: TRONRENDER and NEWTRON (neon lines on black, hardly maintained) and
 * the default theme with inverted colors. It is a theme in its own right, kept up to date by VTM.
 *
 * @param dark whether the map is dark.
 * @return the theme to draw the map with.
 */
internal fun vtmTheme(dark: Boolean): ThemeFile = if (dark) VtmThemes.DARK else VtmThemes.DEFAULT
