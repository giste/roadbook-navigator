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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import dev.giste.core.ui.theme.GisteTheme
import dev.giste.geo.Distance
import dev.giste.roadbook.ImportRoadbookFailure
import dev.giste.roadbook.RoadbookStyle
import dev.giste.roadbook.ShortDistanceThreshold
import dev.giste.roadbook.domain.roadbook.Roadbook
import dev.giste.roadbook.domain.roadbook.RoadbookPosition
import dev.giste.roadbook.domain.roadbook.testWaypoint
import dev.giste.roadbook.ui.theme.FIA_ROADBOOK_COLORS
import dev.giste.roadbook.ui.waypoint.WaypointTestTags
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
class RoadbookViewerContentTest {

    @get:Rule
    val rule = createComposeRule()

    /** Ten waypoints, 1 km apart, so the partial of waypoint n is (n - 1) km. */
    private val roadbook = Roadbook(
        waypoints = (1..10).map { number ->
            testWaypoint(number, partial = Distance.kilometers(number - 1.0))
        },
    )

    /** The roadbook at [position]: 0 for the header, or the number of the waypoint at the top. */
    private fun content(position: Int = 1) = RoadbookContentState.Content(
        roadbook = roadbook,
        position = RoadbookPosition(position),
        shortDistanceThreshold = ShortDistanceThreshold.DEFAULT,
    )

    private var importClicks = 0
    private var failuresShown = 0
    private val setPartials = mutableListOf<Distance>()
    private val scrollStops = mutableListOf<RoadbookPosition>()

    /** What the screen shows. Tests change it to update the screen. */
    private var state by mutableStateOf(RoadbookUiState())

    /** Switches between touch and key input, as a remote control's key does. */
    private lateinit var inputModeManager: InputModeManager

    private fun show(
        initial: RoadbookUiState,
        showImportButton: Boolean = true,
        headerLogo: (@Composable () -> Unit)? = null,
    ) {
        state = initial
        rule.setContent {
            inputModeManager = LocalInputModeManager.current
            GisteTheme {
                RoadbookViewerContent(
                    state = state,
                    showImportButton = showImportButton,
                    onImportClick = { importClicks++ },
                    onImportFailureShown = { failuresShown++ },
                    onSetPartial = { setPartials += it },
                    onScrollStopped = { scrollStops += it },
                    headerLogo = headerLogo,
                )
            }
        }
    }

