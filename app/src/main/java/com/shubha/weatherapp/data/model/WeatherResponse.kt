package com.shubha.weatherapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Mirrors the JSON returned by OpenWeatherMap's "Current Weather Data" endpoint.
 * Only the fields the app actually uses are declared. Gson maps the JSON keys to
 * these properties using the @SerializedName annotations.
 *
 * Example response: https://openweathermap.org/current
 */
data class WeatherResponse(
    @SerializedName("name") val cityName: String,
    @SerializedName("weather") val weather: List<Weather>,
    @SerializedName("main") val main: Main,
    @SerializedName("wind") val wind: Wind,
    @SerializedName("sys") val sys: Sys,
    @SerializedName("cod") val code: Int
)

data class Weather(
    @SerializedName("id") val id: Int,
    @SerializedName("main") val main: String,
    @SerializedName("description") val description: String,
    @SerializedName("icon") val icon: String
)

data class Main(
    @SerializedName("temp") val temp: Double,
    @SerializedName("feels_like") val feelsLike: Double,
    @SerializedName("temp_min") val tempMin: Double,
    @SerializedName("temp_max") val tempMax: Double,
    @SerializedName("pressure") val pressure: Int,
    @SerializedName("humidity") val humidity: Int
)

data class Wind(
    @SerializedName("speed") val speed: Double,
    @SerializedName("deg") val deg: Int
)

data class Sys(
    @SerializedName("country") val country: String?
)
