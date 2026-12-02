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

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.giste.roadbook.ui.theme.RoadbookTheme
import dev.giste.roadbook.ui.waypoint.ROADBOOK_LINE_WIDTH
import dev.giste.roadbook.ui.waypoint.ROW_ASPECT_RATIO

/**
 * How many waypoint rows high the header is. It spans the whole width, as a waypoint row does,
 * and is taller, so it stands apart from the waypoints.
 */
internal const val HEADER_HEIGHT_IN_ROWS: Float = 2f

/**
 * The header of a roadbook: one cell across the whole width, above the first waypoint, at
 * [RoadbookPosition.HEADER][dev.giste.roadbook.domain.roadbook.RoadbookPosition.HEADER].
 *
 * It is drawn on the roadbook's paper with its line around it, as the waypoint rows. It does not
 * show the roadbook's information yet: for now it only takes its place in the list.
 *
 * @param modifier the modifier applied to the header.
 */
@Composable
internal fun RoadbookHeader(modifier: Modifier = Modifier) {
    val colors = RoadbookTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ROW_ASPECT_RATIO / HEADER_HEIGHT_IN_ROWS)
            .background(colors.surface)
            .border(width = ROADBOOK_LINE_WIDTH, color = colors.onSurface)
            .testTag(RoadbookViewerTestTags.HEADER),
    )
}
