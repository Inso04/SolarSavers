package no.uio.ifi.in2000.team14.solarsaver.ui.data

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
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.repository.RadiationRepository
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name
import java.text.SimpleDateFormat
import java.util.Calendar

class DataViewModel : ViewModel() {
    // private val _coordinateRepository: CoordinateRepository = CoordinateRepository()
    private val _weatherRepository: WeatherRepository = WeatherRepository()
    private val _radiationRepository: RadiationRepository = RadiationRepository()

    private val _dataUIState = MutableStateFlow(DataUIState())
    val dataUIState = _dataUIState.asStateFlow()

    fun setPosition(latitude: Double, longitude: Double) {
        _dataUIState.update { it.copy(latitude = latitude, longitude = longitude) }

        calculateSolarPower()
    }

    fun onButtonClick() {

        /*
        if (_dataUIState.value.address.isBlank() || !isValidAddress(_dataUIState.value.address)) {
            _dataUIState.update {
                it.copy(snackBarMessage = "Adresse må være i formatet: 'navn nummer'")
            }
        } else if (_dataUIState.value.roofArea.toDouble() <= 0) {
            _dataUIState.update {
                it.copy(snackBarMessage = "Areal må være større enn 0")
            }
        } else {
            clearSnackBarMessage()
            calculateSolarPower()
        }
         */

        if (_dataUIState.value.roofArea.toDouble() <= 0) {
            _dataUIState.update {
                it.copy(snackBarMessage = "Areal må være større enn 0")
            }
        } else {
            clearSnackBarMessage()
            val expectedPower: Double = calculatePowerProduction(
                _dataUIState.value.incomingSolarEnergy,
                _dataUIState.value.roofArea.toDouble(),
                _dataUIState.value.roofDegrees.toDouble(),
                _dataUIState.value.roofDirection.fetchName()
            )

            _dataUIState.update {
                it.copy(
                    expectedPowerProduction = expectedPower
                )
            }
        }
    }


    private fun calculateSolarPower() {
        viewModelScope.launch(Dispatchers.IO) {

            /*
            val coordinateList: List<Double> = try {
                _coordinateRepository.convertAddressToCoordinates(_dataUIState.value.address)
            } catch (e: IllegalArgumentException) {
                setSnackBarMessage(e.message)
                return@launch
            } catch (_: Exception) {
                setSnackBarMessage("Feil ved innhenting av koordinater. Vennligst sjekk internettforbindelse og prøv igjen")
                return@launch
            }

            val latitude: Double = coordinateList[0]
            val longitude: Double = coordinateList[1]

             */
            val radiationList: List<Double> = try {
                _radiationRepository.getRadiationData(
                    longitude = dataUIState.value.longitude,
                    latitude = dataUIState.value.latitude
                )
            } catch (e: IllegalArgumentException) {
                setSnackBarMessage(e.message)
                return@launch
            } catch (_: Exception) {
                setSnackBarMessage("Feil ved innhenting av stråling-data. Vennligst sjekk internettforbindelse og prøv igjen")
                return@launch
            }

            val timeframe = getOneYearTimeFrame()

            val weatherList: List<Double> = try {
                _weatherRepository.getHistoricalAverageWeatherData(
                    longitude = dataUIState.value.longitude,
                    latitude = dataUIState.value.latitude,
                    timeframe = timeframe
                )
            } catch (e: IllegalArgumentException) {
                setSnackBarMessage(e.message)
                return@launch
            } catch (_: Exception) {
                setSnackBarMessage("Feil ved innhenting av vær-data. Vennligst sjekk internettforbindelse og prøv igjen")
                return@launch
            }

            val degreesCelsius: Double = weatherList[0]
            val cloudiness: Double = weatherList[1]
            val snowLevel: Double = weatherList[2]

            val incomingEnergy = calculateNetRadiation(
                radiationList[0], degreesCelsius, cloudiness, snowLevel
            )

            _dataUIState.update { it.copy(incomingSolarEnergy = incomingEnergy) }

            /*
            val expectedPower: Double = calculatePowerProduction(
                incomingEnergy,
                _dataUIState.value.roofArea.toDouble(),
                _dataUIState.value.roofDegrees.toDouble(),
                _dataUIState.value.roofDirection.fetchName()
            )

            _dataUIState.update { homeUIState ->
                homeUIState.copy(
                    incomingSolarEnergy = incomingEnergy,
                    expectedPowerProduction = expectedPower
                )
            }
             */
        }
    }

    @SuppressLint("SimpleDateFormat")
    private fun getOneYearTimeFrame(): String {

        val lastYearDate: Calendar = Calendar.getInstance().apply {
            add(Calendar.YEAR, -1)
        }
        val currentDate: Calendar = Calendar.getInstance()

        val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd")
        val formattedDateStringLastYear: String =
            simpleDateFormat.format(lastYearDate.time)  // "2023-01-01" for the year 2023
        val formattedDateStringCurrentDate: String =
            simpleDateFormat.format(currentDate.time)  // "2024-01-01" for the year 2024

        return listOf(
            formattedDateStringLastYear, formattedDateStringCurrentDate
        ).joinToString(separator = "/")
    }

    private fun setSnackBarMessage(msg: String?) {
        _dataUIState.update {
            it.copy(snackBarMessage = msg)
        }
    }

    fun clearSnackBarMessage() {
        _dataUIState.update {
            it.copy(snackBarMessage = null)
        }
    }

    private fun isValidAddress(address: String): Boolean {
        val regex = Regex("^[a-zA-ZæøåÆØÅ ]+\\s\\d+[a-zA-Z]?$")
        return regex.matches(address)
    }

    /*
    fun updateAddress(value: String) {
        _dataUIState.update {
            it.copy(address = value)
        }
    }
     */

    fun updateArea(value: String) {
        _dataUIState.update {
            it.copy(roofArea = value)
        }
    }

    fun updateDegrees(value: String) {
        _dataUIState.update {
            it.copy(roofDegrees = value)
        }
    }

    fun updateDirection(value: Name) {
        _dataUIState.update {
            it.copy(roofDirection = value)
        }
    }
}
