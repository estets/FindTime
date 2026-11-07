package com.estets.meetingwindow.data

import android.content.Context
import androidx.core.content.edit
import com.estets.meetingwindow.core.AppSettings
import com.estets.meetingwindow.core.City
import com.estets.meetingwindow.core.CityCodec

/** On-device persistence. Nothing ever leaves the phone. */
class Store(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("meeting_window", Context.MODE_PRIVATE)

    /** Returns null when the app has never saved a list (first launch). */
    fun loadCities(): List<City>? = prefs.getString(KEY_CITIES, null)?.let { CityCodec.decode(it) }

    fun saveCities(cities: List<City>) {
        prefs.edit { putString(KEY_CITIES, CityCodec.encode(cities)) }
    }

    fun loadSettings(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            workStart = prefs.getInt(KEY_WORK_START, defaults.workStart),
            workEnd = prefs.getInt(KEY_WORK_END, defaults.workEnd),
            use24Hour = prefs.getBoolean(KEY_24H, defaults.use24Hour),
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit {
            putInt(KEY_WORK_START, settings.workStart)
            putInt(KEY_WORK_END, settings.workEnd)
            putBoolean(KEY_24H, settings.use24Hour)
        }
    }

    private companion object {
        const val KEY_CITIES = "cities"
        const val KEY_WORK_START = "work_start"
        const val KEY_WORK_END = "work_end"
        const val KEY_24H = "use_24h"
    }
}
