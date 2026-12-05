package no.stunor.origo.ui

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

expect fun Instant.toLocalizedDateText(): String

expect fun Instant.toLocalizedDateTimeText(): String

expect fun Instant.toLocalizedTimeText(): String

/**
 * Klokkeslettet i brukerens format, med sekunder. Dette er formatet starttider skrives i: med
 * startintervall under minuttet ligger flere starter inne i samme minutt, og to rader som begge sto
 * som «10:00» var umulige å skille. Sekundene står der alltid, også på «10:00:00» — én regel er
 * lettere å lese enn et felt som kommer og går. [no.stunor.origo.finish.formatClockHms] er
 * 24-timersvarianten for arrangørflatene.
 */
expect fun Instant.toLocalizedTimeWithSecondsText(): String

expect fun LocalDate.toLocalizedShortDateText(): String

/**
 * Datoen med årstall, «6. sep. 2027». Brukes der året bærer betydning — en lisens som løper tolv
 * måneder fram slutter i et annet år enn den startet, og «6. sep.» alene sier ikke hvilket.
 */
expect fun LocalDate.toLocalizedShortDateWithYearText(): String

expect fun LocalDate.toLocalizedMonthYearText(): String

expect fun formatLocalizedDateTimeRangeText(start: Instant, finish: Instant): String
