package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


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


// ViewModel for managing the state of FavoriteScreen
class FavoriteScreenViewModel(
    db: AppDatabase,
    private val dataViewModel: DataViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoriteUIState())
    val uiState = _uiState.asStateFlow()

    private val favouriteDao = db.favouriteDao()

    fun setFavoriteToEdit(favorite: Favorite?) {
        _uiState.update { it.copy(itemToEdit = favorite, showEditDialog = true) }
    }

    fun setFavoriteToDelete(favorite: Favorite?) {
        _uiState.update { it.copy(itemToDelete = favorite) }
    }

    // Updates the UI to show all favorites from database
    fun updateFavorites() {
        viewModelScope.launch(Dispatchers.IO) {
            val favs = favouriteDao.getAll().map { fav ->
                Favorite(
                    label = fav.nickname,
                    lat = fav.lat,
                    lon = fav.lon,
                    address = fav.address,
                    roofDegrees = fav.degrees.toDouble(),
                    roofDirection = when (fav.direction.lowercase()) {
                        "nord" -> Direction.NORTH
                        "sør" -> Direction.SOUTH
                        "øst" -> Direction.EAST
                        else -> Direction.WEST
                    },
                    roofArea = fav.area.toDouble()
                )
            }

            _uiState.update { state ->
                state.copy(favorites = favs.filter { it.label.isNotEmpty() })
            }
        }
    }

    // On navigation to result-screens, set states in dataUIState, and call onButtonClick()
    // Reuses the datascreen-functions for retrieving data from the api's, which further updates ui-states in result-screens.
    fun onChosenFavorite(fav: Favorite){
        viewModelScope.launch(Dispatchers.IO){
            dataViewModel.updateStatesFromFavorites(
                fav.roofArea.toString(),
                fav.roofDegrees.toString(),
                fav.roofDirection
            )
            dataViewModel.setPosition(fav.lat, fav.lon)
            dataViewModel.onButtonClick()
        }
    }

    fun setEditDialog(value: Boolean) {
        _uiState.update { it.copy(showEditDialog = value)}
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
                    updateFavorites()
                    _uiState.update {
                        it.copy(labelInput = "", showEditDialog = false, itemToEdit = null, snackbarMessage = null)
                    }
                }
            }
        }
    }

    // Deletes a favorite
    fun onDeleteFavorite(fav: Favorite) {
        viewModelScope.launch(Dispatchers.IO){
            favouriteDao.delete(
                Favourite(
                    nickname = fav.label,
                    lat = fav.lat,
                    lon = fav.lon,
                    area = fav.roofArea.toString(),
                    degrees = fav.roofDegrees.toString(),
                    direction = fav.roofDirection.fetchName(),
                    address = fav.address
                )
            )
            setFavoriteToDelete(null)
            updateFavorites()
        }
    }

    fun onInputChange(nickname: String){
        _uiState.update {
            it.copy(labelInput = nickname)
        }
    }

    fun setOnline(value: Boolean) {
        _uiState.update {
            it.copy(hasInternet = value)
        }
    }

    fun setSnackBarMessage(value: String?){
        _uiState.update {
            it.copy(snackbarMessage = value)
        }
    }

    fun setShowInfoDialog(value: Boolean) {
        _uiState.update { it.copy(showInfoDialog = value) }
    }
}
