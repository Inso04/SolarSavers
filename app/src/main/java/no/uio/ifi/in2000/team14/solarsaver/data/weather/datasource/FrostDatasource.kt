package no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource

import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.LocationInfo
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.MetaDataLocation
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.ObservationInfo
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.OutputObservation

class FrostDatasource(private val clientId: String, private val clientPassword: String) {
    // TODO: Collect temperature, snow and cloud-cover data from Frost

    private val ktorHttpClient = HttpClient{
        install(ContentNegotiation){
            json(Json { ignoreUnknownKeys = true })
        }
        install(Logging){
            logger = Logger.DEFAULT
            level = LogLevel.ALL
        }
        install(Auth){
            basic {
                credentials {
                    BasicAuthCredentials(username = clientId, password = clientPassword)
                }
            }
        }
    }

    // Function to get the location-source IDs, which we can use for observation requests
    suspend fun getLocationInfo(longitude: Double, latitude: Double, element: String, timeframe: String = "now"): List<LocationInfo> {

        val urlEncodedTimeframe = timeframe.replace("/", "%2F")

        val elementName = when(element){
            "temperature" -> "air_temperature"
            "snow" -> "liquid_water_content_of_surface_snow"
            "cloud" -> "cloud_area_fraction"
            else -> return emptyList()
        }

        val url = "https://frost.met.no/sources/v0.jsonld?types=SensorSystem&elements=$elementName&geometry=nearest(POINT($longitude%20$latitude))&nearestmaxcount=10&validtime=$urlEncodedTimeframe&fields=id"

        return try{
            val serializedResponse: MetaDataLocation = ktorHttpClient.get(url).body()
            serializedResponse.data
        } catch (e: Exception){
            e.printStackTrace()
            return emptyList()
        }
    }

    suspend fun getObservation(ids: List<String>, element: String, timeframe: String = "latest"): List<ObservationInfo>{

        val elementName = when(element){
            "temperature" -> "mean(air_temperature P1D)"
            "snow" -> "mean(liquid_water_content_of_surface_snow P1D)"
            "cloud" -> "mean(cloud_area_fraction P1D)"
            else -> return emptyList()
        }

        // Make the list of ids into correct format
        val joinedIds = ids.joinToString(separator = ",")
        val urlEncodedIds = joinedIds.replace(",", "%2C")

        // Make timeframe into correct format as well
        val urlEncodedTimeframe = timeframe.replace("/", "%2F")

        val url = "https://frost.met.no/observations/v0.jsonld?sources=$urlEncodedIds&referencetime=$urlEncodedTimeframe&elements=$elementName"

        return try{
            val serializedResponse: OutputObservation = ktorHttpClient.get(url).body()
            serializedResponse.data.flatMap { it -> it.observations}

        } catch (e: Exception){
            e.printStackTrace()
            return emptyList()
        }
    }
}