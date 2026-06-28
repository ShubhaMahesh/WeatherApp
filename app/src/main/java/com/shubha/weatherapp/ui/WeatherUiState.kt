package com.shubha.weatherapp.ui

import com.shubha.weatherapp.data.model.WeatherResponse

/**
 * Represents every state the weather screen can be in. The UI observes a single
 * [WeatherUiState] value and simply renders whatever the current state is. This
 * makes the "loading / success / error / empty" logic explicit and easy to test.
 */
sealed interface WeatherUiState {

    /** Nothing searched yet — show a friendly prompt. */
    data object Empty : WeatherUiState

    /** A request is in flight — show a spinner. */
    data object Loading : WeatherUiState

    /** Got data — show the weather card. */
    data class Success(val data: WeatherResponse) : WeatherUiState

    /** Something failed — show an error message + retry. */
    data class Error(val message: String) : WeatherUiState
}
