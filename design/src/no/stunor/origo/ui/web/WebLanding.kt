package no.stunor.origo.ui.web

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.AlertStripe
import no.stunor.origo.ui.components.BrandLogo
import no.stunor.origo.ui.components.overlapUp
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.backgroundOrange
import no.stunor.origo.ui.theme.brandSurfaceColor
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.brand_photo_course
import origo.design.generated.resources.brand_photo_drive
import origo.design.generated.resources.brand_photo_maps
import origo.design.generated.resources.brand_photo_organiser
import origo.design.generated.resources.brand_photo_origo
import origo.design.generated.resources.web_test_environment

const val WEB_LANDING_HERO_TAG = "web-landing-hero"
const val WEB_LANDING_LOGO_TAG = "web-landing-logo"
/** Kortet ved siden av: innloggingen, eller det som er brukerens eget når hen er logget inn. */
const val WEB_LANDING_SIGN_IN_TAG = "web-landing-sign-in"
const val WEB_LANDING_FEATURE_TAG = "web-landing-feature"
const val WEB_LANDING_INTRO_TAG = "web-landing-intro"
const val WEB_LANDING_LINK_TAG = "web-landing-link"

/** Fra denne bredden står punktene og innloggingen side om side, og innloggingen går opp i bildet. */
val WebLandingSideBySideMinWidth = 860.dp

/** Bredden på innholdet, som i toppmenyen og sidetittelen. */
private val WebLandingMaxWidth = 1000.dp

/** Så langt kortet går opp i bildet på bred skjerm, og i det lave båndet når brukeren er logget inn. */
private val PanelOverlap = 200.dp
private val CompactPanelOverlap = 88.dp

/** En ting appen gjør: symbolet, en kort tittel og én setning. */
data class WebLandingFeature(val icon: ImageVector, val title: String, val text: String)

/**
 * Hovedbildet til en merkevare, det samme som i `brand/bilder/`: skogen for OriGo, arenaen for Arrangør,
 * kartet under arbeid for Kart, kartet med løype for Løype og arkivhylla for Filer.
 */
fun brandPhoto(brand: OriBrand): DrawableResource = when (brand) {
    OriBrand.OriGo -> Res.drawable.brand_photo_origo
    OriBrand.Organiser -> Res.drawable.brand_photo_organiser
    OriBrand.Maps -> Res.drawable.brand_photo_maps
    OriBrand.Course -> Res.drawable.brand_photo_course
    OriBrand.Drive -> Res.drawable.brand_photo_drive
}

/** En lenke i bildet, som en liten pille: appbutikkene, en nedlasting av appen. */
data class WebLandingLink(val label: String, val onClick: () -> Unit, val icon: ImageVector? = null)

/**
 * Forsiden i et verktøy på web, under [WebTopBar], den samme før og etter innlogging. Øverst merkevarens
 * hovedbilde ([brandPhoto]) med logoen, [title] og [intro] i hvitt på en mørk toning, og [links] som små
 * piller under (appbutikkene, en nedlasting). Så [features] som kort og [extra], det appen viser alle
 * (OriGo løpene i dag, OriGo Kart de offentlige kartene), og ved siden av et kort med [panelTitle] og
 * [panel]: innloggingen for den som ikke er logget inn, og ellers det som er brukerens eget (løpene,
 * klubbene). På bred skjerm står kortet til høyre og går opp i bildet; på smal skjerm kommer det rett
 * under bildet, før resten.
 *
 * Med [signedIn] har brukeren alt valgt verktøyet: bildet blir et lavt bånd med logoen og [title], uten
 * [intro], og [features] står ikke, så det appen viser kommer øverst.
 *
 * Med [backdrop] fyller noe hele flaten under bildet, som kartet over de offentlige kartene i OriGo Kart. På
 * bred skjerm står [features] da i bildet, under [links], og kortet og [extra] ligger oppå flaten, som når
 * minst ned til bunnen av vinduet og har en god del fritt under det som ligger oppå; på smal står den under
 * resten. Den får det som ligger over som innrykk: kanten til venstre for innholdet, [extra] over og kortet
 * til høyre. Gi det videre til `GeoMap(contentPadding)`, så knappene og utsnittet havner i den frie delen.
 *
 * [aside] står under kortet: det som hører til det brukeren har valgt i [extra], som lagringen og papirkurven til
 * klubben. På smal skjerm kommer det sist, etter [extra].
 *
 * Med [testEnvironment] står den gule «Testmiljø»-stripa over bildet, som i [WebPageHeader]. Er appen i beta
 * ([LocalWebBeta]), står «Beta» ved logoen i bildet.
 */
