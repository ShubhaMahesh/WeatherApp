package com.shubha.weatherapp.util

/**
 * A small wrapper used to pass results out of the repository in a type-safe way.
 * Every network call ends up as either [Success] (with data) or [Error] (with a
 * message describing what went wrong). This keeps error handling explicit
 * instead of relying on exceptions bubbling up to the UI.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}
