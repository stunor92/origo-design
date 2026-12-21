package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.alertColor
import no.stunor.origo.ui.theme.errorRed
import no.stunor.origo.ui.theme.primaryColor
import no.stunor.origo.ui.theme.successColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.section_status_attention
import origo.design.generated.resources.section_status_done
import origo.design.generated.resources.section_status_missing
import origo.design.generated.resources.section_status_not_done

/** Testtag på merket. Teksten er lokalisert og duger ikke som velger i tester. */
const val SECTION_HEADER_BADGE_TAG = "section-header-badge"

/** Testtag på statusmerket foran tittelen ([SectionStatus]). */
const val SECTION_HEADER_STATUS_TAG = "section-header-status"

/** Luften over en [SectionHeader] når kallstedet ikke ber om noe annet. */
val SectionHeaderTopPadding: Dp = 20.dp

/**
 * Hvor en del av en skjerm står. Det vises som et merke ved overskriften til delen ([SectionHeader],
 * `FormSection(headerStatus = …)`), ikke som en rad i et skjema: et skjema er noe man fyller ut, og en rad
 * som bare sier «ferdig» ser ut som et felt.
 */
enum class SectionStatus {
    /** Ferdig: grønn hake. */
    Done,

    /** Noe må gjøres eller ses på: gul trekant. */
    Attention,

    /** Noe mangler eller er feil, og det stopper det som kommer etter: rødt. */
    Missing,

    /** Ikke gjort ennå: grått, uten å be om noe. */
    NotDone,
}

/**
 * Merket for [status], i fargen som hører til. Skjermleseren får tilstanden i ord. [SectionHeader] tegner det
 * foran tittelen; det står her for seg så en oversikt over flere deler kan vise det samme merket.
 */
@Composable
fun SectionStatusMark(status: SectionStatus, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    // Fargene hentes ubetinget: de er selv composables, og rene oppslag mot temaet.
    val done = successColor()
    val attention = alertColor()
    val missing = errorRed()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val (icon, tint, label) = when (status) {
        SectionStatus.Done -> Triple(OrigoIcons.StatusDone, done, Res.string.section_status_done)
        SectionStatus.Attention -> Triple(OrigoIcons.StatusWarning, attention, Res.string.section_status_attention)
        SectionStatus.Missing -> Triple(OrigoIcons.StatusError, missing, Res.string.section_status_missing)
        SectionStatus.NotDone -> Triple(OrigoIcons.StatusMinus, muted, Res.string.section_status_not_done)
    }
    Icon(
        imageVector = icon,
        contentDescription = stringResource(label),
        tint = tint,
        modifier = modifier.size(size),
    )
}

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
 *
 * [status] sier hvor delen under overskriften står ([SectionStatus]), som et merke foran tittelen. Uten den
 * er overskriften som før, og med den er den like høy, så skjermen ikke flytter seg når en del blir ferdig.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    color: Color = primaryColor(),
    topPadding: Dp = SectionHeaderTopPadding,
    status: SectionStatus? = null,
) {
    if (badge == null && status == null) {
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
    ) {
        status?.let {
            SectionStatusMark(it, Modifier.testTag(SECTION_HEADER_STATUS_TAG))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.weight(1f, fill = false),
        )
        badge?.let {
            Spacer(Modifier.width(8.dp))
            Text(
                text = it,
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
}

/** Overskriften fra 1.7, uten [SectionStatus]. */
@Deprecated("Har fått status.", level = DeprecationLevel.HIDDEN)
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    color: Color = primaryColor(),
    topPadding: Dp = SectionHeaderTopPadding,
) = SectionHeader(title = title, modifier = modifier, badge = badge, color = color, topPadding = topPadding, status = null)
