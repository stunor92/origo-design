package no.stunor.origo.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlinx.datetime.toNSDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterLongStyle
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.currentLocale
import platform.Foundation.localTimeZone
import kotlin.time.Instant

private fun formatter(dateStyle: ULong, timeStyle: ULong): NSDateFormatter =
    NSDateFormatter().apply {
        locale = NSLocale.currentLocale
        timeZone = NSTimeZone.localTimeZone
        this.dateStyle = dateStyle
        this.timeStyle = timeStyle
    }

private fun patternFormatter(pattern: String): NSDateFormatter =
    formatter(NSDateFormatterNoStyle, NSDateFormatterNoStyle).apply {
        dateFormat = pattern
    }

private fun LocalDate.toNSDate(): NSDate {
    val components = NSDateComponents().apply {
        year = this@toNSDate.year.toLong()
        month = this@toNSDate.month.number.toLong()
        day = this@toNSDate.day.toLong()
    }
    return NSCalendar.currentCalendar.dateFromComponents(components)!!
}

actual fun Instant.toLocalizedDateText(): String =
    formatter(NSDateFormatterLongStyle, NSDateFormatterNoStyle).stringFromDate(toNSDate())

actual fun Instant.toLocalizedDateTimeText(): String =
    formatter(NSDateFormatterMediumStyle, NSDateFormatterShortStyle).stringFromDate(toNSDate())

actual fun Instant.toLocalizedTimeText(): String =
    formatter(NSDateFormatterNoStyle, NSDateFormatterShortStyle).stringFromDate(toNSDate())

actual fun Instant.toLocalizedTimeWithSecondsText(): String =
    formatter(NSDateFormatterNoStyle, NSDateFormatterMediumStyle).stringFromDate(toNSDate())

actual fun LocalDate.toLocalizedShortDateText(): String =
    patternFormatter("d. MMM").stringFromDate(toNSDate())

actual fun LocalDate.toLocalizedShortDateWithYearText(): String =
    patternFormatter("d. MMM yyyy").stringFromDate(toNSDate())

actual fun LocalDate.toLocalizedMonthYearText(): String =
    patternFormatter("LLLL yyyy").stringFromDate(toNSDate())

actual fun formatLocalizedDateTimeRangeText(start: Instant, finish: Instant): String {
    val startDate = start.toNSDate()
    val finishDate = finish.toNSDate()
    val sameDay = NSCalendar.currentCalendar.isDate(startDate, equalToDate = finishDate, toUnitGranularity = NSCalendarUnitDay)

    return if (sameDay) {
        "${formatter(NSDateFormatterMediumStyle, NSDateFormatterNoStyle).stringFromDate(startDate)}, ${start.toLocalizedTimeText()} - ${finish.toLocalizedTimeText()}"
    } else {
        "${start.toLocalizedDateTimeText()} - ${finish.toLocalizedDateTimeText()}"
    }
}
