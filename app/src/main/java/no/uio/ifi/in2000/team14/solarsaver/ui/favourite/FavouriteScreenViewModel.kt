package no.uio.ifi.in2000.team14.solarsaver.ui.favourite


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.database.datasource.AppDatabase
import no.uio.ifi.in2000.team14.solarsaver.data.database.model.Favourite
import no.uio.ifi.in2000.team14.solarsaver.ui.datascreen.DataViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction


// ViewModel for managing the state of FavouriteScreen
class FavouriteScreenViewModel(
    db: AppDatabase,
    private val dataViewModel: DataViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavouriteUIState())
    val uiState = _uiState.asStateFlow()

    private val favouriteDao = db.favouriteDao()

    fun setFavouriteToEdit(favorite: Favourite?) {
        _uiState.update { it.copy(itemToEdit = favorite, showEditDialog = true) }
    }

    fun setFavouriteToDelete(favorite: Favourite?) {
        _uiState.update { it.copy(itemToDelete = favorite) }
    }

// Updates the UI to show all favorites from database
    fun updateFavourites() {
        viewModelScope.launch(Dispatchers.IO) {
            val favs = favouriteDao.getAll()

            _uiState.update { state ->
                state.copy(favorites = favs.filter { it.nickname.isNotEmpty() })
            }
        }
    }

    fun onChosenFavourite(fav: Favourite) {
        // On navigation to result-screens, set states in dataUIState, and call onButtonClick()
        // Reuses the datascreen-functions for retrieving data from the api's, which further updates ui-states in result-screens.
        viewModelScope.launch(Dispatchers.IO) {
            dataViewModel.updateStatesFromFavorites(
                fav.area.toString(),
                fav.degrees.toString(),
                when (fav.direction) {
                    "Nord" -> Direction.NORTH
                    "Sør" -> Direction.SOUTH
                    "Vest" -> Direction.EAST
                    "Øst" -> Direction.WEST
                    else ->
                        throw Exception("Failed read of direction from database, did not match any allowed value")
                   
                }
            )
            dataViewModel.setPosition(fav.lat, fav.lon)
            dataViewModel.onButtonClick()
        }
    }

    fun setEditDialog(value: Boolean) {
        _uiState.update { it.copy(showEditDialog = value) }
    }

    // Updates nicknames on favorites in database
    fun onChangedLabel(oldLabel: String, newLabel: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val fav = favouriteDao.findByName(oldLabel)
            val exists = favouriteDao.findByName(newLabel)

            if (exists != null) {
                _uiState.update {
                    it.copy(snackbarMessage = "Kallenavnet er allerede i bruk!")

                }
            } else {
                if (fav != null) {
                    favouriteDao.updateNickname(oldLabel, newLabel)
                    updateFavourites()
                    _uiState.update {
                        it.copy(
                            labelInput = "",
                            showEditDialog = false,
                            itemToEdit = null,
                            snackbarMessage = null
                        )
                    }
                }
            }
        }
    }

    // Deletes a favourite
    fun onDeleteFavourite(fav: Favourite) {
        viewModelScope.launch(Dispatchers.IO) {
            favouriteDao.delete(
                fav
            )
            setFavouriteToDelete(null)
            updateFavourites()
        }
    }

    fun onInputChange(nickname: String) {
        _uiState.update {
            it.copy(labelInput = nickname)
        }
    }

    fun setOnline(value: Boolean) {
        _uiState.update {
            it.copy(hasInternet = value)
        }
    }

    fun setSnackBarMessage(value: String?) {
        _uiState.update {
            it.copy(snackbarMessage = value)
        }
    }

    fun setShowInfoDialog(value: Boolean) {
        _uiState.update { it.copy(showInfoDialog = value) }
    }
}
