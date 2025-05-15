package no.uio.ifi.in2000.team14.solarsaver.ui.location

import org.maplibre.android.geometry.LatLng
import org.ramani.compose.CameraPosition

// UI-states
data class LocationUIState(
    val address: String = "",
    val coordinate: LatLng? = null,
    val cameraPosition: CameraPosition = CameraPosition(target = LatLng(63.43, 18.0), zoom = 3.0),
    val hasLocation: Boolean = false,
    val snackBarMessage: String? = null,
    val showDialog: Boolean = false,
    val makeFavourite: Boolean = false,
    val hasInternet: Boolean = true
)
