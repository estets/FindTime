package com.estets.meetingwindow

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.estets.meetingwindow.core.AppSettings
import com.estets.meetingwindow.core.City
import com.estets.meetingwindow.core.CityCatalog
import com.estets.meetingwindow.core.CityList
import com.estets.meetingwindow.core.ShareText
import com.estets.meetingwindow.core.TimeMath
import com.estets.meetingwindow.data.Store
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class Screen { Main, AddCity, Settings }

data class UiState(
    val cities: List<City>,
    val settings: AppSettings,
    val selected: Instant,
    val now: Instant,
    /** When true the selection tracks the clock, like the "Now" button. */
    val followNow: Boolean,
    val editMode: Boolean,
    val screen: Screen,
)

class MeetingViewModel(application: Application) : AndroidViewModel(application) {
    private val store = Store(application)

    var state: UiState by mutableStateOf(initialState())
        private set

    init {
        viewModelScope.launch {
            while (isActive) {
                val now = Instant.now()
                state = state.copy(now = now, selected = if (state.followNow) now else state.selected)
                // Wake up just after the next whole minute so clocks tick cleanly.
                delay(60_000L - now.toEpochMilli() % 60_000L + 50L)
            }
        }
    }

    private fun initialState(): UiState {
        val now = Instant.now()
        val cities = store.loadCities() ?: CityCatalog.starterCities(ZoneId.systemDefault()).also { store.saveCities(it) }
        return UiState(
            cities = cities,
            settings = store.loadSettings(),
            selected = now,
            now = now,
            followNow = true,
            editMode = false,
            screen = Screen.Main,
        )
    }

    private val homeZone: ZoneId
        get() = CityList.home(state.cities)?.zone ?: ZoneId.systemDefault()

    fun selectInstant(instant: Instant) {
        state = state.copy(selected = instant, followNow = false)
    }

    fun selectDay(day: LocalDate) {
        state = state.copy(selected = TimeMath.moveToDay(state.selected, day, homeZone), followNow = false)
    }

    fun jumpToNow() {
        val now = Instant.now()
        state = state.copy(now = now, selected = now, followNow = true)
    }

    fun toggleEditMode() {
        state = state.copy(editMode = !state.editMode)
    }

    fun open(screen: Screen) {
        state = state.copy(screen = screen)
    }

    /** Returns true when the back press was consumed. */
    fun back(): Boolean = when {
        state.screen != Screen.Main -> { state = state.copy(screen = Screen.Main); true }
        state.editMode -> { state = state.copy(editMode = false); true }
        else -> false
    }

    fun addCity(city: City) {
        updateCities(CityList.add(state.cities, city))
        state = state.copy(screen = Screen.Main)
    }

    fun removeCity(index: Int) = updateCities(CityList.remove(state.cities, index))

    fun moveCity(from: Int, to: Int) = updateCities(CityList.move(state.cities, from, to))

    fun setHome(index: Int) = updateCities(CityList.setHome(state.cities, index))

    private fun updateCities(cities: List<City>) {
        store.saveCities(cities)
        state = state.copy(cities = cities)
    }

    fun updateSettings(settings: AppSettings) {
        store.saveSettings(settings)
        state = state.copy(settings = settings)
    }

    fun shareText(): String = ShareText.build(state.cities, state.selected, state.settings)
}
