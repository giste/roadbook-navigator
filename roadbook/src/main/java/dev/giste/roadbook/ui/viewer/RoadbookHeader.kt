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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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

/**
 * The header of a roadbook: one cell across the whole width, above the first waypoint, at
 * [RoadbookPosition.HEADER][dev.giste.roadbook.domain.roadbook.RoadbookPosition.HEADER].
 *
 * It is drawn on the roadbook's paper with its line around it, as the waypoint rows, and is as
 * high as what it shows, from top to bottom:
 *
 * - the app's [logo], if any, across the whole width;
 * - the roadbook's name, or a placeholder when the file gives none, on up to two lines;
 * - its description, on up to two lines, when there is one;
 * - where it starts and ends, when the file gives either;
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
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (roadbook.description.isNotBlank()) {
            Text(
                text = roadbook.description,
                color = ink,
                style = typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        routeText(roadbook.startLocation, roadbook.endLocation)?.let { route ->
            Text(
                text = route,
                color = ink,
                style = typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensions.spacingLarge)) {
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
 * Where the route starts and ends, as one line, or `null` when the file gives neither. When it
 * gives only one, the line says which one it is.
 */
@Composable
private fun routeText(start: String, end: String): String? = when {
    start.isNotBlank() && end.isNotBlank() ->
        stringResource(R.string.roadbook_header_route, start, end)
    start.isNotBlank() -> stringResource(R.string.roadbook_header_route_from, start)
    end.isNotBlank() -> stringResource(R.string.roadbook_header_route_to, end)
    else -> null
}

// Preview-only sample data.

/** Three waypoints, 1.2 km apart. */
private val SAMPLE_WAYPOINTS: List<Waypoint> = (1..3).map { number ->
    val fromPrevious = if (number == 1) Distance.ZERO else Distance.meters(1_200.0)
    Waypoint(
        number = WaypointNumber(number),
        position = GeoPoint(latitude = 37.1, longitude = -2.5),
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

/** A roadbook whose file gives no information but its waypoints. */
private val BARE_ROADBOOK = Roadbook(waypoints = SAMPLE_WAYPOINTS.take(1))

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
