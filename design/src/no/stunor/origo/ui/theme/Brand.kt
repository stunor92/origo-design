package no.stunor.origo.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Merkevarene i profilen: OriGo, deltakerappen alle løpere begynner i, og verktøyene for klubber og
 * arrangører, som heter «OriGo» og et produktnavn. De deler kompassmerket, ordmerket «ORIGO», typografien og
 * oppsettet, og det eneste som skifter er aksentfargen: oransje for OriGo, mose for Arrangør, rød for Kart,
 * petrol for Drive og løypelilla for Løype.
 * Fargene er de samme som i `brand/tokens.json`.
 *
 * [displayName] er navnet på bokmål. Navnet på brukerens språk gir [brandName].
 */
enum class OriBrand(val displayName: String) {
    OriGo("OriGo"),
    OriMap("OriGo Kart"),
    OriDrive("OriGo Drive"),
    OriCourse("OriGo Løype"),
    OriOrganiser("OriGo Arrangør"),
}

/**
 * Fargene til én merkevare, lyst og mørkt tema.
 *
 * - [logo] er logofargen (`*-brand`). Den er lik i begge temaene og brukes bare i logo og ikon.
 * - [primaryLight]/[primaryDark] er grensesnittfargen (`*-primary`): knapper, lenker, tall og aktiv
 *   tilstand. Mørkere i lyst tema og lysere i mørkt, så kontrasten holder begge veier.
 * - [deepLight]/[deepDark] er tekst og ikoner oppå den tonede flaten (`*-deep`).
 * - [surfaceLight]/[surfaceDark] er den tonede flaten (`surface-*`) for kort og fremhevede blokker.
 */
data class BrandPalette(
    val logo: Color,
    val primaryLight: Color,
    val primaryDark: Color,
    val deepLight: Color,
    val deepDark: Color,
    val surfaceLight: Color,
    val surfaceDark: Color,
) {
    fun primary(darkTheme: Boolean): Color = if (darkTheme) primaryDark else primaryLight
    fun deep(darkTheme: Boolean): Color = if (darkTheme) deepDark else deepLight
    fun surface(darkTheme: Boolean): Color = if (darkTheme) surfaceDark else surfaceLight
}

private val OriGoPalette = BrandPalette(
    logo = Color(0xFFC55C14),
    primaryLight = darkOrange,
    primaryDark = lightOrange,
    deepLight = darkBackgroundOrange,
    deepDark = lightBackgroundOrange,
    surfaceLight = Color(0xFFFBEDE4),
    surfaceDark = Color(0xFF2A1B11),
)

private val OriMapPalette = BrandPalette(
    logo = Color(0xFFCC0000),
    primaryLight = Color(0xFFCC0000),
    primaryDark = Color(0xFFFF3B30),
    deepLight = Color(0xFF6B0E0E),
    deepDark = Color(0xFFFFC2BD),
    surfaceLight = Color(0xFFFBE7E7),
    surfaceDark = Color(0xFF2A1414),
)

private val OriDrivePalette = BrandPalette(
    logo = Color(0xFF048DA4),
    primaryLight = Color(0xFF067E93),
    primaryDark = Color(0xFF0DBDDB),
    deepLight = Color(0xFF014C5A),
    deepDark = Color(0xFF84DAEF),
    surfaceLight = Color(0xFFE2F4F8),
    surfaceDark = Color(0xFF0C2228),
)

/** Løypelilla: fargen løypa trykkes i på et orienteringskart. */
private val OriCoursePalette = BrandPalette(
    logo = Color(0xFFA0259F),
    primaryLight = Color(0xFF8E1F8D),
    primaryDark = Color(0xFFE870E6),
    deepLight = Color(0xFF4F0F4E),
    deepDark = Color(0xFFF5BEF3),
    surfaceLight = Color(0xFFF8E6F8),
    surfaceDark = Color(0xFF241225),
)

