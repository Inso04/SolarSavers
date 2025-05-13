package no.uio.ifi.in2000.team14.solarsaver.ui.datascreen

import android.annotation.SuppressLint
import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import no.uio.ifi.in2000.team14.solarsaver.calculateNetRadiation
import no.uio.ifi.in2000.team14.solarsaver.calculatePowerProduction
import no.uio.ifi.in2000.team14.solarsaver.data.database.datasource.AppDatabase
import no.uio.ifi.in2000.team14.solarsaver.data.database.model.Favourite
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.repository.RadiationRepository
import no.uio.ifi.in2000.team14.solarsaver.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team14.solarsaver.ui.ResultsViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.isOnline
import org.maplibre.android.geometry.LatLng
import java.text.SimpleDateFormat
import java.util.Calendar

// Viewmodel for datascreen
class DataViewModel(db: AppDatabase, resultViewModel: ResultsViewModel) : ViewModel() {
    private val _weatherRepository: WeatherRepository = WeatherRepository()
    private val _radiationRepository: RadiationRepository = RadiationRepository()
    private var solarPowerJob: Job? = null
    private val favouriteDao = db.favouriteDao()
    private val resViewModel = resultViewModel

    private val _dataUIState = MutableStateFlow(DataUIState())
    val dataUIState = _dataUIState.asStateFlow()

    // Sets the position from the map as the current coordinate, and starts the process of data-retrieval from the api's
    fun setPosition(latitude: Double, longitude: Double) {
        _dataUIState.update { it.copy(latitude = latitude, longitude = longitude) }

        calculateSolarPower()
    }

    // Used from favorite-screen before navigation to results.
    // Since these values are stored in the DB, we can reuse these instead of needing manual inputs
    fun updateStatesFromFavorites(
        area: String,
        degrees: String,
        direction: Name
    ){
        _dataUIState.update {
            it.copy(
                roofArea = area,
                roofDegrees = degrees,
                roofDirection = direction
            )
        }
    }

    // Waits for the data-retrieval process to finish, before starting calculations.
    // This will be called once the user has provided area, degrees and direction-inputs and clicked the "calculate" button.
    fun onButtonClick() {
        viewModelScope.launch(Dispatchers.IO) {
            clearSnackBarMessage()
            // Waits for current job to be finished before continuing
            solarPowerJob!!.join()
            // Local calculations from the collected data
            val expectedPower: Double = calculatePowerProduction(
                _dataUIState.value.incomingSolarEnergy,
                _dataUIState.value.temperature,
                _dataUIState.value.roofArea.toDouble(),
                _dataUIState.value.roofDegrees.toDouble(),
                _dataUIState.value.roofDirection.fetchName(),
            )

            _dataUIState.update {
                it.copy(
                    expectedPowerProduction = expectedPower
                )
            }

            // Sets the states for all the result-screens
            resViewModel.setAllUIStatesAndCallFunctions(
                lat = _dataUIState.value.latitude,
                lon = _dataUIState.value.longitude,
                cloud = _dataUIState.value.cloud,
                snow = _dataUIState.value.snow,
                temp = _dataUIState.value.temperature,
                radiation = _dataUIState.value.incomingSolarEnergy,
                powerProd = _dataUIState.value.expectedPowerProduction,
                roofArea = _dataUIState.value.roofArea.toDouble(),
                roofDirection = _dataUIState.value.roofDirection
            )

            _dataUIState.update {
                it.copy(jobFinished = true)
            }

            // Inserts the location-data into favorites if favorited and if nickname does not already exist
            // Used as a double-check in case the favorites wasn't added during OnChangedNickname
            if (_dataUIState.value.isFavourited) {
                if (favouriteDao.findByName(_dataUIState.value.nickname) == null) {
                    favouriteDao.insertAll(
                        Favourite(
                            _dataUIState.value.nickname,
                            _dataUIState.value.address,
                            _dataUIState.value.latitude,
                            _dataUIState.value.longitude,
                            _dataUIState.value.roofArea,
                            _dataUIState.value.roofDegrees,
                            _dataUIState.value.roofDirection.toString()
                        )
                    )
                }
            }
            // Resets dataUIState, ensuring that the screen is fresh if navigated back to through home-button or back-navigation
            resetUIState()
        }
    }

