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

package dev.giste.roadbooknavigator.integration

import android.app.Activity
import java.util.Collections
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowActivity

/**
 * A Robolectric shadow of [Activity] that records every orientation an activity requests, in
 * order, across activity instances.
 *
 * Robolectric keeps the requested orientation per activity instance and does not rotate the
 * screen, so a recreated activity cannot show that it briefly requested another orientation:
 * only this record does. On a device, that brief request rotates the screen and recreates the
 * activity again.
 */
@Implements(Activity::class)
class OrientationRecordingShadowActivity : ShadowActivity() {

    /** Records [requestedOrientation], then stores it as Robolectric does. */
    @Implementation
    override fun setRequestedOrientation(requestedOrientation: Int) {
        requested += requestedOrientation
        super.setRequestedOrientation(requestedOrientation)
    }

    companion object {
        /**
         * Every orientation requested since the last [clear], oldest first. Synchronized, as
         * tests read it from their own thread.
         */
        val requested: MutableList<Int> = Collections.synchronizedList(mutableListOf())

        /** Forgets the recorded orientations. */
        fun clear() {
            requested.clear()
        }
    }
}
