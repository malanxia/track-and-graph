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
package com.samco.trackandgraph.ui.theming

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.samco.trackandgraph.ui.R
import com.samco.trackandgraph.ui.ui.shapes

enum class TngColorPalette {
    CLAY,
    CLASSIC,
    MATERIAL_YOU,
}

// Legacy color tokens retained for existing call sites
val lightBlue = Color(0xFF74ADD1)
val darkBlue = Color(0xFF427EA0)
val orange = Color(0xFFF46D43)
val darkOrange = Color(0xFFBB3D18)
val blueBlack = Color(0xFF2B3B45)

val darkCharcoal = Color(0xFF121212)
val midCharcoal = Color(0xFF282828)
val lightCharcoal = Color(0xFF3C3C3C)
val fadedLightBlue = Color(0xFF88AABF)
val fadedDarkBlue = Color(0xFF54788C)
val fadedOrange = Color(0xFFE17656)
val redOrange = Color(0xFFFF5329)
val fadedGreen = Color(0xFF4ABF50)

val blueWhitePastel = Color(0xFFD3DADE)
val chalkyWhite = Color(0xFFF3F3F3)
val lightGray = Color(0xFFE0E0E0)
val midGray = Color(0xFF7C7C7C)
val darkGray = Color(0xFF4C4C4C)
val white = Color(0xFFFFFFFF)
val black = Color(0xFF000000)

// Warm clay palette
private val clayPrimary = Color(0xFFC2410C)
private val clayOnPrimary = Color(0xFFFFFFFF)
private val clayPrimaryContainer = Color(0xFFFFDBCC)
private val clayOnPrimaryContainer = Color(0xFF341100)
private val clayBackground = Color(0xFFFAF7F3)
private val claySurface = Color(0xFFFFFFFF)
private val clayOnSurface = Color(0xFF231E1A)
private val claySurfaceVariant = Color(0xFFF2EDE6)
private val clayOnSurfaceVariant = Color(0xFF4F4740)
private val clayOutline = Color(0xFFD8D0C6)
private val clayOutlineVariant = Color(0xFFEAE4DC)

private val clayDarkPrimary = Color(0xFFF08C64)
private val clayDarkOnPrimary = Color(0xFF451804)
private val clayDarkPrimaryContainer = Color(0xFF672E17)
private val clayDarkOnPrimaryContainer = Color(0xFFFFDBCE)
private val clayDarkBackground = Color(0xFF171412)
private val clayDarkSurface = Color(0xFF231F1C)
private val clayDarkOnSurface = Color(0xFFECE5DE)
private val clayDarkSurfaceVariant = Color(0xFF2F2925)
private val clayDarkOnSurfaceVariant = Color(0xFFCFC6BC)
private val clayDarkOutline = Color(0xFF4C443D)
private val clayDarkOutlineVariant = Color(0xFF3A342E)

data class TngColors(
    val isDark: Boolean,
    val colorScheme: ColorScheme,
    val selectorButtonColor: Color,
    val textColorSecondary: Color,
    val toolbarBackgroundColor: Color,
    val hyperlinkColor: Color,
    val goodColor: Color,
) {
    // Convenience accessors for Material 3 ColorScheme
    val primary get() = colorScheme.primary
    val onPrimary get() = colorScheme.onPrimary
    val primaryContainer get() = colorScheme.primaryContainer
    val onPrimaryContainer get() = colorScheme.onPrimaryContainer
    val secondary get() = colorScheme.secondary
    val onSecondary get() = colorScheme.onSecondary
    val secondaryContainer get() = colorScheme.secondaryContainer
    val onSecondaryContainer get() = colorScheme.onSecondaryContainer
    val tertiary get() = colorScheme.tertiary
    val onTertiary get() = colorScheme.onTertiary
    val tertiaryContainer get() = colorScheme.tertiaryContainer
    val onTertiaryContainer get() = colorScheme.onTertiaryContainer
    val error get() = colorScheme.error
    val onError get() = colorScheme.onError
    val errorContainer get() = colorScheme.errorContainer
    val onErrorContainer get() = colorScheme.onErrorContainer
    val background get() = colorScheme.background
    val onBackground get() = colorScheme.onBackground
    val surface get() = colorScheme.surface
    val onSurface get() = colorScheme.onSurface
    val surfaceVariant get() = colorScheme.surfaceVariant
    val onSurfaceVariant get() = colorScheme.onSurfaceVariant
    val outline get() = colorScheme.outline
    val outlineVariant get() = colorScheme.outlineVariant
    val scrim get() = colorScheme.scrim
    val inverseSurface get() = colorScheme.inverseSurface
    val inverseOnSurface get() = colorScheme.inverseOnSurface
    val inversePrimary get() = colorScheme.inversePrimary
    val surfaceDim get() = colorScheme.surfaceDim
    val surfaceBright get() = colorScheme.surfaceBright
    val surfaceContainerLowest get() = colorScheme.surfaceContainerLowest
    val surfaceContainerLow get() = colorScheme.surfaceContainerLow
    val surfaceContainer get() = colorScheme.surfaceContainer
    val surfaceContainerHigh get() = colorScheme.surfaceContainerHigh
    val surfaceContainerHighest get() = colorScheme.surfaceContainerHighest

    val disabledAlpha get() = 0.38f
}

