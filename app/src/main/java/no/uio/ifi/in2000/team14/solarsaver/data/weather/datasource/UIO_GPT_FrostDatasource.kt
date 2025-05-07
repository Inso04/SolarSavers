package no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource

import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.*

class FrostDatasource(private val clientId: String, private val clientPassword: String) {

    private val ktorHttpClient: HttpClient = createHttpClient()

    private fun createHttpClient(): HttpClient {
        return HttpClient {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.ALL
            }
            install(Auth) {
                basic {
                    credentials { BasicAuthCredentials(clientId, clientPassword) }
                }
            }
        }
    }

    suspend fun getLocationInfo(longitude: Double, latitude: Double, timeframe: String = "now"): List<ObservationInfo> {
        val url = createLocationUrl(longitude, latitude, timeframe)
        return fetchData<MetaDataLocation>(url)
    }

    suspend fun getObservations(ids: List<String>, timeframe: String = "latest"): List<ObservationInfo> {
        val url = createObservationUrl(ids, timeframe)
        return fetchData<OutputObservation>(url)
    }

    private fun createLocationUrl(longitude: Double, latitude: Double, timeframe: String): String {
        val elements = getLocationElements(timeframe)
        val urlEncodedTimeframe = encodeUrlParameter(timeframe)
        return "https://frost.met.no/sources/v0.jsonld?types=SensorSystem&elements=$elements&geometry=nearest(POINT($longitude%20$latitude))&nearestmaxcount=10&validtime=$urlEncodedTimeframe&fields=id"
    }

    private fun createObservationUrl(ids: List<String>, timeframe: String): String {
        val elements = getObservationElements(timeframe)
        val urlEncodedIds = encodeUrlList(ids)
        val urlEncodedTimeframe = encodeUrlParameter(timeframe)
        return "https://frost.met.no/observations/v0.jsonld?sources=$urlEncodedIds&referencetime=$urlEncodedTimeframe&elements=$elements&fields=referenceTime%2C%20value%2C%20elementId"
    }

    private fun getLocationElements(timeframe: String): String {
        return when (timeframe) {
            "now" -> listOf("air_temperature", "cloud_area_fraction", "snow_coverage_type")
            else -> listOf("mean(air_temperature%20P1M)", "mean(cloud_area_fraction%20P1M)", "mean(snow_coverage_type%20P1M)")
        }.joinToString(separator = "%2C%20")
    }

    private fun getObservationElements(timeframe: String): String {
        return when (timeframe) {
            "latest" -> listOf("air_temperature", "cloud_area_fraction", "snow_coverage_type")
            else -> listOf("mean(air_temperature%20P1M)", "mean(cloud_area_fraction%20P1M)", "mean(snow_coverage_type%20P1M)")
        }.joinToString(separator = "%2C%20")
    }

    private fun encodeUrlParameter(parameter: String): String {
        return parameter.replace("/", "%2F")
    }

    private fun encodeUrlList(items: List<String>): String {
        return items.joinToString(",").replace(",", "%2C")
    }

    private suspend inline fun <reified T> fetchData(url: String): List<ObservationInfo> {
        return try {
            val response: T = ktorHttpClient.get(url).body()
            processResponse(response)
        } catch (e: Exception) {
            throw e
        }
    }

    private fun processResponse(response: MetaDataLocation): List<LocationInfo> {
        return response.data.ifEmpty { throw IllegalArgumentException("Ingen værstasjoner i nærheten av adressen ble funnet") }
    }

    private fun processResponse(response: OutputObservation): List<ObservationInfo> {
        return response.data.flatMap { it.observations }
            .ifEmpty { throw IllegalArgumentException("Ingen vær-observasjoner for lokasjonen funnet") }
    }
}
