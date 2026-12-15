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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.AlertStripe
import no.stunor.origo.ui.components.BrandLogo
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
 * Med [testEnvironment] står den gule «Testmiljø»-stripa over bildet, som i [WebPageHeader].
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
) {
    BoxWithConstraints(modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
        val wide = maxWidth >= WebLandingSideBySideMinWidth
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            if (testEnvironment) {
                AlertStripe(stringResource(Res.string.web_test_environment), Modifier.testTag(WEB_TEST_ENVIRONMENT_TAG))
            }
            LandingHero(brand, title, intro.takeUnless { signedIn }, links, wide, compact = signedIn)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                val content = Modifier
                    .widthIn(max = WebLandingMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                val shownFeatures = if (signedIn) emptyList() else features
                val left: @Composable (Modifier, Int) -> Unit = { columnModifier, columns ->
                    Column(columnModifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        if (shownFeatures.isNotEmpty()) LandingFeatures(shownFeatures, columns)
                        extra?.invoke()
                    }
                }
                if (wide) {
                    Row(content, horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                        left(Modifier.weight(1f), 2)
                        LandingPanel(
                            panelTitle,
                            panel,
                            Modifier.width(400.dp).overlapUp(if (signedIn) CompactPanelOverlap else PanelOverlap),
                        )
                    }
                } else {
                    Column(content, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        LandingPanel(panelTitle, panel, Modifier.fillMaxWidth())
                        left(Modifier.fillMaxWidth(), 1)
                    }
                }
            }
        }
    }
}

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
    wide: Boolean,
    compact: Boolean,
) {
    val height = when {
        compact && wide -> 200.dp
        compact -> 140.dp
        wide -> 360.dp
        else -> 240.dp
    }
    Box(Modifier.fillMaxWidth().height(height).testTag(WEB_LANDING_HERO_TAG)) {
        Image(
            painter = painterResource(brandPhoto(brand)),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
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
        Box(Modifier.fillMaxSize().background(scrim))
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = if (wide) Alignment.CenterStart else Alignment.BottomStart,
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier
                        .widthIn(max = WebLandingMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = if (compact) 16.dp else 24.dp),
                ) {
                    Column(Modifier.widthIn(max = 520.dp)) {
                        // På smal skjerm står logoen allerede i toppmenyen rett over.
                        if (wide) {
                            BrandLogo(
                                modifier = Modifier.height(if (compact) 40.dp else 52.dp).testTag(WEB_LANDING_LOGO_TAG),
                                brand = brand,
                                onDark = true,
                            )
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
                    }
                }
            }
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

/** Løfter kortet [by] opp, og trekker det fra høyden, så det ikke blir stående et hull under det. */
private fun Modifier.overlapUp(by: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val dy = by.roundToPx()
    layout(placeable.width, (placeable.height - dy).coerceAtLeast(0)) { placeable.place(0, -dy) }
}
