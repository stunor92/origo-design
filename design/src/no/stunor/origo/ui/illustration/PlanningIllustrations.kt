package no.stunor.origo.ui.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import no.stunor.origo.ui.components.ControlMarkerShape
import no.stunor.origo.ui.components.drawControlSymbol

// Planleggingen: påmeldinger, løyper, klasser og løyper, gafling og starttider.
// Koordinatene er skissenes, i en flate på 300 × 160.

private object PlanningPaths {
    val cloud by lazy { svgPath("M18 52 H62 a18 18 0 0 0 0 -36 a24 24 0 0 0 -46 6 a15 15 0 0 0 2 30z") }
    val syncArrows by lazy { svgPath("M32 34 h20 l-6 -6 M52 40 h-20 l6 6") }
    val shoulders by lazy { svgPath("M12 32 a10 9 0 0 1 20 0z") }
    val openArea by lazy { svgPath("M0 115 C60 95 90 135 160 113 S260 85 300 105 V160 H0Z") }
    val contours by lazy {
        listOf(
            svgPath("M30 22 C80 12 120 52 100 82 S40 92 30 22Z"),
            svgPath("M160 36 C200 26 240 66 220 91 S150 86 160 36Z"),
        )
    }
    val forks by lazy {
        listOf(
            svgPath("M80 80 C110 80 120 34 160 34 L200 34"),
            svgPath("M80 80 L200 80"),
            svgPath("M80 80 C110 80 120 126 160 126 L200 126"),
        )
    }
}

private const val CourseStroke = 2.4f

/** Påmeldinger: tre personkort glir inn fra et påmeldingssystem (skya). */
internal fun IllustrationScope.drawEntries() {
    group(dx = 20f, dy = 52f) {
        drawPath(PlanningPaths.cloud, colors.card)
        drawPath(PlanningPaths.cloud, colors.orange, style = roundStroke(5f))
        drawPath(PlanningPaths.syncArrows, colors.orange, style = roundStroke(3.5f))
    }
    dashed(Offset(108f, 80f), Offset(136f, 80f), colors.faintLine)
    val people = listOf(Triple("H21", 60f, 40f), Triple("D16", 52f, 46f), Triple("D21", 64f, 36f))
    people.forEachIndexed { i, (className, nameWidth, clubWidth) ->
        val shown = a(0.1f * i)
        group(alpha = shown, dx = 146f - 90f * (1f - shown), dy = 14f + 46f * i) {
            card(0f, 0f, 132f, 40f, 7f, colors.card, colors.cardEdge)
            box(8f, 6f, 28f, 28f, 5f, colors.orangeTint)
            drawCircle(colors.orange, 5.5f, Offset(22f, 16f))
            drawPath(PlanningPaths.shoulders, colors.orange)
            box(44f, 11f, nameWidth, 6f, 3f, colors.nameLine)
            box(44f, 23f, clubWidth, 5f, 2.5f, colors.faintLine)
            box(104f, 20f, 20f, 12f, 6f, colors.orange)
            label(className, 114f, 26f, 7f, colors.onOrange)
        }
    }
}

/** Løyper: løypa tegnes i overtrykk på et kart, post for post. */
internal fun IllustrationScope.drawCourses() {
    drawPath(PlanningPaths.openArea, colors.openArea)
    PlanningPaths.contours.forEach { drawPath(it, colors.contour, style = Stroke(1.4f)) }
    controlSymbol(ControlMarkerShape.Triangle, Offset(52f, 122f), 12f, pop(0f))
    leg(Offset(56f, 118f), Offset(95f, 70f), a(0.06f))
    controlSymbol(ControlMarkerShape.Ring, Offset(102f, 62f), RingRadius, pop(0.12f))
    leg(Offset(112f, 60f), Offset(180f, 50f), a(0.18f))
    controlSymbol(ControlMarkerShape.Ring, Offset(190f, 48f), RingRadius, pop(0.24f))
    leg(Offset(194f, 58f), Offset(226f, 108f), a(0.30f))
    controlSymbol(ControlMarkerShape.DoubleRing, Offset(232f, 118f), 12f, pop(0.36f))
}

/** `drawControlSymbol` tegner ringen på 0.85 av radien; skissens post har radius 10. */
private const val RingRadius = 10f / 0.85f

private fun IllustrationScope.controlSymbol(shape: ControlMarkerShape, center: Offset, radius: Float, scale: Float) =
    group(scale = scale, pivot = center) { drawControlSymbol(shape, center, colors.overprint, CourseStroke, radius) }

private fun IllustrationScope.leg(from: Offset, to: Offset, drawn: Float) {
    if (drawn > 0f) drawLine(colors.overprint, from, lerp(from, to, drawn), CourseStroke)
}

/**
 * Klasser og løyper: klasselappene flyr fra klasselista til venstre og fester seg på hver sin løype.
 * Lista blir stående med en blek plass der lappen satt, så den venstre halvdelen ikke er tom når
 * tegningen står stille.
 */
