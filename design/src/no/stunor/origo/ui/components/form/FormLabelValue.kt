package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Luften mellom etiketten og verdien når de står på samme linje. */
private val FormLabelValueSpacing: Dp = 10.dp

/** Luften mellom etiketten og verdien når verdien har falt ned på egen linje. */
private val FormLabelValueLineGap: Dp = 2.dp

/**
 * Etiketten og verdien i en formrad: side om side når begge får plass, ellers verdien på egen linje
 * under etiketten.
 *
 * Grunnen til at dette ikke bare er en `Row`: Compose måler barn uten vekt først, så en lang verdi
 * — «7. aug. 2026, 00:00 – 9. aug. 2026, 00:00» på en telefon — tar hele bredden og etterlater
 * etiketten noen få piksler. «Dato» ble da brutt til «D / at / o» nedover raden. Her måles
 * etiketten først og verdien får resten; rekker det ikke til begge, faller verdien ned på egen
 * linje i stedet for å presse etiketten sammen.
 */
@Composable
fun FormLabelValue(
    label: String,
    value: String?,
    modifier: Modifier = Modifier,
    valueModifier: Modifier = Modifier,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    valueColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = labelColor)
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = valueColor,
                    modifier = valueModifier,
                )
            }
        },
    ) { measurables, constraints ->
        val spacing = FormLabelValueSpacing.roundToPx()
        val lineGap = FormLabelValueLineGap.roundToPx()
        val labelMeasurable = measurables[0]
        val valueMeasurable = measurables.getOrNull(1)
        val bounded = constraints.hasBoundedWidth
        val available = constraints.maxWidth

        if (valueMeasurable == null) {
            val labelPlaceable = labelMeasurable.measure(constraints)
            val width = if (bounded) available else labelPlaceable.width
            return@Layout layout(width, labelPlaceable.height) { labelPlaceable.place(0, 0) }
        }

        // Intrinsikkene, ikke en prøvemåling: en Measurable kan bare måles én gang per runde.
        val labelWanted = labelMeasurable.maxIntrinsicWidth(Constraints.Infinity)
        val valueWanted = valueMeasurable.maxIntrinsicWidth(Constraints.Infinity)
        val sideBySide = !bounded || labelWanted + spacing + valueWanted <= available

        if (sideBySide) {
            val labelPlaceable = labelMeasurable.measure(
                Constraints(maxWidth = if (bounded) available else Constraints.Infinity),
            )
            val valuePlaceable = valueMeasurable.measure(
                Constraints(
                    maxWidth = if (bounded) {
                        (available - labelPlaceable.width - spacing).coerceAtLeast(0)
                    } else {
                        Constraints.Infinity
                    },
                ),
            )
            val width = if (bounded) available else labelPlaceable.width + spacing + valuePlaceable.width
            val height = maxOf(labelPlaceable.height, valuePlaceable.height)
            layout(width, height) {
                labelPlaceable.place(0, (height - labelPlaceable.height) / 2)
                valuePlaceable.place(width - valuePlaceable.width, (height - valuePlaceable.height) / 2)
            }
        } else {
            // Verdien venstrestilles under etiketten: høyrestilt over flere linjer gir en fillete
            // venstrekant, og en lang verdi er nettopp den som trenger flere linjer.
            val labelPlaceable = labelMeasurable.measure(Constraints(maxWidth = available))
            val valuePlaceable = valueMeasurable.measure(Constraints(maxWidth = available))
            layout(available, labelPlaceable.height + lineGap + valuePlaceable.height) {
                labelPlaceable.place(0, 0)
                valuePlaceable.place(0, labelPlaceable.height + lineGap)
            }
        }
    }
}
