package no.stunor.origo.ui.components.image

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.AdaptiveFormContainer
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.photo_crop_cancel
import origo.design.generated.resources.photo_crop_confirm
import origo.design.generated.resources.photo_crop_help
import origo.design.generated.resources.photo_crop_title
import kotlin.math.roundToInt

/**
 * Siden på utsnittsflata.
 *
 * Ikke [fillMaxWidth]: i den brede dialogen (`AdaptiveFormContainer(wide = true)`) er bredden opptil
 * 560 dp, og en flate som fylte den ville blitt et kvadrat på over 500 dp — høyt nok til at
 * bekreft-knappen havnet under brettekanten i den scrollbare kolonnen. En knapp som er scrollet ut
 * av syne tar ikke imot klikk i det hele tatt (`performClick()` treffer ingenting og feiler stille,
 * uten unntak) — MÅLT ved at det samme klikket fungerte så snart et `performScrollTo()` ble satt inn
 * foran. Fast størrelse holder hele arket, bekreft-knappen inkludert, innenfor det ufoldede
 * området — MÅLT for dialogvarianten (`wide = true`): innholdet blir rundt 440 dp høyt, godt
 * innenfor `heightIn(max = 680.dp)` som `AdaptiveFormContainer` i `sharedUiCore` setter for den
 * varianten. Ikke målt for `wide = false`: der bruker `AdaptiveFormContainer` en `ModalBottomSheet`
 * uten noen tilsvarende høydetak, og en telefon i landskap (~360 dp høy) er dermed ikke et scenario
 * denne konstanten er satt mot.
 */
private val CropCanvasSize = 280.dp

/**
 * Velger utsnitt før opplasting.
 *
 * Vises alltid, også for et bilde som alt er kvadratisk: et kvadratisk bilde kan også være dårlig
 * innrammet — ansiktet er sjelden midt i — og en flyt som av og til har et steg er verre å lære
 * enn en som alltid har det. Den som er fornøyd med forslaget trykker bare bekreft.
 */
