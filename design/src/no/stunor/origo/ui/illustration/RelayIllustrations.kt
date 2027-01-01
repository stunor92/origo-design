package no.stunor.origo.ui.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

// Stafett: lagnummer og gafling, og fellesstarten.
// Koordinatene er skissenes, i en flate på 300 × 160.

private object RelayPaths {
    val branches by lazy {
        listOf(
            svgPath("M124 65 C150 65 150 38 176 38"),
            svgPath("M124 65 C150 65 150 92 176 92"),
            svgPath("M124 65 C150 65 150 140 176 140"),
        )
    }
    val flag by lazy { svgPath("M0 0 H32 L26 12 L32 24 H0Z") }
    val runner by lazy { svgPath("M-12 46 C-12 6 12 6 12 46Z") }
}

/** Lagnummer og gafling: lagnummeret deler seg i etapper, hver med sin variant. */
internal fun IllustrationScope.drawRelayNumbers() {
    bibPlate(26f, 34f, 92f, 62f, "12", corner = 7f, edge = 2.5f, hole = 2.5f, inset = 9f, size = 26f)
    RelayPaths.branches.forEachIndexed { i, branch -> partialStroke(branch, a(0.06f * i), colors.overprint, 2.4f) }
    listOf("1" to "AB", "2" to "BA", "3" to "AC").forEachIndexed { i, (leg, variant) ->
        val y = listOf(24f, 78f, 126f)[i]
        group(scale = pop(0.12f + 0.06f * i), pivot = Offset(231f, y + 14f)) {
            box(182f, y, 98f, 28f, 6f, colors.orangeTint)
            val text = buildAnnotatedString {
                withStyle(SpanStyle(color = colors.ink)) { append("$leg · ") }
                withStyle(SpanStyle(color = colors.overprint)) { append(variant) }
            }
            label(text, 231f, y + 14f, 12f, colors.ink, FontWeight.Bold)
        }
    }
}

/** Fellesstart: løperne stiller seg på startstreken, og flagget går. */
internal fun IllustrationScope.drawMassStart() {
    startField(flagX = 250f)
    repeat(5) { i ->
        val shown = a(0.03f * i)
        group(alpha = shown, dx = 46f + 40f * i, dy = 72f + 12f * (1f - shown)) {
            runner(colors.vests[i % colors.vests.size])
        }
    }
    card(26f, 20f, 64f, 26f, 6f, colors.card, colors.cardEdge, 1f)
    label("18:30", 58f, 33f, 13f, colors.ink, FontWeight.ExtraBold)
}

/** Gresset, startstreken og flagget ved [flagX]. */
internal fun IllustrationScope.startField(flagX: Float) {
    box(0f, 122f, 300f, 38f, 0f, colors.grass)
    dashed(Offset(20f, 122f), Offset(280f, 122f), colors.faintLine, width = 4f, dash = 10f, gap = 6f)
    drawLine(colors.ink, Offset(flagX, 30f), Offset(flagX, 122f), 3f, cap = StrokeCap.Round)
    group(dx = flagX, dy = 30f, degrees = ringDegrees(p)) { drawPath(RelayPaths.flag, colors.red) }
}

/** En løper med startnummer på brystet, 46 høy, med midten i origo. */
internal fun IllustrationScope.runner(vest: Color) {
    drawPath(RelayPaths.runner, vest)
    drawCircle(colors.person, 9f, Offset(0f, 8f))
    box(-8f, 22f, 16f, 10f, 2f, colors.card)
}
