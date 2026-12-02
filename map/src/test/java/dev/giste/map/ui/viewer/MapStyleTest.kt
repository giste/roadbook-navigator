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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.oscim.theme.internal.VtmThemes

class MapStyleTest {

    @Test
    fun isDark_appInDarkTheme_isDark() {
        assertTrue(MapTheme.APP.isDark(appInDarkTheme = true))
    }

    @Test
    fun isDark_appInLightTheme_isLight() {
        assertFalse(MapTheme.APP.isDark(appInDarkTheme = false))
    }

    @Test
    fun isDark_lightWithTheAppInDarkTheme_isLight() {
        assertFalse(MapTheme.LIGHT.isDark(appInDarkTheme = true))
    }

    @Test
    fun isDark_darkWithTheAppInLightTheme_isDark() {
        assertTrue(MapTheme.DARK.isDark(appInDarkTheme = false))
    }

    @Test
    fun vtmTheme_light_isTheDefaultTheme() {
        assertEquals(VtmThemes.DEFAULT, vtmTheme(dark = false))
    }

    @Test
    fun vtmTheme_dark_isTheDarkTheme() {
        assertEquals(VtmThemes.DARK, vtmTheme(dark = true))
    }
}
