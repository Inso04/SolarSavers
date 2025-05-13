package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name

// Data class to represent the actual favorite-objects used in the screens
data class Favorite(
    val label: String,
    val lat: Double,
    val lon: Double,
    val address: String,
    val roofArea: Double,
    val roofDegrees: Double,
    val roofDirection: Name
)

// UIState
data class FavoriteUIState (
    val favorites: List<Favorite> = emptyList(),
    val labelInput: String = "",
    val showDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val snackbarMessage: String? = null,
    val showInfoDialog: Boolean = false,
    val itemToEdit: Favorite? = null,
    val itemToDelete: Favorite? = null,
    val hasInternet: Boolean = true,
)