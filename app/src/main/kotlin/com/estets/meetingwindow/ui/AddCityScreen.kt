package com.estets.meetingwindow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.estets.meetingwindow.core.AppSettings
import com.estets.meetingwindow.core.CatalogEntry
import com.estets.meetingwindow.core.City
import com.estets.meetingwindow.core.CityCatalog
import com.estets.meetingwindow.core.TimeMath
import com.estets.meetingwindow.ui.theme.Palette
import java.time.Instant
import java.time.ZoneId

@Composable
fun AddCityScreen(
    existing: List<City>,
    home: City?,
    now: Instant,
    settings: AppSettings,
    onAdd: (City) -> Unit,
    onBack: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query) { CityCatalog.search(query) }
    val deviceCity = remember { CityCatalog.forZone(ZoneId.systemDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Navy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        ScreenHeader(title = "Add a city", onBack = onBack)

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search city or country", color = Palette.TextSecondary) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Palette.TextSecondary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear search", tint = Palette.TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Palette.TextPrimary,
                unfocusedTextColor = Palette.TextPrimary,
                focusedContainerColor = Palette.Card,
                unfocusedContainerColor = Palette.Card,
                focusedBorderColor = Palette.Amber,
                unfocusedBorderColor = Palette.Outline,
                cursorColor = Palette.Amber,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (query.isBlank()) {
                item(key = "device") {
                    CityRow(
                        city = deviceCity,
                        subtitle = "Your phone's time zone",
                        home = home,
                        now = now,
                        settings = settings,
                        alreadyAdded = existing.any { it.samePlace(deviceCity) },
                        onClick = { onAdd(deviceCity) },
                    )
                }
            }
            if (results.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = "No matches. Try a nearby large city or a country name.",
                        color = Palette.TextSecondary,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            }
            items(results, key = { it.zoneId + "|" + it.name }) { entry: CatalogEntry ->
                val city = entry.toCity()
                CityRow(
                    city = city,
                    subtitle = entry.country,
                    home = home,
                    now = now,
                    settings = settings,
                    alreadyAdded = existing.any { it.samePlace(city) },
                    onClick = { onAdd(city) },
                )
            }
        }
    }
}

@Composable
private fun CityRow(
    city: City,
    subtitle: String,
    home: City?,
    now: Instant,
    settings: AppSettings,
    alreadyAdded: Boolean,
    onClick: () -> Unit,
) {
    val local = now.atZone(city.zone)
    val time = TimeMath.timeParts(local, settings.use24Hour)
    val offset = home?.let { TimeMath.offsetText(TimeMath.offsetFromHome(city, it, now)) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !alreadyAdded, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = city.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (alreadyAdded) Palette.TextSecondary else Palette.TextPrimary,
            )
            Text(
                text = "$subtitle · ${TimeMath.zoneAbbreviation(local)}",
                fontSize = 13.sp,
                color = Palette.TextSecondary,
            )
        }
        Spacer(Modifier.width(12.dp))
        if (alreadyAdded) {
            Icon(Icons.Filled.Check, contentDescription = "Already added", tint = Palette.Mint)
        } else {
            Column(horizontalAlignment = Alignment.End) {
                Text(text = time.full, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Palette.TextPrimary)
                offset?.let { Text(text = it, fontSize = 12.sp, color = Palette.TextSecondary) }
            }
        }
    }
}

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Palette.TextPrimary)
        }
        Spacer(Modifier.width(4.dp))
        Text(text = title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Palette.TextPrimary)
    }
    Spacer(Modifier.height(4.dp))
}
