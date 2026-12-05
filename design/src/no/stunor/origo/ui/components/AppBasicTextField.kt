package no.stunor.origo.ui.components

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import kotlinx.coroutines.delay

/**
 * Hvor markøren havner når et felt får fokus av et trykk: **bakerst**, der neste tegn skal inn.
 *
 * Compose legger den der fingeren traff — og på iOS ved nærmeste ordgrense. I et høyrejustert
 * skjemafelt ([no.stunor.origo.ui.components.form.FormTextRow]) eller et smalt, sentrert tallfelt
 * betyr det nesten alltid *foran* teksten, fordi tomrommet fingeren treffer ligger til venstre for
 * den: slettetasten når ingenting, og det som skrives havner først. Et felt som allerede har fokus,
 * lar trykket plassere markøren der det traff — det er det andre trykket som retter en skrivefeil
 * midt i et navn.
 *
 * Ren funksjon, så regelen kan testes uten Compose: [justFocused] er sann bare fra fokus kom til den
 * første endringen etter det. Endrer [incoming] selve teksten, eller er det et utvalg og ikke en
 * markør, er det brukeren som gjør noe, og det slippes uendret gjennom.
 */
internal fun caretAfterFocusTap(
    current: TextFieldValue,
    incoming: TextFieldValue,
    justFocused: Boolean,
): TextFieldValue =
    if (justFocused && incoming.text == current.text && incoming.selection.collapsed) {
        incoming.copy(selection = TextRange(incoming.text.length))
    } else {
        incoming
    }

/**
 * Bufferen bak et tekstfelt som følger [caretAfterFocusTap]. Feltene våre er strengbaserte, men
 * markøren kan bare styres gjennom en [TextFieldValue] — denne holder den, så kallstedet kan beholde
 * `value: String` og `onValueChange: (String) -> Unit`.
 *
 * Tre ting må brukes sammen: [value] og [onValueChange] i feltets verdi-par, og [modifier] på selve
 * feltet (den lytter på fokuset og på pekeren, og må derfor sitte på modifier-en feltet får, ikke på
 * raden rundt).
 *
 * Regelen gjelder en finger, ikke en mus. En mus treffer det den sikter på, og et klikk som flyttet
 * markøren et annet sted enn pilen sto, ville vært en feil på desktop-appen. Musa gir fokus allerede
 * når knappen trykkes ned; et fingertrykk gir det når fingeren slipper — så en mus som holdes nede i
 * det fokuset kommer, er det som skiller dem.
 * [AppBasicTextField] kobler alle tre; Material-feltene tar dem direkte.
 */
@Stable
class EndCaretField internal constructor(initial: String) {
    /** Det feltet sist viste eller meldte — tekst, markør og komposisjon. */
    private var state by mutableStateOf(TextFieldValue(initial, TextRange(initial.length)))

    /** Kallstedets streng, satt i hver komposisjon. Ikke tilstand: den leses bare sammen med [state]. */
    internal var external: String = initial
    internal var onTextChange: (String) -> Unit = {}

    /** Sann fra feltet fikk fokus til trykket som ga det fokus har satt markøren sin. */
    private var justFocused = false
    private var focused = false

    /** Holdes en museknapp nede over feltet akkurat nå? Se klassedokumentasjonen. */
    private var mousePressed = false

    /** Teller fokusøkter, så [rememberEndCaretField] kan slippe [justFocused] etter et øyeblikk. */
    internal var focusGeneration by mutableIntStateOf(0)
        private set

    /**
     * Verdien feltet skal vise: bufferen så lenge den har kallstedets tekst, ellers kallstedets tekst
     * med markøren bakerst — en endring utenfra (tømmeknappen, et avvist tegn, et tallfelt som henter
     * modellens verdi tilbake) er ikke noe markøren skal bli stående midt i.
     */
    val value: TextFieldValue
        get() = state.takeIf { it.text == external } ?: TextFieldValue(external, TextRange(external.length))

