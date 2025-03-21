package no.uio.ifi.in2000.team14.solarsaver.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import org.maplibre.android.geometry.LatLng
import java.net.UnknownHostException

class LocationScreenViewModel : ViewModel() {
    private val _coordinateRepository: CoordinateRepository = CoordinateRepository()

    private val _locationUIState = MutableStateFlow(LocationUIState())
    val locationUIState = _locationUIState.asStateFlow()

    fun onAddressChange(newString: String) {
        _locationUIState.update { currentState -> currentState.copy(address = newString) }
    }

    fun onAddressCommitted() {
        viewModelScope.launch(Dispatchers.IO) {
            val coordinateList: List<Double>? = try {
                _coordinateRepository.convertAddressToCoordinates(_locationUIState.value.address)
            } catch (_: UnknownHostException) {
                null
            }

            coordinateList?.let {
                _locationUIState.update { currentState ->
                    currentState.copy(
                        coordinate = LatLng(
                            coordinateList[0], coordinateList[1]
                        )
                    )
                }
            }
        }
    }

    fun onMapClick(coordinate: LatLng) {
        _locationUIState.update { currentState -> currentState.copy(coordinate = coordinate) }
    }
}