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
import org.ramani.compose.CameraPosition
import java.net.UnknownHostException
import kotlin.math.max

class LocationScreenViewModel : ViewModel() {
    private val _coordinateRepository: CoordinateRepository = CoordinateRepository()

    private val _locationUIState = MutableStateFlow(LocationUIState())
    val locationUIState = _locationUIState.asStateFlow()

    fun onAddressChange(newString: String) {
        _locationUIState.update { it.copy(address = newString) }
    }

    fun onAddressCommitted() {
        viewModelScope.launch(Dispatchers.IO) {
            val coordinateList: List<Double>? = try {
                _coordinateRepository.convertAddressToCoordinates(_locationUIState.value.address)
            } catch (_: UnknownHostException) {
                null
            }

            coordinateList?.let {
                onCoordinateChange(LatLng(coordinateList[0], coordinateList[1]), onTap = false)
            }
        }
    }

    fun onCoordinateChange(coordinate: LatLng, onTap: Boolean = true) {
        _locationUIState.update {
            it.copy(
                coordinate = coordinate,
                hasLocation = true,
                address = if (onTap) "" else it.address
            )
        }
        setCameraPosition(
            target = coordinate,
            zoom = max(_locationUIState.value.cameraPosition.zoom!!, 16.0)
        )
    }

    fun zoomIn() {
        setCameraPosition(zoom = _locationUIState.value.cameraPosition.zoom!! * 1.05)
    }
    fun zoomOut() {
        setCameraPosition(zoom = _locationUIState.value.cameraPosition.zoom!! * 0.95)
    }

    private fun setCameraPosition(target: LatLng? = null, zoom: Double? = null) {
        _locationUIState.update {
            val oldTarget = it.cameraPosition.target
            val oldZoom = it.cameraPosition.zoom
            it.copy(
                cameraPosition = CameraPosition(
                    target = target ?: oldTarget,
                    zoom = zoom ?: oldZoom
                )
            )
        }
    }
}