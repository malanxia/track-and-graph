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

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.core.content.edit
import com.samco.trackandgraph.ui.theming.TngColorPalette
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

val LocalSingleColumnLayout = compositionLocalOf { true }

class AppearancePreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = getPrefs(context)

    fun getColorPalette(): TngColorPalette {
        val raw = prefs.getString(COLOR_PALETTE_PREF_KEY, null) ?: return TngColorPalette.CLAY
        return TngColorPalette.entries.firstOrNull { it.name == raw } ?: TngColorPalette.CLAY
    }

    fun setColorPalette(palette: TngColorPalette) {
        prefs.edit { putString(COLOR_PALETTE_PREF_KEY, palette.name) }
    }

    fun getSingleColumnLayout(): Boolean =
        prefs.getBoolean(SINGLE_COLUMN_LAYOUT_PREF_KEY, true)

    fun setSingleColumnLayout(singleColumn: Boolean) {
        prefs.edit { putBoolean(SINGLE_COLUMN_LAYOUT_PREF_KEY, singleColumn) }
    }

    private companion object {
        const val COLOR_PALETTE_PREF_KEY = "ui_color_palette"
        const val SINGLE_COLUMN_LAYOUT_PREF_KEY = "ui_single_column_layout"
    }
}
