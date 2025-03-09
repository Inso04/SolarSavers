package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class WeatherDataTest {

    @Test
    fun testFrostAPIRequest() = runTest{

        // Arrange
        val repo = WeatherRepository()

        // Act
        val res = repo.getCurrentWeatherData(10.184,59.790)
        val res2 = repo.getHistoricalAverageWeatherData(10.184, 59.790, "2024-01-01/2025-01-01")

        // Assert
        assertEquals(res.size, 10)
        assertEquals(res2.size, 3)
    }
}