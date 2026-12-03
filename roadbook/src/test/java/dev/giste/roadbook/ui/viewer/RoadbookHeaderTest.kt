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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.giste.core.ui.theme.GisteTheme
import dev.giste.geo.Distance
import dev.giste.geo.GeoPoint
import dev.giste.roadbook.RoadbookStyle
import dev.giste.roadbook.domain.roadbook.Roadbook
import dev.giste.roadbook.domain.roadbook.testWaypoint
import dev.giste.roadbook.ui.theme.RoadbookTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
class RoadbookHeaderTest {

    @get:Rule
    val rule = createComposeRule()

    /**
     * Three waypoints: 1,250 m and then 2,005.5 m from the previous one, 3,255.5 m in all. The
     * first is north-west of (0, 0), the last south-east, so the positions cover every hemisphere.
     */
    private val waypoints = listOf(
        testWaypoint(1, position = GeoPoint(latitude = 40.61058333, longitude = -3.71465)),
        testWaypoint(2, distanceFromPrevious = Distance.meters(1_250.0)),
        testWaypoint(
            3,
            distanceFromPrevious = Distance.meters(2_005.5),
            position = GeoPoint(latitude = -33.9, longitude = 151.2),
        ),
    )

    private val full = Roadbook(
        name = "Stage 2",
        description = "Through the river bed",
        startLocation = "Albox",
        endLocation = "Huércal-Overa",
        waypoints = waypoints,
    )

    private fun show(roadbook: Roadbook, logo: Boolean = false) = show(roadbook) { logo }

