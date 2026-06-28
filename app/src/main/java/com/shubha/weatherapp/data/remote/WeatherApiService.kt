package com.shubha.weatherapp.data.remote

import com.shubha.weatherapp.data.model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for the OpenWeatherMap REST API.
 *
 * Each function is a suspend function so it can be called from a coroutine and
 * will not block the main thread. Retrofit builds the actual HTTP request from
 * the annotations.
 */
interface WeatherApiService {

    /** Look up current weather by city name (e.g. "Chemnitz"). */
    @GET("data/2.5/weather")
    suspend fun getWeatherByCity(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<WeatherResponse>

    /** Look up current weather by GPS coordinates. */
    @GET("data/2.5/weather")
    suspend fun getWeatherByCoordinates(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<WeatherResponse>
}
