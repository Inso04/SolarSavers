package no.uio.ifi.in2000.team14.solarsaver.ui.production

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.AffectDegree
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name
import kotlin.math.floor
import kotlin.math.roundToInt

class ProductionScreenViewModel : ViewModel() {

    private val _productionUIState = MutableStateFlow(ProductionUIState())
    val productionUIState = _productionUIState.asStateFlow()

    // Sets all states, and starts the local calculations
    fun setUIState(
        lat: Double,
        lon: Double,
        powerProd: Double,
        roofArea: Double,
        roofDirection: Name,
        radiation: Double,
    ) {
        _productionUIState.update {
            it.copy(
                latitude = lat,
                longitude = lon,
                expectedPowerProduction = (powerProd * 12),
                roofDirection = roofDirection
            )
        }

        calculateNumPanels(roofArea)
        setAffectDegree(roofDirection)
        calculatePerPanel(radiation)
    }

    fun setSnackBarMessage(msg: String?) {
        _productionUIState.update {
            it.copy(snackBarMessage = msg)
        }
    }

    fun calculateNumPanels(area: Double) {
        _productionUIState.update {
            it.copy(numPanels = floor(area / 1.6).toInt())
        }
    }

    fun calculatePerPanel(incomingEnergy: Double) {
        _productionUIState.update {
            it.copy(perPanel = (incomingEnergy * 1.6).roundToInt())
        }
    }


    fun setAffectDegree(direction: Name) {
        _productionUIState.update {
            it.copy(
                affectDegree = when (direction) {
                    Direction.NORTH -> AffectDegree.BAD
                    Direction.SOUTH -> AffectDegree.GOOD
                    else -> AffectDegree.OKAY
                }
            )
        }
    }

    fun zoomIn() {
        _productionUIState.update {
            it.copy(zoom = it.zoom * 1.02)
        }
    }

    fun zoomOut() {
        _productionUIState.update {
            it.copy(zoom = it.zoom * 0.98)
        }
    }

    fun clearSnackBarMessage() {
        _productionUIState.update {
            it.copy(snackBarMessage = null)
        }
    }

    fun showDialog() {
        _productionUIState.update {
            it.copy(showDialog = true)
        }
    }

    fun hideDialog() {
        _productionUIState.update {
            it.copy(showDialog = false)
        }
    }

    fun setOnline(value: Boolean) {
        _productionUIState.update {
            it.copy(isOnline = value)
        }
    }

    fun resetUIState() {
        _productionUIState.update {
            it.copy(
                expectedPowerProduction = 0.0,
                roofDirection = Direction.NORTH,
                snackBarMessage = null,
                latitude = 0.0,
                longitude = 0.0,
                zoom = 16.0,
                showDialog = false,
                affectDegree = AffectDegree.GOOD,
                numPanels = 0,
                perPanel = 0,
            )
        }
    }
}