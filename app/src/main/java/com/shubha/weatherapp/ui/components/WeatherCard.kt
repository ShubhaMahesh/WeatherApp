package com.shubha.weatherapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shubha.weatherapp.R
import com.shubha.weatherapp.data.model.WeatherResponse
import kotlin.math.roundToInt

/**
 * The main result card. Shows the city, current temperature, a short
 * description and a row of secondary stats (feels-like, humidity, wind).
 */
@Composable
fun WeatherCard(
    weather: WeatherResponse,
    modifier: Modifier = Modifier
) {
    val condition = weather.weather.firstOrNull()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // City + country
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = buildString {
                        append(weather.cityName)
                        weather.sys.country?.let { append(", $it") }
                    },
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // Big temperature
            Text(
                text = "${weather.main.temp.roundToInt()}°",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Condition description, e.g. "Light rain"
            condition?.let {
                Text(
                    text = it.description.replaceFirstChar { c -> c.uppercase() },
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Divider(modifier = Modifier.padding(vertical = 20.dp))

            // Secondary stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    label = stringResource(R.string.feels_like, "").trim(),
                    value = "${weather.main.feelsLike.roundToInt()}°"
                )
                StatItem(
                    label = stringResource(R.string.humidity),
                    value = "${weather.main.humidity}%"
                )
                StatItem(
                    label = stringResource(R.string.wind),
                    value = "${weather.wind.speed.roundToInt()} m/s"
                )
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
