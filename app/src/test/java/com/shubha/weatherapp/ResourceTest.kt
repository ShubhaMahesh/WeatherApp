package com.shubha.weatherapp

import com.shubha.weatherapp.util.Resource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Small example unit test for the [Resource] wrapper. Demonstrates the testing
 * setup (JUnit4) and verifies that Success/Error carry the expected payloads.
 */
class ResourceTest {

    @Test
    fun success_holds_data() {
        val result: Resource<Int> = Resource.Success(42)
        assertTrue(result is Resource.Success)
        assertEquals(42, (result as Resource.Success).data)
    }

    @Test
    fun error_holds_message() {
        val result: Resource<Int> = Resource.Error("boom")
        assertTrue(result is Resource.Error)
        assertEquals("boom", (result as Resource.Error).message)
    }
}