@Composable
fun WebLanding(
    title: String,
    intro: String,
    features: List<WebLandingFeature>,
    panelTitle: String,
    panel: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    brand: OriBrand = LocalOriBrand.current,
    testEnvironment: Boolean = false,
    signedIn: Boolean = false,
    links: List<WebLandingLink> = emptyList(),
    extra: (@Composable () -> Unit)? = null,
    backdrop: (@Composable (contentPadding: PaddingValues) -> Unit)? = null,
    aside: (@Composable () -> Unit)? = null,
) = LandingPage(title, intro, features, modifier, brand, testEnvironment, signedIn, links, extra, backdrop, aside) { cardModifier ->
    LandingPanel(panelTitle, panel, cardModifier)
}

/**
 * Forsiden for en som er logget inn, men som ikke har noe å vise ennå: [prompt] er et
 * [PromptCard][no.stunor.origo.ui.components.PromptCard] med det hen kan gjøre, på plassen til kortet ved siden av.
 */
@Composable
fun WebLanding(
    title: String,
    prompt: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    brand: OriBrand = LocalOriBrand.current,
    testEnvironment: Boolean = false,
    links: List<WebLandingLink> = emptyList(),
    extra: (@Composable () -> Unit)? = null,
    backdrop: (@Composable (contentPadding: PaddingValues) -> Unit)? = null,
    aside: (@Composable () -> Unit)? = null,
) = LandingPage(title, "", emptyList(), modifier, brand, testEnvironment, signedIn = true, links, extra, backdrop, aside) { cardModifier ->
    Box(cardModifier, contentAlignment = Alignment.TopCenter) { prompt() }
}

