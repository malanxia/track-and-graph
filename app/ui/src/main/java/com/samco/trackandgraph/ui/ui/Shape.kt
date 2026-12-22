package com.samco.trackandgraph.ui.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val smallIconSize = 20.dp
val largeIconSize = 28.dp

val buttonSize = 45.dp

val cardCornerRadius: Dp = 12.dp

val shapeMedium = 20.dp

val shapeLarge = 28.dp

val shapes: Shapes
    @Composable
    get() = Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(cardCornerRadius),
        medium = RoundedCornerShape(shapeMedium),
        large = RoundedCornerShape(shapeLarge),
        extraLarge = RoundedCornerShape(36.dp),
    )