@Composable
fun PhotoCropSheet(
    image: DecodedImage,
    wide: Boolean,
    onConfirm: (CropRect) -> Unit,
    onDismiss: () -> Unit,
) {
    val bitmap = remember(image) { image.toImageBitmap() }
    // Utsnittsflata er kvadratisk, og viewport er sidelengden i layoutpiksler. Den settes av
    // onSizeChanged nedenfor — en LAYOUT-hendelse, ikke en tegnehendelse — og 0f betyr «ikke målt
    // ennå». Det skillet er det som lukker vinduet beskrevet under `minScale`: onSizeChanged kjører
    // ferdig, med påfølgende rekomposisjon, i samme frame som selve layouten, altså FØR flata i det
    // hele tatt er tegnet og lenge før noen peker kan generere en gest mot `transformable` under.
    // Skulle målingen i stedet skje inne i Canvas-ens tegneblokk (som før), ville det første
    // tegnekallet kunne skrive `viewport` etter at `transformable`s lukning allerede var dannet med
    // `minScale = 0f` fanget fra komposisjonen før — et vindu der en gest rekker å kjøre med feil
    // `minScale` selv om `viewport`-delegaten selv leses fersk.
    var viewport by remember(image) { mutableFloatStateOf(0f) }
    var scale by remember(image) { mutableFloatStateOf(0f) }
    var offset by remember(image) { mutableStateOf(Offset.Zero) }

    // Minste skala som fyller flata. Under denne ville bildet sluppet sirkelen og etterlatt en
    // tom flik, og da ville brukeren valgt et utsnitt som ikke finnes i fila.
    val minScale = if (viewport <= 0f) 0f else viewport / minOf(image.width, image.height)

    fun clampOffset(candidate: Offset, atScale: Float): Offset {
        val drawnW = image.width * atScale
        val drawnH = image.height * atScale
        return Offset(
            x = candidate.x.coerceIn(minOf(viewport - drawnW, 0f), 0f),
            y = candidate.y.coerceIn(minOf(viewport - drawnH, 0f), 0f),
        )
    }

    // 4-parameter overload (centroid, zoomChange, panChange, rotationChange): den 3-parameters
    // varianten er deprecated i denne Compose-versjonen. Centroiden ignoreres bevisst — zoomen her
    // skal alltid skje om flatas eget geometriske midtpunkt (`centre` under), ikke om punktet
    // brukerens fingre tilfeldigvis møtes, slik den opprinnelige oppførselen var.
    val transform = rememberTransformableState { _, zoomChange, panChange, _ ->
        if (viewport > 0f) {
            val next = (scale * zoomChange).coerceIn(minScale, minScale * 8f)
            // Panorer om midten av flata, slik at zoom ikke drar bildet mot hjørnet.
            val centre = Offset(viewport / 2f, viewport / 2f)
            val ratio = next / scale
            scale = next
            offset = clampOffset(recentredOffset(offset, centre, ratio, panChange), next)
        }
    }

    AdaptiveFormContainer(wide = wide, onDismiss = onDismiss) {
        Column(
            modifier = Modifier.padding(16.dp).testTag("photo-crop-sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(Res.string.photo_crop_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.photo_crop_help),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("photo-crop-help"),
            )

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(CropCanvasSize)
                        .transformable(transform)
                        // Klipper bildet til kvadratet: uten dette flyter et innzoomet bilde
                        // utenfor flata og legger seg over resten av arket. Klippingen kom før fra
                        // CompositingStrategy.Offscreen, som var der for BlendMode.Clear-hullet;
                        // hullet er borte (se scrim-en i Canvas-en under), men klippingen må bli.
                        .clip(RectangleShape)
                        // Layout-hendelse, ikke tegnehendelse: se KDoc-en over `viewport` for
                        // hvorfor målingen bor her og ikke i Canvas-ens tegneblokk.
                        .onSizeChanged { size ->
                            if (viewport != size.width.toFloat()) {
                                viewport = size.width.toFloat()
                                val fill = size.width / minOf(image.width, image.height).toFloat()
                                scale = fill
                                // Åpner på det midtstilte kvadratet — samme utsnitt som
                                // centredSquare ville gitt, slik at forslaget og standardverdien
                                // er samme ting.
                                offset = Offset(
                                    x = (size.width - image.width * fill) / 2f,
                                    y = (size.width - image.height * fill) / 2f,
                                )
                            }
                        }
                        // For testene: et panorert utsnitt skal kunne skilles fra det midtstilte
                        // forslaget uten å måtte klikke gjennom noe.
                        .testTag("photo-crop-canvas"),
                ) {
                    Canvas(modifier = Modifier.size(CropCanvasSize)) {
                        if (scale > 0f) {
                            drawImage(
                                image = bitmap,
                                srcOffset = IntOffset.Zero,
                                srcSize = IntSize(image.width, image.height),
                                dstOffset = IntOffset(offset.x.roundToInt(), offset.y.roundToInt()),
                                dstSize = IntSize(
                                    (image.width * scale).roundToInt(),
                                    (image.height * scale).roundToInt(),
                                ),
                            )
                        }
                        // Sirkelen er en FORHÅNDSVISNING av det runde profilbildet — ikke et varsel
                        // om hva som klippes bort. `cropRectFrom` leverer HELE viewport-kvadratet,
                        // hjørnene inkludert; `clip` på Box-en over holder alt utenfor dette kvadratet
                        // usynlig, så det brukeren aldri ser her er også det som aldri når fila. Dempingen
                        // (ikke full skjuling) er bare for at kvadratets hjørner skal forbli lesbare
                        // som «dette er også med» mens man justerer utsnittet.
                        //
                        // Dempingen tegnes som ETT even-odd-drag — kvadratet med sirkelen som hull —
                        // og ikke som et heldekkende rektangel etterfulgt av en BlendMode.Clear-sirkel.
                        // Clear visker ut alt som alt ligger i laget under sirkelen, altså bildet
                        // selv, og da ble utsnittet et tomt hull ned til arkets bakgrunn i stedet for
                        // den eneste delen som var full styrke.
                        val radius = size.minDimension / 2f
                        // Hentet ut FØR `apply`-blokka: inni den er mottakeren Path-en, og både
                        // `size` og `center` ville da vært oppslag på den ytre DrawScope-en. De
                        // leses like godt her, der det er åpenbart hvem de tilhører.
                        val square = Rect(Offset.Zero, size)
                        val hole = Rect(center = center, radius = radius)
                        val scrim = Path().apply {
                            fillType = PathFillType.EvenOdd
                            addRect(square)
                            addOval(hole)
                        }
                        drawPath(path = scrim, color = Color.Black.copy(alpha = 0.45f))
                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f),
                            radius = radius,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("photo-crop-cancel"),
                ) { Text(stringResource(Res.string.photo_crop_cancel)) }
                Button(
                    onClick = { onConfirm(cropRectFrom(image.width, image.height, viewport, scale, offset)) },
                    modifier = Modifier.testTag("photo-crop-confirm"),
                ) { Text(stringResource(Res.string.photo_crop_confirm)) }
            }
        }
    }
}

