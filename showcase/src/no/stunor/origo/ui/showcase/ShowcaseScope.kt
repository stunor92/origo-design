package no.stunor.origo.ui.showcase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf

/**
 * Parameterne til et eksempel. Et eksempel leser verdiene sine her i stedet for å skrive dem fast:
 * bildene på nettsiden ([ShowcaseScope.Defaults]) får standardverdien, og playgrounden
 * ([ShowcaseControls]) viser hver parameter som en kontroll og gir det som er valgt. [label] er både
 * navnet på kontrollen og nøkkelen, så den er unik i eksemplet.
 */
interface ShowcaseScope {
    @Composable
    fun text(label: String, default: String): String

    @Composable
    fun toggle(label: String, default: Boolean): Boolean

    /**
     * Nummeret på det valgte av [names], [default] fra start. Bruk [choice], som gir selve verdien.
     * Ikke generisk: et generisk `@Composable`-kall på et interface blir ugyldig wasm.
     */
    @Composable
    fun choiceIndex(label: String, names: List<String>, default: Int): Int

    /** Standardverdiene, som bildene på nettsiden tegnes med. */
    object Defaults : ShowcaseScope {
        @Composable
        override fun text(label: String, default: String) = default

        @Composable
        override fun toggle(label: String, default: Boolean) = default

        @Composable
        override fun choiceIndex(label: String, names: List<String>, default: Int) = default
    }
}

/** Ett av [options], [default] fra start; [name] er det kontrollen viser for hvert. */
@Composable
fun <T> ShowcaseScope.choice(label: String, options: List<T>, default: T, name: (T) -> String = { it.toString() }): T {
    val start = options.indexOf(default).coerceAtLeast(0)
    return options.getOrElse(choiceIndex(label, options.map(name), start)) { default }
}

/** En parameter slik playgrounden viser den. */
sealed class ShowcaseControl(val label: String) {
    class Text(label: String, val default: String) : ShowcaseControl(label)
    class Toggle(label: String, val default: Boolean) : ShowcaseControl(label)
    class Choice(label: String, val names: List<String>, val default: Int) : ShowcaseControl(label)
}

/**
 * Parameterne til eksemplet playgrounden viser, og verdiene som er valgt. [controls] fylles mens
 * eksemplet tegnes, i den rekkefølgen det leser dem; [set] og [reset] endrer det som er valgt.
 */
class ShowcaseControls : ShowcaseScope {
    val controls = mutableStateListOf<ShowcaseControl>()
    private val values = mutableStateMapOf<String, Any>()

    /** Verdien kontrollen [label] viser: den valgte, ellers standardverdien. */
    fun value(control: ShowcaseControl): Any = values[control.label] ?: when (control) {
        is ShowcaseControl.Text -> control.default
        is ShowcaseControl.Toggle -> control.default
        is ShowcaseControl.Choice -> control.default
    }

    fun set(label: String, value: Any) {
        values[label] = value
    }

    fun reset() {
        values.clear()
    }

    @Composable
    private fun register(control: ShowcaseControl) {
        SideEffect {
            if (controls.none { it.label == control.label }) controls.add(control)
        }
    }

    @Composable
    override fun text(label: String, default: String): String {
        register(ShowcaseControl.Text(label, default))
        return values[label] as? String ?: default
    }

    @Composable
    override fun toggle(label: String, default: Boolean): Boolean {
        register(ShowcaseControl.Toggle(label, default))
        return values[label] as? Boolean ?: default
    }

    @Composable
    override fun choiceIndex(label: String, names: List<String>, default: Int): Int {
        register(ShowcaseControl.Choice(label, names, default))
        return values[label] as? Int ?: default
    }
}
