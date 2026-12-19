package no.stunor.origo.ui.web

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.BrandLogo
import no.stunor.origo.ui.components.Flag
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.backgroundColor
import no.stunor.origo.ui.theme.backgroundOrange
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.web_account
import origo.design.generated.resources.web_help
import origo.design.generated.resources.web_language
import origo.design.generated.resources.web_menu
import origo.design.generated.resources.web_privacy
import origo.design.generated.resources.web_switch_app
import origo.design.generated.resources.web_theme_dark
import origo.design.generated.resources.web_theme_light
import origo.design.generated.resources.web_theme_system

/**
 * En side i toppmenyen, som en knapp i merkevarens farge. Knappen viser den fylte utgaven av [icon]
 * ([OrigoIcons.selected]) når symbolet har en, så den står fram på den fargede knappen.
 */
data class WebDestination(val label: String, val icon: ImageVector, val onClick: () -> Unit)

const val WEB_LANGUAGE_TAG = "web-language"
const val WEB_APP_SWITCHER_TAG = "web-app-switcher"
const val WEB_HELP_TAG = "web-help"
const val WEB_PRIVACY_TAG = "web-privacy"
const val WEB_MENU_TAG = "web-menu"
const val WEB_ACCOUNT_TAG = "web-account"
fun webLanguageItemTag(code: String) = "web-language-$code"
const val WEB_APP_SECTION_TAG = "web-app-section"
fun webAppItemTag(brand: OriBrand, section: Boolean = false) = "web-app-${brand.name}" + if (section) "-section" else ""
fun webDestinationTag(index: Int) = "web-destination-$index"

/** Under denne bredden står logoen i midten og resten bak en menyknapp, som i OriGo. */
private val CompactTopBarMaxWidth = 900.dp

/**
 * Toppmenyen i webappene til OriGo og verktøyene. Logoen og fargene kommer fra merkevaren i
 * `OriGoTheme`, så samme meny passer i alle appene.
 *
 * Til venstre står logoen, som også er appvelgeren: den åpner [apps], og [onOpenApp] får den som
 * velges. Standard er adressene i produksjon; gi `OriApps.forHost(window.location.hostname)`, så lenker
 * appvelgeren i testmiljøet (test.…) til de andre appenes testmiljø. [currentApp] er appen man er i, som standard hovedappen til merkevaren i temaet; har den en
 * `section`, står den i en pille i merkevarens dype farge ved logoen, og er appen i beta ([LocalWebBeta]), står «Beta» i en pille med kant etter den. Sidene ([destinations]) står som knapper i midten. Til høyre står [context] (det appen
 * jobber i, for eksempel en klubb), språkvelgeren, hjelp, personvernerklæringen og temavalget.
 * Språkvelgeren vises med flagget også når appen bare har ett språk, så den er der når flere kommer.
 *
 * På smal skjerm står logoen i midten med en menyknapp, og [context] på en egen linje under.
 * [darkMode] er null når temaet følger systemet. Gir appen [onOpenAccount], står en kontoknapp
 * lengst til høyre, også på smal skjerm.
 */
