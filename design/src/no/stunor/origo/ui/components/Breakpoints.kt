package no.stunor.origo.ui.components

import androidx.compose.ui.unit.dp

/*
 * The width thresholds every adaptive screen branches on. Named rather than inlined, so a screen
 * that splits at "tablet" splits at the same width as the others and a phone never lands between
 * two different ideas of wide.
 *
 * Both are compared against the width of the *pane* a component is laid out in, not the window:
 * inside a two-pane layout the detail pane can be narrow on a wide screen.
 */

/**
 * Above this a screen shows a list and its detail side by side rather than one at a time, and an
 * editor opens as a centred dialog rather than a bottom sheet.
 */
val TwoPaneMinWidth = 600.dp

/**
 * Above this a screen can give its filters their own column beside the content instead of stacking
 * them above it. Higher than [TwoPaneMinWidth] because a filter column only pays for itself once
 * the content beside it is still comfortably readable.
 */
val SideBySideFiltersMinWidth = 900.dp

/**
 * Above this a workspace can put a side panel — a recent-reads list, a queue — beside its body
 * instead of leaving it out. Higher than [TwoPaneMinWidth] because the panel is a fixed 280.dp:
 * at 600.dp the body would be left with 320.dp, which is not enough for the detail beside it.
 */
val WorkspaceSidePanelMinWidth = 720.dp
