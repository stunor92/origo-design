package no.stunor.origo.ui.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import no.stunor.origo.ui.components.ControlMarkerShape
import no.stunor.origo.ui.components.drawControlSymbol
import no.stunor.origo.ui.icons.OrigoIcons

// Arrangørens jobber rundt løpet: fri start, innbydelse, filer og kart, kart, startnummer, avslutning, oppgjør og lisens.
// Koordinatene er skissenes, i en flate på 300 × 160.

private object OrganiserPaths {
    val sheetContours by lazy {
        listOf(
            svgPath("M100 108 C116 84 130 112 148 92 S170 88 174 82"),
            svgPath("M108 84 C120 78 134 82 138 90"),
        )
    }
    val mapContour by lazy { svgPath("M10 46 C26 20 40 50 56 28 S70 22 76 14") }
    val pencil by lazy { svgPath("M0 0 L8 -20 L50 -62 L62 -50 L20 -8Z") }
    val pencilTip by lazy { svgPath("M0 0 L8 -20 L20 -8Z") }
    val pencilEnd by lazy { svgPath("M42 -54 L54 -42") }

    /** Baksiden av mappa. Den er åpen nederst, bak forsiden ([folderFront]). */
    val folderBack by lazy { svgPath("M60 104 V48 a8 8 0 0 1 8 -8 h44 l14 16 h106 a8 8 0 0 1 8 8 V104") }
    val folderFront by lazy { svgPath("M52 84 h196 l-10 46 a10 10 0 0 1 -10 8 H72 a10 10 0 0 1 -10 -8z") }

    // Terrenget på et o-kart, i en flate på 114 × 90.
    val terrainOpen by lazy { svgPath("M0 55.8 C22.8 40.5 39.9 72 62.7 63 S96.9 45 114 55.8 V90 H0Z") }
    val terrainForest by lazy { svgPath("M75.2 0 C68.4 18 88.9 30.6 114 27 V0Z") }
    val terrainLake by lazy { svgPath("M77.5 66.6 c5.7 -10.8 22.8 -9 22.8 1.8 s-6.8 12.6 -14.8 9.9 s-11.4 -4.5 -8 -11.7z") }
    val terrainContours by lazy {
        listOf(
            svgPath("M11.4 30.6 C11.4 3.6 61.6 1.8 61.6 28.8 S16 59.4 11.4 30.6Z"),
            svgPath("M18.7 30.6 C18.7 12.2 52.8 11 52.8 28.8 S21.8 50.2 18.7 30.6Z"),
            svgPath("M26 30.6 C26 20.9 44 20.2 44 28.8 S27.6 41 26 30.6Z"),
        )
    }
    val terrainTrail by lazy { svgPath("M0 77.4 C28.5 66.6 45.6 88.2 66.1 54 S82.1 27 114 39.6") }

    val check by lazy { svgPath("M-4 0 l3 3 l5 -6") }

    /** Kanten og haken i `OrigoIcons.Licence`, på ikonets 256 × 256. */
    val seal by lazy { iconPaths(OrigoIcons.Licence) }
    val ribbon by lazy { svgPath("M-14 8 L-22 46 L-10 40 L-3 46 L0 30 L3 46 L10 40 L22 46 L14 8Z") }
}

/** Fri start: løperne går når de er klare, én etter én. */
internal fun IllustrationScope.drawFreeStart() {
    startField(flagX = 70f)
    val runners = listOf(250f to colors.vests[0], 170f to colors.vests[1], 108f to colors.vests[2])
    runners.forEachIndexed { i, (x, vest) ->
        val shown = a(0.12f * i)
        group(alpha = shown, dx = x - 90f * (1f - shown), dy = 72f) { runner(vest) }
    }
}

/** Innbydelse: et ark med tekst og kart, og en blyant som skriver på det. */
internal fun IllustrationScope.drawInvitation() {
    card(84f, 10f, 104f, 140f, 6f, colors.card, colors.cardEdge)
    box(96f, 22f, 60f, 9f, 4f, colors.orange)
    listOf(80f, 72f, 78f).forEachIndexed { i, width ->
        rising(0.06f * i) { box(96f, 40f + 10f * i, width, 5f, 2f, colors.faintLine) }
    }
    group(scale = pop(0.2f), pivot = Offset(136f, 96f)) {
        box(96f, 76f, 80f, 40f, 3f, colors.openArea)
        OrganiserPaths.sheetContours.forEach { drawPath(it, colors.contour, style = roundStroke(1.6f)) }
    }
    box(96f, 124f, 80f, 5f, 2f, colors.faintLine)
    box(96f, 135f, 56f, 5f, 2f, colors.faintLine)
    rising(0.1f, x = 176f, y = 128f) {
        drawPath(OrganiserPaths.pencil, colors.card)
        drawPath(OrganiserPaths.pencil, colors.ink, style = roundStroke(3f))
        drawPath(OrganiserPaths.pencilTip, colors.ink)
        drawPath(OrganiserPaths.pencilEnd, colors.ink, style = roundStroke(3f))
    }
}

