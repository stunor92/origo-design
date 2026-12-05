package no.stunor.origo.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val zoneId: ZoneId
    get() = ZoneId.systemDefault()

private val locale: Locale
    get() = Locale.getDefault()

private fun Instant.toJavaZonedDateTime() =
    java.time.Instant.ofEpochMilli(toEpochMilliseconds()).atZone(zoneId)

private fun LocalDate.toJavaLocalDate(): java.time.LocalDate =
    java.time.LocalDate.of(year, month.number, day)

actual fun Instant.toLocalizedDateText(): String =
    toJavaZonedDateTime().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale))

actual fun Instant.toLocalizedDateTimeText(): String =
    toJavaZonedDateTime().format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale))

actual fun Instant.toLocalizedTimeText(): String =
    toJavaZonedDateTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))

actual fun Instant.toLocalizedTimeWithSecondsText(): String =
    toJavaZonedDateTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.MEDIUM).withLocale(locale))

actual fun LocalDate.toLocalizedShortDateText(): String =
    toJavaLocalDate().format(DateTimeFormatter.ofPattern("d. MMM").withLocale(locale))

actual fun LocalDate.toLocalizedShortDateWithYearText(): String =
    toJavaLocalDate().format(DateTimeFormatter.ofPattern("d. MMM yyyy").withLocale(locale))

actual fun LocalDate.toLocalizedMonthYearText(): String =
    toJavaLocalDate().format(DateTimeFormatter.ofPattern("LLLL yyyy").withLocale(locale))

actual fun formatLocalizedDateTimeRangeText(start: Instant, finish: Instant): String {
    val startDateTime = start.toJavaZonedDateTime()
    val finishDateTime = finish.toJavaZonedDateTime()

    return if (startDateTime.toLocalDate() == finishDateTime.toLocalDate()) {
        val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
        "${startDateTime.format(dateFormatter)}, ${start.toLocalizedTimeText()} - ${finish.toLocalizedTimeText()}"
    } else {
        "${start.toLocalizedDateTimeText()} - ${finish.toLocalizedDateTimeText()}"
    }
}
