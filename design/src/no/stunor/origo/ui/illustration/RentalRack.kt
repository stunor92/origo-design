package no.stunor.origo.ui.illustration

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.geometry.Offset

// Leiebrikketegningen: et stativ med brikker på kroker, og én brikke som går fra den tomme kroken til
// hånda til en løper. Ren geometri, så den kan testes uten Compose.

/** Hvor brikka står og hvor mye den er vridd. */
internal data class RentalChipPose(val center: Offset, val degrees: Float)

/** Krokene på stativet, fra venstre. Den siste er tom på plakatbildet. */
internal val RentalHookXs = listOf(34f, 66f, 98f, 130f, 162f)

/** Høyden brikkene henger i på krokene. */
internal const val RentalHookChipY = 70f

internal val RentalChipOnHook = RentalChipPose(Offset(RentalHookXs.last(), RentalHookChipY), 0f)
internal val RentalChipInHand = RentalChipPose(Offset(206f, 102f), -12f)

/** Toppen av buen brikka løftes over, så den går av kroken oppover før den daler ned i hånda. */
private val RentalArcControl = Offset(196f, 40f)

private const val CarryStart = 0.12f
private const val CarryDuration = 0.3f

/**
 * Hvor langt brikka er kommet fra kroken (0) til hånda (1) ved fasen [progress]. Den henger litt,
 * går over buen i 0.12–0.42 og ligger i hånda resten av løkka, også på plakatbildet.
 */
internal fun rentalChipCarry(progress: Float): Float =
    FastOutSlowInEasing.transform(((progress - CarryStart) / CarryDuration).coerceIn(0f, 1f))

/** Brikka langs buen fra [RentalChipOnHook] til [RentalChipInHand]. */
internal fun rentalChipPose(progress: Float): RentalChipPose {
    val t = rentalChipCarry(progress)
    if (t == 0f) return RentalChipOnHook
    if (t == 1f) return RentalChipInHand
    val from = RentalChipOnHook.center
    val to = RentalChipInHand.center
    val u = 1f - t
    val center = Offset(
        u * u * from.x + 2f * u * t * RentalArcControl.x + t * t * to.x,
        u * u * from.y + 2f * u * t * RentalArcControl.y + t * t * to.y,
    )
    return RentalChipPose(center, RentalChipOnHook.degrees + (RentalChipInHand.degrees - RentalChipOnHook.degrees) * t)
}
