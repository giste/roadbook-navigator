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

package dev.giste.roadbooknavigator.settings.ui

import android.view.KeyEvent
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import dev.giste.core.ui.theme.GisteTheme
import dev.giste.geo.Distance
import dev.giste.map.MapTheme
import dev.giste.map.MapTilt
import dev.giste.map.MapZoomLevel
import dev.giste.roadbook.RoadbookStyle
import dev.giste.roadbook.ShortDistanceThreshold
import dev.giste.roadbooknavigator.settings.DashboardSettings
import dev.giste.roadbooknavigator.settings.RemoteAction
import dev.giste.roadbooknavigator.settings.RemoteKey
import dev.giste.roadbooknavigator.settings.RemoteKeys
import dev.giste.roadbooknavigator.settings.RemoteModel
import dev.giste.roadbooknavigator.settings.ScreenOrientation
import dev.giste.roadbooknavigator.settings.ScreenShare
import dev.giste.roadbooknavigator.settings.ThemeMode
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-w411dp-h891dp")
class SettingsContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val calls = mutableListOf<String>()

    /** The color scheme of the shown screen, set by [show]. */
    private lateinit var colorScheme: ColorScheme

    private val defaults = SettingsUiState.Loaded(
        themeMode = ThemeMode.SYSTEM,
        orientation = ScreenOrientation.FOLLOW_SYSTEM,
        fullScreen = true,
        landscapeSideColumn = DashboardSettings.DEFAULT_LANDSCAPE_SIDE_COLUMN,
        canDecreaseLandscapeSideColumn = true,
        canIncreaseLandscapeSideColumn = true,
        canRestoreLandscapeSideColumn = false,
        portraitDistances = DashboardSettings.DEFAULT_PORTRAIT_DISTANCES,
        canDecreasePortraitDistances = false,
        canIncreasePortraitDistances = true,
        canRestorePortraitDistances = false,
        remoteModel = RemoteModel.DND2,
        remoteKeys = RemoteKeys.DND2,
        roadbookStyle = RoadbookStyle.APP_THEME,
        shortDistanceThreshold = ShortDistanceThreshold.DEFAULT,
        canDecreaseShortDistanceThreshold = true,
        canIncreaseShortDistanceThreshold = true,
        canRestoreShortDistanceThreshold = false,
        mapTheme = MapTheme.APP,
        mapZoomLevel = MapZoomLevel.DEFAULT,
        canDecreaseMapZoom = true,
        canIncreaseMapZoom = true,
        canRestoreMapZoom = false,
        mapTilt = MapTilt.DEFAULT,
        canDecreaseMapTilt = true,
        canIncreaseMapTilt = false,
        canRestoreMapTilt = false,
        saveFailed = false,
    )

    private fun show(state: SettingsUiState) {
        composeRule.setContent {
            GisteTheme {
                colorScheme = MaterialTheme.colorScheme
                SettingsContent(
                    state = state,
                    onBack = { calls += "back" },
                    onThemeModeChange = { calls += "theme $it" },
                    onOrientationChange = { calls += "orientation $it" },
                    onFullScreenChange = { calls += "fullScreen $it" },
                    onDecreaseLandscapeSideColumn = { calls += "side column narrower" },
                    onIncreaseLandscapeSideColumn = { calls += "side column wider" },
                    onRestoreLandscapeSideColumn = { calls += "restore side column" },
                    onDecreasePortraitDistances = { calls += "distances shorter" },
                    onIncreasePortraitDistances = { calls += "distances taller" },
                    onRestorePortraitDistances = { calls += "restore distances" },
                    onRemoteModelChange = { calls += "remote $it" },
                    onAssignCustomKey = { action, key -> calls += "assign $action ${key.code}" },
                    onRoadbookStyleChange = { calls += "style $it" },
                    onDecreaseShortDistanceThreshold = { calls += "decrease" },
                    onIncreaseShortDistanceThreshold = { calls += "increase" },
                    onRestoreShortDistanceThreshold = { calls += "restore threshold" },
                    onMapThemeChange = { calls += "map theme $it" },
                    onDecreaseMapZoom = { calls += "zoom out" },
                    onIncreaseMapZoom = { calls += "zoom in" },
                    onRestoreMapZoom = { calls += "restore zoom" },
                    onDecreaseMapTilt = { calls += "tilt down" },
                    onIncreaseMapTilt = { calls += "tilt up" },
                    onRestoreMapTilt = { calls += "restore tilt" },
                    onSaveErrorShown = { calls += "errorShown" },
                    onKeyMoveShown = { calls += "keyMoveShown" },
                    onOpenAbout = { calls += "about" },
                )
            }
        }
    }

    /** The clickable control labeled [text], e.g. a segmented button or a stepper button. */
    private fun control(text: String) =
        composeRule.onNode(hasText(text) and hasClickAction()).performScrollTo()

    /** The button [text] (− or +) of the stepper tagged [stepper]. */
    private fun stepperButton(stepper: String, text: String) = composeRule.onNode(
        hasText(text) and hasClickAction() and hasAnyAncestor(hasTestTag(stepper)),
    ).performScrollTo()

    /** The value the stepper tagged [stepper] shows. */
    private fun stepperValue(stepper: String, text: String) = composeRule.onNode(
        hasText(text) and hasAnyAncestor(hasTestTag(stepper)),
    ).performScrollTo()

    /** The text [text] in the row of [action] and its keys. */
    private fun inBinding(action: RemoteAction, text: String) = composeRule.onNode(
        hasText(text) and hasAnyAncestor(hasTestTag(SettingsTestTags.keyBinding(action))),
    )

    /** The button with the keys of [action], which only custom keys have. */
    private fun keyButton(action: RemoteAction) = composeRule.onNode(
        hasClickAction() and hasAnyAncestor(hasTestTag(SettingsTestTags.keyBinding(action))),
    )

    /** The defaults with the custom remote selected, which starts with DND2's keys. */
    private val custom = defaults.copy(remoteModel = RemoteModel.CUSTOM)

    /** The icon-only choice of [mode]. */
    private fun themeChoice(mode: ThemeMode) =
        composeRule.onNodeWithTag(SettingsTestTags.themeMode(mode)).performScrollTo()

    /** The icon-only choice of the map [theme]. */
    private fun mapThemeChoice(theme: MapTheme) =
        composeRule.onNodeWithTag(SettingsTestTags.mapTheme(theme)).performScrollTo()

    /** The icon-only choice of [orientation]. */
    private fun orientationChoice(orientation: ScreenOrientation) =
        composeRule.onNodeWithTag(SettingsTestTags.orientation(orientation)).performScrollTo()

    @Test
    fun settingsContent_loaded_showsEverySetting() {
        show(defaults)

        composeRule.onNodeWithText("Settings").assertExists()
        composeRule.onNodeWithText("Theme").assertExists()
        composeRule.onNodeWithText("Screen orientation").assertExists()
        ThemeMode.entries.forEach { themeChoice(it).assertExists() }
        ScreenOrientation.entries.forEach { orientationChoice(it).assertExists() }
        composeRule.onNodeWithText("Full screen").assertExists()
        composeRule.onNodeWithText(
            "Hide the status and navigation bars. Swipe from the edge of the screen to show them " +
                "for a moment.",
        ).assertExists()
        composeRule.onNodeWithText("Remote control").assertExists()
        composeRule.onNodeWithText("Keys").assertExists()
        composeRule.onNodeWithText("Roadbook colors").assertExists()
        composeRule.onNodeWithText("Highlight close waypoints").assertExists()
        composeRule.onNodeWithText("250 m").assertExists()
    }

    @Test
    fun settingsContent_loaded_selectsTheCurrentChoices() {
        show(
            defaults.copy(
                themeMode = ThemeMode.DARK,
                orientation = ScreenOrientation.HORIZONTAL,
                roadbookStyle = RoadbookStyle.FIA,
            ),
        )

        themeChoice(ThemeMode.DARK).assertIsSelected()
        themeChoice(ThemeMode.LIGHT).assertIsNotSelected()
        themeChoice(ThemeMode.SYSTEM).assertIsNotSelected()
        orientationChoice(ScreenOrientation.HORIZONTAL).assertIsSelected()
        orientationChoice(ScreenOrientation.VERTICAL).assertIsNotSelected()
        orientationChoice(ScreenOrientation.FOLLOW_SYSTEM).assertIsNotSelected()
        control("FIA").assertIsSelected()
        control("App theme").assertIsNotSelected()
    }

    @Test
    fun settingsContent_loading_showsOnlyTheTopBar() {
        show(SettingsUiState.Loading)

        composeRule.onNodeWithText("Settings").assertExists()
        composeRule.onNodeWithText("Theme").assertDoesNotExist()
    }

    @Test
    fun settingsContent_themeModePicked_reportsIt() {
        show(defaults)

        themeChoice(ThemeMode.LIGHT).performClick()
        themeChoice(ThemeMode.DARK).performClick()

        assertEquals(listOf("theme LIGHT", "theme DARK"), calls)
    }

    @Test
    fun settingsContent_mapThemeChoices_showTheCurrentOne() {
        show(defaults.copy(mapTheme = MapTheme.DARK))

        composeRule.onNodeWithText("Map theme").performScrollTo().assertExists()
        mapThemeChoice(MapTheme.DARK).assertIsSelected()
        mapThemeChoice(MapTheme.LIGHT).assertIsNotSelected()
        mapThemeChoice(MapTheme.APP).assertIsNotSelected()
    }

    @Test
    fun settingsContent_mapThemePicked_reportsIt() {
        show(defaults)

        mapThemeChoice(MapTheme.LIGHT).performClick()
        mapThemeChoice(MapTheme.DARK).performClick()

        assertEquals(listOf("map theme LIGHT", "map theme DARK"), calls)
    }

    @Test
    fun settingsContent_orientationPicked_reportsIt() {
        show(defaults.copy(orientation = ScreenOrientation.VERTICAL))

        orientationChoice(ScreenOrientation.HORIZONTAL).performClick()
        orientationChoice(ScreenOrientation.FOLLOW_SYSTEM).performClick()

        assertEquals(
            listOf("orientation HORIZONTAL", "orientation FOLLOW_SYSTEM"),
            calls,
        )
    }

    @Test
    fun settingsContent_fullScreen_showsItOn() {
        show(defaults)

        control("Full screen").assertIsOn()
    }

    @Test
    fun settingsContent_notFullScreen_showsItOff() {
        show(defaults.copy(fullScreen = false))

        control("Full screen").assertIsOff()
    }

    @Test
    fun settingsContent_fullScreenTapped_reportsTheOppositeValue() {
        show(defaults)

        control("Full screen").performClick()

        assertEquals(listOf("fullScreen false"), calls)
    }

    @Test
    fun settingsContent_notFullScreenTapped_reportsFullScreen() {
        show(defaults.copy(fullScreen = false))

        // The switch is part of the row, so tapping it toggles the row's value.
        composeRule.onNodeWithText("Hide the status", substring = true).performClick()

        assertEquals(listOf("fullScreen true"), calls)
    }

    @Test
    fun settingsContent_selectedChoice_showsNoCheckMark() {
        show(defaults.copy(remoteModel = RemoteModel.TERRA_PIRATA))

        // A check mark would push the label off the button's center, towards the end.
        val button = control("Terra Pirata").getUnclippedBoundsInRoot()
        val label = composeRule.onNode(hasText("Terra Pirata"), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val buttonCenter = (button.left + button.right) / 2
        val labelCenter = (label.left + label.right) / 2
        assertTrue(
            "Label centered at $labelCenter, button at $buttonCenter",
            abs((labelCenter - buttonCenter).value) < 1f,
        )
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun settingsContent_selectedChoice_isInThePrimaryColor() {
        show(defaults)

        val button = themeChoice(ThemeMode.SYSTEM).captureToImage().toPixelMap()

        // Between the centered icon and the end of the button.
        assertEquals(colorScheme.primary, button[button.width * 3 / 4, button.height / 2])
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun settingsContent_unselectedChoice_isInTheBackgroundColor() {
        show(defaults)

        val button = themeChoice(ThemeMode.LIGHT).captureToImage().toPixelMap()

        // Not filled, so the background of the screen shows through.
        assertEquals(colorScheme.background, button[button.width * 3 / 4, button.height / 2])
    }

    @Test
    fun settingsContent_selectedChoice_labelIsInTheOnPrimaryColor() {
        show(defaults)

        assertEquals(colorScheme.onPrimary, text("App theme").style().color)
    }

    @Test
    fun settingsContent_sectionTitles_areBoldAndInThePrimaryColor() {
        show(defaults)

        listOf("Appearance", "Dashboard", "Remote control", "Roadbook", "Map", "About").forEach { title ->
            val style = text(title).style()
            assertEquals(title, colorScheme.primary, style.color)
            assertEquals(title, FontWeight.Bold, style.fontWeight)
        }
    }

    @Test
    fun settingsContent_descriptions_areMuted() {
        show(custom)

        listOf(
            "Hide the status and navigation bars. Swipe from the edge of the screen to show them for a moment.",
            "How much of the screen width the distances and the map take when the screen is wider than tall.",
            "How much of the screen height the total and the partial take when the screen is taller than wide.",
            "Tap an action's key to change it.",
            "Waypoints closer than this to the previous one are highlighted.",
            "How close the map is shown. Each level shows the ground twice as large as the one before.",
            "How much the map leans towards the horizon. At 0° it looks straight down.",
        ).forEach { description ->
            assertEquals(description, colorScheme.onSurfaceVariant, text(description).style().color)
        }
    }

    @Test
    fun settingsContent_stepperValue_isInThePrimaryColor() {
        show(defaults)

        assertEquals(colorScheme.primary, text("60°").style().color)
    }

    /** The text node showing exactly [text], even inside a control that merges its texts. */
    private fun text(text: String) = composeRule.onNode(hasText(text), useUnmergedTree = true)

    /** The style this text is drawn with. */
    private fun SemanticsNodeInteraction.style(): TextStyle {
        val results = mutableListOf<TextLayoutResult>()
        performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single().layoutInput.style
    }

    @Test
    fun settingsContent_remoteModel_selectsTheCurrentOne() {
        show(defaults.copy(remoteModel = RemoteModel.TERRA_PIRATA))

        control("Terra Pirata").assertIsSelected()
        control("DND2").assertIsNotSelected()
        control("Custom").assertIsNotSelected()
    }

    @Test
    fun settingsContent_remoteModelPicked_reportsIt() {
        show(defaults)

        control("Custom").performClick()

        assertEquals(listOf("remote CUSTOM"), calls)
    }

    @Test
    fun settingsContent_dnd2_showsEachActionWithItsKey() {
        show(defaults)

        inBinding(RemoteAction.NEXT_WAYPOINT, "Next waypoint").assertExists()
        inBinding(RemoteAction.NEXT_WAYPOINT, "D-pad up").assertExists()
        inBinding(RemoteAction.PREVIOUS_WAYPOINT, "D-pad down").assertExists()
        inBinding(RemoteAction.INCREASE_PARTIAL, "D-pad right").assertExists()
        inBinding(RemoteAction.DECREASE_PARTIAL, "D-pad left").assertExists()
        inBinding(RemoteAction.RESET_PARTIAL, "F6").assertExists()
    }

    @Test
    fun settingsContent_terraPirata_showsEveryKeyOfAnAction() {
        show(
            defaults.copy(
                remoteModel = RemoteModel.TERRA_PIRATA,
                remoteKeys = RemoteKeys.TERRA_PIRATA,
            ),
        )

        inBinding(RemoteAction.NEXT_WAYPOINT, "Next track").assertExists()
        inBinding(RemoteAction.PREVIOUS_WAYPOINT, "Previous track").assertExists()
        inBinding(RemoteAction.INCREASE_PARTIAL, "Volume up").assertExists()
        inBinding(RemoteAction.DECREASE_PARTIAL, "Volume down").assertExists()
        inBinding(RemoteAction.RESET_PARTIAL, "Play/pause").assertExists()
        inBinding(RemoteAction.RESET_PARTIAL, "Play").assertExists()
    }

    @Test
    fun settingsContent_customKeys_namesAnyKeyAndActionsWithoutKeys() {
        val custom = RemoteKeys(
            mapOf(
                RemoteAction.NEXT_WAYPOINT to setOf(RemoteKey(KeyEvent.KEYCODE_F1)),
                RemoteAction.PREVIOUS_WAYPOINT to setOf(RemoteKey(KeyEvent.KEYCODE_BUTTON_A)),
                RemoteAction.INCREASE_PARTIAL to setOf(RemoteKey(KeyEvent.KEYCODE_ENTER)),
                RemoteAction.DECREASE_PARTIAL to setOf(RemoteKey(KeyEvent.KEYCODE_MEDIA_PAUSE)),
            ),
        )

        show(defaults.copy(remoteModel = RemoteModel.CUSTOM, remoteKeys = custom))

        inBinding(RemoteAction.NEXT_WAYPOINT, "F1").assertExists()
        // Android's own name, which Robolectric gives as the bare number.
        val buttonA = KeyEvent.keyCodeToString(KeyEvent.KEYCODE_BUTTON_A).removePrefix("KEYCODE_")
        inBinding(RemoteAction.PREVIOUS_WAYPOINT, "Key $buttonA").assertExists()
        inBinding(RemoteAction.INCREASE_PARTIAL, "Enter").assertExists()
        inBinding(RemoteAction.DECREASE_PARTIAL, "Pause").assertExists()
        inBinding(RemoteAction.RESET_PARTIAL, "No key").assertExists()
    }

    @Test
    fun settingsContent_preset_keyButtonsAreDisabled() {
        show(defaults)

        RemoteAction.entries.forEach { keyButton(it).performScrollTo().assertIsNotEnabled() }
        composeRule.onNodeWithText("Tap an action's key to change it.").assertDoesNotExist()
    }

    @Test
    fun settingsContent_presetKeyButtonPressed_opensNothing() {
        show(defaults)

        keyButton(RemoteAction.NEXT_WAYPOINT).performScrollTo().performClick()

        composeRule.onNodeWithText("Press the key on your remote for this action.").assertDoesNotExist()
    }

    @Test
    fun settingsContent_custom_everyActionsKeysAreAButton() {
        show(custom)

        composeRule.onNodeWithText("Tap an action's key to change it.").assertExists()
        RemoteAction.entries.forEach { keyButton(it).performScrollTo().assertIsEnabled() }
    }

    @Test
    fun settingsContent_customKeyButton_opensTheCaptureDialog() {
        show(custom)

        keyButton(RemoteAction.NEXT_WAYPOINT).performScrollTo().performClick()

        composeRule.onNodeWithText("Press the key on your remote for this action.").assertExists()
        composeRule.onNodeWithText("Now: D-pad up").assertExists()
    }

    @Test
    fun settingsContent_keyPressedInTheDialog_assignsItAndCloses() {
        show(custom)
        keyButton(RemoteAction.RESET_PARTIAL).performScrollTo().performClick()

        composeRule.onNodeWithText("Now: F6").performKeyInput { pressKey(Key(KeyEvent.KEYCODE_F7)) }

        assertEquals(listOf("assign RESET_PARTIAL ${KeyEvent.KEYCODE_F7}"), calls)
        composeRule.onNodeWithText("Now: F6").assertDoesNotExist()
    }

    @Test
    fun settingsContent_dialogCanceled_assignsNothing() {
        show(custom)
        keyButton(RemoteAction.RESET_PARTIAL).performScrollTo().performClick()

        composeRule.onNodeWithText("Cancel").performClick()

        assertEquals(emptyList<String>(), calls)
        composeRule.onNodeWithText("Now: F6").assertDoesNotExist()
    }

    @Test
    fun settingsContent_dialogOpen_survivesRecreation() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            GisteTheme {
                SettingsContent(
                    state = custom,
                    onBack = {},
                    onThemeModeChange = {},
                    onOrientationChange = {},
                    onFullScreenChange = {},
                    onDecreaseLandscapeSideColumn = {},
                    onIncreaseLandscapeSideColumn = {},
                    onRestoreLandscapeSideColumn = {},
                    onDecreasePortraitDistances = {},
                    onIncreasePortraitDistances = {},
                    onRestorePortraitDistances = {},
                    onRemoteModelChange = {},
                    onAssignCustomKey = { _, _ -> },
                    onRoadbookStyleChange = {},
                    onDecreaseShortDistanceThreshold = {},
                    onIncreaseShortDistanceThreshold = {},
                    onRestoreShortDistanceThreshold = {},
                    onMapThemeChange = {},
                    onDecreaseMapZoom = {},
                    onIncreaseMapZoom = {},
                    onRestoreMapZoom = {},
                    onDecreaseMapTilt = {},
                    onIncreaseMapTilt = {},
                    onRestoreMapTilt = {},
                    onSaveErrorShown = {},
                    onKeyMoveShown = {},
                    onOpenAbout = {},
                )
            }
        }
        keyButton(RemoteAction.RESET_PARTIAL).performScrollTo().performClick()

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Now: F6").assertExists()
    }

    @Test
    fun settingsContent_keyMoved_showsTheMoveAndReportsItShown() {
        val dpadUp = RemoteKey(KeyEvent.KEYCODE_DPAD_UP)
        show(custom.copy(keyMoved = KeyMove(dpadUp, RemoteAction.NEXT_WAYPOINT, RemoteAction.RESET_PARTIAL)))

        composeRule.onNodeWithText("D-pad up moved from “Next waypoint” to “Reset partial”.").assertExists()
        composeRule.mainClock.advanceTimeBy(SNACKBAR_SHORT_MILLIS)
        composeRule.waitForIdle()

        assertEquals(listOf("keyMoveShown"), calls)
    }

    @Test
    fun settingsContent_roadbookStylePicked_reportsIt() {
        show(defaults)

        control("FIA").performClick()

        assertEquals(listOf("style FIA"), calls)
    }

    @Test
    fun settingsContent_stepperPressed_reportsIt() {
        show(defaults)

        stepperButton(SettingsTestTags.SHORT_DISTANCE_THRESHOLD_STEPPER, "−").performClick()
        stepperButton(SettingsTestTags.SHORT_DISTANCE_THRESHOLD_STEPPER, "+").performClick()

        assertEquals(listOf("decrease", "increase"), calls)
    }

    @Test
    fun settingsContent_shortestThreshold_disablesDecrease() {
        show(
            defaults.copy(
                shortDistanceThreshold = ShortDistanceThreshold.of(Distance.meters(100.0)),
                canDecreaseShortDistanceThreshold = false,
            ),
        )

        stepperValue(SettingsTestTags.SHORT_DISTANCE_THRESHOLD_STEPPER, "100 m").assertExists()
        stepperButton(SettingsTestTags.SHORT_DISTANCE_THRESHOLD_STEPPER, "−").assertIsNotEnabled()
        stepperButton(SettingsTestTags.SHORT_DISTANCE_THRESHOLD_STEPPER, "+").assertIsEnabled()
    }

    @Test
    fun settingsContent_longestThreshold_disablesIncrease() {
        show(defaults.copy(canIncreaseShortDistanceThreshold = false))

        stepperButton(SettingsTestTags.SHORT_DISTANCE_THRESHOLD_STEPPER, "−").assertIsEnabled()
        stepperButton(SettingsTestTags.SHORT_DISTANCE_THRESHOLD_STEPPER, "+").assertIsNotEnabled()
    }

    @Test
    fun settingsContent_mapSettings_showTheirValues() {
        show(defaults)

        composeRule.onNodeWithText("Map zoom").performScrollTo().assertExists()
        stepperValue(SettingsTestTags.MAP_ZOOM_STEPPER, "18").assertExists()
        composeRule.onNodeWithText("Map tilt").performScrollTo().assertExists()
        stepperValue(SettingsTestTags.MAP_TILT_STEPPER, "60°").assertExists()
    }

    /** The restore button tagged [tag], scrolled into view. */
    private fun restoreButton(tag: String) = composeRule.onNodeWithTag(tag).performScrollTo()

    /** Every restore button's tag. */
    private val restoreTags = listOf(
        SettingsTestTags.LANDSCAPE_SIDE_COLUMN_RESTORE,
        SettingsTestTags.PORTRAIT_DISTANCES_RESTORE,
        SettingsTestTags.SHORT_DISTANCE_THRESHOLD_RESTORE,
        SettingsTestTags.MAP_ZOOM_RESTORE,
        SettingsTestTags.MAP_TILT_RESTORE,
    )

    @Test
    fun settingsContent_atDefaults_disablesEveryRestoreButton() {
        show(defaults)

        restoreTags.forEach { restoreButton(it).assertIsNotEnabled() }
    }

    @Test
    fun settingsContent_changedValues_restoreButtonsReportThem() {
        show(
            defaults.copy(
                canRestoreLandscapeSideColumn = true,
                canRestorePortraitDistances = true,
                canRestoreShortDistanceThreshold = true,
                canRestoreMapZoom = true,
                canRestoreMapTilt = true,
            ),
        )

        restoreTags.forEach { restoreButton(it).assertIsEnabled().performClick() }

        assertEquals(
            listOf(
                "restore side column",
                "restore distances",
                "restore threshold",
                "restore zoom",
                "restore tilt",
            ),
            calls,
        )
    }

    @Test
    fun settingsContent_oneChangedValue_enablesOnlyItsRestoreButton() {
        show(defaults.copy(canRestoreMapZoom = true))

        restoreButton(SettingsTestTags.LANDSCAPE_SIDE_COLUMN_RESTORE).assertIsNotEnabled()
        restoreButton(SettingsTestTags.PORTRAIT_DISTANCES_RESTORE).assertIsNotEnabled()
        restoreButton(SettingsTestTags.SHORT_DISTANCE_THRESHOLD_RESTORE).assertIsNotEnabled()
        restoreButton(SettingsTestTags.MAP_ZOOM_RESTORE).assertIsEnabled()
        restoreButton(SettingsTestTags.MAP_TILT_RESTORE).assertIsNotEnabled()
    }

    @Test
    fun settingsContent_dashboardSettings_showTheirValues() {
        show(defaults)

        composeRule.onNodeWithText("Dashboard").performScrollTo().assertExists()
        composeRule.onNodeWithText("Side column (landscape)").performScrollTo().assertExists()
        stepperValue(SettingsTestTags.LANDSCAPE_SIDE_COLUMN_STEPPER, "30 %").assertExists()
        composeRule.onNodeWithText("Distances height (portrait)").performScrollTo().assertExists()
        stepperValue(SettingsTestTags.PORTRAIT_DISTANCES_STEPPER, "8 %").assertExists()
    }

    @Test
    fun settingsContent_dashboardSteppersPressed_reportThem() {
        show(defaults.copy(canDecreasePortraitDistances = true))

        stepperButton(SettingsTestTags.LANDSCAPE_SIDE_COLUMN_STEPPER, "−").performClick()
        stepperButton(SettingsTestTags.LANDSCAPE_SIDE_COLUMN_STEPPER, "+").performClick()
        stepperButton(SettingsTestTags.PORTRAIT_DISTANCES_STEPPER, "−").performClick()
        stepperButton(SettingsTestTags.PORTRAIT_DISTANCES_STEPPER, "+").performClick()

        assertEquals(
            listOf(
                "side column narrower",
                "side column wider",
                "distances shorter",
                "distances taller",
            ),
            calls,
        )
    }

    @Test
    fun settingsContent_defaultDistancesRow_cannotGetShorter() {
        show(defaults)

        stepperButton(SettingsTestTags.PORTRAIT_DISTANCES_STEPPER, "−").assertIsNotEnabled()
        stepperButton(SettingsTestTags.PORTRAIT_DISTANCES_STEPPER, "+").assertIsEnabled()
    }

    @Test
    fun settingsContent_dashboardAtTheLimits_disablesTheirButtons() {
        show(
            defaults.copy(
                landscapeSideColumn = ScreenShare.of(40),
                canIncreaseLandscapeSideColumn = false,
                portraitDistances = ScreenShare.of(12),
                canDecreasePortraitDistances = true,
                canIncreasePortraitDistances = false,
            ),
        )

        stepperValue(SettingsTestTags.LANDSCAPE_SIDE_COLUMN_STEPPER, "40 %").assertExists()
        stepperButton(SettingsTestTags.LANDSCAPE_SIDE_COLUMN_STEPPER, "−").assertIsEnabled()
        stepperButton(SettingsTestTags.LANDSCAPE_SIDE_COLUMN_STEPPER, "+").assertIsNotEnabled()
        stepperValue(SettingsTestTags.PORTRAIT_DISTANCES_STEPPER, "12 %").assertExists()
        stepperButton(SettingsTestTags.PORTRAIT_DISTANCES_STEPPER, "−").assertIsEnabled()
        stepperButton(SettingsTestTags.PORTRAIT_DISTANCES_STEPPER, "+").assertIsNotEnabled()
    }

    @Test
    fun settingsContent_mapSteppersPressed_reportThem() {
        show(defaults.copy(canIncreaseMapTilt = true))

        stepperButton(SettingsTestTags.MAP_ZOOM_STEPPER, "−").performClick()
        stepperButton(SettingsTestTags.MAP_ZOOM_STEPPER, "+").performClick()
        stepperButton(SettingsTestTags.MAP_TILT_STEPPER, "−").performClick()
        stepperButton(SettingsTestTags.MAP_TILT_STEPPER, "+").performClick()

        assertEquals(listOf("zoom out", "zoom in", "tilt down", "tilt up"), calls)
    }

    @Test
    fun settingsContent_mapAtTheLimits_disablesTheirButtons() {
        show(
            defaults.copy(
                mapZoomLevel = MapZoomLevel.of(20),
                canIncreaseMapZoom = false,
                mapTilt = MapTilt.of(0.0),
                canDecreaseMapTilt = false,
                canIncreaseMapTilt = true,
            ),
        )

        stepperValue(SettingsTestTags.MAP_ZOOM_STEPPER, "20").assertExists()
        stepperButton(SettingsTestTags.MAP_ZOOM_STEPPER, "−").assertIsEnabled()
        stepperButton(SettingsTestTags.MAP_ZOOM_STEPPER, "+").assertIsNotEnabled()
        stepperValue(SettingsTestTags.MAP_TILT_STEPPER, "0°").assertExists()
        stepperButton(SettingsTestTags.MAP_TILT_STEPPER, "−").assertIsNotEnabled()
        stepperButton(SettingsTestTags.MAP_TILT_STEPPER, "+").assertIsEnabled()
    }

    @Test
    fun settingsContent_defaultTilt_cannotIncrease() {
        show(defaults)

        stepperButton(SettingsTestTags.MAP_TILT_STEPPER, "−").assertIsEnabled()
        stepperButton(SettingsTestTags.MAP_TILT_STEPPER, "+").assertIsNotEnabled()
    }

    @Test
    fun settingsContent_backPressed_reportsIt() {
        show(defaults)

        composeRule.onNodeWithTag(SettingsTestTags.BACK).performClick()

        assertEquals(listOf("back"), calls)
    }

    @Test
    fun settingsContent_saveFailed_showsTheErrorAndReportsItShown() {
        show(defaults.copy(saveFailed = true))

        composeRule.onNodeWithText("The setting couldn't be saved. Try again.").assertExists()
        composeRule.mainClock.advanceTimeBy(SNACKBAR_SHORT_MILLIS)
        composeRule.waitForIdle()

        assertEquals(listOf("errorShown"), calls)
    }

    @Test
    fun settingsContent_controls_areAtLeastTheMinimumTouchTarget() {
        show(defaults)

        listOf("Full screen", "Terra Pirata", "FIA").forEach { label ->
            val height = control(label).getUnclippedBoundsInRoot().height
            assertTrue("$label is $height high", height >= 56.dp)
        }
        val iconChoices = ThemeMode.entries.map { themeChoice(it) } +
            ScreenOrientation.entries.map { orientationChoice(it) }
        iconChoices.forEach { choice ->
            val height = choice.getUnclippedBoundsInRoot().height
            assertTrue("An icon choice is $height high", height >= 56.dp)
        }
        val steppers = listOf(
            SettingsTestTags.LANDSCAPE_SIDE_COLUMN_STEPPER,
            SettingsTestTags.PORTRAIT_DISTANCES_STEPPER,
            SettingsTestTags.SHORT_DISTANCE_THRESHOLD_STEPPER,
            SettingsTestTags.MAP_ZOOM_STEPPER,
            SettingsTestTags.MAP_TILT_STEPPER,
        )
        steppers.forEach { stepper ->
            listOf("−", "+").forEach { label ->
                val height = stepperButton(stepper, label).getUnclippedBoundsInRoot().height
                assertTrue("$stepper $label is $height high", height >= 56.dp)
            }
        }
        val back = composeRule.onNodeWithTag(SettingsTestTags.BACK).getUnclippedBoundsInRoot()
        assertTrue("Back is ${back.height} high", back.height >= 56.dp)
        restoreTags.forEach { tag ->
            val bounds = restoreButton(tag).getUnclippedBoundsInRoot()
            assertTrue("$tag is ${bounds.height} high", bounds.height >= 56.dp)
        }
        val about = control("About and licences").getUnclippedBoundsInRoot()
        assertTrue("About is ${about.height} high", about.height >= 56.dp)
    }

    @Test
    fun settingsContent_aboutPressed_reportsIt() {
        show(defaults)

        composeRule.onNodeWithText("About").performScrollTo().assertExists()
        control("About and licences").performClick()

        assertEquals(listOf("about"), calls)
    }

    @Test
    fun settingsContent_customKeyButtons_areAtLeastTheMinimumTouchTarget() {
        show(custom)

        RemoteAction.entries.forEach { action ->
            val bounds = keyButton(action).performScrollTo().getUnclippedBoundsInRoot()
            assertTrue("$action keys are ${bounds.height} high", bounds.height >= 56.dp)
        }
    }

    @Test
    @Config(qualifiers = "es-w411dp-h891dp")
    fun settingsContent_spanishCustomKeys_useSpanishTexts() {
        val dpadUp = RemoteKey(KeyEvent.KEYCODE_DPAD_UP)
        show(custom.copy(keyMoved = KeyMove(dpadUp, RemoteAction.NEXT_WAYPOINT, RemoteAction.RESET_PARTIAL)))

        composeRule.onNodeWithText("Toca la tecla de una acción para cambiarla.").assertExists()
        composeRule.onNodeWithText("Cruceta arriba pasa de «Viñeta siguiente» a «Poner el parcial a cero».").assertExists()
        // Let the snackbar go, so it does not cover the button once it is scrolled into view.
        composeRule.mainClock.advanceTimeBy(SNACKBAR_SHORT_MILLIS)
        composeRule.waitForIdle()
        keyButton(RemoteAction.NEXT_WAYPOINT).performScrollTo().performClick()
        composeRule.onNodeWithText("Pulsa en el mando la tecla para esta acción.").assertExists()
        composeRule.onNodeWithText("Ahora: Cruceta arriba").assertExists()
        composeRule.onNodeWithText("Cancelar").assertExists()
    }

    @Test
    @Config(qualifiers = "es-w411dp-h891dp")
    fun settingsContent_spanish_usesSpanishTexts() {
        show(defaults)

        composeRule.onNodeWithText("Ajustes").assertExists()
        composeRule.onNodeWithText("Tema").assertExists()
        composeRule.onNodeWithText("Orientación de la pantalla").assertExists()
        control("Pantalla completa").assertExists()
        composeRule.onNodeWithText("Panel").performScrollTo().assertExists()
        composeRule.onNodeWithText("Columna lateral (horizontal)").performScrollTo().assertExists()
        composeRule.onNodeWithText("Altura de las distancias (vertical)").performScrollTo().assertExists()
        composeRule.onNodeWithText(
            "Oculta las barras de estado y de navegación. Desliza desde el borde de la pantalla " +
                "para verlas un momento.",
        ).assertExists()
        control("Personalizado").assertExists()
        inBinding(RemoteAction.NEXT_WAYPOINT, "Viñeta siguiente").assertExists()
        inBinding(RemoteAction.NEXT_WAYPOINT, "Cruceta arriba").assertExists()
        composeRule.onNodeWithText("Resaltar viñetas cercanas").assertExists()
        composeRule.onNodeWithText("Mapa").performScrollTo().assertExists()
        composeRule.onNodeWithText("Zoom del mapa").performScrollTo().assertExists()
        composeRule.onNodeWithText("Inclinación del mapa").performScrollTo().assertExists()
        composeRule.onNodeWithText("Acerca de").performScrollTo().assertExists()
        control("Acerca de y licencias").assertExists()
    }

    private companion object {
        /** How long a short snackbar stays, plus a margin. */
        const val SNACKBAR_SHORT_MILLIS = 5_000L
    }
}
