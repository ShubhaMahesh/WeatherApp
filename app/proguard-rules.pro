# Add project specific ProGuard rules here.
# Keep Gson model classes so JSON parsing keeps working after minification.
-keep class com.shubha.weatherapp.data.model.** { *; }