/** Filer og kart: et kart og et ark kommer opp av en mappe. */
internal fun IllustrationScope.drawFilesAndMaps() {
    drawPath(OrganiserPaths.folderBack, colors.orangeTint)
    drawPath(OrganiserPaths.folderBack, colors.orange, style = roundStroke(3f))
    rising(0f, x = 84f, y = 24f) {
        card(0f, 0f, 84f, 62f, 4f, colors.card, colors.cardEdge)
        box(6f, 6f, 72f, 50f, 2f, colors.openArea)
        drawPath(OrganiserPaths.mapContour, colors.contour, style = roundStroke(1.6f))
        drawControlSymbol(ControlMarkerShape.Triangle, Offset(24f, 40f), colors.overprint, 1.8f, 6f)
        drawControlSymbol(ControlMarkerShape.Ring, Offset(56f, 26f), colors.overprint, 1.8f, 5f / 0.85f)
    }
    rising(0.12f, x = 178f, y = 30f) {
        card(0f, 0f, 46f, 58f, 4f, colors.card, colors.cardEdge)
        box(7f, 9f, 26f, 5f, 2f, colors.orange)
        listOf(32f, 28f, 30f).forEachIndexed { i, width -> box(7f, 22f + 9f * i, width, 4f, 2f, colors.faintLine) }
    }
    // Forsiden er tett, så arkene står nede i mappa.
    drawPath(OrganiserPaths.folderFront, colors.card)
    drawPath(OrganiserPaths.folderFront, colors.orange.copy(alpha = 0.35f))
    drawPath(OrganiserPaths.folderFront, colors.orange, style = roundStroke(3f))
}

/** Kart: to o-kart legges bak, det valgte foran, og haken kommer på til slutt. */
internal fun IllustrationScope.drawMaps() {
    rising(0f, x = 34f, y = 42f) { group(degrees = -9f, scale = 0.875f) { mapSheet(chosen = false) } }
    rising(0.08f, x = 158f, y = 20f) { group(degrees = 8f, scale = 0.875f) { mapSheet(chosen = false) } }
    rising(0.18f, x = 86f, y = 34f) { mapSheet(chosen = true) }
    group(dx = 210f, dy = 40f, scale = pop(0.3f)) {
        drawCircle(colors.card, 16f, Offset.Zero)
        drawCircle(colors.banknote, 14f, Offset.Zero)
        group(scale = 1.5f) { drawPath(OrganiserPaths.check, colors.onBanknote, style = roundStroke(2.2f)) }
    }
}

/** Et o-kart på et ark, 128 × 104. Det [chosen] har kant i appens farge og vann, så det skiller seg ut. */
private fun IllustrationScope.mapSheet(chosen: Boolean) {
    box(0f, 0f, 128f, 104f, 5f, colors.card)
    group(dx = 7f, dy = 7f) {
        clipped(114f, 90f) {
            drawPath(OrganiserPaths.terrainOpen, colors.openArea)
            drawPath(OrganiserPaths.terrainForest, colors.grass)
            if (chosen) {
                // Papiret under, så vannet er blått og ikke blandet med det gule.
                drawPath(OrganiserPaths.terrainLake, colors.card)
                drawPath(OrganiserPaths.terrainLake, colors.water)
            }
            OrganiserPaths.terrainContours.forEach { drawPath(it, colors.contour, style = roundStroke(1.5f)) }
            drawPath(
                OrganiserPaths.terrainTrail,
                colors.ink,
                style = Stroke(1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 3f))),
            )
        }
    }
    val edge = if (chosen) colors.orange else colors.cardEdge
    card(0f, 0f, 128f, 104f, 5f, Color.Transparent, edge, if (chosen) 3f else 1.5f)
}

/** Startnummer: tre numre legges ut etter hverandre. */
internal fun IllustrationScope.drawStartNumbers() {
    listOf("101", "102", "103").forEachIndexed { i, number ->
        val x = 26f + 86f * i
        group(scale = pop(0.1f * i), pivot = Offset(x + 38f, 80f)) {
            bibPlate(x, 52f, 76f, 56f, number, corner = 5f, edge = 2f, hole = 2f, inset = 7f, size = 15f)
        }
    }
}

