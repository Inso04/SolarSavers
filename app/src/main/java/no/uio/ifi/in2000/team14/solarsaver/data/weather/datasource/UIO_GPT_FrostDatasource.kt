package no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource

import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.LocationInfo
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.MetaDataLocation
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.ObservationInfo
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.OutputObservation

class UIO_GPT_FrostDatasource(private val clientId: String, private val clientPassword: String) {

    private val ktorHttpClient = createHttpClient()

    private fun createHttpClient() = HttpClient {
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

    suspend fun getLocationInfo(longitude: Double, latitude: Double, timeframe: String = "now"): List<LocationInfo> {
        val url = createLocationInfoUrl(longitude, latitude, timeframe)
        return fetchData<MetaDataLocation>(url)?.data ?: throw IllegalArgumentException("Ingen værstasjoner i nærheten av adressen ble funnet")
    }

    suspend fun getObservations(ids: List<String>, timeframe: String = "latest"): List<ObservationInfo> {
        val url = createObservationsUrl(ids, timeframe)
        return fetchData<OutputObservation>(url)?.data?.flatMap { it.observations }
            ?: throw IllegalArgumentException("Ingen vær-observasjoner for lokasjonen funnet")
    }

    private suspend inline fun <reified T> fetchData(url: String): T? {
        return try {
            ktorHttpClient.get(url).body()
        } catch (e: Exception) {
            throw e
        }
    }

    private fun createLocationInfoUrl(longitude: Double, latitude: Double, timeframe: String): String {
        val urlEncodedTimeframe = encodeTimeframe(timeframe)
        val elements = getElementsForLocationInfo(timeframe)
        return "https://frost.met.no/sources/v0.jsonld?types=SensorSystem&elements=$elements&geometry=nearest(POINT($longitude%20$latitude))&nearestmaxcount=10&validtime=$urlEncodedTimeframe&fields=id"
    }

    private fun createObservationsUrl(ids: List<String>, timeframe: String): String {
        val urlEncodedIds = ids.joinToString(separator = ",").replace(",", "%2C")
        val urlEncodedTimeframe = encodeTimeframe(timeframe)
        val elements = getElementsForObservations(timeframe)
        return "https://frost.met.no/observations/v0.jsonld?sources=$urlEncodedIds&referencetime=$urlEncodedTimeframe&elements=$elements&fields=referenceTime%2C%20value%2C%20elementId"
    }

    private fun encodeTimeframe(timeframe: String): String {
        return timeframe.replace("/", "%2F")
    }

    private fun getElementsForLocationInfo(timeframe: String): String {
        return when (timeframe) {
            "now" -> listOf("air_temperature", "cloud_area_fraction", "snow_coverage_type")
            else -> listOf("mean(air_temperature%20P1M)", "mean(cloud_area_fraction%20P1M)", "mean(snow_coverage_type%20P1M)")
        }.joinToString(separator = "%2C%20")
    }

    private fun getElementsForObservations(timeframe: String): String {
        return when (timeframe) {
            "latest" -> listOf("air_temperature", "cloud_area_fraction", "snow_coverage_type")
            else -> listOf("mean(air_temperature%20P1M)", "mean(cloud_area_fraction%20P1M)", "mean(snow_coverage_type%20P1M)")
        }.joinToString(separator = "%2C%20")
    }
}
