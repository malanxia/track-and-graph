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
package com.samco.trackandgraph.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.samco.trackandgraph.R
import com.samco.trackandgraph.ui.theming.TnGComposeTheme
import com.samco.trackandgraph.ui.theming.TngColorPalette
import com.samco.trackandgraph.ui.ui.CustomDialog
import com.samco.trackandgraph.ui.ui.DialogWidth
import com.samco.trackandgraph.ui.ui.RowRadioButton
import com.samco.trackandgraph.ui.ui.dialogInputSpacing
import com.samco.trackandgraph.ui.ui.halfDialogInputSpacing
import com.samco.trackandgraph.ui.ui.inputSpacingLarge

@Composable
fun AppearanceSettingsDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    currentPalette: TngColorPalette,
    onPaletteSelected: (TngColorPalette) -> Unit,
    singleColumn: Boolean,
    onSingleColumnSelected: (Boolean) -> Unit,
) {
    if (!visible) return
    CustomDialog(
        onDismissRequest = onDismiss,
        width = DialogWidth.Standard,
        paddingValues = PaddingValues(
            start = inputSpacingLarge,
            top = inputSpacingLarge,
            end = inputSpacingLarge,
            bottom = halfDialogInputSpacing,
        ),
    ) {
        AppearanceSettingsDialogContent(
            currentPalette = currentPalette,
            onPaletteSelected = onPaletteSelected,
            singleColumn = singleColumn,
            onSingleColumnSelected = onSingleColumnSelected,
            onDismiss = onDismiss,
        )
    }
}

@Composable
internal fun AppearanceSettingsDialogContent(
    currentPalette: TngColorPalette,
    onPaletteSelected: (TngColorPalette) -> Unit,
    singleColumn: Boolean,
    onSingleColumnSelected: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    Text(
        text = stringResource(R.string.appearance_and_layout),
        style = MaterialTheme.typography.headlineSmall,
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = inputSpacingLarge, bottom = halfDialogInputSpacing),
        text = stringResource(R.string.color_palette),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        PaletteOption(
            palette = TngColorPalette.CLAY,
            selected = currentPalette == TngColorPalette.CLAY,
            labelRes = R.string.color_palette_clay,
            onPaletteSelected = onPaletteSelected,
        )
        PaletteOption(
            palette = TngColorPalette.CLASSIC,
            selected = currentPalette == TngColorPalette.CLASSIC,
            labelRes = R.string.color_palette_classic,
            onPaletteSelected = onPaletteSelected,
        )
        PaletteOption(
            palette = TngColorPalette.MATERIAL_YOU,
            selected = currentPalette == TngColorPalette.MATERIAL_YOU,
            labelRes = R.string.color_palette_material_you,
            onPaletteSelected = onPaletteSelected,
        )
    }

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = inputSpacingLarge, bottom = halfDialogInputSpacing),
        text = stringResource(R.string.home_card_layout),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        RowRadioButton(
            selected = singleColumn,
            onClick = { onSingleColumnSelected(true) },
            text = stringResource(R.string.home_layout_single),
        )
        RowRadioButton(
            selected = !singleColumn,
            onClick = { onSingleColumnSelected(false) },
            text = stringResource(R.string.home_layout_double),
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = inputSpacingLarge),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.TextButton(onClick = onDismiss) {
            Text(text = stringResource(R.string.close))
        }
    }
}

@Composable
private fun PaletteOption(
    palette: TngColorPalette,
    selected: Boolean,
    labelRes: Int,
    onPaletteSelected: (TngColorPalette) -> Unit,
) {
    RowRadioButton(
        selected = selected,
        onClick = { onPaletteSelected(palette) },
        text = stringResource(labelRes),
    )
}

@Preview(showBackground = true)
@Composable
private fun AppearanceSettingsDialogLightPreview() {
    TnGComposeTheme(darkTheme = false) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column(modifier = Modifier.padding(halfDialogInputSpacing)) {
                AppearanceSettingsDialogContent(
                    currentPalette = TngColorPalette.CLAY,
                    onPaletteSelected = {},
                    singleColumn = true,
                    onSingleColumnSelected = {},
                    onDismiss = {},
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171412)
@Composable
private fun AppearanceSettingsDialogDarkPreview() {
    TnGComposeTheme(darkTheme = true, palette = TngColorPalette.MATERIAL_YOU) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column(modifier = Modifier.padding(dialogInputSpacing)) {
                AppearanceSettingsDialogContent(
                    currentPalette = TngColorPalette.CLASSIC,
                    onPaletteSelected = {},
                    singleColumn = false,
                    onSingleColumnSelected = {},
                    onDismiss = {},
                )
            }
        }
    }
}
