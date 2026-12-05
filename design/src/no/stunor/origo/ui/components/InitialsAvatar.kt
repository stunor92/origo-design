package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.absoluteValue

private val AVATAR_PALETTE = listOf(
    Color(0xFFB85614),
    Color(0xFF7A3A0A),
    Color(0xFFD4855C),
    Color(0xFF5C3000),
    Color(0xFFE8A87C),
)

public fun initialsFor(fullName: String, maxInitials: Int = 2): String =
    fullName.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(maxInitials)
        .joinToString("") { it.first().uppercaseChar().toString() }

public fun avatarColorFor(fullName: String): Color =
    AVATAR_PALETTE[fullName.hashCode().absoluteValue % AVATAR_PALETTE.size]

fun avatarFontSize(size: Dp, initials: String): TextUnit =
    (size.value * if (initials.length <= 1) 0.6f else 0.4f).sp

@Composable
fun InitialsAvatar(fullName: String, size: Dp = 36.dp, maxInitials: Int = 2) {
    val initials = initialsFor(fullName, maxInitials)
    Box(
        modifier = Modifier
            .size(size)
            .background(avatarColorFor(fullName), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val fontSize = avatarFontSize(size, initials)
        Text(
            text = initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            // Linjehøyden lik skriften, og bokstaven midt i den. Arvet stilen sin fra omgivelsene,
            // fikk en liten sirkel — klubblogoen på en skjermrad — en tekstboks på 24 sp, og
            // bokstaven havnet nederst og ble kuttet.
            style = TextStyle(
                fontSize = fontSize,
                lineHeight = fontSize,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both,
                ),
            ),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.wrapContentSize(unbounded = true),
        )
    }
}
