package com.shubha.weatherapp.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

/**
 * Thin wrapper around Google Play Services' FusedLocationProviderClient.
 *
 * It turns the callback-based location API into a single suspend function that
 * returns the current [Location] (or null if it can't be determined). The
 * caller is responsible for making sure location permission has been granted
 * before calling this — that is enforced with @SuppressLint below and a runtime
 * permission check in the UI.
 */
class LocationHelper(context: Context) {

    private val fusedClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        return try {
            fusedClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                null
            ).await()
        } catch (e: Exception) {
            null
        }
    }
}
