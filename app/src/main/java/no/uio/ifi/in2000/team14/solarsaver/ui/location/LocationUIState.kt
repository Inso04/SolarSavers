package no.uio.ifi.in2000.team14.solarsaver.ui.location

import org.maplibre.android.geometry.LatLng

data class LocationUIState(
    val address: String = "",
    val coordinate: LatLng? = null,
)
