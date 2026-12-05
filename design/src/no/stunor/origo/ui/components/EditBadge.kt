package no.stunor.origo.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons

/**
 * Blyanten oppå et bilde man kan bytte — klubblogoen og profilbildet.
 *
 * Merket ER hele inngangen til å endre bildet: ingen av de to skjermene har en egen bilde-seksjon,
 * fordi det stedet man ser bildet er det stedet man vil endre det.
 *
 * [saving] gjør det uklikkbart og bytter blyanten med en spinner. Uten det ville et nytt trykk
 * startet en ny opplasting oppå den som holder på.
 */
@Composable
fun EditBadge(
    saving: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .size(28.dp)
            .then(if (saving) Modifier else Modifier.clickable(onClick = onClick))
            .semantics { this.contentDescription = contentDescription }
            .testTag(testTag),
    ) {
        // fillMaxSize: uten den ville innholdet lagt seg i hjørnet av den 28 dp store flaten i
        // stedet for midt i den.
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (saving) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            } else {
                Icon(
                    imageVector = OrigoIcons.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
