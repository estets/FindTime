package com.estets.meetingwindow.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class CityListTest {
    private val la = City("Los Angeles", "America/Los_Angeles", isHome = true)
    private val ny = City("New York, NY", "America/New_York")
    private val london = City("London", "Europe/London")

    @Test
    fun `first city added becomes home`() {
        val list = CityList.add(emptyList(), ny)
        assertTrue(list.single().isHome)
    }

    @Test
    fun `duplicates are ignored`() {
        val list = CityList.add(listOf(la, ny), City("New York, NY", "America/New_York"))
        assertEquals(2, list.size)
    }

    @Test
    fun `removing the home city promotes the first remaining city`() {
        val list = CityList.remove(listOf(la, ny, london), 0)
        assertEquals(listOf("New York, NY", "London"), list.map { it.name })
        assertEquals(listOf(true, false), list.map { it.isHome })
    }

    @Test
    fun `move and set home`() {
        val moved = CityList.move(listOf(la, ny, london), 2, 0)
        assertEquals(listOf("London", "Los Angeles", "New York, NY"), moved.map { it.name })
        val rehomed = CityList.setHome(moved, 0)
        assertEquals(listOf(true, false, false), rehomed.map { it.isHome })
    }

    @Test
    fun `codec round trips and repairs missing home`() {
        val text = CityCodec.encode(listOf(la, ny, london))
        assertEquals(listOf(la, ny, london), CityCodec.decode(text))
        val noHome = CityCodec.decode("A\tEurope/Paris\t0\nB\tAsia/Tokyo\t0\nbad line\nC\tNot/AZone\t1")
        assertEquals(listOf("A", "B"), noHome.map { it.name })
        assertTrue(noHome[0].isHome)
        assertTrue(CityCodec.decode(null).isEmpty())
    }

    @Test
    fun `catalog zones are all valid and search works`() {
        CityCatalog.entries.forEach { assertTrue(it.zoneId, CityCodec.isValidZone(it.zoneId)) }
        assertEquals("London", CityCatalog.search("lon").first().name)
        assertTrue(CityCatalog.search("india").all { it.country == "India" })
        assertTrue(CityCatalog.search("new york").any { it.name == "New York, NY" })
    }

    @Test
    fun `starter cities use the device zone as home`() {
        val starter = CityCatalog.starterCities(ZoneId.of("Europe/London"))
        assertEquals("London", starter[0].name)
        assertTrue(starter[0].isHome)
        assertEquals(listOf("New York, NY", "Tokyo"), starter.drop(1).map { it.name })
        val unknown = CityCatalog.starterCities(ZoneId.of("Antarctica/Troll"))
        assertEquals("Troll", unknown[0].name)
        assertEquals("Los Angeles", CityCatalog.forZone(ZoneId.of("America/Los_Angeles")).name)
        assertEquals("New York, NY", CityCatalog.forZone(ZoneId.of("America/New_York")).name)
    }
}
