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

package dev.giste.core.ui.theme.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Palette based on beer colors. Beer styles use the color of their typical SRM (Standard
// Reference Method) value; HCT values are hue, chroma and tone as Material Color Utilities
// computes them.
//
// - Primary: two beers used crosswise, each always with the same content color.
//   - Bock (SRM 18, #A63E00, HCT 42/62/40) with foam (#FFF8F3) on it: 6.0:1.
//   - Tripel (SRM 6, #F8A600, HCT 74/59/74) with stout (#18120D) on it: 9.2:1.
//   The light scheme uses bock as primary and tripel as primaryContainer; the dark scheme swaps
//   them, and each inversePrimary is the other scheme's primary. The brand then reads the same
//   in both themes. This departs from the Material 3 tones on purpose: the light container is a
//   bright gold (tone 74, not 90) that stays visible in sunlight, and the dark container is the
//   rich bock copper (tone 40, not 30), since the generated tone-30 amber looked olive brown.
// - Secondary: soft lager straw (#6E5C3B, HCT hue 83, chroma 18). Its low chroma keeps tonal
//   buttons, keypads and selections calm next to the primary.
// - Tertiary: dry-hop sage (#566426, HCT hue 123, chroma 34). Green is the one beer hue that is
//   neither amber nor red, so tertiary accents never look like the primary or like an error.
//   Amber, brown and red tertiaries were tried and failed one way or the other.
// - Neutrals: warm foam (light) and stout (dark). Content on the brand colors uses foam or stout.
//   The background is the same color as the surface, so screens (on background) match their top
//   bars and panels (on surface).
// - Error: kriek cherry (#8B1E3F, HCT hue 7, tone 31). Its hue leans to crimson and it sits nine
//   tones below bock, so the two stay apart even in daylight, where hue washes out first; the
//   hibiscus red it replaced (#A4243B) looked like bock on a tablet. The pale and dark error roles
//   are its tonal palette.
//
// Each seed gives a tonal palette (CIELAB lightness = Material "tone"), and the roles not named
// above use the Material 3 baseline tone for them: e.g. secondary is tone 40 in light and 80 in
// dark. The inverse surfaces keep the baseline tones (20 and 90), so a snackbar never glares on
// the dark scheme at night. The fixed roles (primaryFixed and the like) are the same in both
// schemes, as Material defines them: tones 90 (fixed), 80 (fixed dim), 10 (on fixed) and 30
// (on fixed variant) of each palette. Every role is set, so no default purple-tinted color leaks
// in.
//
// The main color of each role in both schemes (primary, secondary, tertiary and error), and foam
// and stout, are constants. Every other value stays a literal, and does not follow the constants:
// after changing one, generate its palette's other tones again.
//
// BeerColorSchemeTest checks that every content color reaches WCAG AA contrast (4.5:1) on its
// background, that every brand color stays clearly distinct from its error counterpart, and that
// no role is left at its Material default.

/** Bock (SRM 18): the light primary and the dark primary container. Takes [FOAM] content. */
private val BOCK = Color(0xFFA63E00)

/** Tripel (SRM 6): the dark primary and the light primary container. Takes [STOUT] content. */
private val TRIPEL = Color(0xFFF8A600)

/** Lager straw: the light secondary. Takes [FOAM] content. */
private val STRAW = Color(0xFF6E5C3B)

/** Pale lager straw ([STRAW] at tone 80): the dark secondary. Takes [STOUT] content. */
private val PALE_STRAW = Color(0xFFD8C4A0)

/** Dry-hop sage: the light tertiary. Takes [FOAM] content. */
private val SAGE = Color(0xFF566426)

/** Pale dry-hop sage ([SAGE] at tone 80): the dark tertiary. Takes [STOUT] content. */
private val PALE_SAGE = Color(0xFFBCCE8D)

/** Kriek cherry: the light error. Takes [FOAM] content. */
private val KRIEK = Color(0xFF8B1E3F)

/** Pale kriek cherry ([KRIEK] at tone 80): the dark error. */
private val PALE_KRIEK = Color(0xFFFFB2BE)

/** Foam: the light surface and background, and the content color on bock and the light brand colors. */
private val FOAM = Color(0xFFFFF8F3)

/** Stout: the dark surface and background, and the content color on tripel and the dark brand colors. */
private val STOUT = Color(0xFF18120D)

/** Light scheme: bock copper and tripel gold, soft straw and dry-hop sage on foam. */
internal val LightBeerColorScheme: ColorScheme = lightColorScheme(
    primary = BOCK,
    onPrimary = FOAM,
    primaryContainer = TRIPEL,
    onPrimaryContainer = STOUT,
    inversePrimary = TRIPEL,
    secondary = STRAW,
    onSecondary = FOAM,
    secondaryContainer = Color(0xFFF5E0BB),
    onSecondaryContainer = Color(0xFF271900),
    tertiary = SAGE,
    onTertiary = FOAM,
    tertiaryContainer = Color(0xFFD8EAA8),
    onTertiaryContainer = Color(0xFF181E00),
    background = FOAM,
    onBackground = Color(0xFF211A17),
    surface = FOAM,
    onSurface = Color(0xFF211A17),
    surfaceVariant = Color(0xFFF2DFD7),
    onSurfaceVariant = Color(0xFF53433D),
    surfaceTint = BOCK,
    inverseSurface = Color(0xFF362F2C),
    inverseOnSurface = Color(0xFFF9EFEB),
    error = KRIEK,
    onError = FOAM,
    errorContainer = Color(0xFFFFD9DF),
    onErrorContainer = Color(0xFF3F0015),
    outline = Color(0xFF85736D),
    outlineVariant = Color(0xFFD6C3BB),
    scrim = Color(0xFF000000),
    surfaceBright = FOAM,
    surfaceDim = Color(0xFFE2D8D4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF2EE),
    surfaceContainer = Color(0xFFF6ECE8),
    surfaceContainerHigh = Color(0xFFF0E6E2),
    surfaceContainerHighest = Color(0xFFEAE0DD),
    primaryFixed = Color(0xFFFFDCC6),
    primaryFixedDim = Color(0xFFFFB689),
    onPrimaryFixed = Color(0xFF311300),
    onPrimaryFixedVariant = Color(0xFF733600),
    secondaryFixed = Color(0xFFF5E0BB),
    secondaryFixedDim = PALE_STRAW,
    onSecondaryFixed = Color(0xFF271900),
    onSecondaryFixedVariant = Color(0xFF554424),
    tertiaryFixed = Color(0xFFD8EAA8),
    tertiaryFixedDim = PALE_SAGE,
    onTertiaryFixed = Color(0xFF181E00),
    onTertiaryFixedVariant = Color(0xFF3F4C09),
)

/** Dark scheme: tripel gold and bock copper, straw and dry-hop sage on stout. */
internal val DarkBeerColorScheme: ColorScheme = darkColorScheme(
    primary = TRIPEL,
    onPrimary = STOUT,
    primaryContainer = BOCK,
    onPrimaryContainer = FOAM,
    inversePrimary = BOCK,
    secondary = PALE_STRAW,
    onSecondary = STOUT,
    secondaryContainer = Color(0xFF554424),
    onSecondaryContainer = Color(0xFFF5E0BB),
    tertiary = PALE_SAGE,
    onTertiary = STOUT,
    tertiaryContainer = Color(0xFF3F4C09),
    onTertiaryContainer = Color(0xFFD8EAA8),
    background = STOUT,
    onBackground = Color(0xFFE8E2DA),
    surface = STOUT,
    onSurface = Color(0xFFE8E2DA),
    surfaceVariant = Color(0xFF4F4539),
    onSurfaceVariant = Color(0xFFD0C5B6),
    surfaceTint = TRIPEL,
    inverseSurface = Color(0xFFE8E2DA),
    inverseOnSurface = Color(0xFF34302A),
    error = PALE_KRIEK,
    onError = Color(0xFF660027),
    errorContainer = Color(0xFF871A3C),
    onErrorContainer = Color(0xFFFFD9DF),
    outline = Color(0xFF9A8F81),
    outlineVariant = Color(0xFF4F4539),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF3D3833),
    surfaceDim = STOUT,
    surfaceContainerLowest = Color(0xFF110E09),
    surfaceContainerLow = Color(0xFF1F1B16),
    surfaceContainer = Color(0xFF231F19),
    surfaceContainerHigh = Color(0xFF2E2924),
    surfaceContainerHighest = Color(0xFF39342E),
    primaryFixed = Color(0xFFFFDCC6),
    primaryFixedDim = Color(0xFFFFB689),
    onPrimaryFixed = Color(0xFF311300),
    onPrimaryFixedVariant = Color(0xFF733600),
    secondaryFixed = Color(0xFFF5E0BB),
    secondaryFixedDim = PALE_STRAW,
    onSecondaryFixed = Color(0xFF271900),
    onSecondaryFixedVariant = Color(0xFF554424),
    tertiaryFixed = Color(0xFFD8EAA8),
    tertiaryFixedDim = PALE_SAGE,
    onTertiaryFixed = Color(0xFF181E00),
    onTertiaryFixedVariant = Color(0xFF3F4C09),
)

/**
 * Selects the beer color scheme for the requested mode.
 *
 * @param darkTheme `true` for the dark (stout) scheme, `false` for the light (foam) one.
 * @return [DarkBeerColorScheme] or [LightBeerColorScheme].
 */
internal fun beerColorScheme(darkTheme: Boolean): ColorScheme =
    if (darkTheme) DarkBeerColorScheme else LightBeerColorScheme
