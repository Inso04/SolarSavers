package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

// ViewModel for managing the state of FavoriteScreen
class FavoriteScreenViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FavoriteUIState())
    val uiState = _uiState.asStateFlow()

    // Updates label input
    fun onLabelInputChange(newLabel: String) {
        _uiState.update { it.copy(labelInput = newLabel) }
    }

    // Updates address input
    fun onAddressInputChange(newAddress: String) {
        _uiState.update { it.copy(addressInput = newAddress) }
    }

    // Adds a new favorite to the list and clears inputs
    fun onAddFavorite() {
        if (uiState.value.labelInput.isNotBlank() && _uiState.value.addressInput.isNotBlank()) {
            val newFavorite = Favorite(
                id = UUID.randomUUID().toString(),
                label = _uiState.value.labelInput,
                address = _uiState.value.addressInput
            )
            _uiState.update {
                it.copy (
                    favorites = it.favorites + newFavorite,
                    labelInput = "",
                    addressInput= "",
                    showDialog = false
                )
            }

        }
    }

    // Deletes a favorite by ID
    fun onDeleteFavorite(fav: Favorite) {
        _uiState.update {
            it.copy(favorites = it.favorites.filterNot { it.id == fav.id })
        }
    }
    // Toggles visibility of the dialog
    fun setShowDialog() {
        _uiState.update {it.copy(showDialog = !_uiState.value.showDialog)}
    }
}
