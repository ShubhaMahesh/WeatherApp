package com.shubha.weatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shubha.weatherapp.R
import com.shubha.weatherapp.ui.WeatherUiState
import com.shubha.weatherapp.ui.components.ErrorView
import com.shubha.weatherapp.ui.components.LoadingIndicator
import com.shubha.weatherapp.ui.components.WeatherCard

/**
 * Stateless-ish screen: it receives the current [uiState] and forwards user
 * actions through callbacks. Keeping side effects (permissions, ViewModel) in
 * MainActivity makes this composable easy to preview and reason about.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    uiState: WeatherUiState,
    onSearch: (String) -> Unit,
    onUseLocation: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {

        Text(
            text = stringResource(R.string.title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
        )

        // Search field with a trailing search icon.
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.search_hint)) },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = { onSearch(query) }) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search)
                    )
                }
            },
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                onSearch = { onSearch(query) }
            ),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        // "Use my location" shortcut.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            TextButton(onClick = onUseLocation) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null
                )
                Text(
                    text = stringResource(R.string.use_my_location),
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }

        // The body switches on the current UI state.
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (uiState) {
                is WeatherUiState.Empty -> EmptyPrompt()
                is WeatherUiState.Loading -> LoadingIndicator()
                is WeatherUiState.Success -> WeatherCard(weather = uiState.data)
                is WeatherUiState.Error -> ErrorView(
                    message = errorMessageFor(uiState.message),
                    onRetry = onRetry
                )
            }
        }
    }
}

@Composable
private fun EmptyPrompt() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.empty_prompt),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Maps the internal error keys (from the repository) to localized, user-facing
 * strings. Doing this here keeps the repository free of Android Context.
 */
@Composable
private fun errorMessageFor(key: String): String = when (key) {
    "ERROR_NO_INTERNET" -> stringResource(R.string.error_no_internet)
    "ERROR_CITY_NOT_FOUND" -> stringResource(R.string.error_city_not_found)
    "ERROR_INVALID_KEY" -> stringResource(R.string.error_invalid_key)
    else -> stringResource(R.string.error_generic)
}
