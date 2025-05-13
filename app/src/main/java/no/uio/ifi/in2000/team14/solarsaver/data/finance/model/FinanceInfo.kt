package no.uio.ifi.in2000.team14.solarsaver.data.finance.model

import kotlinx.serialization.Serializable

// Serializable data classes for HvaKosterStrommen-responses
@Serializable
data class FinanceInfo(
    val NOK_per_kWh: Double,
    val EUR_per_kWh: Double,
    val EXR: Double,
    val time_start: String,
    val time_end: String
)
