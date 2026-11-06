package com.estets.meetingwindow.core

import java.time.ZoneId

/**
 * Tiny line-based serialization for the city list, so the app needs no
 * reflection or JSON library. Format: one city per line, fields separated by
 * a tab: name, zone id, "1" if home.
 */
object CityCodec {
    private const val SEP = "\t"

    fun encode(cities: List<City>): String =
        cities.joinToString("\n") { c ->
            listOf(c.name.replace(SEP, " "), c.zoneId, if (c.isHome) "1" else "0").joinToString(SEP)
        }

    fun decode(text: String?): List<City> {
        if (text.isNullOrBlank()) return emptyList()
        val cities = text.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val parts = line.split(SEP)
                if (parts.size < 2) return@mapNotNull null
                val zone = parts[1]
                if (!isValidZone(zone)) return@mapNotNull null
                City(name = parts[0], zoneId = zone, isHome = parts.getOrNull(2) == "1")
            }
            .toList()
        // Guarantee exactly one home city.
        val homeIndex = cities.indexOfFirst { it.isHome }
        return if (cities.isEmpty()) cities
        else cities.mapIndexed { i, c -> c.copy(isHome = i == (if (homeIndex >= 0) homeIndex else 0)) }
    }

    fun isValidZone(id: String): Boolean = try {
        ZoneId.of(id); true
    } catch (e: Exception) {
        false
    }
}
