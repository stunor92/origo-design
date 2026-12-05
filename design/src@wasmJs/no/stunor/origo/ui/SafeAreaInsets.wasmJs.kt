package no.stunor.origo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.browser.window
import org.w3c.dom.events.Event
import kotlin.js.ExperimentalWasmJsInterop

/**
 * The browser's `env(safe-area-inset-*)` values, non-zero only when the page asks to be laid out edge
 * to edge — the notch, the home indicator and Safari's floating toolbar all sit inside the viewport,
 * and the insets describe what they cover. Compose sizes the wasm canvas from its host element's CSS
 * pixel box, so one dp is one CSS pixel and the values can be used as padding directly.
 */
data class SafeAreaInsets(
    val top: Dp = 0.dp,
    val right: Dp = 0.dp,
    val bottom: Dp = 0.dp,
    val left: Dp = 0.dp,
) {
    companion object {
        val Zero = SafeAreaInsets()
    }
}

private const val SAFE_AREA_EVENT = "origo-safe-area-change"

private const val EDGE_TOP = 0
private const val EDGE_RIGHT = 1
private const val EDGE_BOTTOM = 2
private const val EDGE_LEFT = 3

/**
 * Current safe-area insets, recomposing when they change (rotation, the browser
 * toolbar expanding or collapsing, entering or leaving full screen).
 */
@Composable
fun rememberSafeAreaInsets(): SafeAreaInsets {
    var insets by remember { mutableStateOf(SafeAreaInsets.Zero) }

    DisposableEffect(Unit) {
        installSafeAreaProbe()

        fun read() {
            insets = SafeAreaInsets(
                top = safeAreaInsetPx(EDGE_TOP).dp,
                right = safeAreaInsetPx(EDGE_RIGHT).dp,
                bottom = safeAreaInsetPx(EDGE_BOTTOM).dp,
                left = safeAreaInsetPx(EDGE_LEFT).dp,
            )
        }

        read()
        val listener: (Event) -> Unit = { read() }
        window.addEventListener(SAFE_AREA_EVENT, listener)

        onDispose { window.removeEventListener(SAFE_AREA_EVENT, listener) }
    }

    return insets
}

/**
 * Installs (once per document) a hidden element whose padding is driven by the
 * safe-area environment variables. `getComputedStyle` resolves those to pixels,
 * which is the only reliable way to read `env()` from script — reading the custom
 * properties back off `:root` returns the unsubstituted token stream in some
 * engines.
 */
@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """
() => {
    if (window.__origoSafeArea) return;

    const state = { top: 0, right: 0, bottom: 0, left: 0 };
    window.__origoSafeArea = state;

    const probe = document.createElement('div');
    probe.setAttribute('aria-hidden', 'true');
    probe.style.cssText =
        'position:fixed;top:0;left:0;width:0;height:0;visibility:hidden;pointer-events:none;' +
        // notices.js setter --notice-safe-top til 0px mens driftsvarsel-stripa vises: stripa har da
        // alt tatt notchen, og webApp-ens toppstripe skulle ellers lagt den til en gang til.
        'padding-top:var(--notice-safe-top,env(safe-area-inset-top,0px));' +
        'padding-right:env(safe-area-inset-right,0px);' +
        // Safari 26 shrinks safe-area-inset-bottom as the Liquid Glass toolbar collapses.
        // The max variant is constant, so trailing content keeps a stable clearance
        // instead of jittering while the user scrolls. Older engines fall back to the
        // dynamic value, and everything else to zero.
        'padding-bottom:env(safe-area-max-inset-bottom,env(safe-area-inset-bottom,0px));' +
        'padding-left:env(safe-area-inset-left,0px);';
    document.body.appendChild(probe);

    const read = () => {
        const style = getComputedStyle(probe);
        const top = parseFloat(style.paddingTop) || 0;
        const right = parseFloat(style.paddingRight) || 0;
        const bottom = parseFloat(style.paddingBottom) || 0;
        const left = parseFloat(style.paddingLeft) || 0;
        if (top === state.top && right === state.right &&
            bottom === state.bottom && left === state.left) return;
        state.top = top;
        state.right = right;
        state.bottom = bottom;
        state.left = left;
        window.dispatchEvent(new Event('origo-safe-area-change'));
    };

    read();
    window.addEventListener('resize', read, { passive: true });
    window.addEventListener('orientationchange', read, { passive: true });
    window.addEventListener('pageshow', read, { passive: true });
    if (window.visualViewport) {
        window.visualViewport.addEventListener('resize', read, { passive: true });
        window.visualViewport.addEventListener('scroll', read, { passive: true });
    }
}
""",
)
private external fun installSafeAreaProbe()

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """
(edge) => {
    const state = window.__origoSafeArea;
    if (!state) return 0;
    if (edge === 0) return state.top;
    if (edge === 1) return state.right;
    if (edge === 2) return state.bottom;
    return state.left;
}
""",
)
private external fun safeAreaInsetPx(edge: Int): Double
