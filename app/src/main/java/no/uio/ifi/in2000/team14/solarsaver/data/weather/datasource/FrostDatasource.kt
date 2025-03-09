package no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource

import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.LocationInfo
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.MetaDataLocation
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.ObservationInfo
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.OutputObservation

class FrostDatasource {
    // TODO: Collect temperature, snow and cloud-cover data from Frost

    private val ktorHttpClient = HttpClient(){
        install(ContentNegotiation){
            json(Json { ignoreUnknownKeys = true })
        }
        install(Logging){
            logger = Logger.DEFAULT
            level = LogLevel.ALL
        }
    }

    // Function to get the location-source ID, which we can use for observation requests
    suspend fun getLocationInfo(longitude: Double, latitude: Double): List<LocationInfo> {

        val url = "https://frost.met.no/sources/v0.jsonld?geometry=nearest(POINT($longitude%20$latitude))"

        return try{
            val serializedResponse: MetaDataLocation = ktorHttpClient.get(url).body()
            serializedResponse.data
        } catch (e: Exception){
            e.printStackTrace()
            return emptyList()
        }
    }

    suspend fun getObservation(id: String, element: String, timeframe: String = "latest"): List<ObservationInfo>{

        val elementName = when(element){
            "temperature" -> "air_temperature"
            "snow" -> "liquid_water_content_of_surface_snow"
            "cloud" -> "cloud_area_fraction"
            else -> return emptyList()
        }

        val url = "https://frost.met.no/observations/v0.jsonld?sources=$id%3Aall&referencetime=$timeframe&elements=$elementName"

        return try{
            val serializedResponse: OutputObservation = ktorHttpClient.get(url).body()
            serializedResponse.data.flatMap { it -> it.observations}

        } catch (e: Exception){
            e.printStackTrace()
            return emptyList()
        }
    }
}