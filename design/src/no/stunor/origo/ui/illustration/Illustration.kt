package no.stunor.origo.ui.illustration

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.stunor.origo.ui.components.rememberReducedMotion
import no.stunor.origo.ui.theme.alertColor
import no.stunor.origo.ui.theme.courseOverprintColor
import no.stunor.origo.ui.theme.primaryColor
import no.stunor.origo.ui.theme.resultColor
import no.stunor.origo.ui.theme.successColor
import no.stunor.origo.ui.theme.weatherColor

/**
 * Tegningene i designsystemet: små, animerte scener i appens farger, på en flate på 300 × 160. Hver har en
 * stabil [id] som en app kan sende videre, for eksempel fra Swift til Kotlin, og lese tilbake med [fromId].
 *
 * En tegning tar ingen data fra appen. Den viser et motiv, og teksten ved siden av sier hva det betyr.
 */
enum class OrigoIllustration(val id: String) {
    /** Tre personkort glir inn fra et påmeldingssystem. */
    Entries("entries"),

    /** En løype tegnes i overtrykk på et kart, post for post. */
    Courses("courses"),

    /** Klasselapper flyr fra en klasseliste og fester seg på hver sin løype. */
    ClassesAndCourses("classes-and-courses"),

    /** En løype deler seg i variantene AB, BA og AC, hver med sitt startnummer. */
    Forking("forking"),

    /** En klokke går, og løperne bytter plass når startlista trekkes. */
    StartTimes("start-times"),

    /** Mynter og sedler som regner ned. Går i ett uten å falme ut. */
    Fees("fees"),

    /** Et stativ med leiebrikker, og én brikke som går fra kroken til hånda til en løper. */
    RentalCards("rental-cards"),

    /** Tre personer i vester. */
    Officials("officials"),

    /** En startliste sendes til telefonene, og en bjelle ringer. */
    Publish("publish"),

    /** Dag 1 og dag 2 legges sammen til en totaltid. */
    Overall("overall"),

    /** Et lagnummer deler seg i etapper, hver med sin variant. */
    RelayNumbers("relay-numbers"),

    /** Løpere stiller seg på startstreken, og flagget går. */
    MassStart("mass-start"),

    /** Løpere går fra start én etter én, når de er klare. */
    FreeStart("free-start"),

    /** Et ark med tekst og kart, og en blyant som skriver på det. */
    Invitation("invitation"),

    /** Et kart og et ark i en mappe. */
    FilesAndMaps("files-and-maps"),

    /** Tre startnumre legges ut. */
    StartNumbers("start-numbers"),

    /** En liste krysses av, og målflagget går. */
    CloseRace("close-race"),

    /** Linjene på et ark legges sammen, med mynter ved siden av. */
    Settlement("settlement"),

    /** Tre o-kart legges ut, og det øverste velges. */
    Maps("maps"),

    /** En faktura med linjer og en sum, og et godkjent segl over hjørnet. */
    Licence("licence"),
    ;

    companion object {
        /** Tegningen med [id], eller null for en id ingen tegning har. */
        fun fromId(id: String): OrigoIllustration? = entries.firstOrNull { it.id == id }
    }
}

/**
 * Bryteren skjermbilder og tester slår av, så en tegning aldri beveger seg der det ikke er noen til å se
 * på den.
 */
object IllustrationMotion {
    var enabled: Boolean = true
}

/** Om omgivelsene tillater bevegelse. Av som standard: skjermen som viser tegningen stort, slår det på. */
val LocalIllustrationMotion = staticCompositionLocalOf { false }

/** Om tegningen går i løkke akkurat nå. Satt på noden med testtaggen `illustration-<id>`, så en app kan teste det. */
val IllustrationAnimatingKey = SemanticsPropertyKey<Boolean>("IllustrationAnimating")
private var SemanticsPropertyReceiver.illustrationAnimating by IllustrationAnimatingKey

/** Tegneflaten i logiske enheter. */
internal const val IllustrationWidth = 300f
internal const val IllustrationHeight = 160f

