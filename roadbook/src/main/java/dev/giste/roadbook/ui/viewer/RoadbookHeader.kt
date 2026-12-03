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

package dev.giste.roadbook.ui.viewer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.giste.core.ui.theme.GisteTheme
import dev.giste.geo.Distance
import dev.giste.geo.GeoPoint
import dev.giste.roadbook.R
import dev.giste.roadbook.RoadbookStyle
import dev.giste.roadbook.domain.roadbook.Roadbook
import dev.giste.roadbook.domain.roadbook.Waypoint
import dev.giste.roadbook.domain.roadbook.WaypointNumber
import dev.giste.roadbook.ui.theme.RoadbookTheme
import dev.giste.roadbook.ui.waypoint.ROADBOOK_LINE_WIDTH
import dev.giste.roadbook.ui.waypoint.formatKilometers
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

/**
 * The header of a roadbook: one cell across the whole width, above the first waypoint, at
 * [RoadbookPosition.HEADER][dev.giste.roadbook.domain.roadbook.RoadbookPosition.HEADER].
 *
 * It is drawn on the roadbook's paper with its line around it, as the waypoint rows, and is as
 * high as what it shows, everything centered, from top to bottom:
 *
 * - the app's [logo], if any, across the whole width;
 * - the roadbook's name, or a placeholder when the file gives none, on up to two lines;
 * - its description, on up to two lines, when there is one;
 * - where it starts and ends: the start, an arrow and the end, each the location the file gives
 *   or else the position of the first or the last waypoint, latitude above longitude, in degrees
 *   and decimal minutes;
 * - how many waypoints it has, and its length in kilometers.
 *
 * Texts that are too long are cut with an ellipsis, except the length, which is always whole.
 * Nothing reacts to a touch.
 *
 * @param roadbook the roadbook whose header this is.
 * @param modifier the modifier applied to the header.
 * @param logo the app's logo, or `null` for none. It is given the header's whole width and sets
 * its own height, e.g. with an aspect ratio. `:roadbook` has no logo of its own: each app passes
 * its own.
 */
