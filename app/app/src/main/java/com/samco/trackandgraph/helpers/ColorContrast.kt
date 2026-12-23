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
import kotlin.math.pow

/**
 * WCAG 2.x relative luminance for an opaque sRGB color.
 */
internal fun relativeLuminance(color: Color): Float {
    fun channel(v: Float): Double {
        val c = v.toDouble()
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return (0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)).toFloat()
}

internal fun contrastRatio(colorA: Color, colorB: Color): Float {
    val l1 = relativeLuminance(colorA)
    val l2 = relativeLuminance(colorB)
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

/**
 * Returns [preferred] when it already has at least [minContrast] against [background].
 * Otherwise falls back to pure black or white (whichever has higher contrast against
 * [background]), which mathematically guarantees at least ~4.58:1 contrast for any opaque background.
 *
 * Used because the legacy CLASSIC ColorScheme has M3 role pairings that collide on containers
 * (e.g. error == errorContainer, onSecondaryContainer == white on lightGray).
 */
internal fun readableColorOn(
    background: Color,
    preferred: Color,
    minContrast: Float = 4.5f,
): Color {
    if (contrastRatio(background, preferred) >= minContrast) return preferred
    val blackContrast = contrastRatio(background, Color.Black)
    val whiteContrast = contrastRatio(background, Color.White)
    return if (blackContrast >= whiteContrast) Color.Black else Color.White
}
