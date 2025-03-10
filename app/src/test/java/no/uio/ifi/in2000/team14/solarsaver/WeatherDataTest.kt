package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue


class WeatherDataTest {

    // Test the api-requests, and ensure that the result is a list of size 3,
    // e.g one value for each of the elements temp, cloud, snow
    @Test
    fun test_Frost_API_Request() = runTest {

        // Arrange
        val repo = WeatherRepository()

        // These coordinates refer to Fredrikstad, Norway
        val lon = 10.949
        val lat = 59.221

        // Act
        val resultsCurrentDate = repo.getCurrentWeatherData(lon, lat)
        val resultsHistoricalAverage = repo.getHistoricalAverageWeatherData(lon, lat,"2022-01-01/2025-01-01")

        // Assert
        assertEquals(resultsCurrentDate.size, 3)
        assertEquals(resultsHistoricalAverage.size, 3)
    }

    // Test the response-values if they are in the correct ranges
    // Using the actual values from MET-s test-interface with the same input
    @Test
    fun test_FrostAPI_Response_Values() = runTest {

        // Arrange
        val repo = WeatherRepository()
        val lon = 10.949
        val lat = 59.221

        // Act
        val resultsHistoricalAverage = repo.getHistoricalAverageWeatherData(lon, lat, "2022-01-01/2025-01-01")

        // Assert

        // The average temperature within these 3 years should be within the range (0, 10) in any place of Norway
        assertTrue(resultsHistoricalAverage[0] > 0 && resultsHistoricalAverage[0] < 10)

        // Add more tests for current dates using repo.getCurrentWeatherData to see
        // if it matches the actual weather the day you are running the tests.
    }
}