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
import java.util.Locale
import kotlin.math.max

class LocationScreenViewModel : ViewModel() {
    var _coordinateRepository: CoordinateRepository = CoordinateRepository()
    private val _locationUIState = MutableStateFlow(LocationUIState())
    val locationUIState = _locationUIState.asStateFlow()

    fun onAddressChange(newString: String) {
        _locationUIState.update { it.copy(address = newString) }
    }

    // Checks if the users address-input is on correct format, and if the address
    // Exists, using the GeoNorge-datasource through coordinate-repository. If failed, show snackbar,
    // else call onCoordinateChange()
    fun onAddressCommitted() {

        if (isValidAddress(_locationUIState.value.address)) {
            viewModelScope.launch(Dispatchers.IO) {
                val coordinateList: LatLng? = try {
                    _coordinateRepository.convertAddressToCoordinates(_locationUIState.value.address)
                } catch (e: IllegalArgumentException) {
                    setSnackBarMessage("Adresse ikke funnet, vennligst sjekk for stavefeil og prøv igjen")
                    return@launch
                } catch (e: Exception) {
                    setSnackBarMessage("Feil ved innhenting av data, vennligst prøv igjen")
                    return@launch
                }

                coordinateList?.let {
                    onCoordinateChange(coordinateList)
                }
            }
        } else {
            setSnackBarMessage("Adresse må være på formatet: 'navn nummer' ")
        }
    }

    // Shows the provided address on the map
    fun onCoordinateChange(coordinate: LatLng) {

        viewModelScope.launch(Dispatchers.IO) {
            val newAddress: String? = try {
                _coordinateRepository.convertCoordinatesToAddress(
                    coordinate.latitude,
                    coordinate.longitude
                )
            } catch (e: Exception) {
                listOf(
                    String.format(Locale.US, "%.3f", coordinate.latitude),
                    String.format(Locale.US, "%.3f", coordinate.longitude)
                )
                    .joinToString(", ")
            }

            _locationUIState.update {
                it.copy(
                    coordinate = coordinate,
                    hasLocation = true,
                    address = newAddress ?: ""
                )
            }
            setCameraPosition(
                target = coordinate,
                zoom = max(_locationUIState.value.cameraPosition.zoom!!, 16.0)
            )
        }
    }

    fun zoomIn() {
        setCameraPosition(zoom = _locationUIState.value.cameraPosition.zoom!! * 1.05)
    }

    fun zoomOut() {
        setCameraPosition(zoom = _locationUIState.value.cameraPosition.zoom!! * 0.95)
    }

    // Sets the camera of the map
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

    // Uses a regex to check if the address provided from the user is in the correct format
    private fun isValidAddress(address: String): Boolean {
        val regex = Regex("^[\\p{L}\\p{M} \\-.']+\\s\\d+[a-zA-Z]?$")
        return regex.matches(address.trim())
    }

    fun setSnackBarMessage(msg: String?) {
        _locationUIState.update {
            it.copy(snackBarMessage = msg)
        }
    }

    fun setFav(bool: Boolean) {
        _locationUIState.update {
            it.copy(isFavorited = bool)
        }
    }

    fun clearSnackBarMessage() {
        _locationUIState.update {
            it.copy(snackBarMessage = null)
        }
    }

    fun showDialog() {
        _locationUIState.update {
            it.copy(showDialog = true)
        }
    }

    fun hideDialog() {
        _locationUIState.update {
            it.copy(showDialog = false)
        }
    }

    fun setOnline(value: Boolean) {
        _locationUIState.update {
            it.copy(hasInternet = value)
        }
    }
}