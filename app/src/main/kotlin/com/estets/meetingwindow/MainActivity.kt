package com.estets.meetingwindow

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.estets.meetingwindow.core.CityList
import com.estets.meetingwindow.ui.AddCityScreen
import com.estets.meetingwindow.ui.MainScreen
import com.estets.meetingwindow.ui.SettingsScreen
import com.estets.meetingwindow.ui.theme.MeetingWindowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeetingWindowTheme {
                MeetingWindowApp()
            }
        }
    }
}

@Composable
fun MeetingWindowApp(viewModel: MeetingViewModel = viewModel()) {
    val state = viewModel.state
    val context = LocalContext.current

    BackHandler(enabled = state.screen != Screen.Main || state.editMode) {
        viewModel.back()
    }

    when (state.screen) {
        Screen.Main -> MainScreen(
            state = state,
            onSelectInstant = viewModel::selectInstant,
            onSelectDay = viewModel::selectDay,
            onNow = viewModel::jumpToNow,
            onToggleEdit = viewModel::toggleEditMode,
            onOpenSettings = { viewModel.open(Screen.Settings) },
            onAddCity = { viewModel.open(Screen.AddCity) },
            onShare = {
                val text = viewModel.shareText()
                if (text.isNotBlank()) {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(send, "Share meeting time"))
                }
            },
            onMoveCity = viewModel::moveCity,
            onRemoveCity = viewModel::removeCity,
            onSetHome = viewModel::setHome,
        )

        Screen.AddCity -> AddCityScreen(
            existing = state.cities,
            home = CityList.home(state.cities),
            now = state.now,
            settings = state.settings,
            onAdd = viewModel::addCity,
            onBack = { viewModel.back() },
        )

        Screen.Settings -> SettingsScreen(
            settings = state.settings,
            onChange = viewModel::updateSettings,
            onBack = { viewModel.back() },
        )
    }
}