/**
 * En tegning fra [OrigoIllustration] i appens farger, 300 × 160 i forhold. Den går i løkke når [animated],
 * omgivelsene ([LocalIllustrationMotion]) og systemets innstilling for redusert bevegelse tillater det, og
 * står ellers på [IllustrationPoster], der alt er kommet inn. [framed] gir den en avrundet bakgrunn.
 *
 * Tegningen er pynt: den har ingen `contentDescription`, så teksten ved siden av må si det samme.
 * Testtaggen er `illustration-<id>`.
 */
@Composable
fun Illustration(
    illustration: OrigoIllustration,
    animated: Boolean,
    modifier: Modifier = Modifier,
    framed: Boolean = true,
) {
    val reducedMotion = rememberReducedMotion()
    val moving = animated && LocalIllustrationMotion.current && IllustrationMotion.enabled && !reducedMotion
    val palette = rememberIllustrationPalette()
    val measurer = rememberTextMeasurer(cacheSize = 32)
    // Bare den animerte grenen eier en klokke; en stillestående tegning ber aldri om nye bilder.
    val progress: State<Float> = if (moving) {
        rememberInfiniteTransition(label = "illustration").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(IllustrationLoopMillis, easing = LinearEasing)),
            label = "illustration-progress",
        )
    } else {
        remember { mutableFloatStateOf(IllustrationPoster) }
    }
    val shape = RoundedCornerShape(16.dp)
    Canvas(
        modifier = modifier
            .aspectRatio(IllustrationWidth / IllustrationHeight)
            .then(if (framed) Modifier.clip(shape).background(palette.paper, shape) else Modifier.clipToBounds())
            .clearAndSetSemantics {
                testTag = "illustration-${illustration.id}"
                illustrationAnimating = moving
            },
    ) {
        val p = progress.value
        val unit = size.width / IllustrationWidth
        withTransform({ scale(unit, unit, pivot = Offset.Zero) }) {
            IllustrationScope(this, p, palette, measurer).drawIllustration(illustration)
        }
    }
}

private fun IllustrationScope.drawIllustration(illustration: OrigoIllustration) =
    group(alpha = if (fadesWithLoop(illustration)) loopFade(p) else 1f) {
        when (illustration) {
            OrigoIllustration.Entries -> drawEntries()
            OrigoIllustration.Courses -> drawCourses()
            OrigoIllustration.ClassesAndCourses -> drawClassesAndCourses()
            OrigoIllustration.Forking -> drawForking()
            OrigoIllustration.StartTimes -> drawStartTimes()
            OrigoIllustration.Fees -> drawFees()
            OrigoIllustration.RentalCards -> drawRentalCards()
            OrigoIllustration.Officials -> drawOfficials()
            OrigoIllustration.Publish -> drawPublish()
            OrigoIllustration.Overall -> drawOverall()
            OrigoIllustration.RelayNumbers -> drawRelayNumbers()
            OrigoIllustration.MassStart -> drawMassStart()
            OrigoIllustration.FreeStart -> drawFreeStart()
            OrigoIllustration.Invitation -> drawInvitation()
            OrigoIllustration.FilesAndMaps -> drawFilesAndMaps()
            OrigoIllustration.StartNumbers -> drawStartNumbers()
            OrigoIllustration.CloseRace -> drawCloseRace()
            OrigoIllustration.Settlement -> drawSettlement()
            OrigoIllustration.Maps -> drawMaps()
            OrigoIllustration.Licence -> drawLicence()
        }
    }

// --- Paletten -------------------------------------------------------------------------------------

/** Skissenes farger, oversatt til temaet. Ingen literaler: alt følger lyst og mørkt tema. */
internal class IllustrationPalette(
    /** Bakgrunnen bak tegningen. */
    val paper: Color,
    val card: Color,
    val cardEdge: Color,
    val ink: Color,
    /** Navnestreken på et kort, og tekst som er svakere enn blekket. */
    val nameLine: Color,
    /** Klubbstreken, stiplede linjer og strekene på et ark. */
    val faintLine: Color,
    val orange: Color,
    val onOrange: Color,
    /** Viseren og flagget. */
    val red: Color,
    val overprint: Color,
    val openArea: Color,
    val contour: Color,
    val grass: Color,
    val water: Color,
    val bell: Color,
    /** Myntene i avgiftstegningen, med kant og ring i [orange]. */
    val coin: Color,
    /** Sedlene i avgiftstegningen, og merkene på dem ([onBanknote]). */
    val banknote: Color,
    val onBanknote: Color,
    /** Vestene funksjonærene og løperne har på seg. Personene selv er [person]. */
    val vests: List<Color>,
    val person: Color,
) {
    /** Avatarfeltet og radene i startlista. */
    val orangeTint: Color get() = orange.copy(alpha = 0.15f)
}

