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

package dev.giste.roadbooknavigator.ui

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.giste.core.ui.theme.GisteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppWordmarkTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun wordmark_givenAWidth_fillsItAtItsAspectRatio() {
        rule.setContent {
            GisteTheme {
                AppWordmark(modifier = Modifier.width(300.dp))
            }
        }

        val size = rule.onNodeWithTag(AppWordmarkTestTags.WORDMARK).fetchSemanticsNode().size
        val expectedWidth = with(rule.density) { 300.dp.roundToPx() }
        assertEquals(expectedWidth, size.width)
        assertEquals(size.width / WORDMARK_ASPECT_RATIO, size.height.toFloat(), 1f)
    }
}
