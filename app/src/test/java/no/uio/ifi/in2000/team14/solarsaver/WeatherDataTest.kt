package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import org.junit.jupiter.api.Test

class WeatherDataTest {

    @Test
    fun testFrostAPIRequest() = runTest{

        // Arrange
        val repo = WeatherRepository()

        // Act
        val res = repo.getCurrentWeatherData(10.184,59.790)

        // Assert
    }
}