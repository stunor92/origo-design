package no.stunor.origo.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.brandName
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.primaryColor
import no.stunor.origo.ui.web.OriApp
import no.stunor.origo.ui.web.OriApps
import no.stunor.origo.ui.web.WebLanguage
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.desktop_menu_account
import origo.design.generated.resources.desktop_menu_go_to
import origo.design.generated.resources.desktop_menu_help
import origo.design.generated.resources.desktop_menu_view
import origo.design.generated.resources.desktop_theme_dark
import origo.design.generated.resources.desktop_theme_light
import origo.design.generated.resources.desktop_theme_system
import origo.design.generated.resources.profile_title
import origo.design.generated.resources.web_account
import origo.design.generated.resources.web_privacy

const val DESKTOP_ACCOUNT_TAG = "desktop-account"

/**
 * Rammen rundt et program på datamaskinen, i stedet for toppmenyen på nett: menylinja øverst med kontoknappen
 * til høyre, og innholdet under. Navnet på appen og det som er åpent, står i tittellinja til vinduet.
 *
 * [menus] er programmets egne menyer i rekkefølge; [desktopViewMenu], [desktopGoToMenu], [desktopAccountMenu] og
 * [desktopHelpMenu] er de alle programmene har. Tastene virker når vinduet sender tastetrykkene til en
 * [MenuShortcuts] med de samme menyene. [status] står til venstre for kontoknappen, for eksempel at appen er
 * frakoblet. [notice] står under menylinja, for eksempel et oppdateringsvarsel. Uten [onOpenAccount] vises ikke
 * kontoknappen.
 */
@Composable
fun DesktopShell(
    menus: List<AppMenu>,
    modifier: Modifier = Modifier,
    mac: Boolean = false,
    onOpenAccount: (() -> Unit)? = null,
    status: (@Composable () -> Unit)? = null,
    notice: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
        DesktopMenuBar(menus, mac = mac, onOpenAccount = onOpenAccount, status = status)
        notice?.invoke()
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
    }
}

/** Menylinja i [DesktopShell] alene, for et program som har sin egen ramme rundt innholdet. */
@Composable
fun DesktopMenuBar(
    menus: List<AppMenu>,
    modifier: Modifier = Modifier,
    mac: Boolean = false,
    onOpenAccount: (() -> Unit)? = null,
    status: (@Composable () -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(lerp(MaterialTheme.colorScheme.surface, primaryColor(), BarTint))
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MenuBar(menus, mac = mac)
            Spacer(Modifier.weight(1f))
            status?.invoke()
            onOpenAccount?.let {
                IconButton(onClick = it, modifier = Modifier.size(32.dp).testTag(DESKTOP_ACCOUNT_TAG)) {
                    Icon(
                        OrigoIcons.AccountFilled,
                        contentDescription = stringResource(Res.string.web_account),
                        tint = primaryColor(),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/** Hvor mye av merkevarefargen menylinja har over vanlig flate. */
private const val BarTint = 0.08f

/**
 * «Vis»: [groups] er det programmet har selv, og så temaet og språket. [darkMode] er null når temaet følger
 * systemet. Har programmet bare ett språk, står det ikke.
 */
@Composable
fun desktopViewMenu(
    darkMode: Boolean?,
    onDarkMode: (Boolean?) -> Unit,
    languages: List<WebLanguage>,
    language: WebLanguage,
    onLanguage: (WebLanguage) -> Unit,
    groups: List<List<MenuEntry>> = emptyList(),
): AppMenu {
    val themes = listOf(
        null to stringResource(Res.string.desktop_theme_system),
        false to stringResource(Res.string.desktop_theme_light),
        true to stringResource(Res.string.desktop_theme_dark),
    )
    return AppMenu(
        stringResource(Res.string.desktop_menu_view),
        groups +
            listOf(themes.map { (value, label) -> MenuEntry(label, checked = value == darkMode) { onDarkMode(value) } }) +
            listOfNotNull(
                languages.takeIf { it.size > 1 }?.map { option ->
                    MenuEntry(option.label, checked = option == language, tag = "desktop-language-${option.code}") { onLanguage(option) }
                },
            ),
    )
}

/** «Gå til»: [groups] er steder i programmet selv, og så de andre appene, som åpnes med [onOpenApp]. */
@Composable
fun desktopGoToMenu(
    onOpenApp: (OriApp) -> Unit,
    apps: List<OriApp> = OriApps.all,
    groups: List<List<MenuEntry>> = emptyList(),
): AppMenu {
    val current = LocalOriBrand.current
    val others = apps.filter { it.brand != current }.map { app ->
        val name = listOfNotNull(brandName(app.brand), app.section).joinToString(" ")
        MenuEntry(name, tag = "desktop-app-${app.brand.name}") { onOpenApp(app) }
    }
    return AppMenu(stringResource(Res.string.desktop_menu_go_to), groups + listOf(others))
}

/** «Konto»: profilen, og så [groups], for eksempel «Logg ut». */
@Composable
fun desktopAccountMenu(onOpenAccount: () -> Unit, groups: List<List<MenuEntry>> = emptyList()): AppMenu = AppMenu(
    stringResource(Res.string.desktop_menu_account),
    listOf(listOf(MenuEntry(stringResource(Res.string.profile_title), onClick = onOpenAccount))) + groups,
)

/** «Hjelp»: [help] er programmets egen hjelp, så personvernerklæringen, og så [groups], for eksempel oppdateringer. */
@Composable
fun desktopHelpMenu(
    help: List<MenuEntry>,
    onOpenPrivacy: () -> Unit,
    groups: List<List<MenuEntry>> = emptyList(),
): AppMenu = AppMenu(
    stringResource(Res.string.desktop_menu_help),
    listOf(help, listOf(MenuEntry(stringResource(Res.string.web_privacy), onClick = onOpenPrivacy))) + groups,
)
