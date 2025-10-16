package com.systemsltd.sampleapplication_ai.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Define a dark color scheme with specific colors for primary, secondary, and tertiary elements
private val DarkColorScheme = darkColorScheme(
    primary = Purple80, // Primary color for dark theme
    secondary = PurpleGrey80, // Secondary color for dark theme
    tertiary = Pink80 // Tertiary color for dark theme
)

// Define a light color scheme with specific colors for primary, secondary, and tertiary elements
private val LightColorScheme = lightColorScheme(
    primary = Purple40, // Primary color for light theme
    secondary = PurpleGrey40, // Secondary color for light theme
    tertiary = Pink40 // Tertiary color for light theme

    /* Other default colors to override
    background = Color(0xFFFFFBFE), // Background color for light theme
    surface = Color(0xFFFFFBFE), // Surface color for light theme
    onPrimary = Color.White, // Text color on primary for light theme
    onSecondary = Color.White, // Text color on secondary for light theme
    onTertiary = Color.White, // Text color on tertiary for light theme
    onBackground = Color(0xFF1C1B1F), // Text color on background for light theme
    onSurface = Color(0xFF1C1B1F), // Text color on surface for light theme
    */
)

// Composable function to apply the theme based on system settings and user preferences
@Composable
fun SampleApplicationAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // Determine if the system is in dark theme
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true, // Flag to enable dynamic color schemes
    content: @Composable () -> Unit // Content to be themed
) {
    // Determine the appropriate color scheme based on the theme and dynamic color settings
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> { // Check for dynamic color support
            val context = LocalContext.current // Get the current context
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context) // Choose dynamic scheme based on theme
        }

        darkTheme -> DarkColorScheme // Use dark color scheme if darkTheme is true
        else -> LightColorScheme // Use light color scheme otherwise
    }

    // Apply the MaterialTheme with the selected color scheme and typography
    MaterialTheme(
        colorScheme = colorScheme, // Set the color scheme
        typography = Typography, // Set the typography


                                    content = content // Assign the content to be displayed within the theme
    )
}