/**
 * Bakgrunnen bak en tegning, den samme som `framed` gir. For en app som legger tegningen på sin egen flate,
 * som et lite merke ved et navn.
 */
@Composable
fun illustrationPaperColor(): Color = MaterialTheme.colorScheme.surfaceContainerLow

@Composable
internal fun rememberIllustrationPalette(): IllustrationPalette {
    val scheme = MaterialTheme.colorScheme
    val orange = primaryColor()
    val alert = alertColor()
    val result = resultColor()
    val overprint = courseOverprintColor()
    val success = successColor()
    val water = weatherColor()
    return remember(scheme, orange, alert, result, overprint, success, water) {
        illustrationPalette(scheme, orange, alert, result, overprint, success, water)
    }
}

private fun illustrationPalette(
    scheme: ColorScheme,
    orange: Color,
    alert: Color,
    result: Color,
    overprint: Color,
    success: Color,
    water: Color,
) = IllustrationPalette(
    // Samme som illustrationPaperColor().
    paper = scheme.surfaceContainerLow,
    card = scheme.surface,
    cardEdge = scheme.outlineVariant,
    ink = scheme.onSurface,
    nameLine = scheme.onSurfaceVariant,
    faintLine = scheme.outline,
    orange = orange,
    onOrange = scheme.surface,
    red = scheme.primary,
    overprint = overprint,
    openArea = alert.copy(alpha = 0.35f),
    contour = orange.copy(alpha = 0.5f),
    grass = success.copy(alpha = 0.3f),
    water = water.copy(alpha = 0.45f),
    bell = alert,
    coin = alert,
    banknote = success,
    onBanknote = scheme.surface,
    vests = listOf(orange, alert, result),
    person = scheme.onSurfaceVariant,
)

// --- Bevegelsen -----------------------------------------------------------------------------------

/** Bjella og flagget: stille, så et dempet slag i 0.6–0.8 (±14°). Står stille på plakatbildet. */
internal fun ringDegrees(progress: Float): Float {
    val at = floatArrayOf(0.6f, 0.65f, 0.7f, 0.75f, 0.8f)
    val degrees = floatArrayOf(0f, 14f, -14f, 8f, 0f)
    if (progress <= at.first() || progress >= at.last()) return 0f
    val i = at.indexOfLast { it <= progress }
    val t = (progress - at[i]) / (at[i + 1] - at[i])
    return degrees[i] + (degrees[i + 1] - degrees[i]) * t
}

/** Klokkeviseren går én runde per løkke og står på klokka to på plakatbildet. */
internal fun clockHandDegrees(progress: Float): Float =
    (60f + 360f * (progress - IllustrationPoster)).mod(360f)

/**
 * Hvor langt navnestrekene i rad 1 og 2 i startlista har byttet plass: fram i 0.15–0.35, tilbake i
 * 0.85–1. Tidene og startnumrene står i rekkefølge, så lista leses riktig på plakatbildet.
 */
internal fun rowSwap(progress: Float): Float = when {
    progress < 0.15f -> 0f
    progress < 0.35f -> FastOutSlowInEasing.transform((progress - 0.15f) / 0.2f)
    progress < 0.85f -> 1f
    else -> 1f - FastOutSlowInEasing.transform(((progress - 0.85f) / 0.15f).coerceAtMost(1f))
}

// --- Tegneverktøyet -------------------------------------------------------------------------------

