package no.stunor.origo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.accentColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.circle


@Composable
fun LiveDot(size: Int, color: Color = accentColor()) {
    val infiniteTransition = rememberInfiniteTransition(label = "")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing)
        ), label = ""
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size.dp)
    ) {
        Icon(
            imageVector = OrigoIcons.Dot,
            contentDescription = stringResource(Res.string.circle),
            tint = color,
            modifier = Modifier.size(size.dp/2)
        )
        Canvas(modifier = Modifier.size((pulse * 2).dp)) {

            drawCircle(
                color = color.copy(alpha = 0.5f),
                radius = pulse,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Icon(
            imageVector = OrigoIcons.StatusNotStarted,
            contentDescription = stringResource(Res.string.circle),
            tint = color.copy(alpha = 0.5f),
            modifier = Modifier.size((pulse * 2).dp)
        )
    }
}
