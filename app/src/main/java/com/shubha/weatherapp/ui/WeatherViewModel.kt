package com.shubha.weatherapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubha.weatherapp.data.repository.WeatherRepository
import com.shubha.weatherapp.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The ViewModel is the "VM" in MVVM. It holds and exposes UI state, survives
 * configuration changes (like screen rotation), and contains the logic for
 * fetching weather. The UI only reads [uiState] and calls these public methods —
 * it never touches the network or repository directly.
 *
 * State is exposed as a read-only [StateFlow]; Compose collects it and
 * recomposes automatically whenever it changes.
 */
class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    // No-arg constructor used by the default Compose viewModel() factory, which
    // instantiates ViewModels via reflection. The primary constructor above
    // still allows passing a fake repository in unit tests.
    constructor() : this(WeatherRepository())

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Empty)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    // Remember the last query so "Retry" can repeat it.
    private var lastQuery: Query? = null

    fun searchByCity(city: String) {
        if (city.isBlank()) return
        lastQuery = Query.City(city)
        fetch { repository.getWeatherByCity(city) }
    }

    fun searchByLocation(lat: Double, lon: Double) {
        lastQuery = Query.Coordinates(lat, lon)
        fetch { repository.getWeatherByCoordinates(lat, lon) }
    }

    /** Re-runs whatever the last successful/failed query was. */
    fun retry() {
        when (val q = lastQuery) {
            is Query.City -> searchByCity(q.city)
            is Query.Coordinates -> searchByLocation(q.lat, q.lon)
            null -> Unit
        }
    }

    /** Called by the UI if location couldn't be obtained. */
    fun onLocationError() {
        _uiState.value = WeatherUiState.Error(WeatherRepository.ERROR_GENERIC)
    }

    private fun fetch(call: suspend () -> Resource<com.shubha.weatherapp.data.model.WeatherResponse>) {
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = call()) {
                is Resource.Success -> WeatherUiState.Success(result.data)
                is Resource.Error -> WeatherUiState.Error(result.message)
            }
        }
    }

    private sealed interface Query {
        data class City(val city: String) : Query
        data class Coordinates(val lat: Double, val lon: Double) : Query
    }
}