    /** Shows the header of [roadbook], with the stand-in logo while [logo] says so. */
    private fun show(roadbook: Roadbook, logo: () -> Boolean) {
        rule.setContent {
            GisteTheme {
                RoadbookTheme(style = RoadbookStyle.APP_THEME) {
                    RoadbookHeader(
                        roadbook = roadbook,
                        logo = if (logo()) {
                            { Box(modifier = Modifier.fillMaxWidth().height(LOGO_HEIGHT).testTag(LOGO)) }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    /** Matches a text shown in the header. */
    private fun inHeader(text: String, substring: Boolean = false) =
        hasText(text, substring = substring) and
            hasAnyAncestor(hasTestTag(RoadbookViewerTestTags.HEADER))

    /** The header's height, in pixels. */
    private fun headerHeight(): Float =
        rule.onNodeWithTag(RoadbookViewerTestTags.HEADER).fetchSemanticsNode().size.height
            .toFloat()

    @Test
    fun header_fullRoadbook_showsEveryPiece() {
        show(full)

        rule.onNode(inHeader("Stage 2")).assertIsDisplayed()
        rule.onNode(inHeader("Through the river bed")).assertIsDisplayed()
        rule.onNode(inHeader("Albox")).assertIsDisplayed()
        rule.onNode(inHeader("Huércal-Overa")).assertIsDisplayed()
        rule.onNode(inHeader("3 waypoints")).assertIsDisplayed()
        rule.onNode(inHeader("3.26 km")).assertIsDisplayed()
    }

    @Test
    fun header_noName_showsPlaceholder() {
        show(full.copy(name = ""))

        rule.onNode(inHeader("Untitled roadbook")).assertIsDisplayed()
    }

    @Test
    fun header_blankName_showsPlaceholder() {
        show(full.copy(name = "   "))

        rule.onNode(inHeader("Untitled roadbook")).assertIsDisplayed()
    }

    @Test
    fun header_noDescription_showsNoDescriptionLine() {
        show(full.copy(description = ""))

        // Name, start, end, waypoints and length: nothing else.
        assertEquals(5, headerTexts().size)
    }

    @Test
    fun header_locations_startArrowEndSideBySide() {
        show(full)

        val start = bounds(inHeader("Albox"))
        val arrow = bounds(hasTestTag(RoadbookViewerTestTags.ROUTE_ARROW))
        val end = bounds(inHeader("Huércal-Overa"))
        assertTrue(start.right <= arrow.left)
        assertTrue(arrow.right <= end.left)
    }

    @Test
    fun header_noEndLocation_showsLastWaypointPosition() {
        show(full.copy(endLocation = ""))

        assertEquals(
            listOf("Albox", "33°54.000'S", "151°12.000'E"),
            routeTexts(),
        )
    }

    @Test
    fun header_blankStartLocation_showsFirstWaypointPosition() {
        show(full.copy(startLocation = " "))

        // Rounded to the thousandth of a minute.
        assertEquals(listOf("40°36.635'N", "3°42.879'W", "Huércal-Overa"), routeTexts())
    }

    @Test
    fun header_minutesRoundingUpTo60_carryIntoTheDegrees() {
        val roadbook = Roadbook(
            waypoints = listOf(
                testWaypoint(1, position = GeoPoint(latitude = 40.9999999, longitude = 0.1)),
            ),
        )

        show(roadbook)

        // 40°59.999994' rounds to 41°00.000', and minutes always have two whole digits.
        rule.onAllNodes(inHeader("41°00.000'N")).assertCountEquals(2)
        rule.onAllNodes(inHeader("0°06.000'E")).assertCountEquals(2)
    }

    @Test
    fun header_noLocations_showsBothPositionsStackedAroundTheArrow() {
        show(full.copy(startLocation = "", endLocation = ""))

        val startLatitude = bounds(inHeader("40°36.635'N"))
        val startLongitude = bounds(inHeader("3°42.879'W"))
        val arrow = bounds(hasTestTag(RoadbookViewerTestTags.ROUTE_ARROW))
        val endLatitude = bounds(inHeader("33°54.000'S"))
        val endLongitude = bounds(inHeader("151°12.000'E"))
        // Latitude above longitude, centered on each other.
        assertTrue(startLatitude.bottom <= startLongitude.top)
        assertEquals(startLatitude.center.x, startLongitude.center.x, TOLERANCE_PX)
        assertTrue(endLatitude.bottom <= endLongitude.top)
        assertEquals(endLatitude.center.x, endLongitude.center.x, TOLERANCE_PX)
        // Start, arrow, end, from left to right, the arrow between the lines of each end.
        assertTrue(maxOf(startLatitude.right, startLongitude.right) <= arrow.left)
        assertTrue(arrow.right <= endLatitude.left)
        assertTrue(arrow.top >= startLatitude.top && arrow.bottom <= startLongitude.bottom)
    }

    @Test
    fun header_everyLine_isCentered() {
        show(full.copy(endLocation = ""), logo = true)

        val center = bounds(hasTestTag(RoadbookViewerTestTags.HEADER)).center.x
        // A line of two pieces is centered as a whole: from the start of one to the end of the
        // other. The end's longitude is wider than its latitude.
        val route = bounds(inHeader("Albox")).left..bounds(inHeader("151°12.000'E")).right
        val numbers = bounds(inHeader("3 waypoints")).left..bounds(inHeader("3.26 km")).right
        val lines = listOf(
            bounds(hasTestTag(LOGO)).let { it.left..it.right },
            bounds(inHeader("Stage 2")).let { it.left..it.right },
            bounds(inHeader("Through the river bed")).let { it.left..it.right },
            route,
            numbers,
        )
        lines.forEach { line ->
            assertEquals(center, (line.start + line.endInclusive) / 2, TOLERANCE_PX)
        }
    }

    @Test
    fun header_longTexts_areCenteredLineByLine() {
        val long = "Very long text ".repeat(4).trim()
        show(full.copy(name = long, description = long, startLocation = long, endLocation = long))

        val layouts = mutableListOf<TextLayoutResult>()
        rule.onAllNodes(inHeader(long)).fetchSemanticsNodes().forEach { node ->
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        }
        // Name, description, start and end: each centers its lines.
        assertEquals(4, layouts.size)
        layouts.forEach { layout ->
            assertEquals(TextAlign.Center, layout.layoutInput.style.textAlign)
        }
    }

    @Test
    fun header_longLocations_eachKeepsHalfTheRoom() {
        val long = "Very long location name ".repeat(10).trim()
        show(full.copy(startLocation = long, endLocation = long))

        val header = bounds(hasTestTag(RoadbookViewerTestTags.HEADER))
        val arrow = bounds(hasTestTag(RoadbookViewerTestTags.ROUTE_ARROW))
        // The arrow stays in the middle, inside the header.
        assertEquals(header.center.x, arrow.center.x, header.width * 0.05f)
    }

    @Test
    fun header_bareRoadbook_showsPlaceholderPositionsCountAndLength() {
        show(Roadbook(waypoints = waypoints.take(1)))

        // With one waypoint, the route starts and ends at it.
        assertEquals(
            listOf(
                "Untitled roadbook",
                "40°36.635'N",
                "3°42.879'W",
                "40°36.635'N",
                "3°42.879'W",
                "1 waypoint",
                "0.00 km",
            ),
            headerTexts(),
        )
    }



    @Test
    fun header_withLogo_showsIt() {
        show(full, logo = true)

        rule.onNodeWithTag(LOGO).assertIsDisplayed()
    }

    @Test
    fun header_withoutLogo_showsNone() {
        show(full)

        rule.onAllNodesWithTag(LOGO).assertCountEquals(0)
    }

    @Test
    fun header_withLogo_logoSpansTheWidthAboveTheName() {
        show(full, logo = true)

        val logo = rule.onNodeWithTag(LOGO).fetchSemanticsNode().boundsInRoot
        val header = rule.onNodeWithTag(RoadbookViewerTestTags.HEADER)
            .fetchSemanticsNode().boundsInRoot
        val name = rule.onNode(inHeader("Stage 2")).fetchSemanticsNode().boundsInRoot
        // As wide as the header's inside, the same padding on both sides.
        assertEquals(logo.left - header.left, header.right - logo.right, TOLERANCE_PX)
        assertTrue(logo.width > header.width * 0.8f)
        assertTrue(logo.bottom <= name.top)
    }

    @Test
    fun header_withLogo_isTallerByAtLeastTheLogo() {
        var logo by mutableStateOf(false)
        show(full, logo = { logo })
        val withoutLogo = headerHeight()

        logo = true
        rule.waitForIdle()

        val logoHeight = with(rule.density) { LOGO_HEIGHT.toPx() }
        assertTrue(headerHeight() - withoutLogo >= logoHeight)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun header_longName_isCutAfterTwoLines() {
        show(full.copy(name = "Stage ".repeat(60)))

        val layouts = mutableListOf<TextLayoutResult>()
        rule.onNode(inHeader("Stage ".repeat(60).trim(), substring = true))
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertEquals(2, layouts.single().lineCount)
        assertTrue(layouts.single().hasVisualOverflow)
    }

    @Test
    @Config(qualifiers = "es")
    fun header_spanish_isTranslatedWithDecimalComma() {
        show(full.copy(name = "", startLocation = ""))

        rule.onNodeWithText("Roadbook sin título").assertIsDisplayed()
        rule.onNodeWithText("40°36,635'N").assertIsDisplayed()
        rule.onNodeWithText("3°42,879'O").assertIsDisplayed()
        rule.onNodeWithText("3 viñetas").assertIsDisplayed()
        rule.onNodeWithText("3,26 km").assertIsDisplayed()
    }

    /** Where the node matching [matcher] is drawn. */
    private fun bounds(matcher: SemanticsMatcher) =
        rule.onNode(matcher).fetchSemanticsNode().boundsInRoot

    /**
     * The texts of the route line: those between the description and the waypoint count, in
     * the order [headerTexts] gives them.
     */
    private fun routeTexts(): List<String> =
        headerTexts()
            .dropWhile { it != full.description }
            .drop(1)
            .takeWhile { !it.endsWith("waypoints") }

    /** Every text shown in the header, top to bottom and start to end. */
    private fun headerTexts(): List<String> =
        rule.onAllNodes(hasAnyAncestor(hasTestTag(RoadbookViewerTestTags.HEADER)))
            .fetchSemanticsNodes()
            .flatMap { node ->
                node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
            }
            .map { it.text }

    private companion object {
        /** The test's stand-in for an app's logo. */
        const val LOGO = "test_logo"

        /** The stand-in logo's height. */
        val LOGO_HEIGHT = 40.dp

        /** Allowed difference between two positions, in pixels. */
        const val TOLERANCE_PX = 1f
    }
}
