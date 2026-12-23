/*
 *  This file is part of Track & Graph
 *
 *  Track & Graph is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Track & Graph is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Track & Graph.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.samco.trackandgraph.helpers

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorContrastTest {

    @Test
    fun readableColorOn_preservesAlreadyReadableColor() {
        val bg = Color(0xFFB3261E) // Clay light error
        val fg = Color.White       // Clay light onError (6.54:1)
        assertTrue(readableColorOn(bg, fg) == fg)
    }

    @Test
    fun readableColorOn_fixesClassicRunningTimerButtonCollision() {
        // Classic light: errorContainer == error == darkOrange, onError == fadedGreen
        val classicLightError = Color(0xFFBB3D18)
        val classicLightOnError = Color(0xFF4ABF50)
        val fixedLight = readableColorOn(classicLightError, classicLightOnError)
        assertTrue(contrastRatio(classicLightError, fixedLight) >= 4.5f)

        // Classic dark: error == redOrange, onError == fadedGreen
        val classicDarkError = Color(0xFFFF5329)
        val fixedDark = readableColorOn(classicDarkError, classicLightOnError)
        assertTrue(contrastRatio(classicDarkError, fixedDark) >= 4.5f)
    }

    @Test
    fun readableColorOn_fixesClassicErrorContainerTextContrast() {
        // Classic dark running capsule: onErrorContainer white on redOrange is 3.22:1
        val capsuleBg = Color(0xFFFF5329)
        val preferred = Color.White
        val fixed = readableColorOn(capsuleBg, preferred)
        assertTrue(contrastRatio(capsuleBg, fixed) >= 4.5f)
    }

    @Test
    fun readableColorOn_fixesClassicDarkPrimaryButtonText() {
        // Classic dark primary = fadedOrange, onPrimary = white (3.03:1)
        val primary = Color(0xFFE17656)
        val fixed = readableColorOn(primary, Color.White)
        assertTrue(contrastRatio(primary, fixed) >= 4.5f)
    }

    @Test
    fun readableColorOn_guaranteesContrastAcrossArbitraryColors() {
        val samples = listOf(
            0xFF000000, 0xFFFFFFFF, 0xFF808080, 0xFF777777, 0xFFFF0000,
            0xFF00FF00, 0xFF0000FF, 0xFFFF5329, 0xFFE0E0E0, 0xFF4C4C4C,
        )
        for (hex in samples) {
            val bg = Color(hex)
            for (pref in listOf(Color.Black, Color.White, Color(0xFF4ABF50))) {
                val out = readableColorOn(bg, pref)
                assertTrue(contrastRatio(bg, out) >= 4.5f)
            }
        }
    }
}
