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

package dev.giste.core.ui.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

// Native graphics draw real pixels, so the captured image shows the thumb.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner::class)
class ScrollbarTest {

    @get:Rule
    val rule = createComposeRule()

    /** The scroll state of the column shown by [showColumn]. */
    private lateinit var scrollState: ScrollState

    /** The list state of the list shown by [showList]. */
    private lateinit var listState: LazyListState

    /**
     * Shows a white 100 × 100 dp scrolling column with [contentHeight] of content and a red,
     * 10 dp thick scrollbar, so a pixel is red only where the thumb is.
     */
    private fun showColumn(
        contentHeight: Dp,
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    ) {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                scrollState = rememberScrollState()
                Column(
                    Modifier
                        .testTag(TAG)
                        .size(SIDE)
                        .background(Color.White)
                        .verticalScrollbar(scrollState, Color.Red, THICKNESS)
                        .verticalScroll(scrollState),
                ) {
                    Box(Modifier.height(contentHeight))
                }
            }
        }
    }

    /** Like [showColumn], with a lazy list of ten 40 dp items (four viewports long). */
    private fun showList() {
        rule.setContent {
            listState = rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .testTag(TAG)
                    .size(SIDE)
                    .background(Color.White)
                    .verticalScrollbar(listState, Color.Red, THICKNESS),
            ) {
                items(10) { Box(Modifier.size(SIDE, 40.dp)) }
            }
        }
    }

    /** Captures the container's pixels. */
    private fun pixels(): PixelMap = rule.onNodeWithTag(TAG).captureToImage().toPixelMap()

    /** The color at [xFraction], [yFraction] of the captured container (0 = left/top, 1 = right/bottom). */
    private fun PixelMap.at(xFraction: Float, yFraction: Float): Color =
        this[(width * xFraction).toInt().coerceAtMost(width - 1), (height * yFraction).toInt().coerceAtMost(height - 1)]

    @Test
    fun verticalScrollbar_atTop_drawsThumbAtTopOfEndEdge() {
        showColumn(contentHeight = 400.dp)

        val pixels = pixels()

        // The thumb is a quarter of the track: 0–25 %. It is 10 % wide, at the right edge.
        assertEquals(Color.Red, pixels.at(END_X, 0.12f))
        assertEquals(Color.White, pixels.at(END_X, 0.5f))
        assertEquals(Color.White, pixels.at(START_X, 0.12f))
    }

    @Test
    fun verticalScrollbar_scrolledToEnd_drawsThumbAtBottom() {
        showColumn(contentHeight = 400.dp)

        runBlocking { scrollState.scrollTo(scrollState.maxValue) }
        val pixels = pixels()

        assertEquals(Color.White, pixels.at(END_X, 0.12f))
        assertEquals(Color.Red, pixels.at(END_X, 0.88f))
    }

    @Test
    fun verticalScrollbar_contentFits_drawsNothing() {
        showColumn(contentHeight = 80.dp)

        val pixels = pixels()

        for (y in 0 until pixels.height) assertEquals(Color.White, pixels[pixels.width - 1, y])
    }

    @Test
    fun verticalScrollbar_stateWithoutIndicator_drawsNothing() {
        rule.setContent {
            // A plain scrollable state knows no content size, so it has no scroll indicator state.
            val state = rememberScrollableState { it }
            Box(
                Modifier
                    .testTag(TAG)
                    .size(SIDE)
                    .background(Color.White)
                    .verticalScrollbar(state, Color.Red, THICKNESS),
            )
        }

        val pixels = pixels()

        for (y in 0 until pixels.height) assertEquals(Color.White, pixels[pixels.width - 1, y])
    }

    @Test
    fun verticalScrollbar_rightToLeft_drawsThumbAtLeftEdge() {
        showColumn(contentHeight = 400.dp, layoutDirection = LayoutDirection.Rtl)

        val pixels = pixels()

        assertEquals(Color.Red, pixels.at(START_X, 0.12f))
        assertEquals(Color.White, pixels.at(END_X, 0.12f))
    }

    @Test
    fun verticalScrollbar_lazyListScrolled_followsList() {
        showList()

        runBlocking { listState.scrollToItem(index = 6) }
        val pixels = pixels()

        // Item 6 at the top is 240 of the 300 dp the list can scroll (400 dp of items in 100 dp),
        // so the 25 % thumb moves 80 % of its 75 % free track: it spans 60–85 %.
        assertEquals(Color.White, pixels.at(END_X, 0.12f))
        assertEquals(Color.Red, pixels.at(END_X, 0.72f))
        assertEquals(Color.White, pixels.at(END_X, 0.92f))
    }

    private companion object {
        const val TAG = "scrollbar_container"
        val SIDE = 100.dp
        val THICKNESS = 10.dp

        /** Inside the thumb when it lies at the right edge (the thumb is the last 10 %). */
        const val END_X = 0.95f

        /** Inside the thumb when it lies at the left edge (the thumb is the first 10 %). */
        const val START_X = 0.05f
    }
}
