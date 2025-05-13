package no.uio.ifi.in2000.team14.solarsaver.ui.production

import no.uio.ifi.in2000.team14.solarsaver.ui.utils.AffectDegree
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name

// UI-states
data class ProductionUIState (
    val expectedPowerProduction: Double = 0.0,
    val roofDirection: Name = Direction.NORTH,
    val snackBarMessage: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val zoom: Double = 16.0,
    val showDialog: Boolean = false,
    val affectDegree: AffectDegree = AffectDegree.GOOD,
    val numPanels: Int = 0,
    val perPanel: Int = 0,
    val isOnline: Boolean = true

)