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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.giste.core.ui.theme.GisteTheme
import dev.giste.roadbooknavigator.R

/**
 * How much the launcher icon's layers are enlarged, so the logo shows what a launcher shows.
 *
 * An adaptive icon's layers are 108 dp, and launchers mask all but the inner 72 dp, so the
 * drawing is laid out within that part: 108 / 72.
 */
private const val ADAPTIVE_ICON_SCALE: Float = 108f / 72f

/** Test tags of the app logo. */
internal object AppLogoTestTags {

    /** The logo: it has no text. */
    const val LOGO: String = "app_logo"
}

/**
 * The app's logo: its launcher icon, drawn as a launcher with round icons draws it.
 *
 * Compose cannot load the adaptive icon itself (`mipmap/ic_launcher`), so this draws its two
 * layers, the background and the foreground, one over the other, enlarged to the part a launcher
 * shows and clipped to a circle. The icon has a single source, its drawables, so the logo always
 * matches it.
 *
 * It fills the size [modifier] gives it; give it a square.
 *
 * @param modifier the modifier applied to the logo.
 */
@Composable
internal fun AppLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .testTag(AppLogoTestTags.LOGO),
    ) {
        AdaptiveIconLayer(R.drawable.ic_launcher_background)
        AdaptiveIconLayer(R.drawable.ic_launcher_foreground)
    }
}

/** One layer of the adaptive launcher icon, filling the logo and enlarged as a launcher does. */
@Composable
private fun AdaptiveIconLayer(drawable: Int) {
    Image(
        painter = painterResource(drawable),
        contentDescription = null,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = ADAPTIVE_ICON_SCALE
                scaleY = ADAPTIVE_ICON_SCALE
            },
    )
}

@Preview(name = "Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AppLogoPreview() {
    GisteTheme {
        AppLogo(modifier = Modifier.size(96.dp))
    }
}
