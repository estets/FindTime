package com.estets.meetingwindow.core

/**
 * User preferences.
 *
 * Working hours are expressed as whole hours in each city's local time.
 * An hour h is "working" when workStart <= h < workEnd.
 */
data class AppSettings(
    val workStart: Int = 8,
    val workEnd: Int = 17,
    val use24Hour: Boolean = false,
) {
    fun isWorkingHour(hour: Int): Boolean = hour in workStart until workEnd

    fun withWorkStart(hour: Int): AppSettings {
        val start = hour.coerceIn(0, 23)
        return copy(workStart = start, workEnd = maxOf(workEnd, start + 1))
    }

    fun withWorkEnd(hour: Int): AppSettings {
        val end = hour.coerceIn(1, 24)
        return copy(workEnd = end, workStart = minOf(workStart, end - 1))
    }
}