data class TngTypography(
    val materialTypography: Typography,
    val code: TextStyle = TextStyle(
        fontFamily = FontFamily(Font(resId = R.font.roboto_mono)),
        fontSize = materialTypography.bodyLarge.fontSize,
        lineHeight = 22.sp,
    )
)

// Classic upstream palette (kept verbatim for users switching back)
val LightColorScheme = lightColorScheme(
    primary = orange,
    onPrimary = blueBlack,
    primaryContainer = orange,
    onPrimaryContainer = blueBlack,
    inversePrimary = Color(0xffffb59f),
    secondary = lightBlue,
    onSecondary = blueBlack,
    secondaryContainer = lightGray,
    onSecondaryContainer = white,
    tertiary = lightBlue,
    onTertiary = blueBlack,
    tertiaryContainer = Color(0xff74add1),
    onTertiaryContainer = Color(0xff00405b),
    background = chalkyWhite,
    onBackground = black,
    surface = Color(0xfffcf8f8),
    onSurface = black,
    surfaceVariant = white,
    onSurfaceVariant = darkGray,
    surfaceTint = orange,
    inverseSurface = Color(0xff313030),
    inverseOnSurface = Color(0xfff4f0ef),
    error = darkOrange,
    onError = fadedGreen,
    errorContainer = darkOrange,
    onErrorContainer = white,
    outline = lightGray,
    outlineVariant = lightGray,
    scrim = black,
    surfaceBright = Color(0xfffcf8f8),
    surfaceContainer = Color(0xfff1edec),
    surfaceContainerHigh = Color(0xffebe7e7),
    surfaceContainerHighest = Color(0xffe5e2e1),
    surfaceContainerLow = Color(0xfff6f3f2),
    surfaceContainerLowest = Color(0xffffffff),
    surfaceDim = Color(0xffddd9d9),
)

val DarkColorScheme = darkColorScheme(
    primary = fadedOrange,
    onPrimary = white,
    primaryContainer = fadedOrange,
    onPrimaryContainer = black,
    inversePrimary = Color(0xffa93711),
    secondary = fadedLightBlue,
    onSecondary = blueBlack,
    secondaryContainer = darkGray,
    onSecondaryContainer = black,
    tertiary = fadedLightBlue,
    onTertiary = blueBlack,
    tertiaryContainer = Color(0xff74add1),
    onTertiaryContainer = Color(0xff00405b),
    background = darkCharcoal,
    onBackground = lightGray,
    surface = midCharcoal,
    onSurface = lightGray,
    surfaceVariant = midCharcoal,
    onSurfaceVariant = lightGray,
    surfaceTint = fadedOrange,
    inverseSurface = Color(0xffe5e2e1),
    inverseOnSurface = Color(0xff313030),
    error = redOrange,
    onError = fadedGreen,
    errorContainer = redOrange,
    onErrorContainer = white,
    outline = darkGray,
    outlineVariant = darkGray,
    scrim = black,
    surfaceBright = Color(0xff3a3939),
    surfaceContainer = Color(0xff201f1f),
    surfaceContainerHigh = Color(0xff2a2a2a),
    surfaceContainerHighest = Color(0xff353434),
    surfaceContainerLow = Color(0xff1c1b1b),
    surfaceContainerLowest = Color(0xff0e0e0e),
    surfaceDim = Color(0xff141313),
)

val LightClayColorScheme = lightColorScheme(
    primary = clayPrimary,
    onPrimary = clayOnPrimary,
    primaryContainer = clayPrimaryContainer,
    onPrimaryContainer = clayOnPrimaryContainer,
    inversePrimary = Color(0xFFFFB695),
    secondary = Color(0xFF5B7272),
    onSecondary = white,
    secondaryContainer = Color(0xFFDCE8E6),
    onSecondaryContainer = Color(0xFF182B2B),
    tertiary = Color(0xFF7C6A4E),
    onTertiary = white,
    tertiaryContainer = Color(0xFFF1E4CC),
    onTertiaryContainer = Color(0xFF251A08),
    background = clayBackground,
    onBackground = clayOnSurface,
    surface = claySurface,
    onSurface = clayOnSurface,
    surfaceVariant = claySurfaceVariant,
    onSurfaceVariant = clayOnSurfaceVariant,
    surfaceTint = clayPrimary,
    inverseSurface = Color(0xFF312C28),
    inverseOnSurface = Color(0xFFF6F1EA),
    error = Color(0xFFB3261E),
    onError = white,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = clayOutline,
    outlineVariant = clayOutlineVariant,
    scrim = black,
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF3EFE9),
    surfaceContainerHigh = Color(0xFFEDE8E1),
    surfaceContainerHighest = Color(0xFFE7E1D8),
    surfaceContainerLow = Color(0xFFFAF7F3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDED8D0),
)

