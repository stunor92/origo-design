package no.stunor.origo.ui.illustration

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import no.stunor.origo.ui.icons.OrigoIcons

// Løpet: avgifter, leiebrikker, funksjonærer, publisering og sammenlagt.
// Koordinatene er skissenes, i en flate på 300 × 160.

private object RacePaths {
    val chip by lazy { chipParts(OrigoIcons.Chip) }
    val hooks by lazy {
        Path().apply {
            RentalHookXs.forEach { x ->
                moveTo(x, RackY)
                lineTo(x, RackY + 10f)
                quadraticTo(x, RackY + 16f, x + 5f, RackY + 14f)
            }
        }
    }
    val handOff by lazy { Path().apply { moveTo(168f, 46f); quadraticTo(196f, 46f, 204f, 78f) } }
    val bell by lazy { svgPath("M252 34 C252 18 272 18 272 34 L275 38 H249Z") }
    val noteBody by lazy { roundRectPath(NoteWidth / 2f, NoteHeight / 2f, 3f) }
    val noteFrame by lazy { roundRectPath(NoteWidth / 2f - 3f, NoteHeight / 2f - 3f, 1.5f) }
    val torso by lazy { svgPath("M-32 112 C-32 44 32 44 32 112Z") }
}

/** Et avrundet rektangel med midten i origo, så det kan flyttes og vris uten en ny sti. */
private fun roundRectPath(halfWidth: Float, halfHeight: Float, radius: Float) = Path().apply {
    addRoundRect(RoundRect(-halfWidth, -halfHeight, halfWidth, halfHeight, radius, radius))
}

/** Høyden stanga i leiebrikkestativet står i. */
private const val RackY = 28f

/** Ikonene er tegnet på et rutenett på 256 med strek 16. */
private const val IconStroke = 16f

/**
 * Avgifter: mynter og sedler som regner ned. Hver mynt og seddel faller én gang per løkke, så løkka
 * går i ett uten å falme ut ([fadesWithLoop]); se [moneyRain] for hvor de står.
 */
internal fun IllustrationScope.drawFees() {
    moneyRain(p).forEach { drop ->
        when (drop.kind) {
            MoneyKind.Note -> group(dx = drop.center.x, dy = drop.center.y, degrees = drop.degrees) {
                drawPath(RacePaths.noteBody, colors.banknote)
                drawPath(RacePaths.noteFrame, colors.onBanknote.copy(alpha = 0.55f), style = Stroke(1.2f))
                drawCircle(colors.onBanknote, 6.5f, Offset.Zero)
                drawCircle(colors.banknote, 3.5f, Offset.Zero, style = Stroke(1.6f))
            }
            MoneyKind.Coin -> {
                val coin = colors.coin
                val edge = colors.orange
                withTransform({ scale(drop.scaleX, 1f, drop.center) }) {
                    drawCircle(coin, drop.radius, drop.center)
                    drawCircle(edge, drop.radius, drop.center, style = Stroke(1.6f))
                    drawCircle(edge, drop.radius * 0.62f, drop.center, style = Stroke(1.4f))
                }
            }
        }
    }
}

/**
 * Leiebrikker: et stativ med brikker på kroker. Den siste kroken er tom, for brikka er gitt til en
 * løper. I løkka går den fra kroken langs buen til hånda ([rentalChipPose]) og blir liggende der.
 */
internal fun IllustrationScope.drawRentalCards() = group(alpha = a(0f, 0.08f)) {
    drawLine(colors.ink, Offset(18f, RackY), Offset(178f, RackY), 4f, cap = StrokeCap.Round)
    drawPath(RacePaths.hooks, colors.ink, style = roundStroke(2.5f))
    RentalHookXs.dropLast(1).forEach { x -> drawChip(RentalChipPose(Offset(x, RentalHookChipY), 0f)) }
    drawPath(
        RacePaths.handOff,
        colors.faintLine,
        style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))),
    )
    // Løperen: armen ut mot hånda, så kroppen og hodet.
    val hand = Offset(216f, 104f)
    val vest = colors.vests[2]
    drawLine(vest, Offset(246f, 104f), hand, 9f, cap = StrokeCap.Round)
    drawCircle(colors.person, 6f, hand)
    group(dx = 260f, dy = 34f) {
        drawPath(RacePaths.torso, vest)
        drawCircle(colors.person, 19f, Offset(0f, 48f))
    }
    drawChip(rentalChipPose(p))
}

