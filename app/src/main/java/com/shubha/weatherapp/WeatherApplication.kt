package com.shubha.weatherapp

import android.app.Application

/**
 * Custom Application class. Currently minimal — it exists so the manifest's
 * android:name reference is valid and gives a single place to add app-wide
 * initialization later (e.g. dependency injection, crash reporting).
 */
class WeatherApplication : Application()
