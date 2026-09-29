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

private val DarkColorScheme = darkColorScheme(
  primary = EmeraldDarkPrimary,
  onPrimary = EmeraldDarkOnPrimary,
  primaryContainer = EmeraldDarkPrimaryContainer,
  onPrimaryContainer = EmeraldDarkOnPrimaryContainer,
  secondary = SecondaryDarkGreen,
  onSecondary = EmeraldDarkOnPrimary,
  secondaryContainer = SecondaryDarkGreenContainer,
  tertiary = AmberDarkTertiary,
  background = DarkBackground,
  surface = DarkSurface,
  surfaceVariant = DarkSurfaceVariant,
  onBackground = DarkOnSurface,
  onSurface = DarkOnSurface,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  error = DueRedDark
)

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = EmeraldOnPrimary,
  primaryContainer = EmeraldPrimaryContainer,
  onPrimaryContainer = EmeraldOnPrimaryContainer,
  secondary = SecondaryGreen,
  onSecondary = EmeraldOnPrimary,
  secondaryContainer = SecondaryGreenContainer,
  tertiary = AmberTertiary,
  background = LightBackground,
  surface = LightSurface,
  surfaceVariant = LightSurfaceVariant,
  onBackground = LightOnSurface,
  onSurface = LightOnSurface,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  error = DueRed
)

@Composable
fun MealCounterTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // prioritize custom branded emerald palette
  content: @Composable () -> Unit,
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