/**
 * Utsnittet i bildets egne piksler, regnet ut av visningens skala og forskyvning.
 *
 * Klemmes inn i bildet til slutt: avrunding kan ellers gi et kvadrat som stikker én piksel utenfor,
 * og en beskjæring utenfor kilden er ikke et utsnitt — det er en krasj hos koderen. `side` klemmes
 * i BEGGE ender fordi funksjonen ikke har noen egen øvre grense på `scale` — kontrakten er
 * `side > 0` for ethvert positivt `viewport`/`scale`-par en kaller gir den, ikke bare de verdiene
 * `PhotoCropSheet` selv kan produsere (der er taket `minScale * 8`, men det er UI-ens grense, ikke
 * denne funksjonens). `CropRectFromTest`s «the crop invariant holds»-test dekker nettopp det: et
 * 400×300-bilde ved `scale = 1000f`, en skala UI-en aldri når. Med bare `coerceAtMost(...)` ville en
 * tilstrekkelig høy `scale` rundet `viewport / scale` ned til 0 — et tomt utsnitt, samme feilklasse
 * som den svarte, tomme flaten en tidligere mutasjonstest i denne featuren fant. `coerceIn(1, ...)`
 * i stedet for `coerceAtMost(...)` lukker det for ethvert input, ikke bare de UI-en selv når.
 *
 * Denne klemmingen er BEVISST doblet med `clampToImage` i `PhotoNormalisation.kt`, som kjører
 * uansett rett før tegnekallet. De to gjør ikke identisk jobb — denne binder `side` til
 * `minOf(width, height)` og `x`/`y` direkte, mens `clampToImage` heller krymper `side` rundt et
 * ankret `x`/`y` — men resultatet er alltid gyldig fra begge. `clampToImage` er den AUTORITATIVE:
 * den er det som faktisk står mellom et utsnitt og et tegnekall som får et upinnet rektangel (se
 * KDoc-en der). Klemmingen her er invariant-beviset for [cropRectFrom] alene, testet i
 * `CropRectFromTest`, og skal ikke fjernes fordi «den andre klemmer jo uansett».
 */
internal fun cropRectFrom(
    width: Int,
    height: Int,
    viewport: Float,
    scale: Float,
    offset: Offset,
): CropRect {
    if (viewport <= 0f || scale <= 0f) return centredSquare(width, height)
    val side = (viewport / scale).roundToInt().coerceIn(1, maxOf(1, minOf(width, height)))
    val x = (-offset.x / scale).roundToInt().coerceIn(0, maxOf(0, width - side))
    val y = (-offset.y / scale).roundToInt().coerceIn(0, maxOf(0, height - side))
    return CropRect(x = x, y = y, side = side)
}

/**
 * Ny forskyvning etter en zoom med faktor [ratio] rundt [centre], pluss en påfølgende panorering.
 * Et bildepunkt `p = (centre − offset) / scale` skal stå i ro under zoomen: det krever
 * `offset' = centre + ratio · (offset − centre)`, som er nøyaktig det dette regner ut.
 *
 * Egen funksjon fordi dette er den vanskeligste matematikken i fila, og fordi den — i motsetning til
 * [cropRectFrom] — ikke kan pinnes med et ekte pekerdrag i en Compose-test: `TransformableState`s
 * gestdetektor har egen touch-slop-oppførsel for zoom, så det finnes ingen driftsuavhengig måte å
 * hevde en eksakt forventet verdi gjennom en simulert pinch. Pinnet direkte, som ren funksjon, i
 * `RecentredOffsetTest`.
 */
internal fun recentredOffset(offset: Offset, centre: Offset, ratio: Float, panChange: Offset): Offset =
    (offset - centre) * ratio + centre + panChange
