package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import kotlinx.serialization.Serializable

@Serializable
data class FinanceUIState(
    val dailyDataList: List<Double> = emptyList()
)