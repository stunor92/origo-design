package no.stunor.origo.ui.components.image

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import no.stunor.origo.ui.components.Flag
import no.stunor.origo.ui.components.InitialsAvatar

const val IMAGE_AVATAR_IMAGE_TAG = "image-avatar-image"
const val IMAGE_AVATAR_INITIALS_TAG = "image-avatar-initials"
const val FLAG_LOGO_IMAGE_TAG = "flag-logo-image"
const val FLAG_LOGO_FLAG_TAG = "flag-logo-flag"

/** Hvordan [ImageAvatar] tegner bildet. */
enum class ImageAvatarShape(internal val maxInitials: Int) {
    /** Et profilbilde: beskåret til en sirkel, med to initialer når det mangler. */
    Photo(maxInitials = 2),

    /** En logo: hele bildet, uten beskjæring og med bakgrunnen urørt, og én initial når den mangler. */
    Logo(maxInitials = 1),
}

/**
 * Et bilde fra en adresse, med [InitialsAvatar] for [name] til bildet er lastet, og i stedet for det når
 * adressen mangler eller ikke gir noe bilde (for eksempel en 404 for en klubb uten logo). Komponenten
 * vet ikke hva bildet er: adressen bygges av appen.
 *
 * Bildet hentes med Coil og Ktor. Appen sørger for Ktor-motoren (OkHttp, Darwin); i nettleseren har
 * Ktor den selv. `AsyncImage` og ikke `SubcomposeAsyncImage`, fordi `SubcomposeLayout` ikke kan
 * måles intrinsisk og krasjer i lazy lister og nedtrekksmenyer.
 */
@Composable
fun ImageAvatar(
    imageUrl: String?,
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    shape: ImageAvatarShape = ImageAvatarShape.Photo,
    contentDescription: String? = null,
) {
    RemoteImage(
        imageUrl = imageUrl,
        size = size,
        modifier = modifier,
        circle = shape == ImageAvatarShape.Photo,
        contentDescription = contentDescription,
        testTag = IMAGE_AVATAR_IMAGE_TAG,
    ) {
        Box(Modifier.testTag(IMAGE_AVATAR_INITIALS_TAG)) {
            InitialsAvatar(fullName = name, size = size, maxInitials = shape.maxInitials)
        }
    }
}

/**
 * En logo, med flagget til [countryCode] til den er lastet, og i stedet for den når adressen mangler eller ikke gir
 * noe bilde. For det som hører til et land og kan ha en logo: flere i samme land skilles på logoen.
 */
@Composable
fun FlagLogo(
    logoUrl: String?,
    countryCode: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    contentDescription: String? = null,
) {
    RemoteImage(logoUrl, size, modifier, circle = false, contentDescription = contentDescription, testTag = FLAG_LOGO_IMAGE_TAG) {
        Box(Modifier.testTag(FLAG_LOGO_FLAG_TAG)) { Flag(countryCode, size) }
    }
}

/** Bildet fra adressen, og [placeholder] til det er lastet eller når det ikke finnes. [circle] beskjærer det. */
@Composable
private fun RemoteImage(
    imageUrl: String?,
    size: Dp,
    modifier: Modifier,
    circle: Boolean,
    contentDescription: String?,
    testTag: String,
    placeholder: @Composable () -> Unit,
) {
    val url = imageUrl?.takeIf { it.isNotBlank() && !LocalInspectionMode.current }
    var state by remember(url) { mutableStateOf(LoadState.Loading) }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        if (url == null || state != LoadState.Loaded) {
            placeholder()
        }
        if (url != null && state != LoadState.Failed) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = if (circle) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier.size(size)
                    .let { if (circle) it.clip(CircleShape) else it }
                    .testTag(testTag),
                onState = { painterState ->
                    state = when (painterState) {
                        is AsyncImagePainter.State.Success -> LoadState.Loaded
                        is AsyncImagePainter.State.Error -> LoadState.Failed
                        else -> LoadState.Loading
                    }
                },
            )
        }
    }
}

private enum class LoadState { Loading, Loaded, Failed }
