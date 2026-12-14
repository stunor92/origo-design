package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.BrandLogoShapes.CAP_HEIGHT
import no.stunor.origo.ui.components.BrandLogoShapes.DESCENT
import no.stunor.origo.ui.components.BrandLogoShapes.PRODUCT_FONT_SIZE
import no.stunor.origo.ui.components.BrandLogoShapes.PRODUCT_START
import no.stunor.origo.ui.components.BrandLogoShapes.WORDMARK_WIDTH
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.LocalOriGoDarkTheme
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.palette
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.brand_product_course
import origo.design.generated.resources.brand_product_drive
import origo.design.generated.resources.brand_product_map
import origo.design.generated.resources.brand_product_organiser
import origo.design.generated.resources.origo_grotesk
import kotlin.math.min
import kotlin.math.roundToInt

/** Hvilken del av logoen: hele ordmerket («ORIGO» og produktnavnet) eller kompass-O-en alene. */
enum class BrandLogoKind { Wordmark, Mark }

/** Produktnavnet til [brand] på brukerens språk («Kart», «Arrangør», «Maps» …). OriGo har ingen. */
@Composable
fun brandProductName(brand: OriBrand = LocalOriBrand.current): String? = when (brand) {
    OriBrand.OriGo -> null
    OriBrand.OriOrganiser -> stringResource(Res.string.brand_product_organiser)
    OriBrand.OriMap -> stringResource(Res.string.brand_product_map)
    OriBrand.OriDrive -> stringResource(Res.string.brand_product_drive)
    OriBrand.OriCourse -> stringResource(Res.string.brand_product_course)
}

/** Hele navnet til [brand] på brukerens språk: «OriGo», «OriGo Kart», «OriGo Maps» … */
@Composable
fun brandName(brand: OriBrand = LocalOriBrand.current): String =
    brandProductName(brand)?.let { "OriGo $it" } ?: "OriGo"

/**
 * Logoen til [brand], tegnet her: «ORIGO» med kompassmerket som første O, og produktnavnet etter i OriGo
 * Grotesk, på brukerens språk. I OriGo er «GO» oransje; i de andre er «ORIGO» ensfarget og produktnavnet
 * står i merkefargen, eller i hvitt på mørk bunn. Nålen har alltid merkefargen.
 *
 * Gi den en høyde, som `Modifier.height(32.dp)`, så blir bredden det ordmerket trenger. Høyden rommer
 * versalene og de nedre lengdene i produktnavnet (g, p, y), så «ORIGO» står i den øvre delen. Logoen er
 * beskåret til selve merket: gi den frisone i oppsettet, minst høyden på O-en rundt. Under 90 dp bredde leses
 * ikke ordmerket, bruk da [BrandLogoKind.Mark], som er kvadratisk.
 *
 * [onDark] gjelder flaten logoen står på, som i mørkt tema er mørk. På foto: `onDark = true`.
 * [monochrome] skriver også produktnavnet og «GO» i svart eller hvitt, for trykk og flater der merkefargen
 * ikke passer; nålen beholder merkefargen.
 */
@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    brand: OriBrand = LocalOriBrand.current,
    kind: BrandLogoKind = BrandLogoKind.Wordmark,
    onDark: Boolean = LocalOriGoDarkTheme.current,
    monochrome: Boolean = false,
    contentDescription: String? = brandName(brand),
) {
    val product = if (kind == BrandLogoKind.Wordmark) brandProductName(brand) else null
    val fontFamily = FontFamily(Font(Res.font.origo_grotesk))
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val ink = if (onDark) Color.White else LogoInk
    val logo = brand.palette.logo
    val goColor = if (brand == OriBrand.OriGo && !monochrome) logo else ink
    val productColor = if (monochrome || onDark) ink else logo
    val productStyle = { px: Float -> TextStyle(fontFamily = fontFamily, fontSize = with(density) { px.toSp() }, color = productColor) }

    // Bredden i logoens enheter (versalhøyden er CAP_HEIGHT): produktnavnet måles i en fast størrelse.
    val unitsWide = when {
        kind == BrandLogoKind.Mark -> CAP_HEIGHT
        product == null -> WORDMARK_WIDTH
        else -> PRODUCT_START + measurer.measure(product, productStyle(MEASURE_PX)).size.width * PRODUCT_FONT_SIZE / MEASURE_PX
    }
    val unitsHigh = if (kind == BrandLogoKind.Mark) CAP_HEIGHT else CAP_HEIGHT + DESCENT
    val aspect = unitsWide / unitsHigh

    Layout(
        content = {},
        modifier = modifier
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                    role = Role.Image
                }
            }
            .drawWithCache {
                val s = min(size.height / unitsHigh, size.width / unitsWide)
                val left = (size.width - unitsWide * s) / 2
                val top = (size.height - unitsHigh * s) / 2
                val text = product?.let { measurer.measure(it, productStyle(PRODUCT_FONT_SIZE * s)) }
                onDrawBehind {
                    translate(left, top) {
                        scale(s, s, pivot = Offset.Zero) {
                            drawPath(LogoPaths.ring, ink)
                            if (kind == BrandLogoKind.Wordmark) {
                                drawPath(LogoPaths.ri, ink)
                                drawPath(LogoPaths.go, goColor)
                            }
                            drawPath(LogoPaths.needleWhite, Color.White)
                            drawPath(LogoPaths.needleTinted, logo)
                        }
                        if (text != null) {
                            drawText(text, topLeft = Offset(PRODUCT_START * s, CAP_HEIGHT * s - text.firstBaseline))
                        }
                    }
                }
            },
    ) { _, constraints ->
        val default = with(Density(density.density)) { DEFAULT_HEIGHT.dp.toPx() }
        var height = when {
            constraints.hasFixedHeight -> constraints.maxHeight.toFloat()
            constraints.hasFixedWidth -> constraints.maxWidth / aspect
            constraints.hasBoundedHeight -> min(default, constraints.maxHeight.toFloat())
            else -> default
        }
        if (constraints.hasBoundedWidth && height * aspect > constraints.maxWidth) height = constraints.maxWidth / aspect
        layout(constraints.constrainWidth((height * aspect).roundToInt()), constraints.constrainHeight(height.roundToInt())) {}
    }
}

private const val MEASURE_PX = 100f
private const val DEFAULT_HEIGHT = 32
private val LogoInk = Color(0xFF111111)

/** Stiene fra [BrandLogoShapes], lest én gang. */
private object LogoPaths {
    val ring = parse(BrandLogoShapes.RING)
    val ri = parse(BrandLogoShapes.RI)
    val go = parse(BrandLogoShapes.GO)
    val needleTinted = parse(BrandLogoShapes.NEEDLE_TINTED)
    val needleWhite = parse(BrandLogoShapes.NEEDLE_WHITE)

    private fun parse(d: String): Path = PathParser().parsePathString(d).toPath().apply { fillType = PathFillType.EvenOdd }
}
