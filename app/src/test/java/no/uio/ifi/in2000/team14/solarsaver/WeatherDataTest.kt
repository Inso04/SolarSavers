package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue


class WeatherDataTest {

    // Test the api-requests for weather-data from Frost
    @Test
    fun test_Frost_API_Request() = runTest {

        // Arrange
        val repo = WeatherRepository()

        // These coordinates refer to Fredrikstad, Norway
        val lon = 10.949
        val lat = 59.221

        // Act

        // Averages from current date
        val resultsCurrentDate = repo.getCurrentWeatherData(lon, lat)
        // Averages from 2022-2025
        val resultsHistoricalAverage = repo.getHistoricalAverageWeatherData(lon, lat,"2022-01-01/2025-01-01")

        // Assert
        assertEquals(resultsCurrentDate.size, 3)
        assertEquals(resultsHistoricalAverage.size, 3)
    }

    @Test
    fun test_Frost_API_response_values() = runTest {

        // Arrange
        val repo = WeatherRepository()
        val lon = 10.949
        val lat = 59.221

        // Act
        val resultsHistoricalAverage = repo.getHistoricalAverageWeatherData(lon, lat, "2022-01-01/2025-01-01")

        print(resultsHistoricalAverage)
        // Assert
        assertTrue(resultsHistoricalAverage[0] > 0 && resultsHistoricalAverage[0] < 10)

    }
    // TODO: Add more specific tests
}