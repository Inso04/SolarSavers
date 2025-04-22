package no.uio.ifi.in2000.team14.solarsaver.ui.weather


data class WeatherUIState(
    val cloud: Double = 3.0,
    val temperature: Double = 4.2,
    val snow: Double = 3.0,
    val radiation: Double = 80.0,
    val radiationSummer: Double = 0.0,
    val radiationWinter: Double = 0.0,
    val showDialog: Boolean = false,
)