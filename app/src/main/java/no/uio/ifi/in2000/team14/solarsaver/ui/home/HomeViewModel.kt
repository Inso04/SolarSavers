package no.uio.ifi.in2000.team14.solarsaver.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.repository.RadiationRepository
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import java.net.UnknownHostException
import java.util.Calendar

class HomeViewModel: ViewModel() {
    private val _coordinateRepository: CoordinateRepository = CoordinateRepository()
    private val _weatherRepository: WeatherRepository = WeatherRepository()
    private val _radiationRepository: RadiationRepository = RadiationRepository()

    private val _homeUIState = MutableStateFlow(HomeUIState())
    val homeUIState =_homeUIState.asStateFlow()

    fun calculateCurrentWeather(addressName: String, addressNumber: Int) {
        viewModelScope.launch (Dispatchers.IO) {
            val coordinateList: List<Double> = try {
                _coordinateRepository.convertAddressToCoordinates(addressName = addressName, addressNumber= addressNumber)
            } catch (e: UnknownHostException) {
                listOf(0.0, 0.0)
            }

            val longitude: Double = coordinateList[0]
            val latitude: Double = coordinateList[1]

            val radiationList: List<Double> = try {
                _radiationRepository.getRadiationData(longitude = longitude, latitude = latitude)
            } catch (e: UnknownHostException) {
                listOf(0.0, 0.0)
            }
            // TODO: Designate variables for radiationList that can be used in calculations

            val lastYearDate: Calendar = Calendar.getInstance().apply {
                    add(Calendar.YEAR, -1)
            }
            val weatherList: List<Double> = try {
                _weatherRepository.getHistoricalAverageWeatherData(
                    longitude = longitude,
                    latitude = latitude,
                    timeframe = lastYearDate.toString()  // Chooses last calender year (IF this does not work, just write a random year)
                )
            } catch (e: UnknownHostException) {
                listOf(0.0, 0.0)
            }

            val degreesCelsius: Double = weatherList[0]
            val cloudiness: Double = weatherList[1]
            val snowLevel: Double = weatherList[2]


            val expectedPower: Double = solarProductionCalculation(
                degreesCelsius = degreesCelsius,
                cloudiness = cloudiness,
                snowLevel = snowLevel
            )
            val incomingEnergy: Double = incomingSolarEnergyCalculation()

            _homeUIState.update {homeUIState ->
                homeUIState.copy(
                    expectedPowerProduction = expectedPower,
                    incomingSolarEnergy = incomingEnergy
                )
            }
        }
    }

    /*
    TODO: Write the mathematical formula for calculating solar production
     */
    private fun solarProductionCalculation(degreesCelsius: Double, cloudiness: Double, snowLevel: Double): Double {
        return 0.0
    }

    /*
    TODO: Figure out inputs for the method, alongside writing the mathematical
     formula for calculating incoming solar energy
     */
    private fun incomingSolarEnergyCalculation(): Double {
        return 0.0
    }
}
