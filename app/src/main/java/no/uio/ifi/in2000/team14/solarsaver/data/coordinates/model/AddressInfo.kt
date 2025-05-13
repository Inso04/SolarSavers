package no.uio.ifi.in2000.team14.solarsaver.data.coordinates.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


// Serializable data classes to be used to convert api-responses into kotlin-objects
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

@Serializable
data class CoordinateOutput(
    @SerialName("adresser") val addresses: List<CoordinateInfo>
)

@Serializable
data class CoordinateInfo(
    @SerialName("adressetekst") val addressText: String
)

@Serializable
data class RegionOutput(
    @SerialName("adresser") val addresses: List<RegionInfo>
)

@Serializable
data class RegionInfo(
    @SerialName("kommunenummer") val municipality: String
)

