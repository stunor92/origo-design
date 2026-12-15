package no.stunor.origo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import origo.design.generated.resources.Res
import origo.design.generated.resources.origo_grotesk

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

/**
 * Typografien [OriGoTheme] gir: [Typography], med titlene i OriGo Grotesk, logoens skrift. Det gjelder
 * tittelen i toppfeltet (`titleLarge`), overskriftene (`headline*`) og de store tallene og forsidetitlene
 * (`display*`). Alt annet, også `titleMedium` og `titleSmall` i lister og kort, står i systemfonten, så
 * skriften blir et kjennetegn og ikke et mønster.
 */
@Composable
internal fun origoTypography(): Typography {
    val grotesk = FontFamily(Font(Res.font.origo_grotesk, FontWeight.Bold))
    return remember(grotesk) { Typography.withTitleFont(grotesk) }
}

internal fun Typography.withTitleFont(family: FontFamily): Typography {
    val title = { style: TextStyle -> style.copy(fontFamily = family, fontWeight = FontWeight.Bold) }
    return copy(
        displayLarge = title(displayLarge),
        displayMedium = title(displayMedium),
        displaySmall = title(displaySmall),
        headlineLarge = title(headlineLarge),
        headlineMedium = title(headlineMedium),
        headlineSmall = title(headlineSmall),
        titleLarge = title(titleLarge),
    )
}
