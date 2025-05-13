package no.uio.ifi.in2000.team14.solarsaver.ui.weather

// UI-states
data class WeatherUIState(
    val cloud: Double = 0.0,
    val temperature: Double = 0.0,
    val snow: Double = 0.0,
    val radiation: Double = 0.0,
    val radiationSummer: Double = 0.0,
    val radiationWinter: Double = 0.0,
    val showDialog: Boolean = false,
    val snackBarMessage: String? = null,
    val hasInternet: Boolean = true,
)