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

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.giste.core.ui.theme.GisteTheme
import dev.giste.roadbooknavigator.R

/** The wordmark's width over its height, those of its drawable (165 × 74). */
internal const val WORDMARK_ASPECT_RATIO: Float = 165f / 74f

/** Test tags of the app's wordmark. */
internal object AppWordmarkTestTags {

    /** The wordmark: its words are drawn, not text. */
    const val WORDMARK: String = "app_wordmark"
}

/**
 * The app's wordmark: the launcher icon's R and N, with "oadbook" and "avigator" beside them, on
 * the icon's cream background with rounded corners.
 *
 * It is a vector drawable (`app_wordmark`), with its words drawn as paths, so every device shows
 * the same letters whatever its fonts. Its colors are its own, the same in light and dark themes,
 * as the launcher icon's.
 *
 * It fills the width [modifier] gives it, at its own aspect ratio ([WORDMARK_ASPECT_RATIO]).
 *
 * @param modifier the modifier applied to the wordmark.
 */
@Composable
internal fun AppWordmark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.app_wordmark),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(WORDMARK_ASPECT_RATIO)
            .testTag(AppWordmarkTestTags.WORDMARK),
    )
}

@Preview(name = "Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AppWordmarkPreview() {
    GisteTheme {
        AppWordmark(modifier = Modifier.width(320.dp))
    }
}