internal fun IllustrationScope.drawClassesAndCourses() {
    card(16f, 12f, 120f, 136f, 8f, colors.card, colors.cardEdge)
    listOf("A", "B", "C").forEachIndexed { i, course ->
        val y = 22f + 46f * i
        val middle = y + 17f
        // Klasselista: plassen der lappen satt, og navnelinja ved siden av.
        box(26f, y + 6f, 44f, 22f, 11f, colors.orangeTint)
        box(78f, y + 14f, 46f, 6f, 3f, colors.faintLine)
        card(180f, y, 96f, 34f, 8f, colors.card, colors.overprint, 2f)
        drawControlSymbol(ControlMarkerShape.Triangle, Offset(208f, middle + 1f), colors.overprint, 1.8f, 6f)
        drawLine(colors.overprint, Offset(215f, middle), Offset(224f, middle), 1.8f)
        drawControlSymbol(ControlMarkerShape.Ring, Offset(231f, middle), colors.overprint, 1.8f, 6f / 0.85f)
        label(course, 256f, middle, 15f, colors.overprint, FontWeight.ExtraBold)
    }
    listOf("H21", "D16", "D10").forEachIndexed { i, className ->
        val start = 0.12f * i
        val flown = a(start, duration = 0.3f)
        val y = 22f + 46f * i
        group(
            alpha = a(start, duration = 0.05f),
            dx = 26f + 124f * flown,
            dy = y + 6f - 6f * flown,
            scale = 0.9f + 0.1f * flown,
            pivot = Offset(22f, 11f),
        ) {
            box(0f, 0f, 44f, 22f, 11f, colors.orange)
            label(className, 22f, 11f, 11f, colors.onOrange)
        }
    }
}

/** Gafling: løypa deler seg i AB, BA og AC, og hver variant får sitt startnummer. */
internal fun IllustrationScope.drawForking() {
    drawLine(colors.overprint, Offset(30f, 80f), Offset(80f, 80f), CourseStroke)
    PlanningPaths.forks.forEachIndexed { i, fork -> partialStroke(fork, a(0.06f * i), colors.overprint, CourseStroke) }
    drawCircle(colors.overprint, 8f, Offset(80f, 80f), style = Stroke(CourseStroke))
    label("AB", 116f, 24f, 11f, colors.overprint, start = true)
    label("BA", 130f, 70f, 11f, colors.overprint, start = true)
    label("AC", 116f, 142f, 11f, colors.overprint, start = true)
    listOf("101", "102", "103").forEachIndexed { i, number ->
        val y = 16f + 46f * i
        group(scale = pop(0.2f + 0.06f * i), pivot = Offset(244f, y + 18f)) {
            bibPlate(212f, y, 64f, 36f, number, corner = 5f, edge = 2f, hole = 2f, inset = 7f, size = 15f)
        }
    }
}

/** Et startnummer: hvit lapp med blekkant, et hull i hvert hjørne og «#» i oransje foran nummeret. */
internal fun IllustrationScope.bibPlate(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    number: String,
    corner: Float,
    edge: Float,
    hole: Float,
    inset: Float,
    size: Float,
) {
    card(x, y, w, h, corner, colors.card, colors.ink, edge)
    for (hx in listOf(x + inset, x + w - inset)) for (hy in listOf(y + inset, y + h - inset)) {
        drawCircle(colors.ink, hole, Offset(hx, hy))
    }
    label(bibNumber(number, colors.orange, colors.ink), x + w / 2f, y + h / 2f, size, colors.ink, FontWeight.ExtraBold)
}

internal fun bibNumber(number: String, hash: Color, ink: Color): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = hash)) { append("#") }
    withStyle(SpanStyle(color = ink)) { append(number) }
}

/** Starttider: klokka går, og løperne bytter plass når startlista trekkes. */
internal fun IllustrationScope.drawStartTimes() {
    val clock = Offset(66f, 80f)
    drawCircle(colors.card, 46f, clock)
    drawCircle(colors.ink, 46f, clock, style = Stroke(3f))
    box(clock.x - 1.5f, clock.y - 42f, 3f, 8f, 0f, colors.ink)
    box(clock.x - 1.5f, clock.y + 34f, 3f, 8f, 0f, colors.ink)
    box(clock.x + 34f, clock.y - 1.5f, 8f, 3f, 0f, colors.ink)
    box(clock.x - 42f, clock.y - 1.5f, 8f, 3f, 0f, colors.ink)
    group(degrees = clockHandDegrees(p), pivot = clock) {
        drawLine(colors.red, clock, Offset(clock.x, clock.y - 34f), 3f, cap = StrokeCap.Round)
    }
    drawCircle(colors.red, 4f, clock)

    // Tidene og startnumrene står i rekkefølge; det er løperne (navnestrekene) som bytter plass.
    val swap = rowSwap(p)
    val rows = listOf(Triple("10:00", 38f, "101"), Triple("10:02", 30f, "102"), Triple("10:04", 34f, "103"))
    rows.forEachIndexed { i, (time, nameWidth, number) ->
        val nameShift = when (i) {
            0 -> 36f * swap
            1 -> -36f * swap
            else -> 0f
        }
        group(dx = 150f, dy = 26f + 36f * i) {
            box(0f, 0f, 128f, 30f, 7f, colors.orangeTint)
            label(time, 10f, 15f, 12f, colors.ink, FontWeight.Medium, start = true)
            box(48f, 12f + nameShift, nameWidth, 6f, 3f, colors.nameLine)
            box(90f, 7f, 32f, 16f, 4f, colors.orange)
            label("#$number", 106f, 15f, 10f, colors.onOrange)
        }
    }
}
