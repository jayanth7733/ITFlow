package com.itflow.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Fixed Light Color Scheme - Always use light theme for ITFlow
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),          // ITFlow Blue
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBE4FF),
    onPrimaryContainer = Color(0xFF001A41),
    
    secondary = Color(0xFF03DAC6),         // Teal
    onSecondary = Color.Black,
    
    tertiary = Color(0xFF7D5260),
    onTertiary = Color.White,
    
    background = Color(0xFFF6F8FC),        // Light grey background
    onBackground = Color(0xFF1C1B1F),      // Near black text
    
    surface = Color.White,                  // White surfaces
    onSurface = Color(0xFF1C1B1F),         // Near black text on surfaces
    
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF49454F),
    
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    
    error = Color(0xFFB3261E),
    onError = Color.White
)

@Composable
fun ITFlowTheme(
    // Force light theme - ignore system dark mode since screens use hardcoded white backgrounds
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Always use light color scheme
    val colorScheme = LightColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            // White status bar icons (light icons on dark/blue background)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
