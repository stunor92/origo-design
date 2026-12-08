package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import no.stunor.origo.ui.components.form.FormSearchField
import no.stunor.origo.ui.components.form.FormSection
import no.stunor.origo.ui.components.form.SearchFieldRow
import no.stunor.origo.ui.components.form.SectionCornerRadius
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.search_name_or_club

/**
 * Et søk som står for seg selv over en liste eller seksjonene sine: den samme raden som
 * [FormSearchField], i et eget kort med hjørnene og fargen til en [FormSection]. Så ser søket likt ut
 * enten det står alene eller sammen med andre rader. Står søket på noe som allerede har kortfargen,
 * gir [containerColor] det en annen.
 */
@Composable
fun PlatformSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(Res.string.search_name_or_club),
    containerColor: Color = MaterialTheme.colorScheme.surface,
) {
    SearchFieldRow(
        query = query,
        onQueryChange = onQueryChange,
        placeholder = placeholder,
        divider = false,
        // Kallstedets modifier først: marg og testtag hører til feltet, kortet ligger innenfor margen.
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SectionCornerRadius))
            .background(containerColor),
    )
}