@Composable
fun WebTopBar(
    destinations: List<WebDestination>,
    languages: List<WebLanguage>,
    language: WebLanguage,
    onLanguage: (WebLanguage) -> Unit,
    darkMode: Boolean?,
    onDarkMode: (Boolean?) -> Unit,
    onOpenHelp: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenApp: (OriApp) -> Unit,
    modifier: Modifier = Modifier,
    apps: List<OriApp> = OriApps.all,
    currentApp: OriApp? = null,
    appSwitcherModifier: Modifier = Modifier,
    context: (@Composable () -> Unit)? = null,
    onOpenAccount: (() -> Unit)? = null,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < CompactTopBarMaxWidth) {
                Column(Modifier.fillMaxWidth()) {
                    CenteredBeforeTrailing(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
                        AppSwitcher(apps, currentApp, onOpenApp, logoHeight = 32, modifier = appSwitcherModifier)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            onOpenAccount?.let { AccountButton(it) }
                            TextButton(
                                onClick = { menuOpen = !menuOpen },
                                modifier = Modifier.testTag(WEB_MENU_TAG),
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                            ) {
                                Icon(OrigoIcons.Menu, contentDescription = stringResource(Res.string.web_menu), modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                    context?.let {
                        Box(Modifier.fillMaxWidth().padding(bottom = 6.dp), contentAlignment = Alignment.Center) { it() }
                    }
                    if (menuOpen) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                            destinations.forEachIndexed { index, destination ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .testTag(webDestinationTag(index))
                                        .clickable { menuOpen = false; destination.onClick() }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(destination.shownIcon(), contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text(destination.label, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                LanguagePicker(languages, language, onLanguage)
                                TopBarTextButton(Res.string.web_help, WEB_HELP_TAG) { menuOpen = false; onOpenHelp() }
                                TopBarTextButton(Res.string.web_privacy, WEB_PRIVACY_TAG) { menuOpen = false; onOpenPrivacy() }
                                ThemePicker(darkMode, onDarkMode)
                            }
                        }
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppSwitcher(apps, currentApp, onOpenApp, logoHeight = 40, modifier = appSwitcherModifier)
                    Spacer(Modifier.weight(1f))
                    destinations.forEachIndexed { index, destination ->
                        Button(
                            onClick = destination.onClick,
                            modifier = Modifier.testTag(webDestinationTag(index)),
                            // Svart på den lyse aksenten i mørkt tema, hvitt på den mørke i lyst: OriGos
                            // `onPrimary` er hvit i begge, og hvitt på lys oransje gir bare 2,5:1.
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor(),
                                contentColor = backgroundColor(),
                            ),
                        ) {
                            Icon(destination.shownIcon(), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(destination.label)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    context?.invoke()
                    LanguagePicker(languages, language, onLanguage)
                    TopBarTextButton(Res.string.web_help, WEB_HELP_TAG, onOpenHelp)
                    TopBarTextButton(Res.string.web_privacy, WEB_PRIVACY_TAG, onOpenPrivacy)
                    ThemePicker(darkMode, onDarkMode)
                    onOpenAccount?.let { AccountButton(it) }
                }
            }
        }
    }
}

/**
 * To barn på én linje: det første midt på, det andre helt til høyre. Får ikke det første plass midt på
 * uten å gå inn i det andre (logoen med en pille på en smal telefon), flyttes det mot venstre.
 */
@Composable
private fun CenteredBeforeTrailing(modifier: Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val trailing = measurables[1].measure(loose)
        val centered = measurables[0].measure(loose.copy(maxWidth = (loose.maxWidth - trailing.width).coerceAtLeast(0)))
        val width = constraints.maxWidth
        val height = maxOf(centered.height, trailing.height).coerceAtLeast(constraints.minHeight)
        layout(width, height) {
            val x = minOf((width - centered.width) / 2, width - trailing.width - centered.width).coerceAtLeast(0)
            centered.placeRelative(x, (height - centered.height) / 2)
            trailing.placeRelative(width - trailing.width, (height - trailing.height) / 2)
        }
    }
}

/** Høyden på logoene i appvelgerens meny: «ORIGO» blir omtrent like høy som teksten i en menyrad. */
private val APP_MENU_LOGO_HEIGHT = 22.dp

/**
 * Logoen til appen man er i, med en pil: trykk for å bytte til en av de andre. Er man i en annen del enn
 * hovedappen ([OriApp.section]), står den i en pille mellom logoen og pila, og «Beta» etter den når appen er i
 * beta ([LocalWebBeta]). Menyen viser logoene til appene;
 * appen man er i står med hake og åpner ingenting.
 */
@Composable
private fun AppSwitcher(
    apps: List<OriApp>,
    currentApp: OriApp?,
    onOpenApp: (OriApp) -> Unit,
    logoHeight: Int,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val brand = LocalOriBrand.current
    val current = currentApp ?: apps.firstOrNull { it.brand == brand && it.section == null }
    Box(modifier) {
        Row(
            Modifier
                .testTag(WEB_APP_SWITCHER_TAG)
                .clickable(onClickLabel = stringResource(Res.string.web_switch_app)) { expanded = true }
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandLogo(Modifier.height(logoHeight.dp))
            current?.section?.let { section ->
                Spacer(Modifier.width(8.dp))
                AppSectionPill(section, height = (logoHeight * 3 / 4).dp)
            }
            if (LocalWebBeta.current) {
                val small = logoHeight < 40
                Spacer(Modifier.width(if (small) 6.dp else 8.dp))
                WebBetaPill(height = (logoHeight * 3 / 5).dp, small = small)
            }
            Spacer(Modifier.width(4.dp))
            Icon(OrigoIcons.CaretDown, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            apps.forEach { app ->
                DropdownMenuItem(
                    modifier = Modifier.testTag(webAppItemTag(app.brand, section = app.section != null)),
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BrandLogo(Modifier.height(APP_MENU_LOGO_HEIGHT), brand = app.brand)
                            app.section?.let { section ->
                                Spacer(Modifier.width(8.dp))
                                Text(section, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    },
                    trailingIcon = if (app == current) {
                        { Icon(OrigoIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        if (app != current) onOpenApp(app)
                    },
                )
            }
        }
    }
}

/**
 * Delen av appen ved logoen, fylt med merkevarens dype farge og svart eller hvit skrift, så den skiller
 * seg fra knappene og valgpillene ellers i toppmenyen.
 */
@Composable
private fun AppSectionPill(section: String, height: Dp) {
    Surface(
        modifier = Modifier.height(height).testTag(WEB_APP_SECTION_TAG),
        shape = RoundedCornerShape(50),
        color = backgroundOrange(),
        contentColor = backgroundColor(),
    ) {
        Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(section, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
private fun LanguagePicker(languages: List<WebLanguage>, language: WebLanguage, onLanguage: (WebLanguage) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val description = stringResource(Res.string.web_language)
    Box {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag(WEB_LANGUAGE_TAG),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        ) {
            Flag(language.flagCountry, 16.dp)
            Spacer(Modifier.width(6.dp))
            Text(language.label, style = MaterialTheme.typography.labelSmall)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            languages.forEach { option ->
                DropdownMenuItem(
                    modifier = Modifier.testTag(webLanguageItemTag(option.code)),
                    leadingIcon = { Flag(option.flagCountry, 16.dp) },
                    text = { Text(option.label, style = MaterialTheme.typography.labelMedium) },
                    trailingIcon = if (option == language) {
                        { Icon(OrigoIcons.Check, contentDescription = description, modifier = Modifier.size(18.dp)) }
                    } else {
                        null
                    },
                    onClick = { expanded = false; onLanguage(option) },
                )
            }
        }
    }
}

@Composable
private fun TopBarTextButton(
    label: org.jetbrains.compose.resources.StringResource,
    tag: String,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
        Text(stringResource(label), style = MaterialTheme.typography.labelSmall)
    }
}

/** Symbolet i toppmenyen: alltid den fylte utgaven når symbolet har en. */
internal fun WebDestination.shownIcon(): ImageVector = OrigoIcons.selected(icon)

@Composable
private fun AccountButton(onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.testTag(WEB_ACCOUNT_TAG)) {
        Icon(
            OrigoIcons.AccountFilled,
            contentDescription = stringResource(Res.string.web_account),
            tint = primaryColor(),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun ThemePicker(darkMode: Boolean?, onDarkMode: (Boolean?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val choices = listOf(
        Triple<Boolean?, ImageVector, String>(null, OrigoIcons.ThemeSystem, stringResource(Res.string.web_theme_system)),
        Triple(false, OrigoIcons.Sun, stringResource(Res.string.web_theme_light)),
        Triple(true, OrigoIcons.Moon, stringResource(Res.string.web_theme_dark)),
    )
    val (_, icon, label) = choices.first { it.first == darkMode }
    Box {
        TextButton(
            onClick = { expanded = true },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { (value, choiceIcon, choiceLabel) ->
                DropdownMenuItem(
                    leadingIcon = { Icon(choiceIcon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    text = { Text(choiceLabel, style = MaterialTheme.typography.labelMedium) },
                    onClick = { onDarkMode(value); expanded = false },
                )
            }
        }
    }
}

/**
 * En valgpille for toppmenyens [WebTopBar] `context`: en avrundet pille med fast høyde på en tonet
 * flate. Innholdet (for eksempel et navn over et annet) bestemmes av appen.
 */
@Composable
fun WebContextPill(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            content()
            Spacer(Modifier.width(6.dp))
            Icon(OrigoIcons.CaretDown, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}
