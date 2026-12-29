package no.stunor.origo.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import no.stunor.origo.ui.components.CourseLevel
import no.stunor.origo.ui.components.parseHexColorArgb

val darkOrange = Color(0xFFB85614)
val lightOrange = Color(0xFFFF812B)
val lightBackgroundOrange = Color(0xFFFCB99B)
val darkBackgroundOrange = Color(0xFF6C2F0D)

val red = Color(0xFFD81B1E)

val darkErrorRed = Color(0xFFA21511)
val lightErrorRed = Color(0xFFFF322C)

// Amber, ikke ren gul: #FFFB00 på den mørke flaten lyste som en varsellampe og tok øyet fra alt
// annet på skjermen. Dempet nok til å roe seg, lys nok til at den svarte teksten fortsatt leses.
val lightAlertYellow = Color(0xFFF2C94C)
val darkAlertYellow = Color(0xFFFFBE00)
val alertTextAmber = Color(0xFF8A5A00)

val successGreen = Color(0xFF45A24E)

/**
 * Den grønne flaten bak et merke som sier «dette er i orden nå» — ikke [successGreen], som er en
 * forgrunnsfarge og blir en skrikende pille som bakgrunn. Suffikset sier hvilket tema flaten hører
 * til, ikke hvor lys den er: det lyse temaet får den lyse flaten med mørk skrift, og omvendt.
 */
val successContainerLight = Color(0xFFD7EFDA)
val successContainerDark = Color(0xFF1D4524)
val onSuccessContainerLight = Color(0xFF16421C)
val onSuccessContainerDark = Color(0xFFBCE6C1)

val darkResultBlue = Color(0XFF0000C8)
val lightResultBlue = Color(0XFF008BFF)

val darkStartRed = Color(0XFFB71B14)
val lightStartRed = Color(0XFFFF8F81)

val darkEntryGreen = Color(0XFF146E46)
val lightEntryGreen = Color(0XFF79FFAE)

val purple = Color(0xFF9C27B0)
val lightReplayPurple = Color(0xFFE1A6F0)

// Himmelblå, unna både resultatblått og Entur-blått. Den mørke er 6,5:1 mot hvitt, den lyse 12:1 mot svart.
val darkWeatherBlue = Color(0xFF00639B)
val lightWeatherBlue = Color(0xFF8FCDFF)

val enturDarkBlue = Color(0xFF181C56)
val enturLightBlue = Color(0xFFAEB7E2)
val enturRed = Color(0xFFFF5959)

val gold = Color(0xFFFFBE52)
val silver = Color(0xFF6C6C6C)
val bronze = Color(0xFFC27B10)


/** Grensesnittfargen til merkevaren som gjelder ([LocalOriBrand]): oransje i OriGo. */
@Composable
fun primaryColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
    brand: OriBrand = LocalOriBrand.current,
): Color = brand.palette.primary(darkTheme)

/** Den dype varianten av merkevarens farge ([LocalOriBrand]): tekst og ikoner på den tonede flaten. */
@Composable
fun backgroundOrange(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
    brand: OriBrand = LocalOriBrand.current,
): Color = brand.palette.deep(darkTheme)

@Composable
fun resultColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) lightResultBlue else darkResultBlue

@Composable
fun startColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) lightStartRed else darkStartRed

@Composable
fun enturBackgroundColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) enturLightBlue else enturDarkBlue

@Composable
fun enturForegroundColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) enturDarkBlue else enturLightBlue

@Composable
fun enturRed(): Color = enturRed

@Composable
fun entryColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) lightEntryGreen else darkEntryGreen

/**
 * «Gjenskap løpet»-kortet på arrangementssiden: løypelilla, samme farge som postene på kartet. Som
 * de andre kortfargene mørk i lyst tema (hvit tekst) og lys i mørkt tema (svart tekst).
 */
@Composable
fun replayColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) lightReplayPurple else purple

/**
 * Værkortet («Løpsværet»): himmelblå, så det ikke forveksles med resultatkortet. Som de andre
 * kortfargene mørk i lyst tema (hvit tekst) og lys i mørkt tema (svart tekst).
 */
@Composable
fun weatherColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) lightWeatherBlue else darkWeatherBlue

@Composable
fun errorRed(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) lightErrorRed else darkErrorRed

@Composable
fun backgroundColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) Color.Black else Color.White

@Composable
fun foregroundColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) Color.White else Color.Black

@Composable
fun alertColor(darkTheme: Boolean = LocalOriGoDarkTheme.current): Color = if (darkTheme) lightAlertYellow else darkAlertYellow

/**
 * Tekst og ikoner oppå [alertColor]: svart i begge temaene, for begge de gule tonene er lyse
 * (over 10:1 mot svart). Hvitt på gult leses ikke.
 */
@Composable
fun onAlertColor(): Color = Color.Black

/**
 * Varselfargen brukt som TEKST. [alertColor] er laget for ikoner og flater; som tekst på hvitt har
 * den gule tonen omtrent 1,6:1 i kontrast og er vanskelig å lese. I lyst tema er dette en mørk rav
 * (om lag 6:1 på hvitt), i mørkt tema den samme lyse gule som [alertColor].
 */
@Composable
fun alertTextColor(darkTheme: Boolean = LocalOriGoDarkTheme.current): Color = if (darkTheme) lightAlertYellow else alertTextAmber
@Composable
fun accentColor(): Color = red

@Composable
fun successColor(): Color = successGreen

@Composable
fun successContainerColor(darkTheme: Boolean = LocalOriGoDarkTheme.current): Color = if (darkTheme) successContainerDark else successContainerLight

@Composable
fun onSuccessContainerColor(darkTheme: Boolean = LocalOriGoDarkTheme.current): Color = if (darkTheme) onSuccessContainerDark else onSuccessContainerLight

@Composable
fun purpleColor(): Color = purple

@Composable
fun goldColor(): Color = gold

@Composable
fun silverColor(): Color = silver

@Composable
fun bronzeColor(): Color = bronze

/**
 * Overtrykket på kartet: løypelilla, samme farge som i løypetegningene og postsymbolene. I mørk
 * modus er den lysere, så den står mot mørk bakgrunn.
 */
@Composable
fun courseOverprintColor(
    darkTheme: Boolean = LocalOriGoDarkTheme.current,
): Color = if (darkTheme) lightReplayPurple else purple

/** Fargen til løypenivået [level], lik i begge temaer: den er nivåets egen, som forbundet bruker den. */
fun courseLevelColor(level: CourseLevel): Color = Color(parseHexColorArgb(level.colorHex))

/** Teksten på [courseLevelColor]. Alle fire er mørke nok for hvit. */
fun onCourseLevelColor(): Color = Color.White

/** En tynn kant rundt det svarte nivået i mørkt tema, der det ellers forsvinner i flaten. */
@Composable
fun courseLevelBorderColor(level: CourseLevel, darkTheme: Boolean = LocalOriGoDarkTheme.current): Color =
    if (darkTheme && level == CourseLevel.A) Color.White.copy(alpha = 0.45f) else Color.Transparent