/** Avslutt løpet: det siste krysses av, og målflagget går. */
internal fun IllustrationScope.drawCloseRace() {
    card(40f, 20f, 150f, 120f, 8f, colors.card, colors.cardEdge)
    listOf(58f, 48f, 54f).forEachIndexed { i, width ->
        val y = 38f + 34f * i
        box(54f, y, width, 6f, 3f, colors.nameLine)
        box(120f, y, 26f, 6f, 3f, colors.faintLine)
        group(dx = 170f, dy = y + 3f, scale = pop(0.1f * i)) {
            drawCircle(colors.banknote, 9f, Offset.Zero)
            drawPath(OrganiserPaths.check, colors.onBanknote, style = roundStroke(2.2f))
        }
    }
    drawLine(colors.ink, Offset(222f, 26f), Offset(222f, 140f), 4f, cap = StrokeCap.Round)
    group(dx = 222f, dy = 26f, degrees = ringDegrees(p)) {
        box(0f, 0f, 54f, 36f, 2f, colors.card)
        repeat(4) { row ->
            repeat(6) { column ->
                if ((row + column) % 2 == 0) box(9f * column, 9f * row, 9f, 9f, 0f, colors.ink)
            }
        }
        card(0f, 0f, 54f, 36f, 2f, Color.Transparent, colors.ink, 2f)
    }
}

/** Oppgjør: linjene på et ark legges sammen, og myntene kommer inn. */
internal fun IllustrationScope.drawSettlement() {
    card(76f, 12f, 100f, 136f, 6f, colors.card, colors.cardEdge)
    box(88f, 24f, 50f, 8f, 3f, colors.orange)
    listOf(44f, 36f, 40f).forEachIndexed { i, width ->
        rising(0.08f * i) {
            box(88f, 46f + 16f * i, width, 5f, 2f, colors.faintLine)
            box(144f, 46f + 16f * i, 20f, 5f, 2f, colors.nameLine)
        }
    }
    dashed(Offset(88f, 98f), Offset(164f, 98f), colors.faintLine)
    label("1 560,-", 141f, 116f, 13f, colors.ink, FontWeight.ExtraBold)
    listOf(Offset(206f, 110f) to 0.2f, Offset(230f, 84f) to 0.28f, Offset(240f, 120f) to 0.36f).forEach { (center, start) ->
        group(scale = pop(start), pivot = center) {
            drawCircle(colors.coin, 16f, center)
            drawCircle(colors.orange, 16f, center, style = Stroke(2f))
            drawCircle(colors.orange, 10f, center, style = Stroke(1.6f))
        }
    }
}

/** Lisens: en faktura med linjer, beløp og sum, og seglet som settes på hjørnet. */
internal fun IllustrationScope.drawLicence() {
    card(66f, 10f, 122f, 140f, 6f, colors.card, colors.cardEdge)
    // Avsenderen til venstre, fakturanummeret og datoen til høyre.
    box(78f, 22f, 44f, 10f, 3f, colors.orange)
    box(146f, 22f, 30f, 4f, 2f, colors.faintLine)
    box(152f, 30f, 24f, 4f, 2f, colors.faintLine)
    drawLine(colors.cardEdge, Offset(78f, 46f), Offset(176f, 46f), 1.5f)
    listOf(46f to 18f, 38f to 22f, 42f to 16f).forEachIndexed { i, (text, amount) ->
        val y = 55f + 13f * i
        rising(0.08f * i) {
            box(78f, y, text, 5f, 2f, colors.faintLine)
            box(176f - amount, y, amount, 5f, 2f, colors.nameLine)
        }
    }
    dashed(Offset(78f, 96f), Offset(176f, 96f), colors.faintLine)
    rising(0.28f) {
        box(78f, 104f, 26f, 8f, 3f, colors.ink)
        box(134f, 104f, 36f, 8f, 3f, colors.ink)
    }
    val seal = Offset(204f, 112f)
    group(scale = pop(0.38f), pivot = seal) {
        group(dx = seal.x, dy = seal.y) { drawPath(OrganiserPaths.ribbon, colors.coin) }
        group(dx = seal.x - 128f * SEAL_SCALE, dy = seal.y - 126f * SEAL_SCALE, scale = SEAL_SCALE) {
            val (edge, check) = OrganiserPaths.seal
            // Kortfargen rundt seglet skiller det fra arket og båndet.
            drawPath(edge, colors.card, style = roundStroke(44f))
            drawPath(edge, colors.orange)
            drawPath(edge, colors.orange, style = roundStroke(20f))
            drawPath(check, colors.onOrange, style = roundStroke(24f))
        }
    }
}

/** Seglet er tegnet i ikonets rutenett på 256, og blir 52 enheter bredt her. */
private const val SEAL_SCALE = 52f / 220f

/** [block] med origo i ([x], [y]), som stiger 12 enheter på plass fra [start]. */
private inline fun IllustrationScope.rising(start: Float, x: Float = 0f, y: Float = 0f, block: () -> Unit) {
    val shown = a(start)
    group(alpha = shown, dx = x, dy = y + 12f * (1f - shown)) { block() }
}

/** [block] klippet til en flate på [w] × [h] fra origo. */
private inline fun IllustrationScope.clipped(w: Float, h: Float, crossinline block: () -> Unit) =
    clipRect(0f, 0f, w, h) { block() }
