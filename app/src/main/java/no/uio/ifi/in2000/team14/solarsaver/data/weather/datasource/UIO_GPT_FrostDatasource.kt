package no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.plugins.auth.*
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
                    credentials {
                        BasicAuthCredentials(clientId, clientPassword)
                    }
                }
            }
        }
    }

    suspend fun getLocationInfo(longitude: Double, latitude: Double, timeframe: String = "now"): List<LocationInfo> {
        val elements = determineElements(timeframe)
        val url = buildUrlForLocation(longitude, latitude, elements, timeframe)

        return executeGetRequest<MetaDataLocation>(url) {
            it.data.ifEmpty { throw IllegalArgumentException("Ingen værstasjoner i nærheten av adressen ble funnet") }
        }
    }

    suspend fun getObservations(ids: List<String>, timeframe: String = "latest"): List<ObservationInfo> {
        val elements = determineElements(timeframe)
        val url = buildUrlForObservations(ids, elements, timeframe)

        return executeGetRequest<OutputObservation>(url) {
            it.data.flatMap { it.observations }.ifEmpty { throw IllegalArgumentException("Ingen vær-observasjoner for lokasjonen funnet") }
        }
    }

    private fun determineElements(timeframe: String): String {
        return if (timeframe == "now") {
            listOf("air_temperature", "cloud_area_fraction", "snow_coverage_type")
        } else {
            listOf("mean(air_temperature%20P1M)", "mean(cloud_area_fraction%20P1M)", "mean(snow_coverage_type%20P1M)")
        }.joinToString(separator = "%2C%20")
    }

    private fun buildUrlForLocation(longitude: Double, latitude: Double, elements: String, timeframe: String): String {
        val urlEncodedTimeframe = timeframe.replace("/", "%2F")
        return "https://frost.met.no/sources/v0.jsonld?types=SensorSystem&elements=$elements&geometry=nearest(POINT($longitude%20$latitude))&nearestmaxcount=10&validtime=$urlEncodedTimeframe&fields=id"
    }

    private fun buildUrlForObservations(ids: List<String>, elements: String, timeframe: String): String {
        val urlEncodedIds = ids.joinToString(",").replace(",", "%2C")
        val urlEncodedTimeframe = timeframe.replace("/", "%2F")
        return "https://frost.met.no/observations/v0.jsonld?sources=$urlEncodedIds&referencetime=$urlEncodedTimeframe&elements=$elements&fields=referenceTime%2C%20value%2C%20elementId"
    }

    private suspend inline fun <reified T> executeGetRequest(url: String, crossinline onSuccess: (T) -> T): T {
        return try {
            val response: T = ktorHttpClient.get(url).body()
            onSuccess(response)
        } catch (e: Exception) {
            throw e
        }
    }
}
