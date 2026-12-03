package com.example.yummyum.ui.theme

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
    primary = FoodpandaPinkLight,
    secondary = FoodpandaPink,
    tertiary = FoodpandaPinkDark,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onSurface = Color(0xFFFFEEF5)
)

private val LightColorScheme = lightColorScheme(
    primary = FoodpandaPink,
    secondary = FoodpandaPinkLight,
    tertiary = FoodpandaPinkDark,
    background = FoodpandaBackground,
    surface = FoodpandaSurface,
    surfaceVariant = FoodpandaSurfaceVariant,
    onPrimary = OnFoodpandaPrimary,
    onSecondary = Color.White,
    onSurface = Color(0xFF212121),
    onSurfaceVariant = Color(0xFF757575)
)

@Composable
fun YummyumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is false by default so Foodpanda Pink is always guaranteed!
    dynamicColor: Boolean = false,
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
