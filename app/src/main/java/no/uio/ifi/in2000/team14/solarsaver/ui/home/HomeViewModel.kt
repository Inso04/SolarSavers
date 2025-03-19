package no.uio.ifi.in2000.team14.solarsaver.ui.home

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.calculateNetRadiation
import no.uio.ifi.in2000.team14.solarsaver.calculatePowerProduction
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.repository.RadiationRepository
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Calendar

class HomeViewModel: ViewModel() {
    private val _coordinateRepository: CoordinateRepository = CoordinateRepository()
    private val _weatherRepository: WeatherRepository = WeatherRepository()
    private val _radiationRepository: RadiationRepository = RadiationRepository()

    private val _homeUIState = MutableStateFlow(HomeUIState())
    val homeUIState =_homeUIState.asStateFlow()

    fun onButtonClick(
        address: String,
        roofArea: Double,
        roofDegrees: Double,
        roofDirection: Name
    ){
        if (address.isBlank() ||!isValidAddress(address)){
            _homeUIState.update {
                it.copy(snackbarMessage = "Adresse må være i formatet: 'navn nummer'")
            }
        }
        else if (roofArea <= 0) {
            _homeUIState.update {
                it.copy(snackbarMessage = "Areal må være større enn 0")
            }
        }
        else {
            _homeUIState.update { homeUIState ->
                homeUIState.copy(
                    address = address,
                    roofArea = roofArea,
                    roofDegrees = roofDegrees,
                    roofDirection = roofDirection,
                    snackbarMessage = null
                )
            }
            calculateSolarPower()
        }
    }

    private fun isValidAddress(address: String): Boolean {
        val regex = Regex("^[a-zA-ZæøåÆØÅ ]+\\s\\d+[a-zA-Z]?$")
        return regex.matches(address)
    }

    @SuppressLint("SimpleDateFormat")
    fun calculateSolarPower() {
        viewModelScope.launch (Dispatchers.IO) {

            val coordinateList: List<Double> = try {
                _coordinateRepository.convertAddressToCoordinates(_homeUIState.value.address)
            } catch (e: UnknownHostException) {
                listOf(0.0, 0.0)
            }

            val latitude: Double = coordinateList[0]
            val longitude: Double = coordinateList[1]

            val radiationList: List<Double> = try {
                _radiationRepository.getRadiationData(longitude = longitude, latitude = latitude)
            } catch (e: UnknownHostException) {
                listOf(0.0, 0.0, 0.0)
            }

            val lastYearDate: Calendar = Calendar.getInstance().apply {
                add(Calendar.YEAR, -1)
            }
            val currentDate: Calendar = Calendar.getInstance()

            val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd")
            val formattedDateStringLastYear: String = simpleDateFormat.format(lastYearDate.time)  // "2023-01-01" for året 2023
            val formattedDateStringCurrentDate: String = simpleDateFormat.format(currentDate.time)  // "2024-01-01" for året 2023

            val timeframe: String = listOf(formattedDateStringLastYear, formattedDateStringCurrentDate).joinToString(separator = "/")

            val weatherList: List<Double> = try {
                _weatherRepository.getHistoricalAverageWeatherData(
                    longitude = longitude,
                    latitude = latitude,
                    timeframe = timeframe
                )
            } catch (e: UnknownHostException) {
                listOf(0.0, 0.0, 0.0)
            }

            val degreesCelsius: Double = weatherList[0]
            val cloudiness: Double = weatherList[1]
            val snowLevel: Double = weatherList[2]

            val incomingEnergy = calculateNetRadiation(
                radiationList[0],
                degreesCelsius,
                cloudiness,
                snowLevel
            )

            val expectedPower: Double = calculatePowerProduction(
                incomingEnergy,
                _homeUIState.value.roofArea,
                _homeUIState.value.roofDegrees,
                _homeUIState.value.roofDirection.fetchName()
            )

            _homeUIState.update {homeUIState ->
                homeUIState.copy(
                    incomingSolarEnergy = incomingEnergy,
                    expectedPowerProduction = expectedPower
                )
            }
        }
    }
}
