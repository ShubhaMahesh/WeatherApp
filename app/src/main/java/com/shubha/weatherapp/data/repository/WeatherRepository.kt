package com.shubha.weatherapp.data.repository

import com.shubha.weatherapp.BuildConfig
import com.shubha.weatherapp.data.model.WeatherResponse
import com.shubha.weatherapp.data.remote.RetrofitInstance
import com.shubha.weatherapp.data.remote.WeatherApiService
import com.shubha.weatherapp.util.Resource
import retrofit2.Response
import java.io.IOException

/**
 * The repository sits between the ViewModel and the network layer. The ViewModel
 * never talks to Retrofit directly; it asks the repository for data. The
 * repository converts raw Retrofit responses and exceptions into a clean
 * [Resource] result the UI can react to.
 *
 * This is the single source of truth for "where does weather data come from",
 * which is the core idea behind the MVVM "Model" layer.
 */
class WeatherRepository(
    private val api: WeatherApiService = RetrofitInstance.api
) {

    private val apiKey: String = BuildConfig.WEATHER_API_KEY

    suspend fun getWeatherByCity(city: String): Resource<WeatherResponse> {
        if (apiKey.isBlank()) return Resource.Error(ERROR_INVALID_KEY)
        return safeCall { api.getWeatherByCity(city.trim(), apiKey) }
    }

    suspend fun getWeatherByCoordinates(lat: Double, lon: Double): Resource<WeatherResponse> {
        if (apiKey.isBlank()) return Resource.Error(ERROR_INVALID_KEY)
        return safeCall { api.getWeatherByCoordinates(lat, lon, apiKey) }
    }

    /**
     * Runs a network call and translates every possible outcome into a
     * [Resource]. Handles: success, HTTP error codes (401/404/etc.), no
     * internet (IOException) and any other unexpected failure.
     */
    private suspend fun safeCall(
        call: suspend () -> Response<WeatherResponse>
    ): Resource<WeatherResponse> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Resource.Success(body)
                } else {
                    Resource.Error(ERROR_GENERIC)
                }
            } else {
                when (response.code()) {
                    401 -> Resource.Error(ERROR_INVALID_KEY)
                    404 -> Resource.Error(ERROR_CITY_NOT_FOUND)
                    else -> Resource.Error(ERROR_GENERIC)
                }
            }
        } catch (e: IOException) {
            // Thrown when there is no network / the request times out.
            Resource.Error(ERROR_NO_INTERNET)
        } catch (e: Exception) {
            Resource.Error(ERROR_GENERIC)
        }
    }

    companion object {
        // These keys are matched to user-facing strings in the ViewModel.
        const val ERROR_NO_INTERNET = "ERROR_NO_INTERNET"
        const val ERROR_CITY_NOT_FOUND = "ERROR_CITY_NOT_FOUND"
        const val ERROR_INVALID_KEY = "ERROR_INVALID_KEY"
        const val ERROR_GENERIC = "ERROR_GENERIC"
    }
}
