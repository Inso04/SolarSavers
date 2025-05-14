package no.uio.ifi.in2000.team14.solarsaver.ui.favourite


import no.uio.ifi.in2000.team14.solarsaver.data.database.model.Favourite

data class FavouriteUIState(
    val favorites: List<Favourite> = emptyList(),
    val labelInput: String = "",
    val showDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val snackbarMessage: String? = null,
    val showInfoDialog: Boolean = false,
    val itemToEdit: Favourite? = null,
    val itemToDelete: Favourite? = null,
    val hasInternet: Boolean = true,
)