@Composable
internal fun RoadbookHeader(
    roadbook: Roadbook,
    modifier: Modifier = Modifier,
    logo: (@Composable () -> Unit)? = null,
) {
    val colors = RoadbookTheme.colors
    val dimensions = GisteTheme.dimensions
    val ink = colors.onSurface
    val typography = MaterialTheme.typography
    val locale = LocalConfiguration.current.locales[0]
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .border(width = ROADBOOK_LINE_WIDTH, color = colors.onSurface)
            .testTag(RoadbookViewerTestTags.HEADER)
            .padding(dimensions.spacingMedium),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingExtraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (logo != null) {
            Box(
                // More space under the logo than between the lines of text.
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensions.spacingSmall),
                contentAlignment = Alignment.Center,
            ) {
                logo()
            }
        }
        Text(
            text = roadbook.name.ifBlank { stringResource(R.string.roadbook_header_untitled) },
            color = ink,
            style = typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (roadbook.description.isNotBlank()) {
            Text(
                text = roadbook.description,
                color = ink,
                style = typography.bodyLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Route(roadbook = roadbook, locale = locale, style = typography.titleMedium, color = ink)
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                dimensions.spacingLarge,
                Alignment.CenterHorizontally,
            ),
        ) {
            val waypointCount = roadbook.waypoints.size
            // The count gives way to the length, which is never cut.
            Text(
                text = pluralStringResource(
                    R.plurals.roadbook_header_waypoints,
                    waypointCount,
                    waypointCount,
                ),
                color = ink,
                style = typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Text(
                text = stringResource(
                    R.string.roadbook_header_total_distance,
                    roadbook.totalDistance.formatKilometers(locale),
                ),
                color = ink,
                style = typography.titleMedium,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/**
 * Where the route starts and ends: the start, an arrow, and the end, side by side and centered.
 *
 * Each end is the location the file gives or, when it gives none, the position of the first
 * waypoint, for the start, or of the last one, for the end, with the latitude above the
 * longitude. A roadbook always has a waypoint, so there is always a route to show. Each end takes
 * at most half of the room the arrow leaves, so a long name never pushes the other end out.
 */
@Composable
private fun Route(roadbook: Roadbook, locale: Locale, style: TextStyle, color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(
            GisteTheme.dimensions.spacingSmall,
            Alignment.CenterHorizontally,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RouteEnd(
            location = roadbook.startLocation,
            position = roadbook.waypoints.first().position,
            locale = locale,
            style = style,
            color = color,
            modifier = Modifier.weight(1f, fill = false),
        )
        Icon(
            painter = painterResource(R.drawable.roadbook_ic_route_arrow),
            contentDescription = null,
            tint = color,
            modifier = Modifier.testTag(RoadbookViewerTestTags.ROUTE_ARROW),
        )
        RouteEnd(
            location = roadbook.endLocation,
            position = roadbook.waypoints.last().position,
            locale = locale,
            style = style,
            color = color,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

/**
 * One end of the route: [location], on up to two lines, or, when it is blank, [position] as its
 * latitude above its longitude. Its lines are centered on each other.
 */
@Composable
private fun RouteEnd(
    location: String,
    position: GeoPoint,
    locale: Locale,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (location.isNotBlank()) {
            Text(
                text = location,
                color = color,
                style = style,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            CoordinateText(position.latitudeText(locale), style, color)
            CoordinateText(position.longitudeText(locale), style, color)
        }
    }
}

/** One coordinate of a position, on one line. */
@Composable
private fun CoordinateText(text: String, style: TextStyle, color: Color) {
    Text(
        text = text,
        color = color,
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * The latitude in degrees and decimal minutes with its hemisphere instead of a sign, e.g.
 * "40°36.635'N", in [locale]'s number format. The hemisphere letter keeps it clear with a decimal
 * comma too.
 */
@Composable
private fun GeoPoint.latitudeText(locale: Locale): String {
    val angle = DegreesMinutes.of(abs(latitude))
    return stringResource(
        if (latitude < 0) {
            R.string.roadbook_header_latitude_south
        } else {
            R.string.roadbook_header_latitude_north
        },
        angle.degrees,
        angle.formatMinutes(locale),
    )
}

/**
 * The longitude in degrees and decimal minutes with its hemisphere instead of a sign, e.g.
 * "3°42.879'W", in [locale]'s number format.
 */
@Composable
private fun GeoPoint.longitudeText(locale: Locale): String {
    val angle = DegreesMinutes.of(abs(longitude))
    return stringResource(
        if (longitude < 0) {
            R.string.roadbook_header_longitude_west
        } else {
            R.string.roadbook_header_longitude_east
        },
        angle.degrees,
        angle.formatMinutes(locale),
    )
}

/**
 * A non-negative angle as whole degrees and minutes with [MINUTE_DECIMALS] decimals, the format
 * of rally GPS devices.
 *
 * @property degrees the whole degrees.
 * @property thousandthsOfMinute the minutes past [degrees], in thousandths: always below 60,000.
 */
private class DegreesMinutes(val degrees: Int, val thousandthsOfMinute: Int) {

    /** The minutes with two whole digits and [MINUTE_DECIMALS] decimals, e.g. "07.407". */
    fun formatMinutes(locale: Locale): String = NumberFormat.getNumberInstance(locale).apply {
        minimumIntegerDigits = 2
        minimumFractionDigits = MINUTE_DECIMALS
        maximumFractionDigits = MINUTE_DECIMALS
        isGroupingUsed = false
    }.format(BigDecimal.valueOf(thousandthsOfMinute.toLong(), MINUTE_DECIMALS))

    companion object {

        /** Thousandths of a minute in a degree. */
        private const val THOUSANDTHS_PER_DEGREE: Long = 60_000

        /**
         * Splits [decimalDegrees] (not negative) into degrees and minutes. It rounds the whole
         * angle to the thousandth of a minute first, so minutes that round up to 60 carry into
         * the degrees: 40.9999999° is 41°00.000', not 40°60.000'.
         */
        fun of(decimalDegrees: Double): DegreesMinutes {
            val thousandths = BigDecimal.valueOf(decimalDegrees)
                .multiply(BigDecimal.valueOf(THOUSANDTHS_PER_DEGREE))
                .setScale(0, RoundingMode.HALF_UP)
                .toLong()
            return DegreesMinutes(
                degrees = (thousandths / THOUSANDTHS_PER_DEGREE).toInt(),
                thousandthsOfMinute = (thousandths % THOUSANDTHS_PER_DEGREE).toInt(),
            )
        }
    }
}

/** Decimals of the minutes of a coordinate: 3, about 2 m on the ground, as GPS devices show. */
private const val MINUTE_DECIMALS: Int = 3

// Preview-only sample data.

/** Three waypoints, 1.2 km apart, each a little north-east of the previous one. */
private val SAMPLE_WAYPOINTS: List<Waypoint> = (1..3).map { number ->
    val fromPrevious = if (number == 1) Distance.ZERO else Distance.meters(1_200.0)
    Waypoint(
        number = WaypointNumber(number),
        position = GeoPoint(latitude = 37.1 + number / 100.0, longitude = -2.5 + number / 100.0),
        altitude = null,
        partial = Distance.meters(1_200.0 * (number - 1)),
        distanceFromPrevious = fromPrevious,
    )
}

/** A roadbook whose file gives every piece of information. */
private val FULL_ROADBOOK = Roadbook(
    name = "Baja Almanzora · Stage 2",
    description = "Liaison from the bivouac to the start of the special, " +
        "through the dry river bed.",
    startLocation = "Albox",
    endLocation = "Huércal-Overa",
    waypoints = SAMPLE_WAYPOINTS,
)

/** A roadbook whose file gives no information but its waypoints, so its route is positions. */
private val BARE_ROADBOOK = Roadbook(waypoints = SAMPLE_WAYPOINTS)

/** A stand-in for an app's logo: a wide rounded banner. */
@Composable
private fun SampleLogo() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(SAMPLE_LOGO_ASPECT_RATIO)
            .background(
                color = RoadbookTheme.colors.action,
                shape = RoundedCornerShape(GisteTheme.dimensions.spacingMedium),
            ),
    )
}

/** The sample logo's width over its height, about that of a wordmark. */
private const val SAMPLE_LOGO_ASPECT_RATIO: Float = 165f / 74f

/** Both sample headers, one under the other: with a logo, and without one. */
@Composable
private fun SampleHeaders() {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(GisteTheme.dimensions.spacingSmall),
        verticalArrangement = Arrangement.spacedBy(GisteTheme.dimensions.spacingSmall),
    ) {
        RoadbookHeader(roadbook = FULL_ROADBOOK, logo = { SampleLogo() })
        RoadbookHeader(roadbook = BARE_ROADBOOK)
    }
}

@Preview(name = "App theme, light", uiMode = Configuration.UI_MODE_NIGHT_NO, widthDp = 420)
@Preview(name = "App theme, dark", uiMode = Configuration.UI_MODE_NIGHT_YES, widthDp = 420)
@Composable
private fun RoadbookHeaderAppThemePreview() {
    GisteTheme {
        RoadbookTheme(style = RoadbookStyle.APP_THEME) {
            SampleHeaders()
        }
    }
}

@Preview(name = "FIA, light", uiMode = Configuration.UI_MODE_NIGHT_NO, widthDp = 420)
@Preview(name = "FIA, dark", uiMode = Configuration.UI_MODE_NIGHT_YES, widthDp = 420)
@Composable
private fun RoadbookHeaderFiaPreview() {
    GisteTheme {
        RoadbookTheme(style = RoadbookStyle.FIA) {
            SampleHeaders()
        }
    }
}
