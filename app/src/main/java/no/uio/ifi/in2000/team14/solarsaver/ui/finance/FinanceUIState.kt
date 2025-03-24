package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import kotlinx.serialization.Serializable

@Serializable
data class FinanceUIState (
    val yearlyAverage: List<Double> = emptyList(),
    val montlyAverage: List<Double> = emptyList(),
    val coroutineYearlyAverage: List<List<Double>> = emptyList()
)