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
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

/** Decimals of the partial: hundredths of a kilometer (10 m), as in the roadbook. */
internal const val PARTIAL_DECIMALS: Int = 2

/** Whole-kilometer digits of the partial: it shows at most 999.99 km. */
internal const val PARTIAL_INTEGER_DIGITS: Int = 3

/** Decimals of the total: tenths of a kilometer (100 m), as in the previous app. */
internal const val TOTAL_DECIMALS: Int = 1

/** Whole-kilometer digits of the total: it shows at most 9,999.9 km. */
internal const val TOTAL_INTEGER_DIGITS: Int = 4

/** Decimals of a meter kept before cutting the shown decimals: millimeters. */
private const val MILLIMETER_DECIMALS: Int = 3

/**
 * This distance in kilometers with [decimals] decimals and at most [integerDigits] whole digits,
 * in the number format of [locale], with its decimal and thousands separators (e.g. `1,234.5` in
 * English, `1.234,5` in Spanish) and without unit.
 *
 * The decimals that are not shown are cut off, not rounded, as on a rally tripmaster: a digit
 * changes only once that distance has really been covered. This also keeps the partial and the
 * total in step: with the same distance, the total always shows the partial's first decimal
 * (9,147 m is `9.14` and `9.1`), where rounding would show `9.15` and `9.1`.
 *
 * Before cutting, the meters are rounded to the millimeter, as a decimal. Binary floating point
 * may store a distance such as 9,150 m as 9,149.999999… m, and cutting that would show `9.14`.
 *
 * A distance above the largest value that fits is capped to it (e.g. `999.99` for 3 whole digits
 * and 2 decimals), so the text never gets wider than [maxKilometersText].
 *
 * @param decimals how many decimals to show.
 * @param integerDigits how many whole-kilometer digits there may be at most.
 * @param locale the locale of the user.
 * @return the formatted distance.
 */
internal fun Distance.formatKilometers(decimals: Int, integerDigits: Int, locale: Locale): String {
    val kilometers = BigDecimal.valueOf(inMeters)
        .setScale(MILLIMETER_DECIMALS, RoundingMode.HALF_UP)
        .movePointLeft(3)
        .setScale(decimals, RoundingMode.DOWN)
    return kilometers.min(maxKilometers(decimals, integerDigits)).format(decimals, locale)
}

/**
 * The largest distance [Distance.formatKilometers] shows for these [decimals] and
 * [integerDigits], formatted the same way (e.g. `999.99`). With tabular digits it is the widest
 * text the distance can have, so it is used to size the text.
 *
 * @param decimals how many decimals to show.
 * @param integerDigits how many whole-kilometer digits there may be at most.
 * @param locale the locale of the user.
 * @return the formatted largest distance.
 */
internal fun maxKilometersText(decimals: Int, integerDigits: Int, locale: Locale): String =
    maxKilometers(decimals, integerDigits).format(decimals, locale)

/** The largest value with [integerDigits] whole digits and [decimals] decimals: 10^d − 10^−dec. */
private fun maxKilometers(decimals: Int, integerDigits: Int): BigDecimal =
    BigDecimal.TEN.pow(integerDigits) - BigDecimal.ONE.movePointLeft(decimals)

/** This number with exactly [decimals] decimals, in the format of [locale], with its separators. */
private fun BigDecimal.format(decimals: Int, locale: Locale): String =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = decimals
        maximumFractionDigits = decimals
        // The number already has exactly these decimals: this only keeps the format from rounding.
        roundingMode = RoundingMode.DOWN
        isGroupingUsed = true
    }.format(this)
