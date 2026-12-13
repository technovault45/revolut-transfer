package com.qesduka0.panmec.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val RelayTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 40.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 4.sp,
        lineHeight = 46.sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        lineHeight = 30.sp,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 3.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.4.sp,
        lineHeight = 22.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 3.sp,
        lineHeight = 15.sp,
        fontFeatureSettings = "tnum"
    )
)
