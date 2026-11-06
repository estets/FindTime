package com.estets.meetingwindow.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.zone.ZoneOffsetTransition
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/** A clock reading split into the big part and the AM/PM suffix. */
data class TimeParts(val main: String, val suffix: String?) {
    val full: String get() = if (suffix == null) main else "$main $suffix"
}

/** One hour chip in a city's hour strip. */
data class HourChip(
    val instant: Instant,
    val label: String,
    val suffix: String?,
    val working: Boolean,
)

/** A note about an upcoming daylight-saving change in a city. */
data class DstNote(
    val text: String,
    val at: Instant,
)

/** Everything the UI needs to draw one city for the selected moment. */
data class CityMoment(
    val city: City,
    val local: ZonedDateTime,
    val zoneAbbreviation: String,
    val time: TimeParts,
    val dateText: String,
    val offsetFromHome: Duration,
    val offsetText: String?,
    val dstNote: DstNote?,
    val inWorkingHours: Boolean,
    val chips: List<HourChip>,
)

/** Whether the selected moment is inside everyone's working hours. */
data class FitSummary(val allFit: Boolean, val text: String)

object TimeMath {
    const val HOURS_PER_STRIP = 24
    val DST_HORIZON: Duration = Duration.ofDays(14)

    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)
    private val zoneFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("zzz", Locale.US)

    fun dateText(dateTime: ZonedDateTime): String = dateTime.format(dateFormatter)

    fun zoneAbbreviation(dateTime: ZonedDateTime): String = dateTime.format(zoneFormatter)

    fun timeParts(dateTime: ZonedDateTime, use24Hour: Boolean): TimeParts {
        val minute = dateTime.minute.toString().padStart(2, '0')
        return if (use24Hour) {
            TimeParts("${dateTime.hour.toString().padStart(2, '0')}:$minute", null)
        } else {
            TimeParts("${hour12(dateTime.hour)}:$minute", amPm(dateTime.hour))
        }
    }

    fun hourChipLabel(hour: Int, use24Hour: Boolean): Pair<String, String?> =
        if (use24Hour) hour.toString().padStart(2, '0') to null
        else hour12(hour).toString() to amPm(hour)

    private fun hour12(hour: Int): Int = when (hour % 12) { 0 -> 12; else -> hour % 12 }
    private fun amPm(hour: Int): String = if (hour < 12) "AM" else "PM"

    /** "3 h ahead", "5 h 30 min behind", "same time". */
    fun offsetText(offset: Duration): String {
        if (offset.isZero) return "same time"
        val minutes = abs(offset.toMinutes())
        val h = minutes / 60
        val m = minutes % 60
        val amount = buildString {
            if (h > 0) append("$h h")
            if (m > 0) {
                if (h > 0) append(' ')
                append("$m min")
            }
        }
        return if (offset.isNegative) "$amount behind" else "$amount ahead"
    }

    /** "in 20 h", "in 3 d", "2 h ago", "now". */
    fun relativeText(from: Instant, to: Instant): String {
        val d = Duration.between(from, to)
        val seconds = d.seconds
        val absSec = abs(seconds)
        if (absSec < 60) return "now"
        val amount = when {
            absSec < 3600 -> "${(absSec / 60.0).roundToLong()} min"
            absSec < 48 * 3600 -> "${(absSec / 3600.0).roundToLong()} h"
            else -> "${(absSec / 86400.0).roundToLong()} d"
        }
        return if (seconds < 0) "$amount ago" else "in $amount"
    }

    /** The 24 one-hour steps of [day] in the home zone. */
    fun stripInstants(day: LocalDate, homeZone: ZoneId): List<Instant> {
        val start = day.atStartOfDay(homeZone).toInstant()
        return (0 until HOURS_PER_STRIP).map { start.plus(Duration.ofHours(it.toLong())) }
    }

    /** Index of the chip whose hour contains [selected], or -1 if outside the strip. */
    fun selectedChipIndex(instants: List<Instant>, selected: Instant): Int {
        if (instants.isEmpty() || selected.isBefore(instants.first())) return -1
        val last = instants.last().plus(Duration.ofHours(1))
        if (!selected.isBefore(last)) return -1
        return instants.indexOfLast { !it.isAfter(selected) }
    }

    /** Days shown in the day strip: today in the home zone and the following days. */
    fun dayChoices(now: Instant, homeZone: ZoneId, count: Int = 7): List<LocalDate> {
        val today = now.atZone(homeZone).toLocalDate()
        return (0 until count).map { today.plusDays(it.toLong()) }
    }

    fun dayLabel(day: LocalDate, today: LocalDate): String =
        if (day == today) "Today"
        else "${day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US)} ${day.dayOfMonth}"

    /** Keep the home-local time of day but move to [day]. */
    fun moveToDay(selected: Instant, day: LocalDate, homeZone: ZoneId): Instant {
        val local = selected.atZone(homeZone)
        return ZonedDateTime.of(day, local.toLocalTime(), homeZone).toInstant()
    }

    fun nextTransition(zone: ZoneId, after: Instant): ZoneOffsetTransition? =
        zone.rules.nextTransition(after)

    /**
     * Builds the note shown under a city when its clocks change within
     * [DST_HORIZON] of [selected]. The second clause appears only when the
     * change alters the city's offset from the home city.
     */
    fun dstNote(city: City, home: City, selected: Instant): DstNote? {
        val zone = city.zone
        val transition = nextTransition(zone, selected) ?: return null
        if (transition.instant.isAfter(selected.plus(DST_HORIZON))) return null

        val shift = transition.duration
        val direction = if (shift.isNegative) "back" else "forward"
        val amount = offsetAmount(shift.abs())
        val onDate = transition.dateTimeBefore.format(dateFormatter)
        var text = "Clocks go $direction $amount on $onDate"

        if (!city.isHome) {
            // Compare steady-state offsets: look a day past the change so a home
            // city that switches a few hours later does not produce a false note.
            val before = offsetFromHome(city, home, selected)
            val after = offsetFromHome(city, home, transition.instant.plus(Duration.ofDays(1)))
            if (before != after) text += " · then ${offsetText(after)}"
        }
        return DstNote(text, transition.instant)
    }

    private fun offsetAmount(d: Duration): String {
        val minutes = d.toMinutes()
        return if (minutes % 60 == 0L) "${minutes / 60} h" else "$minutes min"
    }

    /** Positive when [city] is ahead of [home] at [at]. */
    fun offsetFromHome(city: City, home: City, at: Instant): Duration {
        val cityOffset = city.zone.rules.getOffset(at).totalSeconds
        val homeOffset = home.zone.rules.getOffset(at).totalSeconds
        return Duration.ofSeconds((cityOffset - homeOffset).toLong())
    }

    fun moment(
        city: City,
        home: City,
        selected: Instant,
        stripInstants: List<Instant>,
        settings: AppSettings,
    ): CityMoment {
        val local = selected.atZone(city.zone)
        val offset = offsetFromHome(city, home, selected)
        val chips = stripInstants.map { instant ->
            val hour = instant.atZone(city.zone).hour
            val (label, suffix) = hourChipLabel(hour, settings.use24Hour)
            HourChip(instant, label, suffix, settings.isWorkingHour(hour))
        }
        return CityMoment(
            city = city,
            local = local,
            zoneAbbreviation = zoneAbbreviation(local),
            time = timeParts(local, settings.use24Hour),
            dateText = dateText(local),
            offsetFromHome = offset,
            offsetText = if (city.isHome) null else offsetText(offset),
            dstNote = dstNote(city, home, selected),
            inWorkingHours = settings.isWorkingHour(local.hour),
            chips = chips,
        )
    }

    fun moments(cities: List<City>, selected: Instant, settings: AppSettings): List<CityMoment> {
        val home = CityList.home(cities) ?: return emptyList()
        val day = selected.atZone(home.zone).toLocalDate()
        val strip = stripInstants(day, home.zone)
        return cities.map { moment(it, home, selected, strip, settings) }
    }

    fun fitSummary(moments: List<CityMoment>): FitSummary {
        if (moments.isEmpty()) return FitSummary(false, "Add a city to begin")
        val outside = moments.filterNot { it.inWorkingHours }.map { it.city.name }
        return when (outside.size) {
            0 -> FitSummary(true, "Works for everyone")
            1 -> FitSummary(false, "Outside hours for ${outside[0]}")
            2 -> FitSummary(false, "Outside hours for ${outside[0]} and ${outside[1]}")
            else -> FitSummary(false, "Outside hours for ${outside.size} cities")
        }
    }
}
