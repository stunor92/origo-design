package no.stunor.origo.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PlatformImeOptions

@Composable
expect fun textFieldSizeModifier(): Modifier

/**
 * Plattformens egne tekstinput-valg for feltene våre, eller null der plattformen ikke har noen.
 *
 * På iOS er det Compose sin native tekstinput: feltet redigeres av UIKit, så markøren, lupa,
 * markeringen og menyen (klipp ut, lim inn, autofyll) oppfører seg som i ethvert annet iOS-felt i
 * stedet for Compose sin etterligning av dem. Den er fortsatt merket eksperimentell i Compose, og
 * derfor samlet her: skal den av igjen, er det én linje i `TextFieldPlatform.ios.kt`.
 */
internal expect val NativeTextInputOptions: PlatformImeOptions?

/**
 * [this] med [NativeTextInputOptions] — med mindre kallstedet allerede har valgt sine egne.
 *
 * Felles felt ([AppBasicTextField], [TextField], [PlatformSearchBar]) har den allerede. Et felt som
 * bruker Material sitt `OutlinedTextField` eller `TextField` direkte, må legge den på selv:
 * `keyboardOptions = KeyboardOptions(…).withNativeTextInput()`. Ellers får det Compose sin
 * etterligning på iOS. `scripts/check-native-text-input.sh` passer på det.
 */
fun KeyboardOptions.withNativeTextInput(): KeyboardOptions {
    val native = NativeTextInputOptions
    return if (platformImeOptions != null || native == null) this else copy(platformImeOptions = native)
}

/**
 * Plattformvalgene for et felt der en engangskode skal inn, eller null. På iOS er feltet merket
 * `oneTimeCode`, og da foreslår tastaturet koden fra en e-post i Mail-appen (og fra SMS).
 */
internal expect val OneTimeCodeTextInputOptions: PlatformImeOptions?

/** Tastaturet for et engangskodefelt: tall, og koden foreslått der plattformen kan det. */
fun oneTimeCodeKeyboardOptions(imeAction: ImeAction = ImeAction.Done): KeyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Number,
    imeAction = imeAction,
    platformImeOptions = OneTimeCodeTextInputOptions,
)

/**
 * Merker feltet som engangskode for autofyll-tjenesten. Det er det Android leser; iOS får det samme
 * gjennom [oneTimeCodeKeyboardOptions]. Legges på selve tekstfeltet.
 */
fun Modifier.oneTimeCodeAutofill(): Modifier = semantics { contentType = ContentType.SmsOtpCode }
