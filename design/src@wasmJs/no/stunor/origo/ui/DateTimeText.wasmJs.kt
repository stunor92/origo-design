package no.stunor.origo.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.time.Instant

actual fun Instant.toLocalizedDateText(): String =
    formatInstantPart(toEpochMilliseconds().toDouble(), 3)

actual fun Instant.toLocalizedDateTimeText(): String =
    formatInstantPart(toEpochMilliseconds().toDouble(), 0)

actual fun Instant.toLocalizedTimeText(): String =
    formatInstantPart(toEpochMilliseconds().toDouble(), 2)

actual fun Instant.toLocalizedTimeWithSecondsText(): String =
    formatInstantPart(toEpochMilliseconds().toDouble(), 4)

actual fun LocalDate.toLocalizedShortDateText(): String =
    formatLocalDatePart(year, month.number, day, 0)

actual fun LocalDate.toLocalizedShortDateWithYearText(): String =
    formatLocalDatePart(year, month.number, day, 2)

actual fun LocalDate.toLocalizedMonthYearText(): String =
    formatLocalDatePart(year, month.number, day, 1)

actual fun formatLocalizedDateTimeRangeText(start: Instant, finish: Instant): String {
    val startMs = start.toEpochMilliseconds().toDouble()
    val finishMs = finish.toEpochMilliseconds().toDouble()

    return if (isSameCalendarDay(startMs, finishMs)) {
        "${formatInstantPart(startMs, 1)}, ${formatInstantPart(startMs, 2)} - ${formatInstantPart(finishMs, 2)}"
    } else {
        "${formatInstantPart(startMs, 0)} - ${formatInstantPart(finishMs, 0)}"
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """
    (epochMs, part) => {
        const locale = navigator.languages && navigator.languages.length > 0 ? navigator.languages : undefined;
        const date = new Date(epochMs);
        if (part === 1) return new Intl.DateTimeFormat(locale, { dateStyle: 'medium' }).format(date);
        if (part === 2) return new Intl.DateTimeFormat(locale, { timeStyle: 'short' }).format(date);
        if (part === 3) return new Intl.DateTimeFormat(locale, { dateStyle: 'long' }).format(date);
        if (part === 4) return new Intl.DateTimeFormat(locale, { timeStyle: 'medium' }).format(date);
        return new Intl.DateTimeFormat(locale, { dateStyle: 'medium', timeStyle: 'short' }).format(date);
    }
    """
)
private external fun formatInstantPart(epochMs: Double, part: Int): String

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """
    (year, month, day, part) => {
        const locale = navigator.languages && navigator.languages.length > 0 ? navigator.languages : undefined;
        const date = new Date(year, month - 1, day);
        if (part === 1) return new Intl.DateTimeFormat(locale, { month: 'long', year: 'numeric' }).format(date);
        if (part === 2) return new Intl.DateTimeFormat(locale, { day: 'numeric', month: 'short', year: 'numeric' }).format(date);
        return new Intl.DateTimeFormat(locale, { day: 'numeric', month: 'short' }).format(date);
    }
    """
)
private external fun formatLocalDatePart(year: Int, month: Int, day: Int, part: Int): String

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """
    (startMs, finishMs) => {
        const start = new Date(startMs);
        const finish = new Date(finishMs);
        return start.getFullYear() === finish.getFullYear()
            && start.getMonth() === finish.getMonth()
            && start.getDate() === finish.getDate();
    }
    """
)
private external fun isSameCalendarDay(startMs: Double, finishMs: Double): Boolean
