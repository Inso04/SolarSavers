package no.uio.ifi.in2000.team14.solarsaver.ui.data

import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name

@Serializable
data class DataUIState(
    val expectedPowerProduction: Double = 0.0,
    val incomingSolarEnergy: Double = 0.0,
    val address: String = "",
    val roofArea: String = "",
    val roofDegrees: String = "",
    val roofDirection: Name = Direction.NORTH,
    val snackBarMessage: String? = null
)
