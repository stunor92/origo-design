package no.stunor.origo.ui.web

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.AlertStripe
import no.stunor.origo.ui.components.BrandLogo
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.OriBrand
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
const val WEB_LANDING_SIGN_IN_TAG = "web-landing-sign-in"
const val WEB_LANDING_FEATURE_TAG = "web-landing-feature"

/** Fra denne bredden står punktene og innloggingen side om side, og innloggingen går opp i bildet. */
val WebLandingSideBySideMinWidth = 860.dp

/** Bredden på innholdet, som i toppmenyen og sidetittelen. */
private val WebLandingMaxWidth = 1000.dp

/** Så langt innloggingskortet går opp i bildet på bred skjerm. */
private val SignInOverlap = 200.dp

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

/**
 * Landingssiden i et verktøy på web, under [WebTopBar]: det den som ikke er logget inn ser. Øverst
 * merkevarens hovedbilde ([brandPhoto]) med logoen, [title] og [intro] i hvitt på en mørk toning, så
 * [features] som kort og innloggingen ([signIn]) i et eget kort under [signInTitle]. På bred skjerm står
 * innloggingen til høyre og går opp i bildet; på smal skjerm kommer den rett under bildet, før punktene.
 *
 * [extra] står under punktene, for det appen vil vise i tillegg (OriGo Kart viser de offentlige kartene).
 * Med [testEnvironment] står den gule «Testmiljø»-stripa over bildet, som i [WebPageHeader].
 */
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
) {
    BoxWithConstraints(modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
        val wide = maxWidth >= WebLandingSideBySideMinWidth
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            if (testEnvironment) {
                AlertStripe(stringResource(Res.string.web_test_environment), Modifier.testTag(WEB_TEST_ENVIRONMENT_TAG))
            }
            LandingHero(brand, title, intro, wide)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                val content = Modifier
                    .widthIn(max = WebLandingMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                val left: @Composable (Modifier, Int) -> Unit = { columnModifier, columns ->
                    Column(columnModifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        LandingFeatures(features, columns)
                        extra?.invoke()
                    }
                }
                if (wide) {
                    Row(content, horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                        left(Modifier.weight(1f), 2)
                        LandingSignIn(signInTitle, signIn, Modifier.width(400.dp).overlapUp(SignInOverlap))
                    }
                } else {
                    Column(content, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        LandingSignIn(signInTitle, signIn, Modifier.fillMaxWidth())
                        left(Modifier.fillMaxWidth(), 1)
                    }
                }
            }
        }
    }
}

/**
 * Bildet med teksten. Motivet står til høyre i alle hovedbildene, så bildet beskjæres fra venstre, og
 * toningen ligger der teksten står: fra venstre på bred skjerm, nedenfra på smal.
 */
@Composable
private fun LandingHero(brand: OriBrand, title: String, intro: String, wide: Boolean) {
    Box(Modifier.fillMaxWidth().height(if (wide) 360.dp else 240.dp).testTag(WEB_LANDING_HERO_TAG)) {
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
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                ) {
                    Column(Modifier.widthIn(max = 520.dp)) {
                        // På smal skjerm står logoen allerede i toppmenyen rett over.
                        if (wide) {
                            BrandLogo(
                                modifier = Modifier.height(52.dp).testTag(WEB_LANDING_LOGO_TAG),
                                brand = brand,
                                onDark = true,
                            )
                            Spacer(Modifier.height(20.dp))
                        }
                        Text(
                            text = title,
                            style = if (wide) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = intro,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
            }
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

@Composable
private fun LandingSignIn(title: String, content: @Composable () -> Unit, modifier: Modifier) {
    Surface(
        modifier.testTag(WEB_LANDING_SIGN_IN_TAG),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            content()
        }
    }
}

/** Løfter kortet [by] opp, og trekker det fra høyden, så det ikke blir stående et hull under det. */
private fun Modifier.overlapUp(by: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val dy = by.roundToPx()
    layout(placeable.width, (placeable.height - dy).coerceAtLeast(0)) { placeable.place(0, -dy) }
}
