package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.primaryColor

/**
 * Standardbredden en matrisekolonne har. [MatrixHeaderCell] og [MatrixCell] leser den samme
 * verdien, så overskrifta står over verdien sin uten at kalleren må holde to tall i takt.
 */
val MatrixCellWidth: Dp = 96.dp

/** Cellenes minste høyde: lav nok til at en matrise med mange rader fortsatt er en matrise. */
private val MatrixCellMinHeight: Dp = 36.dp

/**
 * Kolonneoverskrifta over en [MatrixCell]-kolonne: samme [width] som cellene under, dempet
 * farge, sentrert. Etikettene i en matrise er korte («L1», «Dag 2»), så teksten kuttes med
 * ellipse heller enn å bryte og skyve resten av raden.
 */
@Composable
fun MatrixHeaderCell(
    text: String,
    modifier: Modifier = Modifier,
    width: Dp = MatrixCellWidth,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.width(width).padding(horizontal = 8.dp),
    )
}

/**
 * Én fastbrei celle i en matrise — et rutenett der raden er én ting (et lag, en klasse) og
 * kolonnen én annen (en etappe, en dag) og cellen er verdien i krysset. Tre tilstander, alle fra
 * temaet så de følger lys/mørk modus:
 *
 * - **Valgt** ([selected]): cellen har en verdi — samme tone som [no.stunor.origo.ui.components.form.SelectableFormRow]
 *   tegner den valgte lista-raden i, så «har noe» ser likt ut i matrise og liste.
 * - **Uvalgt**: bare en tynn ramme, verdien (typisk «—») i den dempede tekstfargen.
 * - **Feil** ([error]): verdien er der, men er ikke lenger gyldig — feilrampen, med [leading] som
 *   plass til et varselikon foran teksten.
 *
 * `onClick == null` er en celle uten noe å trykke på i det hele tatt (det finnes ingen rad bak
 * krysset); den tegnes i den deaktiverte tekstfargen og bærer ingen klikk-handling. [selected]
 * ligger i semantikken, så en test kan lese tilstanden uten å lese en bakgrunnsfarge.
 */
@Composable
fun MatrixCell(
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    width: Dp = MatrixCellWidth,
    selected: Boolean = false,
    error: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    val enabled = onClick != null
    val shape = MaterialTheme.shapes.small
    val container = when {
        error -> MaterialTheme.colorScheme.errorContainer
        selected -> primaryColor().copy(alpha = 0.16f)
        else -> Color.Transparent
    }
    val content = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        error -> MaterialTheme.colorScheme.error
        selected -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = modifier
            .width(width)
            .heightIn(min = MatrixCellMinHeight)
            .clip(shape)
            .background(container)
            .then(if (!selected && !error) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { this.selected = selected }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = content,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
