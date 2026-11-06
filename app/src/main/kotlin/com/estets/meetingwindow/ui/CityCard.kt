package com.estets.meetingwindow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.estets.meetingwindow.R
import com.estets.meetingwindow.core.CityMoment
import com.estets.meetingwindow.core.HourChip
import com.estets.meetingwindow.ui.theme.Palette
import java.time.Instant

@Composable
fun CityCard(
    moment: CityMoment,
    selectedIndex: Int,
    editMode: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onPick: (Instant) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onSetHome: () -> Unit,
) {
    val city = moment.city
    val subline = if (city.isHome) {
        "${moment.zoneAbbreviation} · ${moment.dateText}"
    } else {
        "${moment.dateText} · ${moment.offsetText}"
    }

    Surface(shape = RoundedCornerShape(20.dp), color = Palette.Card, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = city.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Palette.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (city.isHome) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = "Home city",
                                tint = Palette.Amber,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(text = subline, fontSize = 14.sp, color = Palette.TextSecondary)
                    moment.dstNote?.let { note ->
                        Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                painter = painterResource(R.drawable.ic_clock_back),
                                contentDescription = null,
                                tint = Palette.Amber,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(text = note.text, fontSize = 13.sp, color = Palette.Amber, lineHeight = 17.sp)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Row {
                    Text(
                        text = moment.time.main,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Palette.TextPrimary,
                        modifier = Modifier.alignByBaseline(),
                    )
                    moment.time.suffix?.let { suffix ->
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = suffix,
                            fontSize = 18.sp,
                            color = Palette.TextSecondary,
                            modifier = Modifier.alignByBaseline(),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (editMode) {
                EditRow(
                    isHome = city.isHome,
                    isFirst = isFirst,
                    isLast = isLast,
                    onMoveUp = onMoveUp,
                    onMoveDown = onMoveDown,
                    onRemove = onRemove,
                    onSetHome = onSetHome,
                )
            } else {
                HourStrip(chips = moment.chips, selectedIndex = selectedIndex, onPick = onPick)
            }
        }
    }
}

@Composable
private fun EditRow(
    isHome: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onSetHome: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onSetHome, enabled = !isHome) {
            Icon(
                imageVector = Icons.Filled.Home,
                contentDescription = null,
                tint = if (isHome) Palette.TextSecondary else Palette.Amber,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isHome) "Home city" else "Set as home",
                color = if (isHome) Palette.TextSecondary else Palette.Amber,
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onMoveUp, enabled = !isFirst) {
            Icon(
                Icons.Filled.KeyboardArrowUp,
                contentDescription = "Move up",
                tint = if (isFirst) Palette.Outline else Palette.TextPrimary,
            )
        }
        IconButton(onClick = onMoveDown, enabled = !isLast) {
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = "Move down",
                tint = if (isLast) Palette.Outline else Palette.TextPrimary,
            )
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Filled.Delete, contentDescription = "Remove city", tint = Palette.Coral)
        }
    }
}

/** 24 one-hour chips; every city's strip scrolls so the selected hour sits fourth. */
@Composable
private fun HourStrip(
    chips: List<HourChip>,
    selectedIndex: Int,
    onPick: (Instant) -> Unit,
) {
    val listState = rememberLazyListState()
    val firstScroll = remember { mutableStateOf(true) }

    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) {
            val target = (selectedIndex - 3).coerceAtLeast(0)
            if (firstScroll.value) {
                listState.scrollToItem(target)
                firstScroll.value = false
            } else {
                listState.animateScrollToItem(target)
            }
        }
    }

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(chips, key = { _, c -> c.instant.epochSecond }) { index, chip ->
            HourChipView(chip = chip, selected = index == selectedIndex, onClick = { onPick(chip.instant) })
        }
    }
}

@Composable
private fun HourChipView(chip: HourChip, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val background = if (chip.working) Palette.ChipLight else Palette.ChipDark
    val foreground = if (chip.working) Palette.Navy else Palette.TextPrimary
    val borderModifier = if (selected) Modifier.border(2.dp, Palette.Amber, shape) else Modifier

    Box(
        modifier = Modifier
            .width(56.dp)
            .height(64.dp)
            .clip(shape)
            .background(background)
            .then(borderModifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = chip.label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = foreground)
            chip.suffix?.let {
                Text(text = it, fontSize = 11.sp, color = foreground.copy(alpha = 0.8f))
            }
        }
    }
}
