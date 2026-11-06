package com.estets.meetingwindow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.estets.meetingwindow.core.AppSettings
import com.estets.meetingwindow.core.TimeMath
import com.estets.meetingwindow.ui.theme.Palette

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onChange: (AppSettings) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Navy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(title = "Settings", onBack = onBack)

        Section(
            title = "Working hours",
            caption = "Hours that count as working time, in each city's local time. " +
                "Light hour chips fall inside this window.",
        ) {
            StepperRow(
                label = "Start",
                value = hourLabel(settings.workStart, settings.use24Hour),
                onMinus = { onChange(settings.withWorkStart(settings.workStart - 1)) },
                onPlus = { onChange(settings.withWorkStart(settings.workStart + 1)) },
                minusEnabled = settings.workStart > 0,
                plusEnabled = settings.workStart < 23,
            )
            Spacer(Modifier.height(8.dp))
            StepperRow(
                label = "End",
                value = hourLabel(settings.workEnd, settings.use24Hour),
                onMinus = { onChange(settings.withWorkEnd(settings.workEnd - 1)) },
                onPlus = { onChange(settings.withWorkEnd(settings.workEnd + 1)) },
                minusEnabled = settings.workEnd > 1,
                plusEnabled = settings.workEnd < 24,
            )
        }

        Section(title = "Clock") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("24-hour time", fontSize = 17.sp, color = Palette.TextPrimary)
                Switch(
                    checked = settings.use24Hour,
                    onCheckedChange = { onChange(settings.copy(use24Hour = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Palette.OnAmber,
                        checkedTrackColor = Palette.Amber,
                    ),
                )
            }
        }

        Section(
            title = "About",
            caption = "Meeting Window puts your cities side by side so you can find an hour that " +
                "works for everyone. It is free, with no ads, no account and no tracking. " +
                "Your city list never leaves this phone.",
        ) {}
    }
}

private fun hourLabel(hour: Int, use24Hour: Boolean): String {
    if (hour == 24) return if (use24Hour) "24:00" else "Midnight"
    val (label, suffix) = TimeMath.hourChipLabel(hour, use24Hour)
    return if (suffix == null) "$label:00" else "$label $suffix"
}

@Composable
private fun Section(title: String, caption: String? = null, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.TextSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        Surface(shape = RoundedCornerShape(20.dp), color = Palette.Card, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
                caption?.let {
                    Text(
                        text = it,
                        fontSize = 13.sp,
                        color = Palette.TextSecondary,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean,
    plusEnabled: Boolean,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 17.sp, color = Palette.TextPrimary, modifier = Modifier.weight(1f))
        StepButton(text = "−", enabled = minusEnabled, onClick = onMinus)
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 88.dp),
        )
        StepButton(text = "+", enabled = plusEnabled, onClick = onPlus)
    }
}

@Composable
private fun StepButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = Palette.Control,
            contentColor = Palette.TextPrimary,
            disabledContainerColor = Palette.Card,
            disabledContentColor = Palette.Outline,
        ),
    ) {
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
