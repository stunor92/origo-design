package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.stunor.origo.ui.theme.backgroundOrange
import no.stunor.origo.ui.theme.errorRed
import no.stunor.origo.ui.theme.foregroundColor


@Composable

fun TextField(
    modifier: Modifier = Modifier,
    text: String = "",
    onTextChange: (String) -> Unit = {},
    label: String = "",
    icon: ImageVector? = null,
    iconDescription: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,

    ) {
    val field = rememberEndCaretField(text, onTextChange)
    TextField(
        value = field.value,
        onValueChange = field::onValueChange,
        label = { Text(label) },
        leadingIcon = {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconDescription,
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType).withNativeTextInput(),
        singleLine = true,
        modifier = modifier.fillMaxWidth().then(textFieldSizeModifier()).then(field.modifier),
        shape = RoundedCornerShape(30.dp),
        colors = TextFieldColors(
            unfocusedContainerColor = backgroundOrange(),
            focusedContainerColor = backgroundOrange(),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Color.White,
            disabledContainerColor = Color.Gray,
            disabledIndicatorColor = Color.Transparent,
            errorContainerColor = errorRed(),
            disabledTextColor = foregroundColor(),
            errorTextColor = errorRed(),
            disabledLabelColor = Color.Gray,
            disabledLeadingIconColor = Color.Gray,
            disabledTrailingIconColor = Color.Gray,
            disabledPlaceholderColor = Color.Gray,
            disabledPrefixColor = Color.Gray,
            disabledSuffixColor = Color.Gray,
            disabledSupportingTextColor = Color.Gray,
            errorCursorColor = errorRed(),
            errorIndicatorColor = errorRed(),
            errorLabelColor = errorRed(),
            errorLeadingIconColor = errorRed(),
            errorPlaceholderColor = errorRed(),
            errorPrefixColor = errorRed(),
            errorSuffixColor = errorRed(),
            errorSupportingTextColor = errorRed(),
            errorTrailingIconColor = errorRed(),
            focusedLabelColor = foregroundColor(),
            focusedLeadingIconColor = foregroundColor(),
            focusedPlaceholderColor = foregroundColor(),
            focusedPrefixColor = foregroundColor(),
            focusedSuffixColor = foregroundColor(),
            focusedSupportingTextColor = foregroundColor(),
            focusedTrailingIconColor = foregroundColor(),
            unfocusedLabelColor = foregroundColor(),
            unfocusedLeadingIconColor = foregroundColor(),
            unfocusedPlaceholderColor = foregroundColor(),
            unfocusedPrefixColor = foregroundColor(),
            unfocusedSuffixColor = foregroundColor(),
            unfocusedSupportingTextColor = foregroundColor(),
            unfocusedTrailingIconColor = foregroundColor(),
            focusedTextColor = foregroundColor(),
            textSelectionColors = TextSelectionColors(
                handleColor = foregroundColor(),
                backgroundColor = backgroundOrange()
            ),
            unfocusedTextColor = foregroundColor()
        ),

        )
}

@Composable
fun CardTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isPassword: Boolean = false,
    showDivider: Boolean = true,
    icon: ImageVector? = null,
    // Lands directly on the BasicTextField below — not on the Row — so a testTag here reaches
    // the node that actually carries the RequestFocus/SetText semantics actions
    // (performTextInput needs the tagged node itself to carry them, not a merged ancestor).
    modifier: Modifier = Modifier,
) {
    val textColor = MaterialTheme.colorScheme.onSurface
    val hintColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val primaryColor = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        AppBasicTextField(
            value = value,
            onValueChange = onValueChange,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            singleLine = true,
            cursorBrush = SolidColor(primaryColor),
            textStyle = TextStyle(fontSize = 16.sp, color = textColor),
            modifier = modifier.weight(1f).padding(start = if (icon != null) 10.dp else 0.dp),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(text = label, fontSize = 16.sp, color = hintColor)
                    }
                    innerTextField()
                }
            },
        )
    }
    if (showDivider) {
        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))
    }
}
