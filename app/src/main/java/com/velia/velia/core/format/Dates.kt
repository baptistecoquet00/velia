package com.velia.velia.core.format

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FRENCH = Locale.FRANCE
private val dayMonth = DateTimeFormatter.ofPattern("d MMM", FRENCH)          // "27 oct."
private val dayMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", FRENCH) // "29 oct. 2026"
private val monthYear = DateTimeFormatter.ofPattern("LLLL yyyy", FRENCH)     // "octobre 2026"
private val shortMonth = DateTimeFormatter.ofPattern("MMM", FRENCH)          // "oct."
private val time = DateTimeFormatter.ofPattern("HH:mm", FRENCH)              // "14:32"

/** "Aujourd'hui", "Hier" ou "27 oct." */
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

/** "29 oct. 2026 · 14:32" */
fun LocalDateTime.toDateTime(): String = "${toLocalDate().toDayMonthYear()} · ${toTime()}"

/** Parse les dates ISO du mock serveur ("2026-10-29" / "2026-10-29T14:32:00"). */
fun String.toLocalDate(): LocalDate = LocalDate.parse(take(10))
fun String.toLocalDateTime(): LocalDateTime = LocalDateTime.parse(this)