@Composable
private fun LandingPage(
    title: String,
    intro: String,
    features: List<WebLandingFeature>,
    modifier: Modifier,
    brand: OriBrand,
    testEnvironment: Boolean,
    signedIn: Boolean,
    links: List<WebLandingLink>,
    extra: (@Composable () -> Unit)?,
    backdrop: (@Composable (contentPadding: PaddingValues) -> Unit)?,
    aside: (@Composable () -> Unit)?,
    panelCard: @Composable (Modifier) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
        val wide = maxWidth >= WebLandingSideBySideMinWidth
        val density = LocalDensity.current
        val pageWidth = maxWidth
        val pageHeight = maxHeight
        // Bildet og spalta til venstre måles, så kartet bak vet hva som ligger over det.
        var topHeight by remember { mutableStateOf(0.dp) }
        var leftHeight by remember { mutableStateOf(0.dp) }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(Modifier.onSizeChanged { topHeight = with(density) { it.height.toDp() } }) {
                if (testEnvironment) {
                    AlertStripe(stringResource(Res.string.web_test_environment), Modifier.testTag(WEB_TEST_ENVIRONMENT_TAG))
                }
                LandingHero(
                    brand = brand,
                    title = title,
                    intro = intro.takeUnless { signedIn },
                    links = links,
                    // Med et bakteppe står punktene i bildet, så flaten under er fri for det.
                    features = if (signedIn || !wide || backdrop == null) emptyList() else features,
                    wide = wide,
                    compact = signedIn,
                    // Ved siden av kortet, som går opp i bildet.
                    textWidth = ((minOf(pageWidth, WebLandingMaxWidth) - 32.dp - PanelWidth - PanelGap)).coerceIn(280.dp, 560.dp),
                )
            }
            val content = Modifier
                .widthIn(max = WebLandingMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
            val shownFeatures = if (signedIn || (wide && backdrop != null)) emptyList() else features
            val left: @Composable (Modifier, Int) -> Unit = { columnModifier, columns ->
                Column(columnModifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    if (shownFeatures.isNotEmpty()) LandingFeatures(shownFeatures, columns)
                    extra?.invoke()
                }
            }
            // Først når bildet er målt: kartet bak skal ikke tilpasse utsnittet til en høyde det ikke får.
            val showBackdrop = backdrop != null && topHeight > 0.dp
            if (wide) {
                // Ned til bunnen av vinduet, og med minst [BackdropMinFree] fritt under det som ligger oppå til venstre.
                val covered = if (leftHeight > 0.dp) 24.dp + leftHeight + 24.dp else 0.dp
                val fill = if (backdrop != null) {
                    Modifier.heightIn(min = maxOf(pageHeight - topHeight, covered + BackdropMinFree))
                } else {
                    Modifier
                }
                Box(Modifier.fillMaxWidth().then(fill)) {
                    if (showBackdrop) {
                        val margin = (pageWidth - WebLandingMaxWidth).coerceAtLeast(0.dp) / 2 + 16.dp
                        Box(Modifier.matchParentSize()) {
                            backdrop(
                                PaddingValues(
                                    start = margin,
                                    top = covered,
                                    end = margin + PanelWidth + PanelGap,
                                ),
                            )
                        }
                    }
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        Row(content, horizontalArrangement = Arrangement.spacedBy(PanelGap)) {
                            left(Modifier.weight(1f).onSizeChanged { leftHeight = with(density) { it.height.toDp() } }, 2)
                            Column(Modifier.width(PanelWidth), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                                panelCard(Modifier.fillMaxWidth().overlapUp(if (signedIn) CompactPanelOverlap else PanelOverlap))
                                aside?.invoke()
                            }
                        }
                    }
                }
            } else {
                Column(content, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    panelCard(Modifier.fillMaxWidth())
                    left(Modifier.fillMaxWidth(), 1)
                    aside?.invoke()
                }
                if (showBackdrop) {
                    Box(Modifier.fillMaxWidth().height((pageHeight * 0.6f).coerceAtLeast(360.dp))) {
                        backdrop(PaddingValues(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}

private val PanelGap = 48.dp

/** Så mye av flaten bak som minst er fri under punktene, så et kart der har plass til å vise noe. */
private val BackdropMinFree = 360.dp
private val PanelWidth = 400.dp

/** Landingssiden fra 1.3, uten noe under kortet. */
@Deprecated("Bruk den med aside.", level = DeprecationLevel.HIDDEN)
@Composable
fun WebLanding(
    title: String,
    intro: String,
    features: List<WebLandingFeature>,
    panelTitle: String,
    panel: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    brand: OriBrand = LocalOriBrand.current,
    testEnvironment: Boolean = false,
    signedIn: Boolean = false,
    links: List<WebLandingLink> = emptyList(),
    extra: (@Composable () -> Unit)? = null,
    backdrop: (@Composable (contentPadding: PaddingValues) -> Unit)? = null,
) = WebLanding(
    title = title,
    intro = intro,
    features = features,
    panelTitle = panelTitle,
    panel = panel,
    modifier = modifier,
    brand = brand,
    testEnvironment = testEnvironment,
    signedIn = signedIn,
    links = links,
    extra = extra,
    backdrop = backdrop,
    aside = null,
)

/** Landingssiden fra 1.2, med innloggingen i kortet. */
@Deprecated(
    "Kortet er ikke bare for innloggingen lenger.",
    ReplaceWith("WebLanding(title, intro, features, signInTitle, signIn, modifier, brand, testEnvironment, extra = extra)"),
    level = DeprecationLevel.HIDDEN,
)
@Composable
fun WebLanding(
    title: String,
    intro: String,
    features: List<WebLandingFeature>,
    signInTitle: String,
    signIn: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    brand: OriBrand = LocalOriBrand.current,
    testEnvironment: Boolean = false,
    extra: (@Composable () -> Unit)? = null,
) = WebLanding(
    title = title,
    intro = intro,
    features = features,
    panelTitle = signInTitle,
    panel = signIn,
    modifier = modifier,
    brand = brand,
    testEnvironment = testEnvironment,
    extra = extra,
    aside = null,
)

/**
 * Bildet med teksten. Motivet står til høyre i alle hovedbildene, så bildet beskjæres fra venstre, og
 * toningen ligger der teksten står: fra venstre på bred skjerm, nedenfra på smal. [compact] er det lave
 * båndet den innloggede ser.
 */
@Composable
private fun LandingHero(
    brand: OriBrand,
    title: String,
    intro: String?,
    links: List<WebLandingLink>,
    features: List<WebLandingFeature>,
    wide: Boolean,
    compact: Boolean,
    textWidth: Dp,
) {
    val height = when {
        compact && wide -> 200.dp
        compact -> 140.dp
        wide -> 360.dp
        else -> 240.dp
    }
    // Minst [height]; med punktene blir bildet så høyt som teksten.
    Box(Modifier.fillMaxWidth().heightIn(min = height).testTag(WEB_LANDING_HERO_TAG)) {
        Image(
            painter = painterResource(brandPhoto(brand)),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
        )
        val scrim = if (wide) {
            Brush.horizontalGradient(
                0f to Color.Black.copy(alpha = 0.72f),
                0.5f to Color.Black.copy(alpha = 0.45f),
                0.85f to Color.Transparent,
            )
        } else {
            Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.25f), 1f to Color.Black.copy(alpha = 0.78f))
        }
        Box(Modifier.matchParentSize().background(scrim))
        Box(
            Modifier.fillMaxWidth().heightIn(min = height),
            contentAlignment = if (wide) Alignment.CenterStart else Alignment.BottomStart,
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier
                        .widthIn(max = WebLandingMaxWidth)
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = when {
                                compact -> 16.dp
                                features.isNotEmpty() -> 40.dp
                                else -> 24.dp
                            },
                        ),
                ) {
                    Column(Modifier.widthIn(max = if (wide && !compact) textWidth else 520.dp)) {
                        // På smal skjerm står logoen allerede i toppmenyen rett over.
                        if (wide) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BrandLogo(
                                    modifier = Modifier.height(if (compact) 40.dp else 52.dp).testTag(WEB_LANDING_LOGO_TAG),
                                    brand = brand,
                                    onDark = true,
                                )
                                if (LocalWebBeta.current) {
                                    Spacer(Modifier.width(12.dp))
                                    WebBetaPill(height = if (compact) 24.dp else 28.dp, onDark = true)
                                }
                            }
                            Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
                        }
                        Text(
                            text = title,
                            style = when {
                                compact -> MaterialTheme.typography.titleLarge
                                wide -> MaterialTheme.typography.displaySmall
                                else -> MaterialTheme.typography.headlineMedium
                            },
                            color = Color.White,
                        )
                        if (intro != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = intro,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.testTag(WEB_LANDING_INTRO_TAG),
                            )
                        }
                        if (links.isNotEmpty()) {
                            Spacer(Modifier.height(if (compact) 10.dp else 16.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                links.forEach { LandingLink(it) }
                            }
                        }
                        if (features.isNotEmpty()) {
                            Spacer(Modifier.height(28.dp))
                            HeroFeatures(features)
                        }
                    }
                }
            }
        }
    }
}

