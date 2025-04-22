package no.uio.ifi.in2000.team14.solarsaver.ui.weather

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


class WeatherViewModel: ViewModel() {

    private val _weatherUIState = MutableStateFlow(WeatherUIState())
    val weatherUIState = _weatherUIState.asStateFlow()

    fun setUIState(
        cloud: Double,
        snow: Double,
        temperature: Double,
        radiation: Double
    ) {
        _weatherUIState.update {
            it.copy(
                cloud = cloud,
                snow = snow,
                temperature = temperature,
                radiation = radiation
            )
        }
    }

    fun showDialog() {
        _weatherUIState.update {
            it.copy(showDialog = true)
        }
    }

    fun hideDialog() {
        _weatherUIState.update {
            it.copy(showDialog = false)
        }
    }

    fun calculateSnowLevel(): String{
        val snow = _weatherUIState.value.snow
        return if (snow < 1.5) "Lav" else if (snow > 2.5) "Høy" else "Middels"
    }

    fun calculateCloudLevel(): String{
        val cloud = _weatherUIState.value.cloud
        return if (cloud < 3) "Lav" else if (cloud > 5) "Høy" else "Middels"
    }

    fun calculateRadiationLevel(): String{
        val radiation = _weatherUIState.value.radiation
        return if (radiation < 50) "Lav" else if (radiation > 80) "Høy" else "Middels"
    }
}