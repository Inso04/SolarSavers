package no.uio.ifi.in2000.team14.solarsaver.data.radiation.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data-classes to serialize the radiation-data from PVGIS
@Serializable
data class RadiationOutputs(
    val outputs: Outputs
)

@Serializable
data class Outputs(
    val monthly: List<MonthlyRadiation>
)

@Serializable
data class MonthlyRadiation(
    val year: Int,
    val month: Int,
    @SerialName("H(h)_m") val radiation: Double
)