/** Punktene i bildet: symbolet, tittelen og setningen i hvitt, to og to. */
@Composable
private fun HeroFeatures(features: List<WebLandingFeature>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        features.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { HeroFeature(it, Modifier.weight(1f)) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroFeature(feature: WebLandingFeature, modifier: Modifier) {
    Row(modifier.testTag(WEB_LANDING_FEATURE_TAG), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.size(36.dp).background(Color.White.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(feature.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(feature.title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(feature.text, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
        }
    }
}

/** En pille i hvitt på toningen: lenkene skal ikke ta mer plass enn tittelen. */
@Composable
private fun LandingLink(link: WebLandingLink) {
    Surface(
        onClick = link.onClick,
        modifier = Modifier.testTag(WEB_LANDING_LINK_TAG),
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.25f),
        contentColor = Color.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
    ) {
        Row(
            Modifier.height(36.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            link.icon?.let { Icon(it, contentDescription = null, modifier = Modifier.size(18.dp)) }
            Text(link.label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun LandingFeatures(features: List<WebLandingFeature>, columns: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        features.chunked(columns).forEach { row ->
            // Like høye kort i samme rad.
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { LandingFeatureCard(it, Modifier.weight(1f).fillMaxHeight()) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun LandingFeatureCard(feature: WebLandingFeature, modifier: Modifier) {
    Surface(modifier.testTag(WEB_LANDING_FEATURE_TAG), color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(40.dp).background(primaryColor().copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(feature.icon, contentDescription = null, tint = primaryColor(), modifier = Modifier.size(22.dp))
            }
            Text(feature.title, style = MaterialTheme.typography.titleSmall)
            Text(
                feature.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Kortet ved siden av, i en dus tone av merkevarefargen så det skiller seg ut fra siden: en tydeligere tone
 * enn [brandSurfaceColor], som i lyst tema er sidens egen bunn. Radene inni, på vanlig flate, løfter seg av
 * kortet.
 */
@Composable
private fun LandingPanel(title: String, content: @Composable () -> Unit, modifier: Modifier) {
    Surface(
        modifier.testTag(WEB_LANDING_SIGN_IN_TAG),
        color = lerp(brandSurfaceColor(), primaryColor(), PanelTint),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, primaryColor().copy(alpha = 0.25f)),
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = backgroundOrange(),
                modifier = Modifier.fillMaxWidth(),
            )
            content()
        }
    }
}

/** Hvor mye av merkevarefargen kortet har over den tonede flaten. */
private const val PanelTint = 0.14f
