package no.uio.ifi.in2000.team14.solarsaver.ui.home

import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name

@Serializable
data class HomeUIState(
    val expectedPowerProduction: Double = 0.0,
    val incomingSolarEnergy: Double = 0.0,
    val address: String = "",
    val roofArea: Double = 0.0,
    val roofDegrees: Double = 0.0,
    val roofDirection: Name = Direction.NORTH,
    val snackbarMessage: String? = null
)
