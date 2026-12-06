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
import no.stunor.origo.ui.components.InitialsAvatar

const val IMAGE_AVATAR_IMAGE_TAG = "image-avatar-image"
const val IMAGE_AVATAR_INITIALS_TAG = "image-avatar-initials"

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
    val url = imageUrl?.takeIf { it.isNotBlank() && !LocalInspectionMode.current }
    var state by remember(url) { mutableStateOf(LoadState.Loading) }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        if (url == null || state != LoadState.Loaded) {
            Box(Modifier.testTag(IMAGE_AVATAR_INITIALS_TAG)) {
                InitialsAvatar(fullName = name, size = size, maxInitials = shape.maxInitials)
            }
        }
        if (url != null && state != LoadState.Failed) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = if (shape == ImageAvatarShape.Photo) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier.size(size)
                    .let { if (shape == ImageAvatarShape.Photo) it.clip(CircleShape) else it }
                    .testTag(IMAGE_AVATAR_IMAGE_TAG),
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
