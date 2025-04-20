package no.uio.ifi.in2000.team14.solarsaver.ui.production

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository

class ProductionScreenViewModel : ViewModel() {
    private val _coordinateRepository: CoordinateRepository = CoordinateRepository()
    private val _productionUIState = MutableStateFlow(ProductionUIState())
    val productionUIState = _productionUIState.asStateFlow()

    private fun setSnackBarMessage(msg: String?) {
        _productionUIState.update {
            it.copy(snackBarMessage = msg)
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
}