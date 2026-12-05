package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import no.stunor.origo.ui.icons.OrigoIcons
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_close

const val FORM_CONTAINER_CLOSE_TAG = "form-container-close"

/**
 * True where a native shell has already put the form in a sheet of its own — the iOS organiser
 * app's SwiftUI sheets. [AdaptiveFormContainer] then draws its content straight in, scrolling,
 * instead of opening a second dialog or bottom sheet inside the first. Only the outermost container
 * is inline: it switches the flag off for whatever it hosts, so a picker inside the form still
 * opens over it.
 */
val LocalInlineFormContainer = staticCompositionLocalOf { false }

/** Whether a pane [width] wide should host an editor as a dialog rather than a bottom sheet. */
fun usesDialogContainer(width: Dp): Boolean = width >= TwoPaneMinWidth

/** How much of the window an [AdaptiveFormContainer] takes. */
enum class FormContainerSize {
    /** An add/edit form: a 560 dp dialog, a sheet as tall as the form. */
    Regular,

    /**
     * A whole flow on top of the app — the setup wizard: a dialog filling most of the window with a
     * margin round it, so the page behind still shows, and a sheet covering nearly all the height.
     * A tap beside it does not close it: it covers so much that a stray tap at the edge is easy, and
     * would throw away whatever was in progress. The close button, Esc/back and dragging the sheet do.
     */
    Large,
}

/**
 * Hosts an add/edit form the way the pane it opens in can carry: a centred dialog when [wide],
 * a modal bottom sheet when not. Both scroll, so a long form is reachable either way.
 *
 * The dialog carries a close button in the top corner that stays put while the form scrolls:
 * tapping beside a dialog is not something anyone can be expected to know about. The sheet needs
 * none — its drag handle already says how it closes.
 *
 * [size] picks how much of the window it takes ([FormContainerSize.Large] for a whole flow), and
 * [scrollContent] = false hands the scrolling to the content: it then gets a column of bounded
 * height, where a fixed header and footer stay put round a `weight(1f)` body that scrolls itself.
 * [title] stands beside the dialog's close button, and above the sheet's content; a native sheet
 * ([LocalInlineFormContainer]) has a title of its own and draws none of it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveFormContainer(
    wide: Boolean,
    onDismiss: () -> Unit,
    size: FormContainerSize = FormContainerSize.Regular,
    scrollContent: Boolean = true,
    title: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val large = size == FormContainerSize.Large
    if (LocalInlineFormContainer.current) {
        CompositionLocalProvider(LocalInlineFormContainer provides false) {
            Column(
                modifier = if (scrollContent) {
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)
                } else {
                    Modifier.fillMaxSize()
                },
                content = content,
            )
        }
        return
    }
    if (wide) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = !large),
        ) {
            // Høyden følger vinduet (Dialog begrenser til skjermen), med et tak for svært høye skjermer.
            // Et fast tak på 680 dp gjorde et lag med flere etapper til et lite vindu midt på en
            // laptop, der mesteparten av skjemaet lå under folden.
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = if (large) {
                    // Det meste av vinduet, med marg rundt så siden bak skimtes.
                    Modifier
                        .padding(horizontal = LargeDialogMargin, vertical = LargeDialogMargin)
                        .widthIn(max = LargeDialogMaxWidth)
                        .fillMaxSize()
                } else {
                    Modifier.widthIn(max = 560.dp).heightIn(max = 1100.dp).padding(vertical = 24.dp)
                },
            ) {
                Column(modifier = if (large) Modifier.fillMaxSize() else Modifier) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.weight(1f)) { title?.invoke() }
                        DialogCloseButton(onDismiss)
                    }
                    // Lukkeknappen står utenfor rullingen, så den er der også nederst i et langt skjema.
                    Column(
                        modifier = when {
                            !scrollContent -> Modifier.weight(1f)
                            large -> Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 16.dp)
                            else -> Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 16.dp)
                        },
                        content = content,
                    )
                }
            }
        }
    } else {
        // Avlegs bare på Android, der navigation-suite-alfaen drar inn en nyere material3 enn
        // JetBrains' 1.9.0. Erstatningen (`rememberBottomSheetState`) finnes ikke der ennå, så
        // felleskoden kan ikke bytte før JetBrains-versjonen tar den igjen.
        @Suppress("DEPRECATION")
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            // En hel flyt står på panelfargen, som dialogen: tittelraden skal ikke bli en lysere stripe
            // over innholdet.
            containerColor = if (large) MaterialTheme.colorScheme.surfaceContainer else BottomSheetDefaults.ContainerColor,
        ) {
            Column(
                modifier = if (large) Modifier.fillMaxWidth().fillMaxHeight(LargeSheetHeightFraction) else Modifier.fillMaxWidth(),
            ) {
                title?.let { heading ->
                    Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) { heading() }
                }
                Column(
                    modifier = when {
                        !scrollContent -> Modifier.fillMaxWidth().weight(1f)
                        large -> Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)
                        else -> Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)
                    },
                    content = content,
                )
            }
        }
    }
}

/** The margin round [FormContainerSize.Large]'s dialog — enough for the page behind to show. */
private val LargeDialogMargin = 32.dp

/** Past this a large dialog stops growing: on a very wide screen the rows would not read as rows. */
private val LargeDialogMaxWidth = 1440.dp

/** [FormContainerSize.Large]'s sheet: nearly the whole height, with a strip of the page above it. */
private const val LargeSheetHeightFraction = 0.94f

@Composable
private fun DialogCloseButton(onClose: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClose, modifier = modifier.testTag(FORM_CONTAINER_CLOSE_TAG)) {
        Icon(
            imageVector = OrigoIcons.Close,
            contentDescription = stringResource(Res.string.admin_close),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
