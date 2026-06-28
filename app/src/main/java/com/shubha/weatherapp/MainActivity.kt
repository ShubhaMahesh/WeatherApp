package com.shubha.weatherapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shubha.weatherapp.ui.WeatherViewModel
import com.shubha.weatherapp.ui.screens.WeatherScreen
import com.shubha.weatherapp.ui.theme.WeatherAppTheme
import com.shubha.weatherapp.util.LocationHelper
import kotlinx.coroutines.launch

/**
 * Single-activity entry point.
 *
 * Responsibilities:
 *  - Host the Compose content.
 *  - Own the runtime location-permission flow (Compose stays UI-only).
 *  - Bridge a granted permission to the ViewModel's location lookup.
 */
class MainActivity : ComponentActivity() {

    private lateinit var locationHelper: LocationHelper

    // The ViewModel is created lazily inside Compose via viewModel(), but we
    // need a reference here to trigger the location fetch after permission is
    // granted. We capture it through a small holder set in setContent.
    private var viewModelRef: WeatherViewModel? = null

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) {
                fetchLocationWeather()
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.permission_rationale),
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationHelper = LocationHelper(applicationContext)

        setContent {
            WeatherAppTheme {
                val vm: WeatherViewModel = viewModel()
                viewModelRef = vm
                val uiState by vm.uiState.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WeatherScreen(
                        uiState = uiState,
                        onSearch = vm::searchByCity,
                        onUseLocation = { requestLocationWeather() },
                        onRetry = vm::retry,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    /** Checks permission and either fetches location or asks for permission. */
    private fun requestLocationWeather() {
        val hasPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            fetchLocationWeather()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    /** Resolves the device location and asks the ViewModel to load weather. */
    private fun fetchLocationWeather() {
        lifecycleScope.launch {
            val location = locationHelper.getCurrentLocation()
            if (location != null) {
                viewModelRef?.searchByLocation(location.latitude, location.longitude)
            } else {
                viewModelRef?.onLocationError()
            }
        }
    }
}
