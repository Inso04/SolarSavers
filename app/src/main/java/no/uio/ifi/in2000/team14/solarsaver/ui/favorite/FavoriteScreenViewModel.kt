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
class FavoriteScreenViewModel(db: AppDatabase, dataVM: DataViewModel) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoriteUIState())
    val uiState = _uiState.asStateFlow()

    private val favouriteDao = db.favouriteDao()
    private val dataViewModel = dataVM

    private val _showInfoDialog = MutableStateFlow(false)
    val showInfoDialog = _showInfoDialog.asStateFlow()

    private val _itemToDelete = MutableStateFlow<Favorite?>(null)
    val itemToDelete = _itemToDelete.asStateFlow()

    private val _itemToEdit = MutableStateFlow<Favorite?>(null)
    val itemToEdit = _itemToEdit.asStateFlow()

    // --- State Setters ---
    fun setShowInfoDialog(value: Boolean) {
        _showInfoDialog.value = value
    }

    fun setItemToDelete(favorite: Favorite?) {
        _itemToDelete.value = favorite
    }

    fun setItemToEdit(favorite: Favorite?) {
        _itemToEdit.value = favorite
    }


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

    // Updates label input
    fun onChangedLabel(oldLabel: String, newLabel: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val fav = favouriteDao.findByName(oldLabel)
            val exists = favouriteDao.findByName(newLabel)
            if (exists != null){
                setSnackBarMessage("Kallenavnet er allerede i bruk! Vennligst velg et annet navn.")
            } else {
                if (fav != null) {
                    favouriteDao.insertAll(
                        Favourite(
                            nickname = newLabel,
                            address = fav.address,
                            lat = fav.lat,
                            lon = fav.lon,
                            area = fav.area,
                            degrees = fav.degrees,
                            direction = fav.direction
                        )
                    )
                    favouriteDao.delete(fav)
                    updateFavorites()
                    setEditDialog()
                    resetInput()
                }
            }
        }
    }

    // Deletes a favorite by ID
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
            updateFavorites()
        }
    }

    fun updateFavorites(){
        viewModelScope.launch(Dispatchers.IO){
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
                state.copy(favorites = favs.filter { it.label.isNotBlank() && it.label.isNotEmpty()})
            }
        }
    }

    fun onInputChange(nickname: String){
        _uiState.update {
            it.copy(labelInput = nickname)
        }

    }

    private fun setSnackBarMessage(msg: String){
        _uiState.update {
            it.copy(snackbarMessage = msg)
        }
    }

    fun resetInput(){
        _uiState.update {
            it.copy(labelInput = "")
        }
    }

    fun setEditDialog() {
        _uiState.update { it.copy(showEditDialog = !_uiState.value.showEditDialog)}
    }
}
