package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = DeepStudyBlue,
    secondary = SkyBlueAccent,
    tertiary = SlateGray,
    background = CosmicBlack,
    surface = InkSlateBlack,
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onBackground = LightIcyWhite,
    onSurface = LightIcyWhite
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DeepStudyBlue,
    secondary = SkyBlueAccent,
    tertiary = SlateGray,
    background = LightIcyWhite,
    surface = PureWhite,
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onBackground = CosmicBlack,
    onSurface = CosmicBlack
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Custom theme-first, default to false so the user receives the beautifully stylized "Sleek" colors exactly as requested
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
