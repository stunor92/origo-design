package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.github.skydoves.colorpicker.compose.BrightnessSlider
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import no.stunor.origo.ui.display.brandHex
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_cancel
import origo.design.generated.resources.admin_ok

/**
 * Fargevelgeren: hjulet for kulør og metning, skyvebryteren under for lyshet, og en prøve som viser
 * hva det ble. [onPick] får `#RRGGBB` — samme format som resten av appen lagrer farger i, så en
 * valgt farge fortsatt kan leses og skrives ned av et menneske.
 *
 * [clearLabel] er ordet for «ingen farge» hos den som kaller (OriGos egen farge, standardpaletten);
 * er den satt, får dialogen en knapp som fører dit, på samme måte som `FormTimeRow` tilbyr sin.
 */
@Composable
fun ColorPickerDialog(
    title: String,
    initial: Color?,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
    clearLabel: String? = null,
    onClear: (() -> Unit)? = null,
) {
    val controller = rememberColorPickerController()
    // Hjulet åpner på fargen klubben har, eller på OriGos egen når den ikke har noen — et hjul som
    // åpner på svart ser ut som en feil. Hjulet melder ikke fra før det er målt opp, og melder
    // gjennomsiktig når det ikke har en farge ennå; ingen av delene er et valg noen har tatt, så
    // OK gir fargen dialogen ble åpnet med til den faktisk er flyttet på.
    val start = initial ?: primaryColor()
    var picked by remember { mutableStateOf(start) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            // Hjulet, bryteren og prøven er høye nok til at en liten telefon i landskap ikke
            // rekker over dem; dialogens egen tekstflate ruller ikke, så den ruller her.
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HsvColorPicker(
                    modifier = Modifier
                        .size(WheelSize)
                        .testTag("color-picker-wheel"),
                    controller = controller,
                    initialColor = start,
                    onColorChanged = { envelope ->
                        if (envelope.color.alpha > 0f) picked = envelope.color
                    },
                )
                BrightnessSlider(
                    modifier = Modifier
                        .width(WheelSize)
                        .height(28.dp)
                        .testTag("color-picker-brightness"),
                    controller = controller,
                    initialColor = start,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(picked)
                            .testTag("color-picker-preview"),
                    )
                    Text(
                        text = brandHex(picked),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("color-picker-hex"),
                    )
                }
                if (clearLabel != null && onClear != null) {
                    TextButton(
                        onClick = onClear,
                        modifier = Modifier.testTag("color-picker-clear"),
                    ) { Text(clearLabel) }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onPick(brandHex(picked)) },
                modifier = Modifier.testTag("color-picker-confirm"),
            ) { Text(stringResource(Res.string.admin_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.admin_cancel)) }
        },
    )
}

/** Hjulet i en dialog: bredt nok til å treffe en farge med fingeren, smalt nok til en telefon. */
private val WheelSize = 240.dp
