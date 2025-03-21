package no.uio.ifi.in2000.team14.solarsaver.data.coordinates.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddressOutput(
    @SerialName("adresser") val addresses: List<AddressMeta>
)

@Serializable
data class AddressMeta(
    @SerialName("representasjonspunkt") val representation: AddressInfo
)

@Serializable
data class AddressInfo(
    val lat: Double,
    val lon: Double
)


