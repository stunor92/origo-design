package no.stunor.origo.ui.components.form

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.SectionHeader
import no.stunor.origo.ui.components.SectionHeaderTopPadding
import no.stunor.origo.ui.components.SectionStatus
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.primaryColor

/**
 * Luften over en seksjon — de samme 20 dp [SectionHeader] legger over overskriften sin. Navngitt og
 * delt nettopp fordi seksjoner uten overskrift skal få like mye luft som seksjoner med; kom avstanden
 * bare fra overskriften, ville en skjerm av headerløse seksjoner fått kortene limt på hverandre.
 */
val FormSectionSpacing: Dp = SectionHeaderTopPadding

/** iOS-style "inset grouped" container: optional header, a rounded surface card of rows, optional footer help text. */
@Composable
fun FormSection(
    modifier: Modifier = Modifier,
    header: String? = null,
    // Default = samme farge overskriften alltid har hatt. Egen parameter, ikke en fast farge på
    // [SectionHeader]: bare oppropets seksjonsoverskrift trenger å si «dette starter nå» i
    // aksentfarge — resten av appen skal se nøyaktig ut som før.
    headerColor: Color? = null,
    // Null som før parameteren fantes: de fleste skjermer har bare én seksjon med denne
    // overskriften om gangen, og teksten selv er uansett ikke noe en test skal låse seg til (se
    // [footerTestTag]). Oppropet er unntaket — mange seksjonsoverskrifter samtidig, og en av dem
    // bærer et signal (nedtellingen) en test faktisk skal kunne bevise er der.
    headerTestTag: String? = null,
    footer: String? = null,
    badge: String? = null,
    // Hvor seksjonen står, som et merke foran overskriften ([SectionStatus]): status vises ved overskriften,
    // ikke som en rad i kortet, som er til å fylle ut. Krever [header].
    headerStatus: SectionStatus? = null,
    // Default holder eksisterende kallsteder (og PersonPhotoEditorTest) uendret. Egen parameter,
    // ikke en fast streng: en skjerm med to FormSection-footere i samme komposisjon ville ellers
    // fått to noder med samme tag, og "expected exactly 1 node" fra den testen som først traff det.
    footerTestTag: String = "form-section-footer",
    // Null = en vanlig seksjon. Satt gjør overskriften til en bryter med en pil som skjuler og
    // viser kortet — for innstillinger med gode forvalg som bare noen få trenger å se. Krever
    // [header]; [footer] vises uansett, så en sammenslått seksjon kan oppsummere det den skjuler.
    expanded: Boolean? = null,
    onExpandedChange: (Boolean) -> Unit = {},
    // Sidemargen seksjonen legger rundt seg selv. 0 der seksjonen står i en kolonne som allerede
    // har marg — ellers blir kortet smalere enn naboene sine, som på løperdetaljene.
    horizontalPadding: Dp = 16.dp,
    // Luften over seksjonen. Default er den samme for seksjoner med og uten overskrift; en lang
    // liste av like seksjoner (oppropets starttider) kan be om mindre, se [SectionHeader].
    topSpacing: Dp = FormSectionSpacing,
    // Noe som hører til seksjonen men ikke er en rad — metodevelgeren i «Utstyr». Står mellom overskriften og
    // kortet, rett på bakgrunnen, slik et valg som styrer radene under står over dem i iOS-skjemaet.
    above: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            // Bare uten overskrift: med overskrift bærer SectionHeader allerede den samme luften,
            // og begge to ville gitt dobbel avstand akkurat der den var riktig fra før.
            .padding(top = if (header == null) topSpacing else 0.dp),
    ) {
        header?.let {
            val color = headerColor ?: primaryColor()
            val tagModifier = headerTestTag?.let { tag -> Modifier.testTag(tag) } ?: Modifier
            if (expanded == null) {
                SectionHeader(title = it, badge = badge, color = color, modifier = tagModifier, topPadding = topSpacing, status = headerStatus)
            } else {
                Row(
                    modifier = tagModifier.fillMaxWidth().clickable { onExpandedChange(!expanded) },
                    verticalAlignment = Alignment.Bottom,
                ) {
                    SectionHeader(
                        title = it,
                        badge = badge,
                        color = color,
                        modifier = Modifier.weight(1f),
                        topPadding = topSpacing,
                        status = headerStatus,
                    )
                    Icon(
                        imageVector = OrigoIcons.CaretDown,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier
                            .padding(end = 4.dp, bottom = 6.dp)
                            .size(14.dp)
                            .graphicsLayer { rotationZ = if (expanded) 180f else 0f },
                    )
                }
            }
        }
        above?.let { slot ->
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) { slot() }
        }
        AnimatedVisibility(visible = expanded != false) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(SectionCornerRadius))
                    .background(MaterialTheme.colorScheme.surface),
                content = content,
            )
        }
        footer?.let {
            // Egen testTag: teksten selv er ikke noe testene skal låse seg til (maskinavhengig,
            // og oversettes), men AT den står der er ikke valgfritt — se PersonPhotoEditorTest.
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp, end = 4.dp).testTag(footerTestTag),
            )
        }
    }
}

/** Seksjonen fra 1.7, uten [SectionStatus] ved overskriften. */
@Deprecated("Har fått headerStatus.", level = DeprecationLevel.HIDDEN)
@Composable
fun FormSection(
    modifier: Modifier = Modifier,
    header: String? = null,
    headerColor: Color? = null,
    headerTestTag: String? = null,
    footer: String? = null,
    badge: String? = null,
    footerTestTag: String = "form-section-footer",
    expanded: Boolean? = null,
    onExpandedChange: (Boolean) -> Unit = {},
    horizontalPadding: Dp = 16.dp,
    topSpacing: Dp = FormSectionSpacing,
    above: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) = FormSection(
    modifier = modifier,
    header = header,
    headerColor = headerColor,
    headerTestTag = headerTestTag,
    footer = footer,
    badge = badge,
    headerStatus = null,
    footerTestTag = footerTestTag,
    expanded = expanded,
    onExpandedChange = onExpandedChange,
    horizontalPadding = horizontalPadding,
    topSpacing = topSpacing,
    above = above,
    content = content,
)

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
internal fun FormSectionPreview() {
    no.stunor.origo.ui.theme.OriGoTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            FormSection(header = "Detaljer", footer = "Hjelpetekst under gruppa.") {
                FormRow(trailing = { Text("Herre") }) { Text("Kjønn") }
                FormRow(divider = false, trailing = { Text("Elite") }) { Text("Type") }
            }
        }
    }
}
