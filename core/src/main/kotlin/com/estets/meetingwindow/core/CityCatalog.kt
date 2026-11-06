package com.estets.meetingwindow.core

import java.time.ZoneId

data class CatalogEntry(val name: String, val country: String, val zoneId: String) {
    fun toCity(isHome: Boolean = false) = City(name = name, zoneId = zoneId, isHome = isHome)
}

/** A built-in list of cities so no network lookup is ever needed. */
object CityCatalog {

    val entries: List<CatalogEntry> = listOf(
        // North America
        CatalogEntry("Anchorage", "United States", "America/Anchorage"),
        CatalogEntry("Atlanta", "United States", "America/New_York"),
        CatalogEntry("Austin", "United States", "America/Chicago"),
        CatalogEntry("Boston", "United States", "America/New_York"),
        CatalogEntry("Calgary", "Canada", "America/Edmonton"),
        CatalogEntry("Chicago", "United States", "America/Chicago"),
        CatalogEntry("Dallas", "United States", "America/Chicago"),
        CatalogEntry("Denver", "United States", "America/Denver"),
        CatalogEntry("Detroit", "United States", "America/Detroit"),
        CatalogEntry("Edmonton", "Canada", "America/Edmonton"),
        CatalogEntry("Guadalajara", "Mexico", "America/Mexico_City"),
        CatalogEntry("Halifax", "Canada", "America/Halifax"),
        CatalogEntry("Honolulu", "United States", "Pacific/Honolulu"),
        CatalogEntry("Houston", "United States", "America/Chicago"),
        CatalogEntry("Las Vegas", "United States", "America/Los_Angeles"),
        CatalogEntry("Los Angeles", "United States", "America/Los_Angeles"),
        CatalogEntry("Mexico City", "Mexico", "America/Mexico_City"),
        CatalogEntry("Miami", "United States", "America/New_York"),
        CatalogEntry("Minneapolis", "United States", "America/Chicago"),
        CatalogEntry("Montreal", "Canada", "America/Toronto"),
        CatalogEntry("New York, NY", "United States", "America/New_York"),
        CatalogEntry("Philadelphia", "United States", "America/New_York"),
        CatalogEntry("Phoenix", "United States", "America/Phoenix"),
        CatalogEntry("Portland", "United States", "America/Los_Angeles"),
        CatalogEntry("Salt Lake City", "United States", "America/Denver"),
        CatalogEntry("San Diego", "United States", "America/Los_Angeles"),
        CatalogEntry("San Francisco", "United States", "America/Los_Angeles"),
        CatalogEntry("Seattle", "United States", "America/Los_Angeles"),
        CatalogEntry("St. John's", "Canada", "America/St_Johns"),
        CatalogEntry("Toronto", "Canada", "America/Toronto"),
        CatalogEntry("Vancouver", "Canada", "America/Vancouver"),
        CatalogEntry("Washington, DC", "United States", "America/New_York"),
        CatalogEntry("Winnipeg", "Canada", "America/Winnipeg"),
        // Central & South America, Caribbean
        CatalogEntry("Bogotá", "Colombia", "America/Bogota"),
        CatalogEntry("Buenos Aires", "Argentina", "America/Argentina/Buenos_Aires"),
        CatalogEntry("Caracas", "Venezuela", "America/Caracas"),
        CatalogEntry("Havana", "Cuba", "America/Havana"),
        CatalogEntry("Lima", "Peru", "America/Lima"),
        CatalogEntry("Montevideo", "Uruguay", "America/Montevideo"),
        CatalogEntry("Panama City", "Panama", "America/Panama"),
        CatalogEntry("Quito", "Ecuador", "America/Guayaquil"),
        CatalogEntry("Rio de Janeiro", "Brazil", "America/Sao_Paulo"),
        CatalogEntry("San José", "Costa Rica", "America/Costa_Rica"),
        CatalogEntry("San Juan", "Puerto Rico", "America/Puerto_Rico"),
        CatalogEntry("Santiago", "Chile", "America/Santiago"),
        CatalogEntry("Santo Domingo", "Dominican Republic", "America/Santo_Domingo"),
        CatalogEntry("São Paulo", "Brazil", "America/Sao_Paulo"),
        // Europe
        CatalogEntry("Amsterdam", "Netherlands", "Europe/Amsterdam"),
        CatalogEntry("Athens", "Greece", "Europe/Athens"),
        CatalogEntry("Barcelona", "Spain", "Europe/Madrid"),
        CatalogEntry("Belgrade", "Serbia", "Europe/Belgrade"),
        CatalogEntry("Berlin", "Germany", "Europe/Berlin"),
        CatalogEntry("Bratislava", "Slovakia", "Europe/Bratislava"),
        CatalogEntry("Brussels", "Belgium", "Europe/Brussels"),
        CatalogEntry("Bucharest", "Romania", "Europe/Bucharest"),
        CatalogEntry("Budapest", "Hungary", "Europe/Budapest"),
        CatalogEntry("Copenhagen", "Denmark", "Europe/Copenhagen"),
        CatalogEntry("Dublin", "Ireland", "Europe/Dublin"),
        CatalogEntry("Edinburgh", "United Kingdom", "Europe/London"),
        CatalogEntry("Frankfurt", "Germany", "Europe/Berlin"),
        CatalogEntry("Geneva", "Switzerland", "Europe/Zurich"),
        CatalogEntry("Hamburg", "Germany", "Europe/Berlin"),
        CatalogEntry("Helsinki", "Finland", "Europe/Helsinki"),
        CatalogEntry("Istanbul", "Türkiye", "Europe/Istanbul"),
        CatalogEntry("Kyiv", "Ukraine", "Europe/Kyiv"),
        CatalogEntry("Lisbon", "Portugal", "Europe/Lisbon"),
        CatalogEntry("Ljubljana", "Slovenia", "Europe/Ljubljana"),
        CatalogEntry("London", "United Kingdom", "Europe/London"),
        CatalogEntry("Luxembourg", "Luxembourg", "Europe/Luxembourg"),
        CatalogEntry("Madrid", "Spain", "Europe/Madrid"),
        CatalogEntry("Manchester", "United Kingdom", "Europe/London"),
        CatalogEntry("Milan", "Italy", "Europe/Rome"),
        CatalogEntry("Minsk", "Belarus", "Europe/Minsk"),
        CatalogEntry("Moscow", "Russia", "Europe/Moscow"),
        CatalogEntry("Munich", "Germany", "Europe/Berlin"),
        CatalogEntry("Oslo", "Norway", "Europe/Oslo"),
        CatalogEntry("Paris", "France", "Europe/Paris"),
        CatalogEntry("Prague", "Czechia", "Europe/Prague"),
        CatalogEntry("Reykjavík", "Iceland", "Atlantic/Reykjavik"),
        CatalogEntry("Riga", "Latvia", "Europe/Riga"),
        CatalogEntry("Rome", "Italy", "Europe/Rome"),
        CatalogEntry("Sofia", "Bulgaria", "Europe/Sofia"),
        CatalogEntry("Stockholm", "Sweden", "Europe/Stockholm"),
        CatalogEntry("Tallinn", "Estonia", "Europe/Tallinn"),
        CatalogEntry("Vienna", "Austria", "Europe/Vienna"),
        CatalogEntry("Vilnius", "Lithuania", "Europe/Vilnius"),
        CatalogEntry("Warsaw", "Poland", "Europe/Warsaw"),
        CatalogEntry("Zagreb", "Croatia", "Europe/Zagreb"),
        CatalogEntry("Zurich", "Switzerland", "Europe/Zurich"),
        // Africa & Middle East
        CatalogEntry("Abu Dhabi", "United Arab Emirates", "Asia/Dubai"),
        CatalogEntry("Accra", "Ghana", "Africa/Accra"),
        CatalogEntry("Addis Ababa", "Ethiopia", "Africa/Addis_Ababa"),
        CatalogEntry("Algiers", "Algeria", "Africa/Algiers"),
        CatalogEntry("Amman", "Jordan", "Asia/Amman"),
        CatalogEntry("Baghdad", "Iraq", "Asia/Baghdad"),
        CatalogEntry("Beirut", "Lebanon", "Asia/Beirut"),
        CatalogEntry("Cairo", "Egypt", "Africa/Cairo"),
        CatalogEntry("Cape Town", "South Africa", "Africa/Johannesburg"),
        CatalogEntry("Casablanca", "Morocco", "Africa/Casablanca"),
        CatalogEntry("Dar es Salaam", "Tanzania", "Africa/Dar_es_Salaam"),
        CatalogEntry("Doha", "Qatar", "Asia/Qatar"),
        CatalogEntry("Dubai", "United Arab Emirates", "Asia/Dubai"),
        CatalogEntry("Jerusalem", "Israel", "Asia/Jerusalem"),
        CatalogEntry("Johannesburg", "South Africa", "Africa/Johannesburg"),
        CatalogEntry("Kampala", "Uganda", "Africa/Kampala"),
        CatalogEntry("Kuwait City", "Kuwait", "Asia/Kuwait"),
        CatalogEntry("Lagos", "Nigeria", "Africa/Lagos"),
        CatalogEntry("Nairobi", "Kenya", "Africa/Nairobi"),
        CatalogEntry("Riyadh", "Saudi Arabia", "Asia/Riyadh"),
        CatalogEntry("Tehran", "Iran", "Asia/Tehran"),
        CatalogEntry("Tel Aviv", "Israel", "Asia/Jerusalem"),
        CatalogEntry("Tunis", "Tunisia", "Africa/Tunis"),
        // Asia
        CatalogEntry("Almaty", "Kazakhstan", "Asia/Almaty"),
        CatalogEntry("Bangalore", "India", "Asia/Kolkata"),
        CatalogEntry("Bangkok", "Thailand", "Asia/Bangkok"),
        CatalogEntry("Beijing", "China", "Asia/Shanghai"),
        CatalogEntry("Chennai", "India", "Asia/Kolkata"),
        CatalogEntry("Colombo", "Sri Lanka", "Asia/Colombo"),
        CatalogEntry("Dhaka", "Bangladesh", "Asia/Dhaka"),
        CatalogEntry("Hanoi", "Vietnam", "Asia/Ho_Chi_Minh"),
        CatalogEntry("Ho Chi Minh City", "Vietnam", "Asia/Ho_Chi_Minh"),
        CatalogEntry("Hong Kong", "Hong Kong", "Asia/Hong_Kong"),
        CatalogEntry("Hyderabad", "India", "Asia/Kolkata"),
        CatalogEntry("Islamabad", "Pakistan", "Asia/Karachi"),
        CatalogEntry("Jakarta", "Indonesia", "Asia/Jakarta"),
        CatalogEntry("Kabul", "Afghanistan", "Asia/Kabul"),
        CatalogEntry("Karachi", "Pakistan", "Asia/Karachi"),
        CatalogEntry("Kathmandu", "Nepal", "Asia/Kathmandu"),
        CatalogEntry("Kolkata", "India", "Asia/Kolkata"),
        CatalogEntry("Kuala Lumpur", "Malaysia", "Asia/Kuala_Lumpur"),
        CatalogEntry("Lahore", "Pakistan", "Asia/Karachi"),
        CatalogEntry("Manila", "Philippines", "Asia/Manila"),
        CatalogEntry("Mumbai", "India", "Asia/Kolkata"),
        CatalogEntry("New Delhi", "India", "Asia/Kolkata"),
        CatalogEntry("Osaka", "Japan", "Asia/Tokyo"),
        CatalogEntry("Pune", "India", "Asia/Kolkata"),
        CatalogEntry("Seoul", "South Korea", "Asia/Seoul"),
        CatalogEntry("Shanghai", "China", "Asia/Shanghai"),
        CatalogEntry("Shenzhen", "China", "Asia/Shanghai"),
        CatalogEntry("Singapore", "Singapore", "Asia/Singapore"),
        CatalogEntry("Taipei", "Taiwan", "Asia/Taipei"),
        CatalogEntry("Tashkent", "Uzbekistan", "Asia/Tashkent"),
        CatalogEntry("Tbilisi", "Georgia", "Asia/Tbilisi"),
        CatalogEntry("Tokyo", "Japan", "Asia/Tokyo"),
        CatalogEntry("Ulaanbaatar", "Mongolia", "Asia/Ulaanbaatar"),
        CatalogEntry("Yangon", "Myanmar", "Asia/Yangon"),
        CatalogEntry("Yerevan", "Armenia", "Asia/Yerevan"),
        // Oceania
        CatalogEntry("Adelaide", "Australia", "Australia/Adelaide"),
        CatalogEntry("Auckland", "New Zealand", "Pacific/Auckland"),
        CatalogEntry("Brisbane", "Australia", "Australia/Brisbane"),
        CatalogEntry("Canberra", "Australia", "Australia/Sydney"),
        CatalogEntry("Christchurch", "New Zealand", "Pacific/Auckland"),
        CatalogEntry("Darwin", "Australia", "Australia/Darwin"),
        CatalogEntry("Hobart", "Australia", "Australia/Hobart"),
        CatalogEntry("Melbourne", "Australia", "Australia/Melbourne"),
        CatalogEntry("Perth", "Australia", "Australia/Perth"),
        CatalogEntry("Suva", "Fiji", "Pacific/Fiji"),
        CatalogEntry("Sydney", "Australia", "Australia/Sydney"),
        CatalogEntry("Wellington", "New Zealand", "Pacific/Auckland"),
        // Reference
        CatalogEntry("UTC", "Coordinated Universal Time", "UTC"),
    ).sortedBy { it.name.lowercase() }

