package no.uio.ifi.in2000.team14.solarsaver.ui.production

import no.uio.ifi.in2000.team14.solarsaver.ui.utils.AffectDegree
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name

data class ProductionUIState (
    val expectedPowerProduction: Double = 0.0,
    val incomingSolarEnergy: Double = 0.0,
    val temperature: Double = 0.0,
    val roofArea: String = "",
    val roofDegrees: String = "",
    val roofDirection: Name = Direction.NORTH,
    val snackBarMessage: String? = null,
    val latitude: Double = Double.MAX_VALUE,
    val longitude: Double = Double.MAX_VALUE,
    val zoom: Double = 16.0,
    val showDialog: Boolean = false,
    val nickname: String = "",
    val isFavourited: Boolean = false,
    val affectDegree: AffectDegree = AffectDegree.GOOD,
    val numPanels: Int = 0,
    val perPanel: Int = 0

)