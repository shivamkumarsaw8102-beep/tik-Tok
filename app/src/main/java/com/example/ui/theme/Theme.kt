package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GamePalette(
  val canvasGlow: Color,
  val boardTray: Color,
  val tileSurface: Color,
  val tileOutline: Color,
  val markX: Color,
  val markXContainer: Color,
  val markO: Color,
  val markOContainer: Color,
  val drawAccent: Color,
  val drawContainer: Color
)

private val LightGamePalette = GamePalette(
  canvasGlow = IvoryGlow,
  boardTray = SandTray,
  tileSurface = PorcelainTile,
  tileOutline = TileOutlineLight,
  markX = VermilionXLight,
  markXContainer = VermilionXContainerLight,
  markO = TealOLight,
  markOContainer = TealOContainerLight,
  drawAccent = AmberDrawLight,
  drawContainer = AmberDrawContainerLight
)

private val DarkGamePalette = GamePalette(
  canvasGlow = ObsidianGlow,
  boardTray = EspressoTray,
  tileSurface = SlateTileDark,
  tileOutline = TileOutlineDark,
  markX = VermilionXDark,
  markXContainer = VermilionXContainerDark,
  markO = TealODark,
  markOContainer = TealOContainerDark,
  drawAccent = AmberDrawDark,
  drawContainer = AmberDrawContainerDark
)

val LocalGamePalette = staticCompositionLocalOf { LightGamePalette }

private val LightColorScheme = lightColorScheme(
  primary = CharcoalInk,
  onPrimary = IvoryGlow,
  primaryContainer = SandTray,
  onPrimaryContainer = CharcoalInk,
  secondary = TealOLight,
  onSecondary = Color.White,
  secondaryContainer = TealOContainerLight,
  onSecondaryContainer = CharcoalInk,
  tertiary = VermilionXLight,
  onTertiary = Color.White,
  tertiaryContainer = VermilionXContainerLight,
  onTertiaryContainer = CharcoalInk,
  background = IvoryCanvas,
  onBackground = CharcoalInk,
  surface = PorcelainTile,
  onSurface = CharcoalInk,
  surfaceVariant = SandTray,
  onSurfaceVariant = StoneMutedLight,
  outline = TileOutlineLight,
  outlineVariant = WarmDividerLight
)

private val DarkColorScheme = darkColorScheme(
  primary = CreamInk,
  onPrimary = ObsidianCanvas,
  primaryContainer = SlateTileDark,
  onPrimaryContainer = CreamInk,
  secondary = TealODark,
  onSecondary = ObsidianCanvas,
  secondaryContainer = TealOContainerDark,
  onSecondaryContainer = CreamInk,
  tertiary = VermilionXDark,
  onTertiary = ObsidianCanvas,
  tertiaryContainer = VermilionXContainerDark,
  onTertiaryContainer = CreamInk,
  background = ObsidianCanvas,
  onBackground = CreamInk,
  surface = SlateTileDark,
  onSurface = CreamInk,
  surfaceVariant = EspressoTray,
  onSurfaceVariant = StoneMutedDark,
  outline = TileOutlineDark,
  outlineVariant = WarmDividerDark
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun TicTacToeTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val gamePalette = if (darkTheme) DarkGamePalette else LightGamePalette

  CompositionLocalProvider(LocalGamePalette provides gamePalette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content
    )
  }
}
