/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/*
 * Tokens do protótipo (docs/prototypes/prototipo-base.html), documentados em docs/guides/design-system.md.
 * Nomes do protótipo entre parênteses.
 */

// Tema claro
private val LightBg = Color(0xFFFBFBFA) // --bg
private val LightSurface = Color(0xFFFFFFFF) // --surface
private val LightSurface2 = Color(0xFFF1F2F4) // --surface2
private val LightText = Color(0xFF171A20) // --text
private val LightMuted = Color(0xFF5B6474) // --muted
private val LightLine = Color(0xFFE5E7EB) // --line
private val LightAccent = Color(0xFF336FDC) // --accent
private val LightAccentInk = Color(0xFFFFFFFF) // --accent-ink
private val LightAccentSoft = Color(0xFFE8F0FD) // --accent-soft
private val LightAccentText = Color(0xFF2A62C6) // --accent-text

// Tema escuro
private val DarkBg = Color(0xFF121418)
private val DarkSurface = Color(0xFF1A1D23)
private val DarkSurface2 = Color(0xFF222630)
private val DarkText = Color(0xFFECEEF2)
private val DarkMuted = Color(0xFF9AA1AE)
private val DarkLine = Color(0xFF2B303A)
private val DarkAccent = Color(0xFF7AA8FF)
private val DarkAccentInk = Color(0xFF0B1220)
private val DarkAccentSoft = Color(0xFF1D2A44)
private val DarkAccentText = Color(0xFF8DB4FF)

// O protótipo não define cor de erro: valores padrão do Material 3.
private val LightError = Color(0xFFB3261E)
private val DarkError = Color(0xFFF2B8B5)

/** Cores do protótipo que não têm lugar no `ColorScheme` do Material. */
@Immutable
class VoxExtraColors(
    /** `--accent-text`: azul para texto e ícones sobre o fundo. */
    val accentText: Color,
    /** `--toast-bg` e `--toast-ink`. */
    val toastBackground: Color,
    val toastContent: Color,
)

private val LightExtra = VoxExtraColors(LightAccentText, Color(0xFF22262E), Color(0xFFFFFFFF))
private val DarkExtra = VoxExtraColors(DarkAccentText, Color(0xFFECEEF2), Color(0xFF14171C))

private val LocalVoxColors = staticCompositionLocalOf { LightExtra }

/** Medidas fixas do protótipo, em dp. */
object VoxDimens {
    val TopBarHeight = 48.dp
    val BottomBarHeight = 56.dp
    val ButtonHeight = 40.dp
    val ButtonMinWidth = 104.dp
    val IconButton = 44.dp
    val ScreenPadding = 16.dp
    val FieldPaddingHorizontal = 20.dp
    val FieldPaddingVertical = 16.dp
    val SectionGap = 28.dp
    val CardPadding = 16.dp
    val Radius = 12.dp // --r
    val Hairline = 1.dp
}

/** Forma "pílula" (raio 999 no protótipo). */
val VoxPill = RoundedCornerShape(percent = 50)

object VoxTheme {
    val colors: VoxExtraColors
        @Composable @ReadOnlyComposable get() = LocalVoxColors.current
}

private val VoxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(VoxDimens.Radius),
    large = RoundedCornerShape(VoxDimens.Radius),
    extraLarge = RoundedCornerShape(VoxDimens.Radius),
)

// O protótipo usa Inter com fallback para a fonte do sistema; não embutimos a Inter (ver docs/guides/design-system.md).
private val VoxTypography = Typography(
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 27.sp), // campo de texto: 17px, line-height 1.6
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold), // botão
    labelMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.06.em),
)

private val LightColors = lightColorScheme(
    primary = LightAccent,
    onPrimary = LightAccentInk,
    primaryContainer = LightAccentSoft,
    onPrimaryContainer = LightAccentText,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurface2,
    onSurfaceVariant = LightMuted,
    outline = LightLine,
    outlineVariant = LightLine,
    error = LightError,
    onError = Color.White,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface2,
    surfaceContainerHigh = LightSurface2,
    surfaceContainerHighest = LightSurface2,
)

private val DarkColors = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkAccentInk,
    primaryContainer = DarkAccentSoft,
    onPrimaryContainer = DarkAccentText,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurface2,
    onSurfaceVariant = DarkMuted,
    outline = DarkLine,
    outlineVariant = DarkLine,
    error = DarkError,
    onError = Color(0xFF601410),
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface2,
    surfaceContainerHigh = DarkSurface2,
    surfaceContainerHighest = DarkSurface2,
)

/** Tema do app: segue o tema claro/escuro do sistema (a opção "Sistema" do protótipo). */
@Composable
fun VoxEzraTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalVoxColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = VoxTypography,
            shapes = VoxShapes,
            content = content,
        )
    }
}