val DarkClayColorScheme = darkColorScheme(
    primary = clayDarkPrimary,
    onPrimary = clayDarkOnPrimary,
    primaryContainer = clayDarkPrimaryContainer,
    onPrimaryContainer = clayDarkOnPrimaryContainer,
    inversePrimary = clayPrimary,
    secondary = Color(0xFF9EC2BF),
    onSecondary = Color(0xFF1B3331),
    secondaryContainer = Color(0xFF2B4341),
    onSecondaryContainer = Color(0xFFB8DCD9),
    tertiary = Color(0xFFD7C09A),
    onTertiary = Color(0xFF3B2C14),
    tertiaryContainer = Color(0xFF564427),
    onTertiaryContainer = Color(0xFFF4E0BE),
    background = clayDarkBackground,
    onBackground = clayDarkOnSurface,
    surface = clayDarkSurface,
    onSurface = clayDarkOnSurface,
    surfaceVariant = clayDarkSurfaceVariant,
    onSurfaceVariant = clayDarkOnSurfaceVariant,
    surfaceTint = clayDarkPrimary,
    inverseSurface = Color(0xFFECE5DE),
    inverseOnSurface = Color(0xFF2E2824),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = clayDarkOutline,
    outlineVariant = clayDarkOutlineVariant,
    scrim = black,
    surfaceBright = Color(0xFF3A332E),
    surfaceContainer = Color(0xFF282320),
    surfaceContainerHigh = Color(0xFF322C28),
    surfaceContainerHighest = Color(0xFF3D3631),
    surfaceContainerLow = Color(0xFF1E1A17),
    surfaceContainerLowest = Color(0xFF13100E),
    surfaceDim = clayDarkBackground,
)

private fun buildTngColors(
    colorScheme: ColorScheme,
    darkTheme: Boolean,
    palette: TngColorPalette,
): TngColors = when (palette) {
    TngColorPalette.CLASSIC -> TngColors(
        isDark = darkTheme,
        colorScheme = colorScheme,
        selectorButtonColor = if (darkTheme) darkGray else lightGray,
        textColorSecondary = if (darkTheme) midGray else darkGray,
        toolbarBackgroundColor = if (darkTheme) midCharcoal else blueWhitePastel,
        hyperlinkColor = if (darkTheme) fadedDarkBlue else darkBlue,
        goodColor = fadedGreen,
    )

    TngColorPalette.CLAY -> TngColors(
        isDark = darkTheme,
        colorScheme = colorScheme,
        selectorButtonColor = if (darkTheme) Color(0xFF3A332D) else Color(0xFFE6DFD5),
        textColorSecondary = if (darkTheme) Color(0xFFB8AFA4) else Color(0xFF6E655C),
        toolbarBackgroundColor = colorScheme.background,
        hyperlinkColor = if (darkTheme) Color(0xFFFFB59A) else Color(0xFFAD3706),
        goodColor = if (darkTheme) Color(0xFF6BCB82) else Color(0xFF3E8E5A),
    )

    TngColorPalette.MATERIAL_YOU -> TngColors(
        isDark = darkTheme,
        colorScheme = colorScheme,
        selectorButtonColor = colorScheme.outlineVariant,
        textColorSecondary = colorScheme.onSurfaceVariant,
        toolbarBackgroundColor = colorScheme.surface,
        hyperlinkColor = colorScheme.primary,
        goodColor = if (darkTheme) Color(0xFF6BCB82) else Color(0xFF3E8E5A),
    )
}

@Composable
fun TnGComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: TngColorPalette = LocalColorPalette.current,
    block: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when (palette) {
        TngColorPalette.CLAY -> if (darkTheme) DarkClayColorScheme else LightClayColorScheme
        TngColorPalette.CLASSIC -> if (darkTheme) DarkColorScheme else LightColorScheme
        TngColorPalette.MATERIAL_YOU -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) DarkClayColorScheme else LightClayColorScheme
            }
        }
    }
    val colors = remember(colorScheme, darkTheme, palette) {
        buildTngColors(colorScheme, darkTheme, palette)
    }
    val typography = remember { TngTypography(CustomTypography) }

    CompositionLocalProvider(
        LocalColors provides colors,
        LocalColorPalette provides palette,
        LocalTypography provides typography,
    ) {
        MaterialTheme(
            colorScheme = colors.colorScheme,
            typography = typography.materialTypography,
            shapes = shapes,
            content = block
        )
    }
}

@Composable
fun DialogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: TngColorPalette = LocalColorPalette.current,
    block: @Composable () -> Unit
) = TnGComposeTheme(darkTheme = darkTheme, palette = palette, block = block)

val LocalColorPalette = compositionLocalOf { TngColorPalette.CLAY }

val LocalColors = staticCompositionLocalOf<TngColors> {
    error("No TngColors provided")
}

val LocalTypography = staticCompositionLocalOf<TngTypography> {
    error("No TngTypography provided")
}

val MaterialTheme.tngColors: TngColors
    @Composable
    @ReadOnlyComposable
    get() = LocalColors.current

val MaterialTheme.tngTypography: TngTypography
    @Composable
    @ReadOnlyComposable
    get() = LocalTypography.current
