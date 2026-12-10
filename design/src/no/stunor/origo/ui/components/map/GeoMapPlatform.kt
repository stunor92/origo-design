package no.stunor.origo.ui.components.map

/** Om flisene hentes av nettleseren, som setter User-Agent selv og ikke lar appen endre den. */
internal expect val tilesFetchedByBrowser: Boolean

/**
 * Hvor mye `scrollDelta` som er ett zoomnivå. Nettleseren gir piksler (100 for et hakk på musehjulet, noen
 * få per hendelse fra en styreflate), desktop og mobil gir linjer (1 per hakk).
 */
internal expect val wheelDeltaPerZoomLevel: Float
