package com.estets.meetingwindow.core

import java.time.Instant

object ShareText {
    /** Plain text listing the selected moment in every city, for the share sheet. */
    fun build(cities: List<City>, selected: Instant, settings: AppSettings): String {
        val moments = TimeMath.moments(cities, selected, settings)
        if (moments.isEmpty()) return ""
        val home = moments.first { it.city.isHome }
        val lines = moments.map { m ->
            "${m.city.name}: ${m.dateText}, ${m.time.full} ${m.zoneAbbreviation}"
        }
        val fit = TimeMath.fitSummary(moments)
        return buildString {
            appendLine("Meeting time: ${home.dateText}, ${home.time.full} ${home.city.name}")
            lines.forEach { appendLine(it) }
            if (moments.size > 1) appendLine(fit.text)
            append("Shared from Meeting Window")
        }
    }
}
