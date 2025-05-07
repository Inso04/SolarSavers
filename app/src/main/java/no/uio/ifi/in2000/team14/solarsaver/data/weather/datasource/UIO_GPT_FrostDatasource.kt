package no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.LocationInfo
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.MetaDataLocation
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.ObservationInfo
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.OutputObservation

class FrostDatasource(private val clientId: String, private val clientPassword: String) {

    private val httpClient: HttpClient = createHttpClient()

    private fun createHttpClient(): HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.ALL
        }
        install(Auth) {
            basic {
                credentials {
                    BasicAuthCredentials(username = clientId, password = clientPassword)
                }
            }
        }
    }

    suspend fun getLocationInfo(
        longitude: Double,
        latitude: Double,
        timeframe: String = "now"
    ): List<LocationInfo> {
        val url = buildLocationInfoUrl(longitude, latitude, timeframe)
        return fetchLocationData(url)
    }

    suspend fun getObservations(
        ids: List<String>,
        timeframe: String = "latest"
    ): List<ObservationInfo> {
        val url = buildObservationsUrl(ids, timeframe)
        return fetchObservationData(url)
    }

    private suspend fun fetchLocationData(url: String): List<LocationInfo> {
        return executeRequest<MetaDataLocation>(url)?.data
            ?: throw IllegalArgumentException("No weather stations found nearby.")
    }

    private suspend fun fetchObservationData(url: String): List<ObservationInfo> {
        return executeRequest<OutputObservation>(url)?.data
            ?.flatMap { it.observations }
            ?: throw IllegalArgumentException("No weather observations found for the location.")
    }

    private suspend inline fun <reified T> executeRequest(url: String): T? {
        return try {
            httpClient.get(url).body()
        } catch (e: Exception) {
            e.printStackTrace() // Optional: Log exception for debugging
            null // Return null; fetch methods handle null safely
        }
    }

    private fun buildLocationInfoUrl(
        longitude: Double,
        latitude: Double,
        timeframe: String
    ): String {
        val elements = determineLocationElements(timeframe)
        val urlEncodedTimeframe = encodeTimeframe(timeframe)
        return "https://frost.met.no/sources/v0.jsonld?types=SensorSystem&elements=$elements&geometry=nearest(POINT($longitude $latitude))&nearestmaxcount=10&validtime=$urlEncodedTimeframe&fields=id"
    }

    private fun buildObservationsUrl(ids: List<String>, timeframe: String): String {
        val urlEncodedIds = encodeIds(ids)
        val elements = determineObservationElements(timeframe)
        val urlEncodedTimeframe = encodeTimeframe(timeframe)
        return "https://frost.met.no/observations/v0.jsonld?sources=$urlEncodedIds&referencetime=$urlEncodedTimeframe&elements=$elements&fields=referenceTime,value,elementId"
    }

    private fun encodeTimeframe(timeframe: String): String {
        return timeframe.replace("/", "%2F")
    }

    private fun encodeIds(ids: List<String>): String {
        return ids.joinToString(separator = ",").replace(",", "%2C")
    }

    private fun determineLocationElements(timeframe: String): String {
        return when (timeframe) {
            "now" -> listOf("air_temperature", "cloud_area_fraction", "snow_coverage_type")
            else -> listOf(
                "mean(air_temperature P1M)",
                "mean(cloud_area_fraction P1M)",
                "mean(snow_coverage_type P1M)"
            )
        }.joinToString(separator = "%2C%20")
    }

    private fun determineObservationElements(timeframe: String): String {
        return when (timeframe) {
            "latest" -> listOf("air_temperature", "cloud_area_fraction", "snow_coverage_type")
            else -> listOf(
                "mean(air_temperature P1M)",
                "mean(cloud_area_fraction P1M)",
                "mean(snow_coverage_type P1M)"
            )
        }.joinToString(separator = "%2C%20")
    }
}

