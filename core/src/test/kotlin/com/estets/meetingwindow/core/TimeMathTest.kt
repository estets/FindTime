package com.estets.meetingwindow.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class TimeMathTest {
    private val la = City("Los Angeles", "America/Los_Angeles", isHome = true)
    private val ny = City("New York, NY", "America/New_York")
    private val london = City("London", "Europe/London")
    private val cities = listOf(la, ny, london)
    private val settings = AppSettings(workStart = 8, workEnd = 17)

    /** Tue, Oct 20 2026, 8:00 AM in Los Angeles (the screenshot scenario). */
    private val selected: Instant =
        ZonedDateTime.of(2026, 10, 20, 8, 0, 0, 0, ZoneId.of("America/Los_Angeles")).toInstant()

    @Test
    fun `every city shows the same instant in local time`() {
        val m = TimeMath.moments(cities, selected, settings)
        assertEquals(listOf("8:00 AM", "11:00 AM", "4:00 PM"), m.map { it.time.full })
        assertEquals(listOf("PDT", "EDT", "BST"), m.map { it.zoneAbbreviation })
        assertEquals("Tue, Oct 20", m[0].dateText)
    }

    @Test
    fun `offsets are relative to the home city`() {
        val m = TimeMath.moments(cities, selected, settings)
        assertNull(m[0].offsetText)
        assertEquals("3 h ahead", m[1].offsetText)
        assertEquals("8 h ahead", m[2].offsetText)
    }

    @Test
    fun `dst notes match the screenshot`() {
        val m = TimeMath.moments(cities, selected, settings)
        assertEquals("Clocks go back 1 h on Sun, Nov 1", m[0].dstNote?.text)
        assertEquals("Clocks go back 1 h on Sun, Nov 1", m[1].dstNote?.text)
        assertEquals("Clocks go back 1 h on Sun, Oct 25 · then 7 h ahead", m[2].dstNote?.text)
    }

    @Test
    fun `no dst note when the change is far away`() {
        val midJuly = ZonedDateTime.of(2026, 7, 10, 9, 0, 0, 0, la.zone).toInstant()
        val m = TimeMath.moments(cities, midJuly, settings)
        assertTrue(m.all { it.dstNote == null })
    }

    @Test
    fun `spring forward is described as forward`() {
        val earlyMarch = ZonedDateTime.of(2026, 3, 1, 9, 0, 0, 0, la.zone).toInstant()
        val note = TimeMath.dstNote(la, la, earlyMarch)
        assertEquals("Clocks go forward 1 h on Sun, Mar 8", note?.text)
    }

    @Test
    fun `works for everyone when all cities are inside working hours`() {
        val m = TimeMath.moments(cities, selected, settings)
        assertEquals(FitSummary(true, "Works for everyone"), TimeMath.fitSummary(m))
    }

    @Test
    fun `names the cities that fall outside working hours`() {
        val tenAm = selected.plus(Duration.ofHours(2)) // London 6 PM
        assertEquals(
            "Outside hours for London",
            TimeMath.fitSummary(TimeMath.moments(cities, tenAm, settings)).text,
        )
        val sixAm = selected.minus(Duration.ofHours(2)) // LA 6 AM, NY 9 AM, London 2 PM
        assertEquals(
            "Outside hours for Los Angeles",
            TimeMath.fitSummary(TimeMath.moments(cities, sixAm, settings)).text,
        )
        val midnight = selected.minus(Duration.ofHours(8))
        assertEquals(
            "Outside hours for Los Angeles and New York, NY",
            TimeMath.fitSummary(TimeMath.moments(cities, midnight, settings)).text,
        )
        val withHonolulu = cities + City("Honolulu", "Pacific/Honolulu")
        assertEquals(
            "Outside hours for 3 cities",
            TimeMath.fitSummary(TimeMath.moments(withHonolulu, midnight, settings)).text,
        )
    }

    @Test
    fun `hour strip covers the home day and labels each city locally`() {
        val m = TimeMath.moments(cities, selected, settings)
        assertEquals(24, m[0].chips.size)
        val idx = TimeMath.selectedChipIndex(m[0].chips.map { it.instant }, selected)
        assertEquals(8, idx)
        assertEquals("8" to "AM", m[0].chips[idx].label to m[0].chips[idx].suffix)
        assertEquals("11" to "AM", m[1].chips[idx].label to m[1].chips[idx].suffix)
        assertEquals("4" to "PM", m[2].chips[idx].label to m[2].chips[idx].suffix)
        // 5 AM in LA is outside working hours, 8 AM is inside; 5 PM London is outside.
        assertFalse(m[0].chips[5].working)
        assertTrue(m[0].chips[8].working)
        assertFalse(m[2].chips[9].working)
    }

    @Test
    fun `selected chip index tolerates minutes and out-of-range instants`() {
        val strip = TimeMath.stripInstants(LocalDate.of(2026, 10, 20), la.zone)
        assertEquals(8, TimeMath.selectedChipIndex(strip, selected.plus(Duration.ofMinutes(30))))
        assertEquals(-1, TimeMath.selectedChipIndex(strip, selected.minus(Duration.ofDays(1))))
        assertEquals(23, TimeMath.selectedChipIndex(strip, strip.last().plus(Duration.ofMinutes(59))))
        assertEquals(-1, TimeMath.selectedChipIndex(strip, strip.last().plus(Duration.ofHours(1))))
    }

    @Test
    fun `relative time text`() {
        val now = ZonedDateTime.of(2026, 10, 19, 12, 8, 0, 0, la.zone).toInstant()
        assertEquals("in 20 h", TimeMath.relativeText(now, selected))
        assertEquals("now", TimeMath.relativeText(now, now.plusSeconds(30)))
        assertEquals("in 35 min", TimeMath.relativeText(now, now.plus(Duration.ofMinutes(35))))
        assertEquals("2 h ago", TimeMath.relativeText(now, now.minus(Duration.ofHours(2))))
        assertEquals("in 3 d", TimeMath.relativeText(now, now.plus(Duration.ofDays(3))))
    }

    @Test
    fun `offset text handles half hours and same time`() {
        assertEquals("same time", TimeMath.offsetText(Duration.ZERO))
        assertEquals("5 h 30 min ahead", TimeMath.offsetText(Duration.ofMinutes(330)))
        assertEquals("30 min behind", TimeMath.offsetText(Duration.ofMinutes(-30)))
        assertEquals("12 h 45 min ahead", TimeMath.offsetText(Duration.ofMinutes(765)))
    }

    @Test
    fun `24 hour format drops the suffix`() {
        val m = TimeMath.moments(cities, selected, settings.copy(use24Hour = true))
        assertEquals(TimeParts("08:00", null), m[0].time)
        assertEquals(TimeParts("16:00", null), m[2].time)
        assertEquals("16" to null, m[2].chips[8].label to m[2].chips[8].suffix)
    }

    @Test
    fun `day choices and labels`() {
        val now = ZonedDateTime.of(2026, 10, 19, 12, 8, 0, 0, la.zone).toInstant()
        val days = TimeMath.dayChoices(now, la.zone, 5)
        assertEquals(LocalDate.of(2026, 10, 19), days.first())
        assertEquals(
            listOf("Today", "Tue 20", "Wed 21", "Thu 22", "Fri 23"),
            days.map { TimeMath.dayLabel(it, days.first()) },
        )
    }

    @Test
    fun `moving to another day keeps the home time of day`() {
        val moved = TimeMath.moveToDay(selected, LocalDate.of(2026, 10, 22), la.zone)
        val local = moved.atZone(la.zone)
        assertEquals(LocalDate.of(2026, 10, 22), local.toLocalDate())
        assertEquals(8, local.hour)
    }

    @Test
    fun `share text lists every city`() {
        val text = ShareText.build(cities, selected, settings)
        assertTrue(text.startsWith("Meeting time: Tue, Oct 20, 8:00 AM Los Angeles"))
        assertTrue(text.contains("New York, NY: Tue, Oct 20, 11:00 AM EDT"))
        assertTrue(text.contains("London: Tue, Oct 20, 4:00 PM BST"))
        assertTrue(text.contains("Works for everyone"))
    }
}
