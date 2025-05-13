package no.uio.ifi.in2000.team14.solarsaver.ui.datascreen

import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name

// UI-state for the datascreen
@Serializable
data class DataUIState(
    val address: String = "",
    val expectedPowerProduction: Double = 0.0,
    val incomingSolarEnergy: Double = 0.0,
    val temperature: Double = 0.0,
    val roofArea: String = "",
    val roofDegrees: String = "",
    val roofDirection: Name = Direction.NORTH,
    val snackBarMessage: String? = null,
    val latitude: Double = Double.MAX_VALUE,
    val longitude: Double = Double.MAX_VALUE,
    val cloud: Double = 0.0,
    val snow: Double = 0.0,
    val zoom: Double = 16.0,
    val showDialog: Boolean = false,
    val errorMessage: String? = null,
    val nickname: String = "",
    val isFavourited: Boolean = false,
    val jobFinished: Boolean = false,
    val showNicknameDialog: Boolean = false,
    val hasInternet: Boolean = true
)