    fun onValueChange(incoming: TextFieldValue) {
        val current = value
        val adjusted = caretAfterFocusTap(current, incoming, justFocused)
        // Bare en tekstendring eller et utvalg avslutter fokustrykket her. Selve trykket kan melde
        // markøren sin mer enn én gang, med frames imellom, så å slippe etter første melding lot
        // den neste legge markøren foran teksten igjen; resten slippes av tidsvinduet i
        // [rememberEndCaretField].
        if (incoming.text != current.text || !incoming.selection.collapsed) justFocused = false
        state = adjusted
        if (adjusted.text != current.text) onTextChange(adjusted.text)
    }

    /**
     * Pekerlytteren og fokuslytteren. Hører hjemme på feltets egen modifier. Pekeren leses i
     * [PointerEventPass.Initial] og konsumeres ikke: feltet selv skal få hvert trykk urørt.
     */
    val modifier: Modifier = Modifier
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    when (event.type) {
                        PointerEventType.Press ->
                            mousePressed = event.changes.any { it.type == PointerType.Mouse }
                        PointerEventType.Release -> mousePressed = false
                    }
                }
            }
        }
        .onFocusChanged { onFocusChanged(it.isFocused) }

    internal fun onFocusChanged(isFocused: Boolean) {
        if (isFocused == focused) return
        focused = isFocused
        if (isFocused && !mousePressed) {
            // Markøren flyttes bakerst med én gang, ikke bare når trykket kommer: fokus fra
            // tastaturet (Tab) eller en FocusRequester har ikke noe trykk som setter den etterpå.
            val shown = value
            state = shown.copy(selection = TextRange(shown.text.length))
            justFocused = true
            focusGeneration++
        } else if (!isFocused) {
            justFocused = false
        }
    }

    /** Holder bufferen lik det som vises, etter at komposisjonen er brukt. */
    internal fun sync() {
        val shown = value
        if (shown != state) state = shown
    }

    internal fun releaseFocusTap() {
        justFocused = false
    }
}

/**
 * Hvor lenge etter fokus en markørmelding regnes som en del av trykket som ga fokus. Kortere enn to
 * trykk etter hverandre tar — og to trykk så tett er et dobbelttrykk, som velger et ord og uansett
 * slipper gjennom.
 */
private const val FOCUS_TAP_WINDOW_MILLIS = 400L

/**
 * Husker et [EndCaretField] for en strengverdi, med [onValueChange] alltid den siste kallstedet ga.
 */
@Composable
fun rememberEndCaretField(value: String, onValueChange: (String) -> Unit): EndCaretField {
    val field = remember { EndCaretField(value) }
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    field.external = value
    field.onTextChange = { latestOnValueChange(it) }
    // Skrives i en SideEffect og ikke midt i komposisjonen som nettopp leste den — som
    // BasicTextField(String) selv gjør det, ellers ville skrivingen utløst en ny runde.
    SideEffect { field.sync() }
    // Trykket som ga fokus, melder markøren sin rett etter fokuset. Et nytt trykk etter vinduet er
    // en retting i et felt som er i bruk, og skal lande der det traff — også når fokuset kom fra
    // tastaturet og intet trykk fulgte.
    LaunchedEffect(field.focusGeneration) {
        delay(FOCUS_TAP_WINDOW_MILLIS)
        field.releaseFocusTap()
    }
    return field
}

/**
 * [BasicTextField] med samme strengbaserte parametre, men med markøren bakerst når feltet får fokus
 * — se [caretAfterFocusTap] — og plattformens egen tekstinput der den finnes (UIKit på iOS, se
 * [NativeTextInputOptions]). Bruk den i stedet for `BasicTextField(value: String, …)` i alt som tar
 * imot tekst fra en finger.
 */
@Composable
fun AppBasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = TextStyle.Default,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    cursorBrush: Brush = SolidColor(Color.Black),
    decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit =
        @Composable { innerTextField -> innerTextField() },
) {
    val field = rememberEndCaretField(value, onValueChange)
    BasicTextField(
        value = field.value,
        onValueChange = field::onValueChange,
        modifier = modifier.then(field.modifier),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions.withNativeTextInput(),
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        visualTransformation = visualTransformation,
        cursorBrush = cursorBrush,
        decorationBox = decorationBox,
    )
}
