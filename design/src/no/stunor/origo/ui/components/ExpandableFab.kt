package no.stunor.origo.ui.components
import no.stunor.origo.ui.icons.OrigoIcons

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.primaryColor

/** Ett valg i [ExpandableFab]: teksten, symbolet foran og hva det gjør. [tag] er radens test-tag. */
data class FabAction(
    val label: String,
    val icon: ImageVector?,
    val tag: String? = null,
    val onClick: () -> Unit,
)

/** Test-tagen på selve pluss-knappen i [ExpandableFab]. */
const val EXPANDABLE_FAB_TAG = "expandable-fab"

/**
 * En pluss-knapp som folder seg ut til valgene over seg når det er flere ting å legge til — «Ny avgift
 * eller tjeneste» — i stedet for en dialog med knapper. Med ett valg gjør knappen det valget med en gang.
 * Et trykk utenfor, eller på knappen igjen (den er da et kryss), legger valgene sammen.
 *
 * Står i en [BoxScope] som fyller lista den legger seg over: den tegner sitt eget slør over hele boksen
 * mens valgene er ute, og legger knappen i nedre høyre hjørne.
 */
@Composable
fun BoxScope.ExpandableFab(
    actions: List<FabAction>,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val single = actions.singleOrNull()
    val rotation by animateFloatAsState(if (expanded) 45f else 0f)

    if (expanded) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.24f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { expanded = false },
                ),
        )
    }

    Column(
        modifier = modifier.align(Alignment.BottomEnd).padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + slideInVertically { it / 4 },
            exit = fadeOut() + slideOutVertically { it / 4 },
        ) {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                actions.forEach { action ->
                    FabActionRow(action) {
                        expanded = false
                        action.onClick()
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { if (single != null) single.onClick() else expanded = !expanded },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag(EXPANDABLE_FAB_TAG),
        ) {
            Icon(
                imageVector = OrigoIcons.Plus,
                contentDescription = contentDescription,
                modifier = Modifier.rotate(rotation),
            )
        }
    }
}

/** Ett valg: teksten i en lapp, og symbolet i en liten knapp på linje med pluss-knappen. Hele raden kan trykkes. */
@Composable
private fun FabActionRow(action: FabAction, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .let { if (action.tag != null) it.testTag(action.tag) else it }
            .clickable(role = Role.Button, onClick = onClick)
            // Den lille knappen er 40 dp og pluss-knappen 56: innrykket setter dem på samme midtlinje.
            .padding(end = 8.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
        ) {
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        SmallFloatingActionButton(
            onClick = onClick,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = primaryColor(),
        ) {
            if (action.icon != null) {
                Icon(action.icon, contentDescription = null, modifier = Modifier.size(24.dp))
            } else {
                Box(Modifier.size(24.dp).background(Color.Transparent))
            }
        }
    }
}
