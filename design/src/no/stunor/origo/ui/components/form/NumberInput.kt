package no.stunor.origo.ui.components.form

/**
 * A decimal field, seen from the keyboard's side.
 *
 * iOS gives its decimal pad the separator of the user's own locale — a comma across the Nordics —
 * while `String.toDouble()` accepts nothing but the dot. So a field asking for [FormDecimalKeyboard]
 * must neither throw away the character its keyboard actually offers nor read "5,5" as 55: the text
 * keeps whatever was typed, and the parse takes either.
 */

/** Digits and at most one decimal separator — dot or comma, kept as typed. */
fun String.filterAsDecimalInput(): String {
    var seenSeparator = false
    return filter { c ->
        when {
            c.isDigit() -> true
            (c == '.' || c == ',') && !seenSeparator -> {
                seenSeparator = true
                true
            }
            else -> false
        }
    }
}

/**
 * Digits, at most one decimal separator, and an optional leading minus. The signed variant exists
 * for coordinates: a southern latitude or a western longitude is negative, and
 * [filterAsDecimalInput] would eat the sign. The index is the one in the string as typed, so a
 * minus anywhere but in front is still dropped.
 */
fun String.filterAsSignedDecimalInput(): String {
    var seenSeparator = false
    return filterIndexed { index, c ->
        when {
            c.isDigit() -> true
            c == '-' && index == 0 -> true
            (c == '.' || c == ',') && !seenSeparator -> {
                seenSeparator = true
                true
            }
            else -> false
        }
    }
}

/** Reads a decimal a user typed, with either separator. */
fun String.toDoubleInput(): Double? = replace(',', '.').toDoubleOrNull()

/**
 * Sifrene, og ikke annet. [maxDigits] kutter det som er lengre enn feltet kan bety — et fødselsår er
 * fire sifre, et radantall to — slik at tastaturet ikke kan skrive et tall ingen kan lagre.
 */
fun String.filterAsIntInput(maxDigits: Int? = null): String {
    val digits = filter { it.isDigit() }
    return if (maxDigits == null) digits else digits.take(maxDigits)
}

/**
 * Tallet slik et felt skal VISE det. `Double.toString()` henger en «.0» på hvert hele tall på JVM og
 * Android, så en reserveprosent på 5 kom tilbake i feltet som «5.0» straks modellen hadde tatt imot
 * den: neste tastetrykk skrev inn i «5.0» og ga «5.05». Halen hører til representasjonen, ikke til
 * tallet, og skal aldri stå i et felt noen skriver i.
 */
fun Double.toFieldText(): String {
    val text = toString()
    return if (text.endsWith(".0")) text.dropLast(2) else text
}

/**
 * Hva en tekst i et tallfelt betyr: [Empty] (feltet er tomt), [Value] (et tall i feltets område) eller
 * [Invalid] (tall, men utenfor området). Compose-radene og native skjemaer leser tastingen likt.
 */
sealed interface NumberFieldInput<out T> {
    data object Empty : NumberFieldInput<Nothing>

    data class Value<T>(val value: T) : NumberFieldInput<T>

    data object Invalid : NumberFieldInput<Nothing>
}

/** Teksten som heltall: filtrert med [filterAsIntInput], så tolket mot [range]. */
fun String.toIntFieldInput(range: IntRange, maxDigits: Int? = null): NumberFieldInput<Int> {
    val typed = filterAsIntInput(maxDigits)
    if (typed.isEmpty()) return NumberFieldInput.Empty
    val value = typed.toIntOrNull()?.takeIf { it in range } ?: return NumberFieldInput.Invalid
    return NumberFieldInput.Value(value)
}

/**
 * Teksten som desimaltall: filtrert med [filterAsDecimalInput] ([filterAsSignedDecimalInput] når
 * [signed]), så tolket mot [range].
 */
fun String.toDecimalFieldInput(range: ClosedFloatingPointRange<Double>, signed: Boolean = false): NumberFieldInput<Double> {
    val typed = if (signed) filterAsSignedDecimalInput() else filterAsDecimalInput()
    if (typed.isEmpty()) return NumberFieldInput.Empty
    val value = typed.toDoubleInput()?.takeIf { it in range } ?: return NumberFieldInput.Invalid
    return NumberFieldInput.Value(value)
}
