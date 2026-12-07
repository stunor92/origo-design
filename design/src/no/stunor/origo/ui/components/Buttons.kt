package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons

@Composable
fun AppButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        // Caller's modifier first, so a testTag/semantics lands on the button node itself — the
        // node that carries the enabled state — while the shared size and padding still win.
        modifier = modifier.fillMaxWidth().height(50.dp).padding(top = 5.dp),
        enabled = enabled,
        shape = shape,
        colors = colors,
        content = content,
    )
}

@Composable
fun AppOutlinedButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(8.dp),
    // Same split as [AppButton]: the caller's modifier goes first so a testTag lands on the button
    // node itself — the node carrying the enabled state and the click — while the shared size and
    // padding still win.
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        // The same top inset as [AppButton]. The height is set OUTSIDE the padding, so 8 dp here
        // made the filled button 45 dp tall and this one 42 — and side by side on one row (the
        // wizard footer is the first place that happens) their centres sat 1.5 dp apart.
        modifier = modifier.fillMaxWidth().height(50.dp).padding(top = 5.dp),
        enabled = enabled,
        shape = shape,
        content = content,
    )
}

/**
 * Tekstknappen med pil tilbake: veien tilbake til et tidligere steg i samme skjema, som «Tilbake til
 * personsøk» over et manuelt utfylt skjema. Forlater ikke skjemaet.
 */
@Composable
fun BackTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(onClick = onClick, modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
        Icon(
            imageVector = OrigoIcons.CaretLeft,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}