/** En [DrawScope] i tegneflatens enheter, med fasen [p], paletten og tekstmåleren. */
internal class IllustrationScope(
    scope: DrawScope,
    val p: Float,
    val colors: IllustrationPalette,
    private val measurer: TextMeasurer,
) : DrawScope by scope {

    fun a(start: Float, duration: Float = 0.12f): Float = appear(p, start, duration)

    fun pop(start: Float): Float = popScale(p, start)

    /**
     * Tegner [block] flyttet, rotert og skalert om [pivot], med [alpha] over det hele. Skjult når
     * [alpha] eller [scale] er 0, så et element som ikke har kommet inn ennå, ikke koster noe.
     */
    inline fun group(
        alpha: Float = 1f,
        dx: Float = 0f,
        dy: Float = 0f,
        scale: Float = 1f,
        pivot: Offset = Offset.Zero,
        degrees: Float = 0f,
        block: () -> Unit,
    ) {
        if (alpha <= 0f || scale <= 0f) return
        val layered = alpha < 1f
        if (layered) {
            drawContext.canvas.saveLayer(
                Rect(-IllustrationWidth, -IllustrationHeight, 2 * IllustrationWidth, 2 * IllustrationHeight),
                Paint().apply { this.alpha = alpha },
            )
        }
        withTransform({
            translate(dx, dy)
            if (degrees != 0f) rotate(degrees, pivot)
            if (scale != 1f) scale(scale, scale, pivot)
        }) { block() }
        if (layered) drawContext.canvas.restore()
    }

    fun box(x: Float, y: Float, w: Float, h: Float, r: Float, fill: Color) =
        drawRoundRect(fill, Offset(x, y), Size(w, h), CornerRadius(r))

    /** Et kort: fylt, med en kant innenfor. */
    fun card(x: Float, y: Float, w: Float, h: Float, r: Float, fill: Color, edge: Color, edgeWidth: Float = 1.5f) {
        box(x, y, w, h, r, fill)
        drawRoundRect(edge, Offset(x, y), Size(w, h), CornerRadius(r), style = Stroke(edgeWidth))
    }

    fun dashed(from: Offset, to: Offset, color: Color, width: Float = 2f, dash: Float = 4f, gap: Float = 4f) =
        drawLine(color, from, to, width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap)))

    /** De første [fraction] av [path], til streken er tegnet ferdig. */
    fun partialStroke(path: Path, fraction: Float, color: Color, width: Float) {
        if (fraction <= 0f) return
        if (fraction >= 1f) {
            drawPath(path, color, style = Stroke(width))
            return
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        val part = Path()
        measure.getSegment(0f, measure.length * fraction, part, true)
        drawPath(part, color, style = Stroke(width))
    }

    fun roundStroke(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    /**
     * [text] med sentrum av versalene på [y]. [x] er midten, eller venstre kant når [start]. Teksten
     * måles med skriftskala 1: den er en del av tegningen og skal ikke vokse ut av den.
     */
    fun label(
        text: AnnotatedString,
        x: Float,
        y: Float,
        size: Float,
        color: Color,
        weight: FontWeight = FontWeight.Bold,
        start: Boolean = false,
    ) {
        val layout = measurer.measure(
            text = text,
            style = TextStyle(color = color, fontSize = size.sp, fontWeight = weight),
            softWrap = false,
            maxLines = 1,
            density = UnitDensity,
        )
        val left = if (start) x else x - layout.size.width / 2f
        val top = y - (layout.firstBaseline - CapHeight * size)
        drawText(layout, topLeft = Offset(left, top))
    }

    fun label(
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Color,
        weight: FontWeight = FontWeight.Bold,
        start: Boolean = false,
    ) = label(AnnotatedString(text), x, y, size, color, weight, start)
}

private val UnitDensity = Density(density = 1f, fontScale = 1f)

/** Halve versalhøyden som andel av skriftstørrelsen, så tall og bokstaver sentreres der de står. */
private const val CapHeight = 0.36f

internal fun svgPath(d: String): Path = addPathNodes(d).toPath()

/** Stiene i et `OrigoIcons`-ikon, i den rekkefølgen ikonet er bygget. */
internal fun iconPaths(icon: ImageVector): List<Path> =
    icon.root.filterIsInstance<VectorPath>().map { it.pathData.toPath() }

/** Brikka fra `OrigoIcons.Chip` del for del: reimene og kroppen, de to bølgene, og prikken. */
internal class ChipParts(val body: List<Path>, val waves: List<Path>, val dot: Path)

internal fun chipParts(icon: ImageVector): ChipParts {
    val paths = iconPaths(icon)
    return ChipParts(body = paths.subList(0, 3), waves = paths.subList(3, 5), dot = paths.last())
}
