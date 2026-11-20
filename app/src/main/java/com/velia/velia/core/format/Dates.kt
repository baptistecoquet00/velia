package com.velia.velia.core.format

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FRENCH = Locale.FRANCE
private val dayMonth = DateTimeFormatter.ofPattern("d MMM", FRENCH)
private val dayMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", FRENCH)
private val monthYear = DateTimeFormatter.ofPattern("LLLL yyyy", FRENCH)
private val shortMonth = DateTimeFormatter.ofPattern("MMM", FRENCH)
private val time = DateTimeFormatter.ofPattern("HH:mm", FRENCH)

fun LocalDate.toRelativeDay(today: LocalDate = LocalDate.now()): String = when (this) {
    today -> "Aujourd'hui"
    today.minusDays(1) -> "Hier"
    else -> format(dayMonth)
}

fun LocalDate.toDayMonth(): String = format(dayMonth)
fun LocalDate.toDayMonthYear(): String = format(dayMonthYear)
fun LocalDate.toShortMonth(): String = format(shortMonth)
fun LocalDate.toMonthYear(): String = format(monthYear).replaceFirstChar { it.titlecase(FRENCH) }
fun LocalDateTime.toTime(): String = format(time)

fun LocalDateTime.toDateTime(): String = "${toLocalDate().toDayMonthYear()} · ${toTime()}"

fun String.toLocalDate(): LocalDate = LocalDate.parse(take(10))
fun String.toLocalDateTime(): LocalDateTime = LocalDateTime.parse(this)
