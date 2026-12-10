package no.stunor.origo.ui.components.map

/**
 * Flisene under kartet: en adresse med `{z}`, `{x}` og `{y}`, og kildehenvisningen som skal stå på kartet
 * ([attribution], som lenker til [attributionUrl]).
 *
 * [userAgent] sendes med hver flis der appen selv henter dem (Android, iOS og desktop); i nettleseren
 * sender nettleseren sin egen. OpenStreetMap krever en egen User-Agent som navngir appen, så en app som
 * viser [OpenStreetMap] utenfor nettleseren setter den med [withUserAgent].
 */
data class TileSource(
    val urlTemplate: String,
    val attribution: String,
    val attributionUrl: String? = null,
    val minZoom: Int = 0,
    val maxZoom: Int = 19,
    val userAgent: String? = null,
) {
    fun url(z: Int, x: Int, y: Int): String =
        urlTemplate.replace("{z}", z.toString()).replace("{x}", x.toString()).replace("{y}", y.toString())

    /** Den samme kilden, hentet med [userAgent], for eksempel `"OriGo/11.0 (+https://ori-go.app)"`. */
    fun withUserAgent(userAgent: String): TileSource = copy(userAgent = userAgent)

    companion object {
        /**
         * OpenStreetMaps eget kart, som alle appene bruker. Vilkårene
         * (https://operations.osmfoundation.org/policies/tiles/): kildehenvisningen synes på kartet, appen
         * sender en egen User-Agent ([withUserAgent]), flisene hurtiglagres som serveren sier, og kartet
         * lastes aldri ned på forhånd eller til bruk uten nett.
         */
        val OpenStreetMap = TileSource(
            urlTemplate = "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
            attribution = "© OpenStreetMap contributors",
            attributionUrl = "https://www.openstreetmap.org/copyright",
            minZoom = 0,
            maxZoom = 19,
        )
    }
}