    fun setAddressAndFav(address: String, fav: Boolean){
        _dataUIState.update {
            it.copy(address = address, isFavourited = fav)
        }
    }

    // Main function, which utilizes the Weather- and Radiation repositories to retrieve data from Frost and PVGIS
    private fun calculateSolarPower() {
        solarPowerJob = viewModelScope.launch(Dispatchers.IO) {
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

            // Calculates net-radiation-values based on the weather-variables
            val incomingEnergy = calculateNetRadiation(
                radiationList[0], cloudiness, snowLevel
            )

            _dataUIState.update {
                it.copy(
                    incomingSolarEnergy = incomingEnergy,
                    temperature = degreesCelsius,
                    cloud = cloudiness,
                    snow = snowLevel
                )
            }
        }
    }

    // Used to retrieve a 1-year time period based on current date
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

    fun setSnackBarMessage(msg: String?) {
        _dataUIState.update {
            it.copy(snackBarMessage = msg)
        }
    }

    // Used to check if the favorite already exists - if yes, show snackbar, if not, add to favorites and proceed
    suspend fun onChangedNickname(): Boolean {
        val exists = withContext(Dispatchers.IO) {
            favouriteDao.findByName(_dataUIState.value.nickname)
        }
        return if (exists != null) {
            _dataUIState.update {
                it.copy(errorMessage = ("Kallenavnet er allerede i bruk! Vennligst velg et annet navn."))
            }
            false
        } else {
            withContext(Dispatchers.IO) {
                favouriteDao.insertAll(
                    Favourite(
                        nickname = _dataUIState.value.nickname,
                        address = _dataUIState.value.address,
                        lat = _dataUIState.value.latitude,
                        lon = _dataUIState.value.longitude,
                        area = dataUIState.value.roofArea,
                        degrees = _dataUIState.value.roofDegrees,
                        direction = _dataUIState.value.roofDirection.fetchName()
                    )
                )
            }
            clearErrorMessage()
            updateNicknameDialog()
            onButtonClick()
            true
        }
    }

    private fun clearErrorMessage(){
        _dataUIState.update {
            it.copy(errorMessage = null)
        }
    }

    fun updateNicknameDialog(){
        _dataUIState.update {
            it.copy(showNicknameDialog = !_dataUIState.value.showNicknameDialog, nickname = "")
        }
    }

    fun updateNickname(name: String){
        _dataUIState.update {
            it.copy(nickname = name)
        }
    }

    fun clearSnackBarMessage() {
        _dataUIState.update {
            it.copy(snackBarMessage = null)
        }
    }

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
    fun zoomIn() {
        _dataUIState.update {
            it.copy(zoom = it.zoom * 1.02)
        }
    }
    fun zoomOut() {
        _dataUIState.update {
            it.copy(zoom = it.zoom * 0.98)
        }
    }

    fun showDialog() {
        _dataUIState.update {
            it.copy(showDialog = true)
        }
    }

    fun hideDialog() {
        _dataUIState.update {
            it.copy(showDialog = false)
        }
    }

    fun setOnline(value: Boolean){
        _dataUIState.update {
            it.copy(hasInternet = value)
        }
    }

    fun resetUIState(){
        _dataUIState.update {
            it.copy(
            expectedPowerProduction = 0.0,
            incomingSolarEnergy = 0.0,
            temperature = 0.0,
            snackBarMessage = null,
            roofArea= "",
            roofDegrees = "",
            roofDirection = Direction.NORTH,
            nickname = "",
            jobFinished = false,
            )
        }
    }
}
