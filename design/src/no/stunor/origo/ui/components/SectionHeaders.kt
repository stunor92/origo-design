package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.primaryColor

/** Testtag på merket. Teksten er lokalisert og duger ikke som velger i tester. */
const val SECTION_HEADER_BADGE_TAG = "section-header-badge"

/** Luften over en [SectionHeader] når kallstedet ikke ber om noe annet. */
val SectionHeaderTopPadding: Dp = 20.dp

/**
 * Seksjonsoverskrift, eventuelt med et merke til høyre. Merket brukes til å si hvilket omfang
 * seksjonen har når ett skjermbilde blander event-bredt og dag-scopet innhold — «Alle dager» mot
 * datoen for løpsdagen. [badge] = null gir nøyaktig samme utseende som før merket fantes.
 *
 * [color] lar en seksjon som selv bærer et signal som ellers varierer per rad — oppropets
 * nedtelling er per starttid, ikke per løper — flytte det signalet opp uten å miste fargen det
 * hadde i raden. Default er uendret fra før parameteren fantes.
 *
 * [topPadding] er luften over overskriften. 20 dp skiller seksjoner på et skjema; en lang liste der
 * hver seksjon er én gruppe av samme slag — oppropets starttider — trenger bare nok til at
 * overskriften hører til kortet under og ikke det over.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    color: Color = primaryColor(),
    topPadding: Dp = SectionHeaderTopPadding,
) {
    if (badge == null) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = modifier
                .fillMaxWidth()
                .padding(start = 4.dp, top = topPadding, bottom = 6.dp),
        )
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = topPadding, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.weight(1f, fill = false),
        )
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier
                .testTag(SECTION_HEADER_BADGE_TAG)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