    private val progressIndicator =
        hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)

    @Test
    fun loading_showsProgressIndicator() {
        show(RoadbookUiState(roadbook = RoadbookContentState.Loading))

        rule.onNode(progressIndicator).assertIsDisplayed()
    }

    @Test
    fun loading_hidesImportButton() {
        show(RoadbookUiState(roadbook = RoadbookContentState.Loading))

        rule.onAllNodesWithTag(RoadbookViewerTestTags.IMPORT).assertCountEquals(0)
    }

    @Test
    fun empty_showsMessageAndImportButton_importsOnClick() {
        show(RoadbookUiState(roadbook = RoadbookContentState.Empty))

        rule.onNodeWithText("No roadbook loaded").assertIsDisplayed()
        rule.onNodeWithTag(RoadbookViewerTestTags.IMPORT).performClick()

        assertEquals(1, importClicks)
    }

    @Test
    fun empty_whileRiding_showsMessageAndHidesImportButton() {
        show(RoadbookUiState(roadbook = RoadbookContentState.Empty), showImportButton = false)

        rule.onNodeWithText("No roadbook loaded").assertIsDisplayed()
        rule.onAllNodesWithTag(RoadbookViewerTestTags.IMPORT).assertCountEquals(0)
    }

    @Test
    fun unreadable_asksToImportAgain_importsOnClick() {
        show(RoadbookUiState(roadbook = RoadbookContentState.Unreadable))

        rule.onNodeWithText("The saved roadbook can't be read. Import it again.")
            .assertIsDisplayed()
        rule.onNodeWithTag(RoadbookViewerTestTags.IMPORT).performClick()

        assertEquals(1, importClicks)
    }

    @Test
    fun unreadable_whileRiding_hidesImportButton() {
        show(RoadbookUiState(roadbook = RoadbookContentState.Unreadable), showImportButton = false)

        rule.onAllNodesWithTag(RoadbookViewerTestTags.IMPORT).assertCountEquals(0)
    }

    @Test
    fun content_showsWaypointsFromPosition() {
        show(RoadbookUiState(roadbook = content(position = 3)))

        // The partial of waypoint 3, the first one shown.
        rule.onNodeWithText("2.00").assertIsDisplayed()
        rule.onAllNodesWithText("0.00").assertCountEquals(0)
    }

    @Test
    fun content_atHeader_showsHeaderAboveFirstWaypoint() {
        show(RoadbookUiState(roadbook = content(position = 0)))

        val header = rule.onNodeWithTag(RoadbookViewerTestTags.HEADER).assertIsDisplayed()
        // Waypoint 1 starts right under the header.
        val firstWaypointTop = waypointRows().minOf { it.positionInRoot.y }
        val headerBottom = header.fetchSemanticsNode().boundsInRoot.bottom
        assertEquals(headerBottom, firstWaypointTop, TOLERANCE_PX)
    }

    @Test
    fun content_atHeader_headerIsTwoRowsHigh() {
        show(RoadbookUiState(roadbook = content(position = 0)))

        val headerHeight = rule.onNodeWithTag(RoadbookViewerTestTags.HEADER)
            .fetchSemanticsNode().size.height
        val rowHeight = waypointRows().first().size.height
        assertEquals(HEADER_HEIGHT_IN_ROWS * rowHeight, headerHeight.toFloat(), TOLERANCE_PX * 2)
    }

    @Test
    fun content_headerLogo_isShownInTheHeader() {
        show(
            RoadbookUiState(roadbook = content(position = 0)),
            headerLogo = { Box(modifier = Modifier.size(10.dp).testTag("test_logo")) },
        )

        val inHeader = hasAnyAncestor(hasTestTag(RoadbookViewerTestTags.HEADER))
        rule.onNode(hasTestTag("test_logo") and inHeader).assertIsDisplayed()
    }

    @Test
    fun content_atWaypoint_hidesHeader() {
        show(RoadbookUiState(roadbook = content(position = 1)))

        rule.onNodeWithTag(RoadbookViewerTestTags.HEADER).assertDoesNotExist()
    }

    @Test
    fun content_importButtonShown_importsOnClick() {
        show(RoadbookUiState(roadbook = content()))

        rule.onNodeWithTag(RoadbookViewerTestTags.IMPORT).performClick()

        assertEquals(1, importClicks)
    }

    @Test
    fun content_whileRiding_hidesImportButton() {
        show(RoadbookUiState(roadbook = content()), showImportButton = false)

        rule.onAllNodesWithTag(RoadbookViewerTestTags.IMPORT).assertCountEquals(0)
    }

    @Test
    fun importing_showsProgressAndHidesImportButton() {
        show(RoadbookUiState(roadbook = content(), import = ImportState.Importing))

        rule.onNode(progressIndicator).assertIsDisplayed()
        rule.onAllNodesWithTag(RoadbookViewerTestTags.IMPORT).assertCountEquals(0)
    }

    @Test
    fun importing_withoutRoadbook_showsProgressAndHidesImportButton() {
        show(RoadbookUiState(roadbook = RoadbookContentState.Empty, import = ImportState.Importing))

        rule.onNode(progressIndicator).assertIsDisplayed()
        rule.onAllNodesWithTag(RoadbookViewerTestTags.IMPORT).assertCountEquals(0)
    }

    @Test
    fun importButton_keyModeFocusRequested_doesNotTakeIt() {
        show(RoadbookUiState(roadbook = content()))
        // As after a key of a remote: in touch mode no button takes the focus anyway.
        rule.runOnIdle { inputModeManager.requestInputMode(InputMode.Keyboard) }
        val button = rule.onNodeWithTag(RoadbookViewerTestTags.IMPORT)

        // Where an unhandled arrow or Tab key would move the focus.
        button.requestFocus()

        button.assert(isFocused().not())
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun importButton_appTheme_isInThePrimaryContainerColor() {
        var primaryContainer = Color.Unspecified
        rule.setContent {
            GisteTheme {
                primaryContainer = MaterialTheme.colorScheme.primaryContainer
                StyledViewer(RoadbookStyle.APP_THEME, content())
            }
        }

        assertEquals(primaryContainer, importButtonColor())
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun importButton_fiaInDarkMode_isDarkGray() {
        rule.setContent {
            GisteTheme(darkTheme = true) {
                StyledViewer(RoadbookStyle.FIA, content())
            }
        }

        assertEquals(FIA_ROADBOOK_COLORS.action, importButtonColor())
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun importButton_fiaWithoutRoadbook_isInThePrimaryContainerColor() {
        val colorScheme = showFiaInDarkMode(RoadbookContentState.Empty)

        assertEquals(colorScheme.primaryContainer, importButtonColor())
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun background_fiaContentInDarkMode_isTheFiaPaper() {
        showFiaInDarkMode(content(position = 10))

        assertEquals(FIA_ROADBOOK_COLORS.surface, backgroundColor())
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun background_fiaLoading_isTheAppSurface() {
        val colorScheme = showFiaInDarkMode(RoadbookContentState.Loading)

        assertEquals(colorScheme.surface, backgroundColor())
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun background_fiaEmpty_isTheAppSurface() {
        val colorScheme = showFiaInDarkMode(RoadbookContentState.Empty)

        assertEquals(colorScheme.surface, backgroundColor())
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun background_fiaUnreadable_isTheAppSurface() {
        val colorScheme = showFiaInDarkMode(RoadbookContentState.Unreadable)

        assertEquals(colorScheme.surface, backgroundColor())
    }

    @Test
    fun message_fiaEmpty_isInTheAppContentColor() {
        val colorScheme = showFiaInDarkMode(RoadbookContentState.Empty)

        assertEquals(colorScheme.onSurface, textColor("No roadbook loaded"))
    }

    @Test
    fun message_fiaUnreadable_isInTheAppContentColor() {
        val colorScheme = showFiaInDarkMode(RoadbookContentState.Unreadable)

        assertEquals(
            colorScheme.onSurface,
            textColor("The saved roadbook can't be read. Import it again."),
        )
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun background_fiaRoadbookLoaded_changesToTheFiaPaper() {
        var roadbook by mutableStateOf<RoadbookContentState>(RoadbookContentState.Empty)
        rule.setContent {
            GisteTheme(darkTheme = true) {
                StyledViewer(RoadbookStyle.FIA, roadbook)
            }
        }
        rule.waitForIdle()

        roadbook = content(position = 10)
        rule.waitForIdle()

        assertEquals(FIA_ROADBOOK_COLORS.surface, backgroundColor())
    }

    /**
     * Shows [roadbook] with the FIA style in dark mode, where its paper and the app's surface
     * differ the most.
     *
     * @return the color scheme of the app theme.
     */
    private fun showFiaInDarkMode(roadbook: RoadbookContentState): ColorScheme {
        lateinit var colorScheme: ColorScheme
        rule.setContent {
            GisteTheme(darkTheme = true) {
                colorScheme = MaterialTheme.colorScheme
                StyledViewer(RoadbookStyle.FIA, roadbook)
            }
        }
        rule.waitForIdle()
        return colorScheme
    }

    /** The viewer of [style] showing [roadbook], with the import button. */
    @Composable
    private fun StyledViewer(style: RoadbookStyle, roadbook: RoadbookContentState) {
        RoadbookViewerContent(
            state = RoadbookUiState(style = style, roadbook = roadbook),
            showImportButton = true,
            onImportClick = {},
            onImportFailureShown = {},
            onSetPartial = {},
            onScrollStopped = {},
        )
    }

    /**
     * The color of the viewer's bottom start corner: away from the message, the progress
     * indicator and the import button, and below the last waypoint when it is at the top.
     */
    private fun backgroundColor(): Color {
        val pixels = rule.onRoot().captureToImage().toPixelMap()
        return pixels[0, pixels.height - 1]
    }

    /** The color [text] is drawn with. */
    private fun textColor(text: String): Color {
        val results = mutableListOf<TextLayoutResult>()
        rule.onNodeWithText(text).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            it(results)
        }
        return results.single().layoutInput.style.color
    }

    /** The color of the import button's container, read next to its top start corner. */
    private fun importButtonColor(): Color {
        val pixels = rule.onNodeWithTag(RoadbookViewerTestTags.IMPORT).captureToImage().toPixelMap()
        // 8 dp in from the corner: inside the rounded corner, and away from the centered icon.
        val inset = with(rule.density) { 8.dp.roundToPx() }
        return pixels[inset, inset]
    }

    @Test
    fun importFailed_eachReason_showsItsMessage() {
        val messages = mapOf(
            ImportRoadbookFailure.UNREADABLE to "The file can't be read.",
            ImportRoadbookFailure.MALFORMED to "The file is not a valid roadbook.",
            ImportRoadbookFailure.NO_WAYPOINTS to "The roadbook has no waypoints.",
            ImportRoadbookFailure.NOT_SAVED to "The roadbook can't be saved on this device.",
        )
        show(RoadbookUiState(roadbook = RoadbookContentState.Empty))

        // waitUntil fails the test when a message is not shown.
        messages.forEach { (reason, message) ->
            state = state.copy(import = ImportState.Failed(reason))
            rule.waitUntil { rule.onAllNodesWithText(message).fetchSemanticsNodes().isNotEmpty() }
            // Back to idle, as the ViewModel does once the failure is shown.
            state = state.copy(import = ImportState.Idle)
            rule.waitForIdle()
        }
    }

    @Test
    fun importFailed_reportsItWasShown() {
        show(
            RoadbookUiState(
                roadbook = RoadbookContentState.Empty,
                import = ImportState.Failed(ImportRoadbookFailure.MALFORMED),
            ),
        )

        rule.onNodeWithText("The file is not a valid roadbook.").assertIsDisplayed()
        rule.mainClock.advanceTimeBy(SNACKBAR_DURATION_MILLIS)
        rule.waitForIdle()

        assertEquals(1, failuresShown)
    }

    @Test
    fun longPress_waypointDistances_setsItsPartial() {
        show(RoadbookUiState(roadbook = content(position = 3)))

        rule.onAllNodesWithTag(WaypointTestTags.DISTANCES)
            .onFirst()
            .performTouchInput { longClick() }

        assertEquals(listOf(Distance.kilometers(2.0)), setPartials)
    }

    @Test
    fun positionChange_scrollsToIt() {
        show(RoadbookUiState(roadbook = content(position = 1)))

        state = state.copy(roadbook = content(position = 6))
        rule.waitForIdle()

        // Waypoint 6 is at the top, and the list reports it once it stops.
        rule.onNodeWithText("5.00").assertIsDisplayed()
        assertEquals(RoadbookPosition(6), scrollStops.last())
    }

    @Test
    fun positionChange_header_scrollsToIt() {
        show(RoadbookUiState(roadbook = content(position = 3)))

        state = state.copy(roadbook = content(position = 0))
        rule.waitForIdle()

        rule.onNodeWithTag(RoadbookViewerTestTags.HEADER).assertIsDisplayed()
        assertEquals(RoadbookPosition.HEADER, scrollStops.last())
    }

    @Test
    fun positionChange_lastWaypoint_scrollsItToTheTop() {
        show(RoadbookUiState(roadbook = content(position = 1)))

        state = state.copy(roadbook = content(position = 10))
        rule.waitForIdle()

        rule.onNodeWithText("9.00").assertIsDisplayed()
        assertEquals(RoadbookPosition(10), scrollStops.last())
    }

    @Test
    fun userScroll_reportsFirstVisibleWaypointWhenItStops() {
        show(RoadbookUiState(roadbook = content(position = 1)))
        scrollStops.clear()

        rule.onNode(hasScrollAction()).performTouchInput { swipeUp() }
        rule.waitForIdle()

        assertTrue(scrollStops.last() > RoadbookPosition(1))
    }

    @Test
    fun userDrag_lessThanHalfARow_snapsBackToTheSameWaypoint() {
        show(RoadbookUiState(roadbook = content(position = 1)))
        scrollStops.clear()

        dragUpAndHold(rowFraction = 0.3f)

        assertTopRowAligned()
        assertEquals(RoadbookPosition(1), scrollStops.last())
    }

    @Test
    fun userDrag_moreThanHalfARow_snapsToTheNextWaypoint() {
        show(RoadbookUiState(roadbook = content(position = 1)))
        scrollStops.clear()

        dragUpAndHold(rowFraction = 0.7f)

        assertTopRowAligned()
        assertEquals(RoadbookPosition(2), scrollStops.last())
    }

    @Test
    fun userDrag_lessThanHalfTheHeader_snapsBackToTheHeader() {
        show(RoadbookUiState(roadbook = content(position = 0)))
        scrollStops.clear()

        dragUpAndHold(rowFraction = 0.3f, rowHeight = headerHeight())

        assertTopRowAligned()
        assertEquals(RoadbookPosition.HEADER, scrollStops.last())
    }

    @Test
    fun userDrag_moreThanHalfTheHeader_snapsToTheFirstWaypoint() {
        show(RoadbookUiState(roadbook = content(position = 0)))
        scrollStops.clear()

        dragUpAndHold(rowFraction = 0.7f, rowHeight = headerHeight())

        assertTopRowAligned()
        assertEquals(RoadbookPosition(1), scrollStops.last())
    }

    @Test
    fun userDragDown_fromFirstWaypoint_snapsToTheHeader() {
        show(RoadbookUiState(roadbook = content(position = 1)))
        scrollStops.clear()

        // The header is not composed yet, but it is two rows high.
        dragUpAndHold(
            rowFraction = -0.7f,
            rowHeight = HEADER_HEIGHT_IN_ROWS * waypointRows().first().size.height,
        )

        assertTopRowAligned()
        assertEquals(RoadbookPosition.HEADER, scrollStops.last())
    }

    @Test
    fun userFling_leavesAWaypointAtTheTop() {
        show(RoadbookUiState(roadbook = content(position = 1)))
        scrollStops.clear()

        rule.onNode(hasScrollAction()).performTouchInput { swipeUp() }
        rule.waitForIdle()

        assertTopRowAligned()
    }

    /**
     * One node per waypoint shown: its distance section, which takes the whole height of the row.
     * Rows the list keeps composed but not placed, to reuse them, are left out: their positions
     * are stale.
     */
    private fun waypointRows(): List<SemanticsNode> =
        rule.onAllNodesWithTag(WaypointTestTags.DISTANCES)
            .fetchSemanticsNodes()
            .filter { it.layoutInfo.isPlaced }

    /** One node per item of the list shown: the header, if placed, and the waypoint rows. */
    private fun rows(): List<SemanticsNode> =
        rule.onAllNodesWithTag(RoadbookViewerTestTags.HEADER)
            .fetchSemanticsNodes()
            .filter { it.layoutInfo.isPlaced } + waypointRows()

    /** The height of the header, in pixels. The header must be composed. */
    private fun headerHeight(): Float =
        rule.onNodeWithTag(RoadbookViewerTestTags.HEADER, useUnmergedTree = true)
            .fetchSemanticsNode().size.height.toFloat()

    /**
     * Drags the list up by [rowFraction] of [rowHeight] (down when negative) and holds still
     * before lifting the finger, so the list is released without velocity, as after a slow drag.
     *
     * @param rowHeight the height to take a fraction of, by default that of a waypoint row.
     */
    private fun dragUpAndHold(
        rowFraction: Float,
        rowHeight: Float = waypointRows().first().size.height.toFloat(),
    ) {
        val direction = if (rowFraction < 0) -1f else 1f
        rule.onNode(hasScrollAction()).performTouchInput {
            down(center)
            // Small steps, so the whole distance scrolls the list once past the touch slop.
            moveBy(Offset(0f, -viewConfiguration.touchSlop * direction))
            repeat(DRAG_STEPS) { moveBy(Offset(0f, -rowHeight * rowFraction / DRAG_STEPS)) }
            advanceEventTime(HOLD_MILLIS)
            up()
        }
        rule.waitForIdle()
    }

    /**
     * Checks that an item (the header or a waypoint) starts exactly at the top of the list, and
     * none is cut by it.
     */
    private fun assertTopRowAligned() {
        val listTop = rule.onNode(hasScrollAction()).fetchSemanticsNode().positionInRoot.y
        // Unclipped positions: a row half scrolled out of the list starts above it.
        val tops = rows().map { it.positionInRoot.y to it.positionInRoot.y + it.size.height }
        assertTrue(tops.any { (top, _) -> abs(top - listTop) < TOLERANCE_PX })
        assertTrue(
            tops.none { (top, bottom) ->
                top < listTop - TOLERANCE_PX && bottom > listTop + TOLERANCE_PX
            },
        )
    }

    private companion object {
        /** Steps of a slow drag. */
        const val DRAG_STEPS = 10

        /** Longer than the velocity tracker remembers, so the finger is lifted without speed. */
        const val HOLD_MILLIS = 500L

        /** Rounding allowed when comparing positions in pixels. */
        const val TOLERANCE_PX = 1f

        /** Longer than a short snackbar is shown. */
        const val SNACKBAR_DURATION_MILLIS = 10_000L
    }
}
