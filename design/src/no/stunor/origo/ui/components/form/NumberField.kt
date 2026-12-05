package no.stunor.origo.ui.components.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged

/**
 * Et tallfelt er et tekstfelt som tilfeldigvis lagrer et tall, og forskjellen er hele problemet.
 *
 * Et felt som leser teksten sin rett ut av modellen («`value = zone.dwellSeconds.toString()`») kan
 * bare vise tall modellen kan holde, og et halvskrevet tall er ikke et av dem. Å slette siste siffer
 * i «15» gir «1», og å slette det også gir tomt — men tomt er ikke et tall, så skrivningen ble enten
 * forkastet (feltet spratt tilbake til «15» og lot seg aldri tømme) eller erstattet av en
 * standardverdi (feltet fylte seg selv igjen). Samme sak med null: der bare positive tall ble
 * skrevet gjennom, forsvant «0» i det du skrev det. Og der modellen går veien om et viewmodel, kom
 * svaret på et tastetrykk tilbake etter det neste og overskrev det arrangøren nettopp hadde skrevet.
 *
 * [NumberFieldState] løser alle tre med én regel: **mens fingeren står i feltet, er teksten i feltet
 * fasit.** Modellen skriver aldri inn i et felt som har fokus, så tomt får lov til å være tomt, «0»
 * får stå, og et sent svar fra serveren kan ikke stjele tegn. Når fokuset går ut, tar feltet imot
 * modellens verdi igjen — så en redigering som aldri ble gyldig (tomt i et felt som må ha et tall,
 * eller «0» der bare positive tall gjelder) blir synlig forkastet i stedet for å bli stående som en
 * løgn om hva som er lagret.
 */
@Stable
class NumberFieldState internal constructor(
    initialText: String,
    private val filter: (String) -> String,
) {
    /** Tegnene som står i feltet akkurat nå — filtrerte, men ikke nødvendigvis et lagrbart tall. */
    var text by mutableStateOf(initialText)
        private set

    /** Står fingeren i feltet? Mens den gjør det, holder modellen seg unna [text]. */
    var focused by mutableStateOf(false)
        private set

    /**
     * Tar imot tegnene brukeren skrev og returnerer det som ble stående etter filteret, slik at
     * kalleren kan prøve å tolke akkurat den teksten uten å lese [text] om igjen.
     */
    fun onTyped(raw: String): String {
        text = filter(raw)
        return text
    }

    internal fun setFocused(value: Boolean) {
        focused = value
    }

    internal fun adopt(canonical: String) {
        if (!focused) text = canonical
    }
}

/**
 * Kobler [state] til feltets fokus. Hører hjemme på selve inndatafeltet (`fieldModifier`), ikke på
 * raden rundt: det er feltet som får og mister fokus.
 */
fun Modifier.numberField(state: NumberFieldState): Modifier =
    onFocusChanged { state.setFocused(it.isFocused) }

/**
 * Bufferen for et felt som viser [canonical] når det ikke redigeres. [filter] avgjør hvilke tegn som
 * i det hele tatt kan skrives — og kalles på hvert tastetrykk, så den må være ren.
 */
@Composable
fun rememberNumberFieldState(canonical: String, filter: (String) -> String): NumberFieldState {
    val state = remember { NumberFieldState(canonical, filter) }
    // Kjøres både når modellen endrer seg og når fokuset slipper: den første holder et felt ingen
    // rører i synkront med modellen, den andre er forkastingen av en redigering som aldri ble gyldig.
    LaunchedEffect(canonical, state.focused) { state.adopt(canonical) }
    return state
}

/** Bufferen for et helt tall. `null` er «feltet står tomt». */
@Composable
fun rememberIntFieldState(value: Int?, maxDigits: Int? = null): NumberFieldState =
    rememberNumberFieldState(value?.toString().orEmpty()) { it.filterAsIntInput(maxDigits) }

/** Bufferen for et desimaltall. [signed] bare for koordinater — se `filterAsSignedDecimalInput`. */
@Composable
fun rememberDecimalFieldState(value: Double?, signed: Boolean = false): NumberFieldState =
    rememberNumberFieldState(value?.toFieldText().orEmpty()) {
        if (signed) it.filterAsSignedDecimalInput() else it.filterAsDecimalInput()
    }

/**
 * Skjemarad for et helt tall: [FormTextRow] med talltastatur og [NumberFieldState] bak.
 *
 * [onValueChange] får `null` når feltet står tomt. Et felt som lagrer et valgfritt tall skriver da
 * nettopp null («ingen overstyring»); et felt som må ha et tall lar kallet ligge — verdien blir
 * stående, og feltet henter den tilbake når fokuset går ut. [range] er hvilke tall som får skrives
 * gjennom: et tall utenfor blir stående i feltet mens det skrives, men når aldri modellen, så
 * `1..Int.MAX_VALUE` er måten å si «0 gjelder ikke her» uten å hindre noen i å taste sifferet.
 */
@Composable
fun FormIntRow(
    label: String,
    value: Int?,
    onValueChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    divider: Boolean = true,
    enabled: Boolean = true,
    range: IntRange = 0..Int.MAX_VALUE,
    maxDigits: Int? = null,
    showClearButton: Boolean = true,
    fieldModifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    /** Står foran etiketten — se [FormTextRow]. */
    leading: (@Composable () -> Unit)? = null,
) {
    val state = rememberIntFieldState(value, maxDigits)
    FormTextRow(
        label = label,
        value = state.text,
        onValueChange = { raw ->
            state.onTyped(raw)
            when (val input = raw.toIntFieldInput(range, maxDigits)) {
                NumberFieldInput.Empty -> onValueChange(null)
                is NumberFieldInput.Value -> onValueChange(input.value)
                NumberFieldInput.Invalid -> Unit
            }
        },
        modifier = modifier,
        placeholder = placeholder,
        divider = divider,
        enabled = enabled,
        keyboardOptions = FormNumberKeyboard,
        showClearButton = showClearButton,
        fieldModifier = fieldModifier.numberField(state),
        trailing = trailing,
        leading = leading,
    )
}

/**
 * Skjemarad for et desimaltall. Samme regler som [FormIntRow], og i tillegg de to desimaltallene har
 * for seg: kommaet fra det nordiske tastaturet overlever tastingen, og et helt tall vises uten den
 * «.0»-halen `Double.toString()` ville gitt det.
 */
@Composable
fun FormDecimalRow(
    label: String,
    value: Double?,
    onValueChange: (Double?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    divider: Boolean = true,
    enabled: Boolean = true,
    range: ClosedFloatingPointRange<Double> = 0.0..Double.MAX_VALUE,
    signed: Boolean = false,
    showClearButton: Boolean = true,
    fieldModifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val state = rememberDecimalFieldState(value, signed)
    FormTextRow(
        label = label,
        value = state.text,
        onValueChange = { raw ->
            state.onTyped(raw)
            when (val input = raw.toDecimalFieldInput(range, signed)) {
                NumberFieldInput.Empty -> onValueChange(null)
                is NumberFieldInput.Value -> onValueChange(input.value)
                NumberFieldInput.Invalid -> Unit
            }
        },
        modifier = modifier,
        placeholder = placeholder,
        divider = divider,
        enabled = enabled,
        keyboardOptions = FormDecimalKeyboard,
        showClearButton = showClearButton,
        fieldModifier = fieldModifier.numberField(state),
        trailing = trailing,
    )
}
