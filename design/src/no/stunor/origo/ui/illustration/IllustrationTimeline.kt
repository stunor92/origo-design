package no.stunor.origo.ui.illustration

import androidx.compose.animation.core.FastOutSlowInEasing

/**
 * Tidslinjen for alle tegningene er en fase `p` i `[0, 1)` over [IllustrationLoopMillis].
 * Elementene kommer inn i 0 til [LastEntrance] og står til 0.85, og alt falmer ut i 0.85 til 1.0
 * (gange med [loopFade]).
 */
const val IllustrationLoopMillis = 5_000

/** Plakatbildet: fasen en stillestående tegning står på, der alt er kommet inn. */
const val IllustrationPoster = 0.6f

internal const val LastEntrance = 0.45f

private const val FadeStart = 0.85f

/** 0 før [start], så en jevn overgang til 1 over [duration]. */
internal fun appear(progress: Float, start: Float, duration: Float = 0.12f): Float {
    val t = ((progress - start) / duration).coerceIn(0f, 1f)
    return FastOutSlowInEasing.transform(t)
}

/** 0 før [start], så 0 til 1.15 til 1 over 0.14, som `pop` i skissen. */
internal fun popScale(progress: Float, start: Float): Float {
    val t = (progress - start) / PopDuration
    return when {
        t <= 0f -> 0f
        t < PopPeakAt -> 1.15f * (t / PopPeakAt)
        t < 1f -> 1.15f - 0.15f * ((t - PopPeakAt) / (1f - PopPeakAt))
        else -> 1f
    }
}

private const val PopDuration = 0.14f
private const val PopPeakAt = 10f / 14f

/** 1 til 0.85, så lineært mot 0 ved 1.0. */
internal fun loopFade(progress: Float): Float =
    if (progress <= FadeStart) 1f else ((1f - progress) / (1f - FadeStart)).coerceIn(0f, 1f)
