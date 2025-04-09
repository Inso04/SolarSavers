package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

// ViewModel for managing the state of FavoriteScreen
class FavoriteScreenViewModel : ViewModel() {

    // List of user-added favorites
    private val _favorites = MutableStateFlow<List<Favorite>>(emptyList())
    val favorites = _favorites.asStateFlow()

    // Current input for the label field
    private val _labelInput = MutableStateFlow("")
    val labelInput = _labelInput.asStateFlow()

    // Current input for the address field
    private val _addressInput = MutableStateFlow("")
    val addressInput = _addressInput.asStateFlow()

    // Whether the "Add Favorite" dialog is shown
    private val _showDialog = MutableStateFlow(false)
    val showDialog = _showDialog.asStateFlow()

    // Updates label input
    fun onLabelInputChange(newLabel: String) {
        _labelInput.value = newLabel
    }

    // Updates address input
    fun onAddressInputChange(newAddress: String) {
        _addressInput.value = newAddress
    }

    // Adds a new favorite to the list and clears inputs
    fun onAddFavorite() {
        if (_labelInput.value.isNotBlank() && _addressInput.value.isNotBlank()) {
            val newFavorite = Favorite(
                id = UUID.randomUUID().toString(),
                label = _labelInput.value,
                address = _addressInput.value
            )
            _favorites.update { it + newFavorite }
            _labelInput.value = ""
            _addressInput.value = ""
            _showDialog.value = false
        }
    }

    // Deletes a favorite by ID
    fun onDeleteFavorite(fav: Favorite) {
        _favorites.update { current -> current.filterNot { it.id == fav.id } }
    }

    // Toggles visibility of the dialog
    fun setShowDialog(value: Boolean) {
        _showDialog.value = value
    }
}
