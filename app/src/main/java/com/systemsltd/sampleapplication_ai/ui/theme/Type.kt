package com.systemsltd.sampleapplication_ai.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    // Define the style for large body text
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default, // Use the default font family
        fontWeight = FontWeight.Normal,   // Set the font weight to normal
        fontSize = 16.sp,                 // Set the font size to 16 sp
        lineHeight = 24.sp,               // Set the line height to 24 sp
        letterSpacing = 0.5.sp            // Set the letter spacing to 0.5 sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default, // Use the default font family
        fontWeight = FontWeight.Normal,   // Set the font weight to normal
        fontSize = 22.sp,                 // Set the font size to 22 sp
        lineHeight = 28.sp,               // Set the line height to 28 sp
        letterSpacing = 0.sp               // Set the letter spacing to 0 sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default, // Use the default font family
        fontWeight = FontWeight.Medium,   // Set the font weight to medium
        fontSize = 11.sp,                 // Set the font size to 11 sp
        lineHeight = 16.sp,               // Set the line height to 16 sp
        letterSpacing = 0.5.sp            // Set the letter spacing to 0.5 sp
    )
    */
)