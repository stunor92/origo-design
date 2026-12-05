package no.stunor.origo.ui

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.time.Instant
import java.time.Instant as JavaInstant
import java.time.LocalDate as JavaLocalDate

private val zone: ZoneId get() = ZoneId.systemDefault()
private val locale: Locale get() = Locale.getDefault()

private fun Instant.toJavaLocalDateTime() =
    JavaInstant.ofEpochMilli(toEpochMilliseconds()).atZone(zone).toLocalDateTime()

actual fun Instant.toLocalizedDateText(): String =
    toJavaLocalDateTime().format(
        DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale),
    )

actual fun Instant.toLocalizedDateTimeText(): String =
    toJavaLocalDateTime().format(
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale),
    )

actual fun Instant.toLocalizedTimeText(): String =
    toJavaLocalDateTime().format(
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale),
    )

actual fun Instant.toLocalizedTimeWithSecondsText(): String =
    toJavaLocalDateTime().format(
        DateTimeFormatter.ofLocalizedTime(FormatStyle.MEDIUM).withLocale(locale),
    )

actual fun LocalDate.toLocalizedShortDateText(): String =
    JavaLocalDate.of(year, month.number, day)
        .format(DateTimeFormatter.ofPattern("d. MMM", locale))

actual fun LocalDate.toLocalizedShortDateWithYearText(): String =
    JavaLocalDate.of(year, month.number, day)
        .format(DateTimeFormatter.ofPattern("d. MMM yyyy", locale))

actual fun LocalDate.toLocalizedMonthYearText(): String =
    JavaLocalDate.of(year, month.number, day)
        .format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))

actual fun formatLocalizedDateTimeRangeText(start: Instant, finish: Instant): String {
    val startDateTime = start.toJavaLocalDateTime()
    val finishDateTime = finish.toJavaLocalDateTime()
    return if (startDateTime.toLocalDate() == finishDateTime.toLocalDate()) {
        val date = startDateTime.format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale),
        )
        "$date, ${start.toLocalizedTimeText()} - ${finish.toLocalizedTimeText()}"
    } else {
        "${start.toLocalizedDateTimeText()} - ${finish.toLocalizedDateTimeText()}"
    }
}
