package com.example.software_engineering.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary              = UpwisePrimary,
    onPrimary            = UpwiseOnPrimary,
    primaryContainer     = UpwisePrimaryContainer,
    onPrimaryContainer   = UpwiseOnPrimaryContainer,
    secondary            = UpwiseTeal,
    onSecondary          = UpwiseOnTeal,
    secondaryContainer   = UpwiseTealContainer,
    onSecondaryContainer = UpwiseOnTeal,
    background           = UpwiseBackground,
    surface              = UpwiseSurface,
    onBackground         = UpwiseOnBackground,
    onSurface            = UpwiseOnSurface,
    onSurfaceVariant     = UpwiseOnSurfaceVariant,
    outline              = UpwiseOutline,
    error                = UpwiseError,
    onError              = UpwiseOnError,
    errorContainer       = UpwiseErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary            = UpwisePrimaryContainer,
    onPrimary          = UpwiseOnPrimaryContainer,
    background         = Color(0xFF1A1C2E),
    surface            = Color(0xFF1A1C2E),
    onBackground       = Color(0xFFE4E1E6),
    onSurface          = Color(0xFFE4E1E6),
    onSurfaceVariant   = Color(0xFFC7C4CF),
    outline            = Color(0x80C7C4CF),
    error              = Color(0xFFFFB4AB),
    onError            = Color(0xFF690005)
)

@Composable
fun SoftwareEngineeringTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // off — preserve Upwise brand colors
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
