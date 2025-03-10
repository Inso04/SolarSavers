package no.uio.ifi.in2000.team14.solarsaver.data.weather.model

import kotlinx.serialization.Serializable

// TODO: Create serializable data class for weather data

// First, retrieve id for a given location in coordinates
@Serializable
data class MetaDataLocation(
    val data: List<LocationInfo>
)

@Serializable
data class LocationInfo(
    val id: String
)

@Serializable
data class OutputObservation(
    val data: List<ObservationMetaData>
)

@Serializable
data class ObservationMetaData(
    val observations: List<ObservationInfo>
)

@Serializable
data class ObservationInfo(
    val elementId: String,
    val value: Double
)