/** Mose: grønn som skog, men gulere og mørkere enn grønnfargene for påmeldt og godkjent. */
private val OriOrganiserPalette = BrandPalette(
    logo = Color(0xFF5E7F1B),
    primaryLight = Color(0xFF4F6B16),
    primaryDark = Color(0xFF9CC54A),
    deepLight = Color(0xFF2A3A0A),
    deepDark = Color(0xFFCFE6A0),
    surfaceLight = Color(0xFFEEF3E2),
    surfaceDark = Color(0xFF1B2210),
)

val OriBrand.palette: BrandPalette
    get() = when (this) {
        OriBrand.OriGo -> OriGoPalette
        OriBrand.OriMap -> OriMapPalette
        OriBrand.OriDrive -> OriDrivePalette
        OriBrand.OriCourse -> OriCoursePalette
        OriBrand.OriOrganiser -> OriOrganiserPalette
    }

/** Merkevaren [OriGoTheme] tegner med. [primaryColor] og [backgroundOrange] følger den. */
val LocalOriBrand = staticCompositionLocalOf { OriBrand.OriGo }

/** Logofargen til merkevaren som gjelder. Bare til logo og ikon, aldri til tekst. */
@Composable
fun brandLogoColor(brand: OriBrand = LocalOriBrand.current): Color = brand.palette.logo

/** Den tonede flaten til merkevaren som gjelder: kort, sitater og fremhevede blokker. */
@Composable
fun brandSurfaceColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
    brand: OriBrand = LocalOriBrand.current,
): Color = brand.palette.surface(darkTheme)

/**
 * Fargesettet for de andre merkevarene enn OriGo, avledet av OriGos: samme roller, med merkevarens grensesnittfarge
 * der OriGo har oransje, og flatene tonet mot merkevarens flate i stedet for mot fersken. Forholdene er
 * de samme som mellom OriGos egne flater, så kontrastene holder på samme måte.
 */
internal fun brandColorScheme(
    base: androidx.compose.material3.ColorScheme,
    palette: BrandPalette,
    darkTheme: Boolean,
): androidx.compose.material3.ColorScheme {
    val primary = palette.primary(darkTheme)
    val onPrimary = if (darkTheme) Color.Black else Color.White
    val surface = palette.surface(darkTheme)
    val deep = palette.deep(darkTheme)
    return if (darkTheme) {
        base.copy(
            primary = primary,
            onPrimary = onPrimary,
            secondary = primary,
            tertiary = palette.primaryLight,
            primaryContainer = primary,
            onPrimaryContainer = Color.Black,
            secondaryContainer = deep,
            onSecondaryContainer = Color.Black,
            tertiaryContainer = lerp(surface, primary, 0.15f),
            onTertiaryContainer = deep,
            surfaceContainerLowest = lerp(Color.Black, surface, 0.29f),
            surfaceContainerLow = lerp(Color.Black, surface, 0.43f),
            surfaceContainer = lerp(Color.Black, surface, 0.5f),
            surfaceContainerHigh = lerp(Color.Black, surface, 0.85f),
            surfaceContainerHighest = lerp(surface, Color.White, 0.05f),
            surfaceBright = lerp(surface, Color.White, 0.12f),
            surfaceVariant = lerp(surface, Color.White, 0.2f),
            onSurfaceVariant = lerp(Color.White, surface, 0.25f),
        )
    } else {
        base.copy(
            primary = primary,
            onPrimary = onPrimary,
            secondary = primary,
            tertiary = palette.primaryDark,
            primaryContainer = primary,
            onPrimaryContainer = Color.White,
            secondaryContainer = deep,
            onSecondaryContainer = Color.White,
            tertiaryContainer = lerp(surface, palette.primaryDark, 0.3f),
            onTertiaryContainer = lerp(deep, Color.Black, 0.3f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = lerp(Color.White, surface, 0.5f),
            surfaceContainer = surface,
            surfaceContainerHigh = lerp(surface, deep, 0.04f),
            surfaceContainerHighest = lerp(surface, deep, 0.075f),
            surfaceBright = lerp(Color.White, surface, 0.3f),
            surfaceVariant = lerp(surface, Color(0xFF808080), 0.1f),
            onSurfaceVariant = lerp(Color(0xFF4A4A4A), deep, 0.3f),
        )
    }
}
