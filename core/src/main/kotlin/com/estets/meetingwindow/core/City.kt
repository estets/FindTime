package com.estets.meetingwindow.core

import java.time.ZoneId

/** A city the user tracks. Exactly one city in the list should be the home city. */
data class City(
    val name: String,
    val zoneId: String,
    val isHome: Boolean = false,
) {
    val zone: ZoneId get() = ZoneId.of(zoneId)

    /** Two cities are the same place if they share a name and a time zone. */
    fun samePlace(other: City): Boolean = name == other.name && zoneId == other.zoneId
}

/** Pure list operations for the city list. The app layer persists the result. */
object CityList {

    fun add(cities: List<City>, city: City): List<City> {
        if (cities.any { it.samePlace(city) }) return cities
        val makeHome = cities.none { it.isHome }
        return cities + city.copy(isHome = makeHome)
    }

    fun remove(cities: List<City>, index: Int): List<City> {
        if (index !in cities.indices) return cities
        val removed = cities[index]
        val rest = cities.filterIndexed { i, _ -> i != index }
        // Never leave the list without a home city.
        return if (removed.isHome && rest.isNotEmpty() && rest.none { it.isHome }) {
            rest.mapIndexed { i, c -> c.copy(isHome = i == 0) }
        } else rest
    }

    fun move(cities: List<City>, from: Int, to: Int): List<City> {
        if (from !in cities.indices || to !in cities.indices || from == to) return cities
        val mutable = cities.toMutableList()
        val item = mutable.removeAt(from)
        mutable.add(to, item)
        return mutable
    }

    fun setHome(cities: List<City>, index: Int): List<City> {
        if (index !in cities.indices) return cities
        return cities.mapIndexed { i, c -> c.copy(isHome = i == index) }
    }

    fun home(cities: List<City>): City? = cities.firstOrNull { it.isHome } ?: cities.firstOrNull()
}
