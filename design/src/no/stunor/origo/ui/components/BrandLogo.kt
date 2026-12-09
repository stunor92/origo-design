package no.stunor.origo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.LocalOriGoDarkTheme
import no.stunor.origo.ui.theme.OriBrand
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.oricourse_merke_lys
import origo.design.generated.resources.oricourse_merke_mork
import origo.design.generated.resources.oricourse_ordmerke_lys
import origo.design.generated.resources.oricourse_ordmerke_mork
import origo.design.generated.resources.oridrive_merke_lys
import origo.design.generated.resources.oridrive_merke_mork
import origo.design.generated.resources.oridrive_ordmerke_lys
import origo.design.generated.resources.oridrive_ordmerke_mork
import origo.design.generated.resources.origo_merke_lys
import origo.design.generated.resources.origo_merke_mork
import origo.design.generated.resources.origo_ordmerke_lys
import origo.design.generated.resources.origo_ordmerke_mork
import origo.design.generated.resources.orimap_merke_lys
import origo.design.generated.resources.orimap_merke_mork
import origo.design.generated.resources.orimap_ordmerke_lys
import origo.design.generated.resources.orimap_ordmerke_mork

/** Hvilken del av logoen: hele ordmerket («Origo», «Orimap», «Oridrive», «Oricourse») eller kompass-O-en alene. */
enum class BrandLogoKind { Wordmark, Mark }

/**
 * Logofilen for [brand], [kind] og bakgrunnen. På lys bunn er «Ori» og ringen svarte, på mørk bunn
 * hvite. Nålen og skriften beholder merkefargen i begge.
 */
fun brandLogoResource(brand: OriBrand, kind: BrandLogoKind, onDark: Boolean): DrawableResource = when (brand) {
    OriBrand.OriGo -> when (kind) {
        BrandLogoKind.Wordmark -> if (onDark) Res.drawable.origo_ordmerke_mork else Res.drawable.origo_ordmerke_lys
        BrandLogoKind.Mark -> if (onDark) Res.drawable.origo_merke_mork else Res.drawable.origo_merke_lys
    }
    OriBrand.OriMap -> when (kind) {
        BrandLogoKind.Wordmark -> if (onDark) Res.drawable.orimap_ordmerke_mork else Res.drawable.orimap_ordmerke_lys
        BrandLogoKind.Mark -> if (onDark) Res.drawable.orimap_merke_mork else Res.drawable.orimap_merke_lys
    }
    OriBrand.OriDrive -> when (kind) {
        BrandLogoKind.Wordmark -> if (onDark) Res.drawable.oridrive_ordmerke_mork else Res.drawable.oridrive_ordmerke_lys
        BrandLogoKind.Mark -> if (onDark) Res.drawable.oridrive_merke_mork else Res.drawable.oridrive_merke_lys
    }
    OriBrand.OriCourse -> when (kind) {
        BrandLogoKind.Wordmark -> if (onDark) Res.drawable.oricourse_ordmerke_mork else Res.drawable.oricourse_ordmerke_lys
        BrandLogoKind.Mark -> if (onDark) Res.drawable.oricourse_merke_mork else Res.drawable.oricourse_merke_lys
    }
}

/**
 * Logoen til [brand]. Filene er beskåret til selve merket, så gi den frisone i oppsettet: minst
 * høyden på O-en rundt. Under 90 dp bredde leses ikke ordmerket, bruk da [BrandLogoKind.Mark].
 * [onDark] gjelder flaten logoen står på, som i mørkt tema er mørk. På foto: `onDark = true`.
 */
@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    brand: OriBrand = LocalOriBrand.current,
    kind: BrandLogoKind = BrandLogoKind.Wordmark,
    onDark: Boolean = LocalOriGoDarkTheme.current,
    contentDescription: String? = brand.displayName,
) {
    Image(
        painter = painterResource(brandLogoResource(brand, kind, onDark)),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
