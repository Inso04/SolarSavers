package no.uio.ifi.in2000.team14.solarsaver.data.radiation.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.model.MonthlyRadiation
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.model.RadiationOutputs


// Datasource for the PVGIS-api
class RadiationDatasource {

    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.ALL
        }
    }

    suspend fun getRadiationForLocation(
        latitude: Double, longitude: Double
    ): List<MonthlyRadiation> {

        // Create url from input
        val url =
            "https://re.jrc.ec.europa.eu/api/MRcalc?lat=$latitude&lon=$longitude&horirrad=1&outputformat=json&startyear=2020"

        // Serialize using the RadiationInfo.kt-dataclasses
        return try {
            val serializedResponse: RadiationOutputs = ktorHttpClient.get(url).body()
            serializedResponse.outputs.monthly.ifEmpty {
                throw IllegalArgumentException("Ingen stråling-data ble funnet for koordinatene")
            }
        } catch (e: Exception) {
            throw e
        }
    }
}