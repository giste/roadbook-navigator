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

package dev.giste.roadbook.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dev.giste.roadbook.RoadbookStyle
import dev.giste.roadbook.ui.icon.IconColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadbookColorsTest {

    private val light = lightColorScheme()
    private val dark = darkColorScheme()

    @Test
    fun roadbookColors_appTheme_takesColorsFromTheme() {
        val colors = roadbookColors(RoadbookStyle.APP_THEME, light)

        assertEquals(
            RoadbookColors(
                surface = light.surface,
                onSurface = light.onSurface,
                track = light.primary,
                trackSecondary = light.onPrimary,
                roadSecondary = light.onSurface.copy(alpha = 0.5f),
                danger = light.error,
                muted = light.outline,
                shortDistanceSurface = light.tertiaryContainer,
                onShortDistanceSurface = light.onTertiaryContainer,
                waypointNumberSurface = light.inverseSurface,
                onWaypointNumberSurface = light.inverseOnSurface,
                action = light.primaryContainer,
                onAction = light.onPrimaryContainer,
            ),
            colors,
        )
    }

    @Test
    fun roadbookColors_appTheme_followsDarkMode() {
        val colors = roadbookColors(RoadbookStyle.APP_THEME, dark)

        assertEquals(dark.surface, colors.surface)
        assertEquals(dark.onSurface, colors.onSurface)
    }

    @Test
    fun roadbookColors_appTheme_centerLineStandsOutOnTheTrackInLightMode() {
        val colors = roadbookColors(RoadbookStyle.APP_THEME, light)

        assertTrue(contrastRatio(colors.trackSecondary, colors.track) >= MIN_LINE_CONTRAST)
    }

    @Test
    fun roadbookColors_appTheme_centerLineStandsOutOnTheTrackInDarkMode() {
        val colors = roadbookColors(RoadbookStyle.APP_THEME, dark)

        assertTrue(contrastRatio(colors.trackSecondary, colors.track) >= MIN_LINE_CONTRAST)
    }

    @Test
    fun roadbookColors_fia_isFiaPalette() {
        assertEquals(FIA_ROADBOOK_COLORS, roadbookColors(RoadbookStyle.FIA, light))
    }

    @Test
    fun roadbookColors_fia_isSameInDarkMode() {
        assertEquals(
            roadbookColors(RoadbookStyle.FIA, light),
            roadbookColors(RoadbookStyle.FIA, dark),
        )
    }

    @Test
    fun fiaColors_areBlackOnWhiteWithBlueTrackAndRedDanger() {
        assertEquals(Color.White, FIA_ROADBOOK_COLORS.surface)
        assertEquals(Color.Black, FIA_ROADBOOK_COLORS.onSurface)
        assertEquals(Color.Blue, FIA_ROADBOOK_COLORS.track)
        assertEquals(Color.Red, FIA_ROADBOOK_COLORS.danger)
    }

    @Test
    fun fiaColors_action_isDarkGrayWithWhiteIcons() {
        assertEquals(Color(0xFF424242), FIA_ROADBOOK_COLORS.action)
        assertEquals(Color.White, FIA_ROADBOOK_COLORS.onAction)
    }

    @Test
    fun fiaColors_action_standsOutOnThePaper() {
        assertTrue(
            contrastRatio(FIA_ROADBOOK_COLORS.action, FIA_ROADBOOK_COLORS.surface) >=
                MIN_LINE_CONTRAST,
        )
    }

    @Test
    fun fiaColors_onAction_isReadableOnTheAction() {
        assertTrue(
            contrastRatio(FIA_ROADBOOK_COLORS.onAction, FIA_ROADBOOK_COLORS.action) >=
                MIN_LINE_CONTRAST,
        )
    }

    @Test
    fun iconColors_noBackground_drawsOnSurface() {
        assertEquals(
            IconColors(
                onSurface = Color.Black,
                surface = Color.White,
                danger = Color.Red,
                muted = FIA_ROADBOOK_COLORS.muted,
            ),
            FIA_ROADBOOK_COLORS.iconColors(),
        )
    }

    @Test
    fun iconColors_highlightedBackground_cutsShapesOutOfIt() {
        val colors = FIA_ROADBOOK_COLORS.iconColors(background = Color.Green)

        assertEquals(Color.Green, colors.surface)
    }

    /** WCAG 2 contrast ratio: (lighter + 0.05) / (darker + 0.05), from 1 to 21. */
    private fun contrastRatio(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private companion object {
        /** WCAG minimum contrast for graphics, such as a line drawn over another color. */
        const val MIN_LINE_CONTRAST = 3.0
    }
}
