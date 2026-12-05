package no.stunor.origo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.OriGoTheme
import no.stunor.origo.ui.theme.foregroundColor
import org.kimplify.countries.Countries
import org.kimplify.countries.model.Alpha3Code
import org.kimplify.countries.model.Country

@Composable
fun Flag(countryCode: String, size: Dp = 24.dp) {
    val flag = flagVector(countryCode)

    if (flag == null) {
        // No country, no flag: IOF, an empty or unknown nationality. The text beside it names it.
        Icon(
            imageVector = OrigoIcons.Globe,
            contentDescription = null,
            tint = foregroundColor(),
            modifier = Modifier.size(size),
        )
        return
    }

    Image(
        imageVector = flag,
        contentDescription = getCountryFromAlpha3(countryCode)?.name?.value,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
    )
}

/**
 * The country for an alpha-3 code, or null when [alpha3Code] is not one. The shape is checked before
 * [Alpha3Code] sees it, whose constructor throws on anything else — and these codes come straight from
 * Eventor, where a missing country arrives as an empty string. A malformed code is a country we cannot
 * draw, not a crash to take the composition down with.
 */
fun getCountryFromAlpha3(alpha3Code: String): Country? {
    if (alpha3Code.length != 3 || !alpha3Code.all { it in 'A'..'Z' }) return null
    return Countries.repository.findByAlpha3(Alpha3Code(alpha3Code))
}

@Preview(showBackground = true)
@Composable
internal fun FlagNoPreview() {
    OriGoTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(8.dp)) {
                Flag("NOR", 24.dp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun FlagSePreview() {
    OriGoTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(8.dp)) {
                Flag("SE", 24.dp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun FlagIofPreview() {
    OriGoTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(8.dp)) {
                Flag("IOF", 24.dp)
            }
        }
    }
}
