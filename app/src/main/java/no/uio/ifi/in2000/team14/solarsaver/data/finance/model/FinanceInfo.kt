package no.uio.ifi.in2000.team14.solarsaver.data.finance.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Serializable data classes for HvaKosterStrommen-responses
@Serializable
data class FinanceInfo(
    @SerialName("NOK_per_kWh") val nokPerKwh: Double,
    @SerialName("EUR_per_kWh") val eurPerKwh: Double,
    @SerialName("EXR") val exr: Double,
    @SerialName("time_start") val timeStart: String,
    @SerialName("time_end") val timeEnd: String
)
