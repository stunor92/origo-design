package no.stunor.origo.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.foregroundColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.person
import kotlin.math.PI
import kotlin.math.sin


/**
 * The animated compass needle on its own, sized to fit inline (e.g. inside a button).
 * [Compass] wraps this in a centered column with an optional message for full-screen loading.
 */
@Composable
fun CompassSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 70.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "")

    // Main rotation - forward motion (slower: 6 seconds per full rotation)
    val mainRotation by infiniteTransition.animateFloat(
        initialValue = 0F,
        targetValue = 360F,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = FastOutSlowInEasing)
        ), label = "main"
    )

    // Back-adjust effect - periodic backward correction (slower: 2.5 seconds per cycle)
    val backAdjust by infiniteTransition.animateFloat(
        initialValue = 0F,
        targetValue = 360F,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing)
        ), label = "adjust"
    )

    // Calculate the adjustment angle (smaller adjustment: ±15 degrees)
    val adjustmentAngle = (sin(backAdjust.toDouble() * PI / 180.0) * 15).toFloat()

    // Final angle: main rotation with periodic back-adjustments
    val finalAngle = mainRotation + adjustmentAngle

    Icon(
        modifier = modifier
            .size(size)
            .rotate(finalAngle),
        tint = tint,
        imageVector = OrigoIcons.RaceDay,
        contentDescription = stringResource(Res.string.person)
    )
}


@Composable
fun Compass(modifier: Modifier = Modifier.fillMaxSize(), message: String? = null) {
    Column(
    modifier = modifier.padding(10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
    )
    {
        CompassSpinner(size = 70.dp)

        message?.let {
            Text(
                text = it,
                color = foregroundColor()
            )
        }


    }
}
