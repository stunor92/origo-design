package no.stunor.origo.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.primaryColor

/**
 * The height a form row never goes below — Apple's 44 pt minimum touch target. Public because a row
 * whose content owns the tap (a text field, say) has to grow to this height *itself* to be hittable:
 * a row that is tall enough while the thing inside it is 24 dp tall still leaves 20 dp of the row
 * dead to the finger.
 */
val FormRowMinHeight: Dp = 44.dp

/** The breathing room above and below a row's content, unless the row asks for its own. */
val FormRowVerticalPadding: Dp = 11.dp

/** The inset on both sides of a row, and the divider's own start inset on a row with no [leading] slot. */
val FormRowHorizontalPadding: Dp = 13.dp

/** The gap between a row's three slots — leading, content, trailing. */
val FormRowSlotSpacing: Dp = 10.dp

/**
 * Testtag on a row's bottom divider. A section holds several, so a test matches the one it means by
 * the row around it — it exists so the divider's INSET can be asserted against the row's own text,
 * which is the whole point of letting the inset follow the leading slot.
 */
const val FORM_ROW_DIVIDER_TAG = "form-row-divider"

/**
 * A single row inside a [FormSection]. Draws an inset bottom divider when [divider] is true.
 *
 * [verticalPadding] is a knob for one case only: a row whose content is itself the touch target and
 * therefore has to reach the row's full height. Such a row passes `0.dp` and pads its own content —
 * see [FormTextRow].
 *
 * [onClickLabel] er hva skjermleseren sier at radtrykket GJØR. Uten den annonseres en klikkbar rad
 * bare som «klikkbar», og på en rad der trykket er den hyppigste handlingen — oppropsraden hekker
 * av frammøtt — er det nettopp primærhandlingen som blir den eneste uten navn, mens de sjeldnere
 * ikonene ved siden av har sitt. Den bor her og ikke i en `semantics`-blokk per rad, så enhver rad
 * i begge appene kan navngi trykket sitt på samme måte.
 *
 * [leading] er alt som står FORAN tekstkolonnen — statusikon, plasseringsmerke, profilbilde, eller
 * flere av dem i en egen `Row`. Skillelinja rykkes inn til bredden av sloten (pluss slot-avstanden),
 * så den flukter med teksten i stedet for å krysse under det som står foran den. Legger en rad
 * bildet sitt i `content` i stedet, ligger linja under bildet igjen — derfor hører alt som er
 * visuelt «foran teksten» hjemme i denne sloten.
 */
@Composable
fun FormRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    showChevron: Boolean = false,
    divider: Boolean = true,
    verticalPadding: Dp = FormRowVerticalPadding,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    // Bredden på leading-sloten, målt og ikke antatt: sloten er et vilkårlig kallsted-innhold
    // (et 20 dp-ikon, et 28 dp-merke, et 36 dp-bilde, eller flere på rad), så det finnes ingen
    // konstant å rykke inn med. Starter på 0 og settes ved første måling — ett ekstra
    // komposisjonspass for raden, og bare for rader som faktisk har en leading-slot.
    var leadingWidth by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClickLabel = onClickLabel, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .heightIn(min = FormRowMinHeight)
            .padding(horizontal = FormRowHorizontalPadding, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FormRowSlotSpacing),
    ) {
        leading?.let { slot ->
            Box(
                modifier = Modifier.onSizeChanged { size ->
                    val measured = with(density) { size.width.toDp() }
                    if (measured != leadingWidth) leadingWidth = measured
                },
            ) {
                slot()
            }
        }
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
        trailing?.invoke()
        if (showChevron) {
            Icon(
                imageVector = OrigoIcons.CaretRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
    if (divider) {
        // Innrykket følger leading-sloten framfor å være et fast tall, så linja flukter med
        // teksten i stedet for å krysse under et bilde eller et merke foran den.
        val dividerInset = if (leading != null) {
            FormRowHorizontalPadding + leadingWidth + FormRowSlotSpacing
        } else {
            FormRowHorizontalPadding
        }
        HorizontalDivider(
            modifier = Modifier
                .padding(start = dividerInset)
                .testTag(FORM_ROW_DIVIDER_TAG),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

/**
 * A [FormRow] that shows whether it is the selected one — the row whose detail is open beside it in
 * a [no.stunor.origo.ui.components.ListDetailLayout]. Tinted rather than filled, so the row's own
 * content keeps its colours and the highlight survives both themes.
 */
@Composable
fun SelectableFormRow(
    selected: Boolean,
    divider: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onClickLabel: String? = null,
    showChevron: Boolean = onClick != null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val highlight = if (selected) primaryColor().copy(alpha = 0.16f) else Color.Transparent
    FormRow(
        modifier = modifier.background(highlight),
        onClick = onClick,
        onClickLabel = onClickLabel,
        showChevron = showChevron,
        divider = divider,
        leading = leading,
        trailing = trailing,
        content = content,
    )
}
