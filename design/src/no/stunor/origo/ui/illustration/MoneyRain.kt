package no.stunor.origo.ui.illustration

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Avgiftstegningen: mynter og sedler som regner ned. Ren geometri, så den kan testes uten Compose.

internal enum class MoneyKind { Coin, Note }

/**
 * Én mynt eller seddel slik den står ved fasen `p`: midtpunktet, hvor mye en seddel er vridd, og hvor
 * smal en mynt er når den snur seg ([scaleX] 1 er rett forfra).
 */
internal data class MoneyDrop(
    val kind: MoneyKind,
    val center: Offset,
    val degrees: Float = 0f,
    val scaleX: Float = 1f,
    val radius: Float = 0f,
) {
    /** Hvor langt fra midten den rekker, uansett hvordan den er vridd. */
    val reach: Float get() = if (kind == MoneyKind.Coin) radius else NoteReach
}

internal const val NoteWidth = 44f
internal const val NoteHeight = 22f
private val NoteReach = kotlin.math.sqrt(NoteWidth * NoteWidth + NoteHeight * NoteHeight) / 2f

/** Over toppen av flaten, der et fall begynner. Langt nok opp til at en vridd seddel er skjult. */
private const val FallTop = -30f

/** Veien en seddel faller per løkke, fra [FallTop] til den begynner på nytt. Sedlene daler sakte. */
private const val NoteTravel = 230f

/** Myntene er tyngre og faller litt fortere: en lengre vei på samme tid. */
private const val CoinTravel = 330f

/**
 * Hvor en mynt eller seddel står på plakatbildet ([x], [y]). [y] kan ligge under bildet: da venter den
 * på å komme inn ovenfra. Hver sort står jevnt fordelt over hele veien sin, så det regner like tett
 * gjennom hele løkka.
 */
private class Drop(
    val kind: MoneyKind,
    val x: Float,
    val y: Float,
    val degrees: Float = 0f,
    val radius: Float = 0f,
    val turn: Float = 0f,
    val sway: Float = 1f,
) {
    val travel: Float get() = if (kind == MoneyKind.Note) NoteTravel else CoinTravel
}

// Plakatbildet: sedlene med 46 enheters mellomrom på veien, myntene med 30. Sedlene tegnes først, så
// en mynt som faller forbi, ligger over.
private val drops = listOf(
    Drop(MoneyKind.Note, 160f, -12f, degrees = 8f, sway = 1f),
    Drop(MoneyKind.Note, 70f, 34f, degrees = -14f, sway = -1f),
    Drop(MoneyKind.Note, 210f, 80f, degrees = 10f, sway = 1f),
    Drop(MoneyKind.Note, 110f, 126f, degrees = 16f, sway = -1f),
    Drop(MoneyKind.Note, 250f, 172f, degrees = -8f, sway = 1f),
    Drop(MoneyKind.Coin, 200f, -22f, radius = 10f, turn = 0.15f),
    Drop(MoneyKind.Coin, 250f, 8f, radius = 10f, turn = 0.35f),
    Drop(MoneyKind.Coin, 140f, 38f, radius = 9f, turn = 0.2f),
    Drop(MoneyKind.Coin, 30f, 68f, radius = 11f, turn = 0f),
    Drop(MoneyKind.Coin, 280f, 98f, radius = 10f, turn = 0.4f),
    Drop(MoneyKind.Coin, 186f, 128f, radius = 11f, turn = 0.05f),
    Drop(MoneyKind.Coin, 40f, 158f, radius = 10f, turn = 0.25f),
    Drop(MoneyKind.Coin, 96f, 188f, radius = 10f, turn = 0.3f),
    Drop(MoneyKind.Coin, 236f, 218f, radius = 11f, turn = 0.1f),
    Drop(MoneyKind.Coin, 20f, 248f, radius = 9f, turn = 0.45f),
    Drop(MoneyKind.Coin, 150f, 278f, radius = 10f, turn = 0.2f),
)

/**
 * Mynter og sedler ved fasen [progress]. Hver faller hele veien én gang per løkke, så `p = 0` og `p = 1`
 * er det samme bildet og løkka går i ett. Sedlene vugger litt fra side til side, og myntene snur seg
 * rolig. På [IllustrationPoster] står alt der [drops] sier; noen er da under bildet og venter.
 */
internal fun moneyRain(progress: Float): List<MoneyDrop> {
    val t = progress - IllustrationPoster
    // To vugger per løkke, så vuggingen også går i ett.
    val swing = sin(2f * PI.toFloat() * 2f * t)
    return drops.map { drop ->
        val start = (drop.y - FallTop) / drop.travel
        val y = FallTop + ((start + t).mod(1f)) * drop.travel
        when (drop.kind) {
            MoneyKind.Note -> MoneyDrop(
                kind = MoneyKind.Note,
                center = Offset(drop.x + 4f * drop.sway * swing, y),
                degrees = drop.degrees + 7f * drop.sway * swing,
            )
            MoneyKind.Coin -> MoneyDrop(
                kind = MoneyKind.Coin,
                center = Offset(drop.x, y),
                scaleX = 0.45f + 0.55f * abs(cos(PI.toFloat() * (t + drop.turn))),
                radius = drop.radius,
            )
        }
    }
}

/**
 * Om tegningen falmer ut og kommer inn igjen hver løkke. Regnet i avgiftstegningen går i ett, så den
 * står uten å falme.
 */
internal fun fadesWithLoop(illustration: OrigoIllustration): Boolean = illustration != OrigoIllustration.Fees
