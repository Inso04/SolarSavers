package no.uio.ifi.in2000.team14.solarsaver.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import java.net.UnknownHostException

class HomeViewModel: ViewModel() {
    private val _coordinateRepository: CoordinateRepository = CoordinateRepository()
    private val _weatherRepository: WeatherRepository = WeatherRepository()

    /*
    Skriv UIState senere
     */

    fun calculateCurrentWeather(addressName: String, addressNumber: Int) {
        viewModelScope.launch (Dispatchers.IO) {
            val coordinateList: List<Double> = try {
                _coordinateRepository.convertAddressToCoordinates(addressName = addressName, addressNumber= addressNumber)
            } catch (e: UnknownHostException) {
                listOf()
            }

            val longitude: Double = coordinateList[0]
            val latitude: Double = coordinateList[1]

            val weatherList: List<Double> = try {
                _weatherRepository.getCurrentWeatherData(longitude = longitude, latitude = latitude)
            } catch (e: UnknownHostException) {
                listOf()
            }

            val degreesCelsius: Double = weatherList[0]
            val cloudiness: Double = weatherList[1]
            val snowlevel: Double = weatherList[2]

            /*
            Oppdater UIState
             */
        }
    }
}