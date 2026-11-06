package com.estets.meetingwindow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.estets.meetingwindow.UiState
import com.estets.meetingwindow.core.CityList
import com.estets.meetingwindow.core.TimeMath
import com.estets.meetingwindow.ui.theme.Palette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun MainScreen(
    state: UiState,
    onSelectInstant: (Instant) -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    onNow: () -> Unit,
    onToggleEdit: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddCity: () -> Unit,
    onShare: () -> Unit,
    onMoveCity: (Int, Int) -> Unit,
    onRemoveCity: (Int) -> Unit,
    onSetHome: (Int) -> Unit,
) {
    val home = CityList.home(state.cities)
    val homeZone = home?.zone ?: ZoneId.systemDefault()
    val moments = remember(state.cities, state.selected, state.settings) {
        TimeMath.moments(state.cities, state.selected, state.settings)
    }
    val fit = remember(moments) { TimeMath.fitSummary(moments) }
    val stripInstants = moments.firstOrNull()?.chips?.map { it.instant } ?: emptyList()
    val selectedIndex = TimeMath.selectedChipIndex(stripInstants, state.selected)
    val days = remember(state.now, homeZone) { TimeMath.dayChoices(state.now, homeZone) }
    val today = days.first()
    val selectedDay = state.selected.atZone(homeZone).toLocalDate()
    val headline = state.selected.atZone(homeZone)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Navy)
            .statusBarsPadding(),
    ) {
        TopBar(
            editMode = state.editMode,
            onToggleEdit = onToggleEdit,
            onOpenSettings = onOpenSettings,
            onShare = onShare,
            onAddCity = onAddCity,
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Meeting Window",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Palette.TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onNow,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.followNow) Palette.Amber else Palette.Control,
                        contentColor = if (state.followNow) Palette.OnAmber else Palette.TextPrimary,
                    ),
                ) {
                    Text("Now", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = buildAnnotatedString {
                    append(TimeMath.dateText(headline))
                    append(' ')
                    withStyle(SpanStyle(color = Palette.Amber, fontWeight = FontWeight.SemiBold)) {
                        append(TimeMath.relativeText(state.now, state.selected))
                    }
                    append(" · ")
                    withStyle(SpanStyle(color = if (fit.allFit) Palette.Mint else Palette.Coral)) {
                        append(fit.text)
                    }
                },
                fontSize = 15.sp,
                color = Palette.TextSecondary,
            )
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (moments.isEmpty()) {
                item { EmptyCard(onAddCity) }
            }
            itemsIndexed(moments, key = { _, m -> m.city.zoneId + "|" + m.city.name }) { index, moment ->
                CityCard(
                    moment = moment,
                    selectedIndex = selectedIndex,
                    editMode = state.editMode,
                    isFirst = index == 0,
                    isLast = index == moments.lastIndex,
                    onPick = onSelectInstant,
                    onMoveUp = { onMoveCity(index, index - 1) },
                    onMoveDown = { onMoveCity(index, index + 1) },
                    onRemove = { onRemoveCity(index) },
                    onSetHome = { onSetHome(index) },
                )
            }
        }

        DayStrip(
            days = days,
            today = today,
            selectedDay = selectedDay,
            onSelect = onSelectDay,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp)
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun TopBar(
    editMode: Boolean,
    onToggleEdit: () -> Unit,
    onOpenSettings: () -> Unit,
    onShare: () -> Unit,
    onAddCity: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillGroup {
            TextButton(onClick = onToggleEdit) {
                Text(
                    text = if (editMode) "Done" else "Edit",
                    color = if (editMode) Palette.Amber else Palette.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = if (editMode) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Palette.TextPrimary)
            }
        }
        PillGroup {
            IconButton(onClick = onShare) {
                Icon(Icons.Filled.Share, contentDescription = "Share", tint = Palette.TextPrimary)
            }
            Box(
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Palette.Amber)
                    .clickable(onClick = onAddCity),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add city", tint = Palette.OnAmber)
            }
        }
    }
}

@Composable
private fun PillGroup(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(28.dp), color = Palette.Control) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    }
}

@Composable
private fun EmptyCard(onAddCity: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Palette.Card,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAddCity),
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No cities yet", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Tap + to add the places you work with.",
                color = Palette.TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun DayStrip(
    days: List<LocalDate>,
    today: LocalDate,
    selectedDay: LocalDate,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(shape = RoundedCornerShape(20.dp), color = Palette.Card, modifier = modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(days, key = { it.toEpochDay() }) { day ->
                val selected = day == selectedDay
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Palette.Amber else Palette.Control)
                        .clickable { onSelect(day) }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = TimeMath.dayLabel(day, today),
                        color = if (selected) Palette.OnAmber else Palette.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                }
            }
        }
    }
}
