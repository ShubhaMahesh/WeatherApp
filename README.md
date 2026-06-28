# Weather App (Android)

A native Android weather app built with **Kotlin** and **Jetpack Compose**. It shows the current weather for your location or any city you search for, using the **OpenWeatherMap** REST API. The app follows the **MVVM** architecture with a `ViewModel` exposing state through `StateFlow`, and handles loading, error, and empty states gracefully.

This is a beginner-friendly project intended to demonstrate clean Android fundamentals: networking with Retrofit + Coroutines, reactive UI with Compose + StateFlow, runtime location permissions, and proper error handling.

---

## App Preview

> The images below are UI design previews that represent the app's screens. Once you build and run the project, you can replace them with real emulator/device screenshots.

| Current weather | Loading | Error & retry |
| :---: | :---: | :---: |
| ![Home screen](screenshots/home_screen.png) | ![Loading state](screenshots/loading_state.png) | ![Error state](screenshots/error_state.png) |

---

## Features

- 📍 **Weather by location** – fetches real-time weather for the device's current location using `FusedLocationProviderClient`.
- 🔎 **Search by city** – look up the weather for any city by name.
- 🌡️ **Clear current conditions** – temperature, description, "feels like", humidity, and wind speed.
- ⏳ **Loading indicator** – a spinner is shown while a request is in flight.
- ⚠️ **Friendly error handling** – distinct, readable messages for no internet, city not found, and a missing/invalid API key, each with a **Retry** button.
- 🎨 **Material Design 3** – clean Compose UI with dynamic color (Material You) on Android 12+.

---

## Tech Stack

| Area | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM (`ViewModel` + `StateFlow`) |
| Networking | Retrofit 2, Gson, OkHttp logging interceptor |
| Async | Kotlin Coroutines |
| Location | Google Play Services Location |
| API | OpenWeatherMap – Current Weather Data |
| Testing | JUnit4 (example unit test) |
| Build | Gradle (Kotlin DSL), AGP 8.5, Kotlin 2.0 |

---

## Architecture

The app uses a simple, layered MVVM structure. The UI never talks to the network directly — it only observes state from the `ViewModel`.

```
UI (Compose)  ──observes──►  WeatherViewModel  ──calls──►  WeatherRepository  ──►  Retrofit API  ──►  OpenWeatherMap
   ▲                              │                              │
   └────── StateFlow<UiState> ────┘                  returns Resource<Success|Error>
```

- **Model** – `WeatherResponse` data classes + `WeatherRepository` (the single source of truth for weather data).
- **ViewModel** – `WeatherViewModel` holds `StateFlow<WeatherUiState>`, runs requests in `viewModelScope`, and survives configuration changes.
- **View** – `WeatherScreen` and small reusable composables (`WeatherCard`, `LoadingIndicator`, `ErrorView`) that simply render whatever the current state is.

Network results are wrapped in a `Resource<T>` (`Success`/`Error`) so error handling is explicit instead of relying on exceptions reaching the UI.

---

## Project Structure

```
app/src/main/java/com/shubha/weatherapp/
├── MainActivity.kt              # Hosts Compose, handles location permission
├── WeatherApplication.kt
├── data/
│   ├── model/WeatherResponse.kt # Gson models for the JSON response
│   ├── remote/
│   │   ├── WeatherApiService.kt # Retrofit endpoints
│   │   └── RetrofitInstance.kt  # Retrofit/OkHttp setup
│   └── repository/
│       └── WeatherRepository.kt # API calls + error mapping
├── ui/
│   ├── WeatherViewModel.kt      # MVVM ViewModel (StateFlow)
│   ├── WeatherUiState.kt        # Empty / Loading / Success / Error
│   ├── screens/WeatherScreen.kt
│   ├── components/              # WeatherCard, LoadingIndicator, ErrorView
│   └── theme/                   # Color, Type, Theme
└── util/
    ├── LocationHelper.kt        # FusedLocationProviderClient wrapper
    └── Resource.kt              # Success/Error result wrapper
```

---

## Getting Started

### 1. Prerequisites
- Android Studio (Hedgehog or newer)
- JDK 17 (bundled with recent Android Studio)
- An Android device or emulator running API 24+

### 2. Get a free API key
1. Sign up at [openweathermap.org/api](https://openweathermap.org/api).
2. Copy your API key from the account dashboard. (New keys can take a little while to activate.)

### 3. Add your key
Open `gradle.properties` in the project root and set:

```properties
WEATHER_API_KEY=your_api_key_here
```

> The key is injected at build time via `BuildConfig.WEATHER_API_KEY`, so it is not hard-coded in source files. For a real secret, prefer your global `~/.gradle/gradle.properties` so it never gets committed.

### 4. Build & run
- Open the project in Android Studio, let Gradle sync, then **Run ▶**, **or**
- From the command line:
  ```bash
  ./gradlew installDebug
  ```

### 5. Run the tests
```bash
./gradlew test
```

---

## How It Works

1. Tap **Use my location** → the app requests location permission, gets coordinates via `FusedLocationProviderClient`, and queries OpenWeatherMap by lat/lon.
2. Or type a city name and tap search → the app queries OpenWeatherMap by city.
3. The `ViewModel` moves through `Loading → Success/Error`, and the Compose UI recomposes to match.
4. On failure, a readable message and a **Retry** button are shown.

---

## Possible Next Steps
- 5-day / hourly forecast
- Weather condition icons from the API
- Caching the last result with Room for offline display
- °C / °F unit toggle

---

## License
This project is provided for educational and portfolio purposes.
