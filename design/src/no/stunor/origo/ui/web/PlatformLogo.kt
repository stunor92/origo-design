package no.stunor.origo.ui.web

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.vectorResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.platform_logo_apple
import origo.design.generated.resources.platform_logo_app_store
import origo.design.generated.resources.platform_logo_google_play
import origo.design.generated.resources.platform_logo_linux
import origo.design.generated.resources.platform_logo_windows

/**
 * Merket til en appbutikk eller en plattform, på lenkene som laster ned en app ([WebLandingLink]). Det er de
 * andres merker, fra Phosphor Icons (MIT), og ikke OriGo-symboler: derfor står de utenfor `OrigoIcons` og
 * tegnes ikke om. [Apple] er macOS-nedlastingen.
 */
enum class PlatformLogo { AppStore, GooglePlay, Apple, Windows, Linux }

/** Merket som vektor, i én farge, så det tar fargen til teksten ved siden av. */
val PlatformLogo.vector: ImageVector
    @Composable get() = vectorResource(
        when (this) {
            PlatformLogo.AppStore -> Res.drawable.platform_logo_app_store
            PlatformLogo.GooglePlay -> Res.drawable.platform_logo_google_play
            PlatformLogo.Apple -> Res.drawable.platform_logo_apple
            PlatformLogo.Windows -> Res.drawable.platform_logo_windows
            PlatformLogo.Linux -> Res.drawable.platform_logo_linux
        },
    )
