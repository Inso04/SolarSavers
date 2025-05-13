package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import kotlinx.serialization.Serializable

// UI-states
@Serializable
data class FinanceUIState(
    val dailyDataList: List<Double> = emptyList(),
    val savingsPerMonth: Double = 0.0,
    val governmentalSupport: Double = -1.0,
    val enovaSupport: Int = 0,
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val finished: Boolean = false,
    val power: String = "",
    val showDialog: Boolean = false,
    val snackBarMessage: String? = null,
    val hasInternet: Boolean = true,

    // Variables from other parts in the code
    val kWhPerMonth: Double = 0.0,
    val area: String = "NO1",

    // If the user tries to check an address outside of Norway
    val internationalPointer: Boolean = false
)