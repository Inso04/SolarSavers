package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.ui.weather.WeatherViewModel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class WeatherViewModelTest {

    private lateinit var weatherViewModel: WeatherViewModel

    // Setup mock-viewmodel
    @BeforeEach
    fun setup() {
        weatherViewModel = WeatherViewModel()
    }

    @Test
    fun test_setUIState_updatesWeatherUIState() = runTest {

        // Act
        weatherViewModel.setUIState(cloud = 5.0, snow = 10.0, temperature = 20.0, radiation = 100.0)

        // Assert
        assertEquals(5.0, weatherViewModel.weatherUIState.value.cloud)
        assertEquals(10.0, weatherViewModel.weatherUIState.value.snow)
        assertEquals(20.0, weatherViewModel.weatherUIState.value.temperature)
        assertEquals(100.0, weatherViewModel.weatherUIState.value.radiation)
    }
}