    /** Case-insensitive match on city, country, or zone id. Blank returns everything. */
    fun search(query: String): List<CatalogEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return entries
        return entries.filter { e ->
            e.name.lowercase().contains(q) ||
                e.country.lowercase().contains(q) ||
                e.zoneId.lowercase().replace('_', ' ').contains(q)
        }.sortedWith(
            compareBy<CatalogEntry> { !it.name.lowercase().startsWith(q) }.thenBy { it.name.lowercase() },
        )
    }

    /** Best built-in match for a device zone, falling back to the zone's own city name. */
    fun forZone(zone: ZoneId): City {
        val id = zone.id
        val zoneCity = id.substringAfterLast('/').replace('_', ' ')
        val candidates = entries.filter { it.zoneId == id }
        val best = candidates.firstOrNull { it.name.equals(zoneCity, ignoreCase = true) }
            ?: candidates.firstOrNull { it.name.startsWith(zoneCity, ignoreCase = true) }
            ?: candidates.firstOrNull()
        return best?.toCity() ?: City(name = zoneCity, zoneId = id)
    }

    /** A sensible starter list: the device zone as home plus two well-known cities. */
    fun starterCities(deviceZone: ZoneId): List<City> {
        val home = forZone(deviceZone).copy(isHome = true)
        val extras = listOf("New York, NY", "London", "Tokyo")
            .mapNotNull { n -> entries.firstOrNull { it.name == n } }
            .map { it.toCity() }
            .filterNot { it.samePlace(home) || it.zoneId == home.zoneId }
            .take(2)
        return listOf(home) + extras
    }
}
