package no.stunor.origo.ui.components


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.accentColor
import no.stunor.origo.ui.theme.backgroundColor
import no.stunor.origo.ui.theme.entryColor
import no.stunor.origo.ui.theme.resultColor
import no.stunor.origo.ui.theme.startColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.cancelled
import origo.design.generated.resources.circle
import origo.design.generated.resources.result
import origo.design.generated.resources.start


@Composable
fun ResultIcon(
    modifier: Modifier,
    colored: Boolean = true
    ) {
    Box(modifier = modifier) {
        Icon(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center),
            imageVector = OrigoIcons.Dot,
            tint = if (colored) resultColor() else backgroundColor(),
            contentDescription = stringResource(Res.string.circle)
        )
        Icon(
            modifier = Modifier
                .fillMaxSize(0.6f)
                .align(Alignment.Center),
            imageVector = OrigoIcons.Results,
            tint = if (colored) backgroundColor() else resultColor(),
            contentDescription = stringResource(Res.string.result)
        )
    }
}
@Composable
fun StartIcon(
    modifier: Modifier,
    colored: Boolean = true
) {
    Icon(
        modifier = modifier,
        imageVector = OrigoIcons.Clock,
        tint = if (colored) startColor() else backgroundColor(),
        contentDescription = stringResource(Res.string.start)
    )
}

@Composable
fun EntryIcon(
    modifier: Modifier,
    colored: Boolean = true
) {
    Icon(
        modifier = modifier,
        imageVector = OrigoIcons.StatusDone,
        tint = if (colored) entryColor() else backgroundColor(),
        contentDescription = stringResource(Res.string.start)
    )
}


@Composable
fun CancelledIcon(
    modifier: Modifier,
    tint: Color = accentColor(),
    circle: Boolean = false
) {
    if(circle){
        Box(modifier = modifier) {
            Icon(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                imageVector = OrigoIcons.Dot,
                tint = accentColor(),
                contentDescription = stringResource(Res.string.circle)
            )
            Icon(
                modifier = Modifier
                    .fillMaxSize(0.6f)
                    .align(Alignment.Center),
                imageVector = OrigoIcons.Cancelled,
                tint = backgroundColor(),
                contentDescription = stringResource(Res.string.cancelled)
            )
        }
    }else {
        Icon(
            modifier = modifier,
            imageVector = OrigoIcons.Cancelled,
            contentDescription = stringResource(Res.string.cancelled),
            tint = tint
        )
    }
}




