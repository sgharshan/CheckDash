package com.example.shopapp.ui.theme

import android.app.Activity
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

private val DarkColorScheme = darkColorScheme(
    primary = SlatePrimaryLight,
    onPrimary = Color.White,
    secondary = TealSecondary,
    onSecondary = Color.White,
    tertiary = OrangeTertiary,
    background = DarkGray,
    surface = SlatePrimaryDark, // Slightly lighter than background for cards
    onBackground = TextWhite,
    onSurface = TextWhite,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = SlatePrimary,
    onPrimary = Color.White,
    secondary = TealSecondary,
    onSecondary = Color.White,
    tertiary = OrangeTertiary,
    
    background = OffWhite,
    onBackground = TextBlack,
    
    surface = Color.White,
    onSurface = TextBlack,
    
    surfaceVariant = LightGray, // For secondary containers/cards
    onSurfaceVariant = TextBlack,
    
    error = ErrorRed
)

@Composable
fun ShopAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Set to false to enforce our custom Minimalistic Theme
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}