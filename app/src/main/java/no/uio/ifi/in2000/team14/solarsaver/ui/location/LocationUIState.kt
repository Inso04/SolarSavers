package no.uio.ifi.in2000.team14.solarsaver.ui.location

import org.maplibre.android.geometry.LatLng
import org.ramani.compose.CameraPosition

data class LocationUIState(
    val address: String = "",
    val coordinate: LatLng? = null,
    val cameraPosition: CameraPosition = CameraPosition(target = LatLng(63.43, 18.0), zoom = 3.0),
    val hasLocation: Boolean = false,
    val hasAddressSelected: Boolean = false,
    val isMapMode: Boolean = false //Optional, for toggle
)
