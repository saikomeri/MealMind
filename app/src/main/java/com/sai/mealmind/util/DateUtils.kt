package com.sai.mealmind.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object DateUtils {

    private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val DISPLAY_FORMAT = DateTimeFormatter.ofPattern("MMM d")
    private val FULL_DISPLAY_FORMAT = DateTimeFormatter.ofPattern("EEEE, MMM d")
    private val WEEK_RANGE_FORMAT = DateTimeFormatter.ofPattern("MMM d")

    fun today(): LocalDate = LocalDate.now()

    fun todayString(): String = today().format(DATE_FORMAT)

    fun currentWeekStart(): LocalDate =
        today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun currentWeekStartString(): String = currentWeekStart().format(DATE_FORMAT)

    fun weekDates(startDate: String): List<String> {
        val start = LocalDate.parse(startDate, DATE_FORMAT)
        return (0L..6L).map { start.plusDays(it).format(DATE_FORMAT) }
    }

    fun dayOfWeekName(date: String): String {
        return try {
            LocalDate.parse(date, DATE_FORMAT)
                .dayOfWeek
                .getDisplayName(TextStyle.FULL, Locale.getDefault())
        } catch (_: Exception) {
            date
        }
    }

    fun dayOfWeekShort(date: String): String {
        return try {
            LocalDate.parse(date, DATE_FORMAT)
                .dayOfWeek
                .getDisplayName(TextStyle.SHORT, Locale.getDefault())
        } catch (_: Exception) {
            date.take(3)
        }
    }

    fun formatDisplay(date: String): String {
        return try {
            LocalDate.parse(date, DATE_FORMAT).format(DISPLAY_FORMAT)
        } catch (_: Exception) {
            date
        }
    }

    fun formatFullDisplay(date: String): String {
        return try {
            LocalDate.parse(date, DATE_FORMAT).format(FULL_DISPLAY_FORMAT)
        } catch (_: Exception) {
            date
        }
    }

    fun weekRangeDisplay(startDate: String): String {
        return try {
            val start = LocalDate.parse(startDate, DATE_FORMAT)
            val end = start.plusDays(6)
            "${start.format(WEEK_RANGE_FORMAT)} - ${end.format(WEEK_RANGE_FORMAT)}"
        } catch (_: Exception) {
            startDate
        }
    }

    fun isToday(date: String): Boolean {
        return try {
            LocalDate.parse(date, DATE_FORMAT) == today()
        } catch (_: Exception) {
            false
        }
    }

    fun todayDayIndex(weekStart: String): Int {
        return try {
            val start = LocalDate.parse(weekStart, DATE_FORMAT)
            val today = today()
            val diff = java.time.temporal.ChronoUnit.DAYS.between(start, today).toInt()
            diff.coerceIn(0, 6)
        } catch (_: Exception) {
            0
        }
    }

    fun daysOfWeek(): List<String> = listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )
}