/** Leiebrikka, en firedel av ikonet, med midten av kroppen i [pose]. */
private fun IllustrationScope.drawChip(pose: RentalChipPose) {
    val chip = RacePaths.chip
    val s = 0.25f
    group(dx = pose.center.x, dy = pose.center.y, degrees = pose.degrees) {
        group(dx = -96f * s, dy = -128f * s, scale = s) {
            drawPath(chip.body[2], colors.card)
            chip.body.forEach { drawPath(it, colors.ink, style = roundStroke(IconStroke)) }
            drawPath(chip.dot, colors.ink)
        }
    }
}

/** Funksjonærer: tre personer i vester. */
internal fun IllustrationScope.drawOfficials() {
    colors.vests.forEachIndexed { i, vest ->
        val shown = a(0.08f * i)
        group(alpha = shown, dx = 70f + 80f * i, dy = 10f + 12f * (1f - shown)) {
            drawPath(RacePaths.torso, vest)
            // Hodet ligger over skulderbuen, så personen henger sammen.
            drawCircle(colors.person, 19f, Offset(0f, 48f))
        }
    }
}

/** Publiser: startlista sendes til telefonene, og bjella ringer. */
internal fun IllustrationScope.drawPublish() {
    card(40f, 26f, 76f, 108f, 8f, colors.card, colors.cardEdge, 1f)
    box(50f, 40f, 56f, 7f, 3f, colors.orange)
    listOf(48f, 52f, 44f, 50f, 40f).forEachIndexed { i, width ->
        box(50f, 58f + 14f * i, width, 5f, 2f, colors.faintLine)
    }
    dashed(Offset(124f, 80f), Offset(160f, 80f), colors.faintLine)
    listOf(Triple(170f, 22f, "10:02"), Triple(224f, 58f, "10:14")).forEachIndexed { i, (x, y, time) ->
        val shown = a(if (i == 0) 0.06f else 0.14f)
        group(alpha = shown, dx = x, dy = y + 12f * (1f - shown)) {
            box(0f, 0f, 40f, 72f, 8f, colors.ink)
            box(4f, 8f, 32f, 56f, 3f, colors.card)
            box(8f, 14f, 24f, 12f, 3f, colors.orangeTint)
            label(time, 20f, 20f, 6f, colors.ink)
        }
    }
    group(degrees = ringDegrees(p), pivot = Offset(262f, 22f)) {
        drawPath(RacePaths.bell, colors.bell)
        drawCircle(colors.bell, 3f, Offset(262f, 41f))
    }
}

/** Sammenlagt: dag 1 + dag 2 = totalen. */
internal fun IllustrationScope.drawOverall() {
    val days = listOf("1" to "42:10", "2" to "38:55")
    days.forEachIndexed { i, (day, time) ->
        val shown = a(0.08f * i)
        group(alpha = shown, dx = 32f + 80f * i, dy = 30f + 12f * (1f - shown)) {
            card(0f, 0f, 52f, 64f, 8f, colors.card, colors.cardEdge, 1f)
            label(day, 26f, 20f, 11f, colors.nameLine, FontWeight.Bold)
            label(time, 26f, 43f, 14f, colors.ink, FontWeight.Bold)
        }
    }
    operator("+", 32f + 66f, colors.orange)
    operator("=", 32f + 146f, colors.orange)
    group(scale = pop(0.2f), pivot = Offset(32f + 199f, 62f)) {
        box(32f + 162f, 24f, 74f, 76f, 10f, colors.orange)
        label("Σ", 32f + 199f, 46f, 14f, colors.onOrange, FontWeight.Bold)
        label("1:21:05", 32f + 199f, 72f, 16f, colors.onOrange, FontWeight.ExtraBold)
    }
}

private fun IllustrationScope.operator(sign: String, x: Float, color: Color) =
    label(sign, x, 62f, 22f, color, FontWeight.Bold)
