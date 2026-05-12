package com.example.kaushalyaapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Force a Dark Premium Theme
private val PremiumColorScheme = darkColorScheme(
    primary = LuxuryGold,          // Gold for main buttons and active fields
    onPrimary = PremiumBlack,      // Black text inside gold buttons
    secondary = DeepRed,           // Red for accents
    onSecondary = TextWhite,       // White text on red backgrounds
    background = PremiumBlack,     // Black background
    onBackground = TextWhite,      // White text on black background
    surface = CardBlack,           // Slightly lighter black for Cards
    onSurface = TextWhite          // White text on Cards
)

@Composable
fun KaushalyaAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = PremiumColorScheme // Always use our new premium colors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Make sure you have a Type.kt file, otherwise remove this line
        content = content
    )
}