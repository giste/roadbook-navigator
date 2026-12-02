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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import dev.giste.core.ui.theme.GisteTheme
import dev.giste.geo.Distance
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

@RunWith(RobolectricTestRunner::class)
class RoadbookHeaderTest {

    @get:Rule
    val rule = createComposeRule()

    /** Three waypoints: 1,250 m and then 2,005.5 m from the previous one, 3,255.5 m in all. */
    private val waypoints = listOf(
        testWaypoint(1),
        testWaypoint(2, distanceFromPrevious = Distance.meters(1_250.0)),
        testWaypoint(3, distanceFromPrevious = Distance.meters(2_005.5)),
    )

    private val full = Roadbook(
        name = "Stage 2",
        description = "Through the river bed",
        startLocation = "Albox",
        endLocation = "Huércal-Overa",
        waypoints = waypoints,
    )

    private fun show(roadbook: Roadbook, logo: Boolean = false) {
        rule.setContent {
            GisteTheme {
                RoadbookTheme(style = RoadbookStyle.APP_THEME) {
                    RoadbookHeader(
                        roadbook = roadbook,
                        logo = if (logo) {
                            { Box(modifier = Modifier.fillMaxSize().testTag(LOGO)) }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    /** Matches a text shown in the header. */
    private fun inHeader(text: String) =
        hasText(text) and hasAnyAncestor(hasTestTag(RoadbookViewerTestTags.HEADER))

    @Test
    fun header_fullRoadbook_showsEveryPiece() {
        show(full)

        rule.onNode(inHeader("Stage 2")).assertIsDisplayed()
        rule.onNode(inHeader("Through the river bed")).assertIsDisplayed()
        rule.onNode(inHeader("Albox → Huércal-Overa")).assertIsDisplayed()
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

        // Name, route, waypoints and length: nothing else.
        assertEquals(4, headerTexts().size)
    }

    @Test
    fun header_onlyStartLocation_saysFrom() {
        show(full.copy(endLocation = ""))

        rule.onNode(inHeader("From Albox")).assertIsDisplayed()
    }

    @Test
    fun header_onlyEndLocation_saysTo() {
        show(full.copy(startLocation = " "))

        rule.onNode(inHeader("To Huércal-Overa")).assertIsDisplayed()
    }

    @Test
    fun header_noLocations_showsNoRouteLine() {
        show(full.copy(startLocation = "", endLocation = ""))

        // Name, description, waypoints and length: nothing else.
        assertEquals(4, headerTexts().size)
        rule.onAllNodes(hasText("→", substring = true)).assertCountEquals(0)
    }

    @Test
    fun header_bareRoadbook_showsPlaceholderCountAndLength() {
        show(Roadbook(waypoints = waypoints.take(1)))

        assertEquals(listOf("Untitled roadbook", "1 waypoint", "0.00 km"), headerTexts())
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
    fun header_withLogo_logoIsSquareWithinHeader() {
        show(full, logo = true)

        val logo = rule.onNodeWithTag(LOGO).fetchSemanticsNode().size
        val header = rule.onNodeWithTag(RoadbookViewerTestTags.HEADER).fetchSemanticsNode().size
        assertEquals(logo.width, logo.height)
        assertTrue(logo.height < header.height)
    }

    @Test
    @Config(qualifiers = "es")
    fun header_spanish_isTranslatedWithDecimalComma() {
        show(full.copy(name = "", startLocation = ""))

        rule.onNodeWithText("Roadbook sin título").assertIsDisplayed()
        rule.onNodeWithText("Hasta Huércal-Overa").assertIsDisplayed()
        rule.onNodeWithText("3 viñetas").assertIsDisplayed()
        rule.onNodeWithText("3,26 km").assertIsDisplayed()
    }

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
    }
}
