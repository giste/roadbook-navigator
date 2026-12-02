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

package dev.giste.roadbooknavigator.ui.dashboard

import dev.giste.geo.Distance
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceFormatTest {

    private val spanish = Locale.forLanguageTag("es-ES")

    @Test
    fun formatKilometers_partialInEnglish_hasTwoDecimalsWithAPoint() {
        assertEquals("12.34", Distance.meters(12_345.0).formatKilometers(PARTIAL_DECIMALS, PARTIAL_INTEGER_DIGITS, Locale.US))
    }

    @Test
    fun formatKilometers_totalInSpanish_hasOneDecimalWithAComma() {
        assertEquals("234,5", Distance.meters(234_567.0).formatKilometers(TOTAL_DECIMALS, TOTAL_INTEGER_DIGITS, spanish))
    }

    @Test
    fun formatKilometers_hiddenDecimals_areCutOff() {
        assertEquals("1.25", Distance.meters(1_259.0).formatKilometers(2, 3, Locale.US))
    }

    @Test
    fun formatKilometers_sameDistance_totalShowsThePartialsFirstDecimal() {
        // Rounding would show 9.15 and 9.1.
        val distance = Distance.meters(9_147.0)

        val partial = distance.formatKilometers(PARTIAL_DECIMALS, PARTIAL_INTEGER_DIGITS, Locale.US)
        val total = distance.formatKilometers(TOTAL_DECIMALS, TOTAL_INTEGER_DIGITS, Locale.US)

        assertEquals("9.14" to "9.1", partial to total)
    }

    @Test
    fun formatKilometers_floatingPointJustBelowAShownValue_showsThatValue() {
        // 9.15 km computed in binary floating point may be just below 9,150 m.
        val distance = Distance.meters(9_150.0 - 1e-9)

        assertEquals("9.15", distance.formatKilometers(2, 3, Locale.US))
    }

    @Test
    fun formatKilometers_moreThanAMillimeterBelowAShownValue_isCutOff() {
        assertEquals("9.14", Distance.meters(9_149.998).formatKilometers(2, 3, Locale.US))
    }

    @Test
    fun formatKilometers_zero_keepsTheDecimals() {
        assertEquals("0.00", Distance.ZERO.formatKilometers(2, 3, Locale.US))
    }

    @Test
    fun formatKilometers_thousandsInEnglish_groupsWithAComma() {
        assertEquals("1,234.5", Distance.meters(1_234_567.0).formatKilometers(1, 4, Locale.US))
    }

    @Test
    fun formatKilometers_thousandsInSpanish_groupsWithAPoint() {
        assertEquals("1.234,5", Distance.meters(1_234_567.0).formatKilometers(1, 4, spanish))
    }

    @Test
    fun formatKilometers_largestValue_isShownAsIs() {
        assertEquals("999.99", Distance.meters(999_990.0).formatKilometers(2, 3, Locale.US))
    }

    @Test
    fun formatKilometers_partialAboveItsLargestValue_isCapped() {
        assertEquals(
            "999.99",
            Distance.meters(1_234_567.0).formatKilometers(PARTIAL_DECIMALS, PARTIAL_INTEGER_DIGITS, Locale.US),
        )
    }

    @Test
    fun formatKilometers_totalAboveItsLargestValue_isCapped() {
        assertEquals(
            "9.999,9",
            Distance.meters(12_345_678.0).formatKilometers(TOTAL_DECIMALS, TOTAL_INTEGER_DIGITS, spanish),
        )
    }

    @Test
    fun formatKilometers_justBelowTheNextWholeKilometerDigit_staysAtTheLargestValue() {
        // Rounding would give 1000.00, which has one digit too many.
        assertEquals("999.99", Distance.meters(999_999.0).formatKilometers(2, 3, Locale.US))
    }

    @Test
    fun maxKilometersText_partialInEnglish_isAllNinesWithAPoint() {
        assertEquals("999.99", maxKilometersText(PARTIAL_DECIMALS, PARTIAL_INTEGER_DIGITS, Locale.US))
    }

    @Test
    fun maxKilometersText_totalInSpanish_isAllNinesWithAComma() {
        assertEquals("9.999,9", maxKilometersText(TOTAL_DECIMALS, TOTAL_INTEGER_DIGITS, spanish))
    }
}
