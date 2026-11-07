package com.estets.meetingwindow

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.estets.meetingwindow.core.AppSettings
import com.estets.meetingwindow.core.City
import com.estets.meetingwindow.ui.AddCityScreen
import com.estets.meetingwindow.ui.MainScreen
import com.estets.meetingwindow.ui.SettingsScreen
import com.estets.meetingwindow.ui.theme.MeetingWindowTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Renders each screen on a phone-sized canvas, checks the key copy is there,
 * and writes PNGs to app/build/screenshots for eyeballing.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h914dp-xxhdpi")
class ScreenRenderTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val la = City("Los Angeles", "America/Los_Angeles", isHome = true)
    private val ny = City("New York, NY", "America/New_York")
    private val london = City("London", "Europe/London")
    private val cities = listOf(la, ny, london)
    private val zone = ZoneId.of("America/Los_Angeles")
    private val selected = ZonedDateTime.of(2026, 10, 20, 8, 0, 0, 0, zone).toInstant()
    private val now = ZonedDateTime.of(2026, 10, 19, 12, 8, 0, 0, zone).toInstant()

    private fun state(editMode: Boolean = false) = UiState(
        cities = cities,
        settings = AppSettings(),
        selected = selected,
        now = now,
        followNow = false,
        editMode = editMode,
        screen = Screen.Main,
    )

    @Test
    fun mainScreen() {
        compose.setContent { MeetingWindowTheme { Main(state()) } }
        compose.onNodeWithText("Works for everyone", substring = true).assertExists()
        compose.onNodeWithText("in 20 h", substring = true).assertExists()
        compose.onNodeWithText("Clocks go back 1 h on Sun, Oct 25 · then 7 h ahead").assertExists()
        compose.onNodeWithText("3 h ahead", substring = true).assertExists()
        save("main")
    }

    @Test
    fun editMode() {
        compose.setContent { MeetingWindowTheme { Main(state(editMode = true)) } }
        compose.onNodeWithText("Done").assertExists()
        compose.onNodeWithText("Home city").assertExists()
        save("edit")
    }

    @Test
    fun addCity() {
        compose.setContent {
            MeetingWindowTheme {
                AddCityScreen(
                    existing = cities,
                    home = la,
                    now = now,
                    settings = AppSettings(),
                    onAdd = {},
                    onBack = {},
                )
            }
        }
        compose.onNodeWithText("Add a city").assertExists()
        save("add_city")
    }

    @Test
    fun settings() {
        compose.setContent {
            MeetingWindowTheme { SettingsScreen(settings = AppSettings(), onChange = {}, onBack = {}) }
        }
        compose.onNodeWithText("Working hours").assertExists()
        compose.onNodeWithText("8 AM").assertExists()
        compose.onNodeWithText("5 PM").assertExists()
        save("settings")
    }

    @androidx.compose.runtime.Composable
    private fun Main(state: UiState) {
        MainScreen(
            state = state,
            onSelectInstant = {},
            onSelectDay = {},
            onNow = {},
            onToggleEdit = {},
            onOpenSettings = {},
            onAddCity = {},
            onShare = {},
            onMoveCity = { _, _ -> },
            onRemoveCity = {},
            onSetHome = {},
        )
    }

    /** Draws the window's view hierarchy into a bitmap; PixelCopy is unavailable under Robolectric. */
    private fun save(name: String) {
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        val dir = File("build/screenshots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
