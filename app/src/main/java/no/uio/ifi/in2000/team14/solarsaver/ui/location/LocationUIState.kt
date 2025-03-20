package no.uio.ifi.in2000.team14.solarsaver.ui.location

data class LocationUIState(
    val address: String = "",
    val coordinate: Pair<Double, Double>? = null,
)
