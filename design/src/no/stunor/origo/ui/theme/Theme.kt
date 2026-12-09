package no.stunor.origo.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

val LocalOriGoDarkTheme = staticCompositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = red,
    secondary = lightOrange,
    tertiary = darkOrange,
    onPrimary = Color.White,
    primaryContainer = lightOrange,
    onPrimaryContainer = Color.Black,
    error = lightErrorRed,
    onError = Color.Black,
    secondaryContainer = lightBackgroundOrange,
    onSecondaryContainer = Color.Black,
    // Flaten bak en beskjed som ikke er en feil (ActionBanner, målskjermens og meldepostenes
    // infomerker). Uten den fikk de Materials lilla standard, som ikke hører hjemme i profilen.
    tertiaryContainer = Color(0xFF4A2A14),
    onTertiaryContainer = lightBackgroundOrange,
    surface = Color(0xFF1F1F1F),
    onSurface = Color.White,
    // Warm, faintly orange-tinted container ramp instead of Material's default
    // lavender tones, so the black/white form cards separate from the panel
    // backgrounds. Ordered darkest -> lightest as Material expects in dark mode.
    // Kept a step below `surface` (0xFF1F1F1F) so the near-black cards stand out.
    surfaceContainerLowest = Color(0xFF0C0906),
    surfaceContainerLow = Color(0xFF120D08),
    surfaceContainer = Color(0xFF150F09),
    surfaceContainerHigh = Color(0xFF231B13),
    surfaceContainerHighest = Color(0xFF2E251C),
    surfaceBright = Color(0xFF3A322A),
    surfaceVariant = Color(0xFF4B4239),
    onSurfaceVariant = Color(0xFFCBC2B8),
    background = Color.Black,
    onBackground = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = red,
    secondary = darkOrange,
    tertiary = lightOrange,
    primaryContainer = darkOrange,
    onPrimaryContainer = Color.White,
    error = darkErrorRed,
    onError = Color.White,
    secondaryContainer = darkBackgroundOrange,
    onSecondaryContainer = Color.White,
    // Se det mørke temaet: en dypere fersken enn panelbakgrunnen, så beskjeden skiller seg ut.
    tertiaryContainer = Color(0xFFF8C9A6),
    onTertiaryContainer = Color(0xFF4A1F05),
    surface = Color.White,
    onSurface = Color.Black,
    // Warm, faintly orange-tinted container ramp instead of Material's default
    // lavender tones, so the black/white form cards separate from the panel
    // backgrounds. Ordered lightest -> darkest as Material expects in light mode.
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF4EE),
    surfaceContainer = Color(0xFFFBEDE4),
    surfaceContainerHigh = Color(0xFFF6E5D9),
    surfaceContainerHighest = Color(0xFFF1DDCE),
    surfaceBright = Color(0xFFFFF8F3),
    surfaceVariant = Color(0xFFEEE1D5),
    onSurfaceVariant = Color(0xFF544A42),
    background = Color(0xFFFAFAFA),
    onBackground = Color.Black
)

/**
 * Aksentfargen (`primary`) i [OriGoTheme]: det knapper, brytere, markører og handlingslenker tegnes i.
 * Deltakerappen bruker merkevarerødt. Arrangørappen bruker samme oransje som [primaryColor] og de
 * native SwiftUI-skjermene på iOS, så et Compose-ark ser ut som skjermen det åpnes fra (#1516).
 */
enum class OriGoAccent { Brand, Organiser }

private val OrganiserLightColorScheme = LightColorScheme.copy(primary = darkOrange, onPrimary = Color.White)
// Svart tekst på den lyse oransjen, som arrangørheaderen i mørkt tema: hvitt gir for svak kontrast.
private val OrganiserDarkColorScheme = DarkColorScheme.copy(primary = lightOrange, onPrimary = Color.Black)

/**
 * Appens fargesett for [darkTheme] — for flater som tegner sitt eget tema, som arena-skjermen.
 * [brand] velger aksentfargen: OriGo har sitt eget oppsett med [accent], OriMap, OriDrive og OriCourse
 * bruker merkevarens grensesnittfarge for begge aksentene (se [brandColorScheme]).
 */
fun origoColorScheme(
    darkTheme: Boolean,
    accent: OriGoAccent = OriGoAccent.Brand,
    brand: OriBrand = OriBrand.OriGo,
): ColorScheme {
    val base = when (accent) {
        OriGoAccent.Brand -> if (darkTheme) DarkColorScheme else LightColorScheme
        OriGoAccent.Organiser -> if (darkTheme) OrganiserDarkColorScheme else OrganiserLightColorScheme
    }
    return if (brand == OriBrand.OriGo) base else brandColorScheme(base, brand.palette, darkTheme)
}

@Composable
fun OriGoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accent: OriGoAccent = OriGoAccent.Brand,
    brand: OriBrand = OriBrand.OriGo,
    content: @Composable () -> Unit
) {
    val colorScheme = origoColorScheme(darkTheme, accent, brand)

    CompositionLocalProvider(LocalOriGoDarkTheme provides darkTheme, LocalOriBrand provides brand) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
        ) {
            // Apply background color and content color to entire composition
            // This ensures all text without explicit colors uses the correct theme-aware color
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxSize(),
                color = colorScheme.background,
                contentColor = colorScheme.onBackground,
                content = content
            )
        }
    }
}
