package com.samco.trackandgraph.ui.theming

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CustomTypography = Typography(
    displayLarge = Typography().displayLarge.copy(
        fontSize = 56.sp,
        lineHeight = 64.sp,
        fontWeight = FontWeight.Bold,
    ),
    displayMedium = Typography().displayMedium.copy(
        fontSize = 42.sp,
        lineHeight = 50.sp,
        fontWeight = FontWeight.Bold,
    ),
    displaySmall = Typography().displaySmall.copy(
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    headlineLarge = Typography().headlineLarge.copy(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineMedium = Typography().headlineMedium.copy(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 28.sp,
    ),
    headlineSmall = Typography().headlineSmall.copy(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleLarge = Typography().titleLarge.copy(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = Typography().titleMedium.copy(
        fontSize = 17.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Medium,
    ),
    titleSmall = Typography().titleSmall.copy(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    ),
    bodyLarge = Typography().bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = Typography().bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = Typography().bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = Typography().labelLarge.copy(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelMedium = Typography().labelMedium.copy(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelSmall = Typography().labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
)
