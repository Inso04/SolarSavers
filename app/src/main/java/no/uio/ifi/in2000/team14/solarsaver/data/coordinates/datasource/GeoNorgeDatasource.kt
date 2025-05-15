package no.uio.ifi.in2000.team14.solarsaver.data.coordinates.datasource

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
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.model.AddressInfo
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.model.AddressOutput
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.model.CoordinateInfo
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.model.CoordinateOutput
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.model.RegionInfo
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.model.RegionOutput

// Datasource for GeoNorge, used to convert addresses into coordinates, vice versa, and
// Retrieve regions (e.g "1663 OSLO") from coordinates.
class GeoNorgeDatasource {

    // ktor-client with logging
    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.ALL
        }
    }

    suspend fun convertAddressIntoCoordinates(address: String): AddressInfo {

        // Format input to fit url for requests
        val addressFormated = address.split(" ").joinToString(separator = "%20")

        val url =
            "https://ws.geonorge.no/adresser/v1/sok?fuzzy=false&adressetekst=$addressFormated&filtrer=adresser.representasjonspunkt&utkoordsys=4258&treffPerSide=1&side=0&asciiKompatibel=true"

        // Serialize using AddressInfo.kt-dataclasses
        return try {
            val serializedResponse: AddressOutput = ktorHttpClient.get(url).body()
            if (serializedResponse.addresses.isNotEmpty()) {
                serializedResponse.addresses[0].representation
            } else {
                throw IllegalArgumentException("Adresse ikke funnet. Vennligst sjekk adressen og prøv igjen")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun convertCoordinatesIntoAddress(lat: Double, lon: Double): CoordinateInfo {

        // Format input
        val url =
            "https://ws.geonorge.no/adresser/v1/punktsok?lat=$lat&lon=$lon&radius=100&koordsys=4258&utkoordsys=4258&treffPerSide=1&side=0&asciiKompatibel=true"

        // Serialize using AddressInfo.kt-dataclasses
        return try {
            val serializedResponse: CoordinateOutput = ktorHttpClient.get(url).body()
            if (serializedResponse.addresses.isNotEmpty()) {
                serializedResponse.addresses[0]
            } else {
                throw IllegalArgumentException("Ingen adresse i nærheten funnet")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun getRegionFromCoordinates(lat: Double, lon: Double): RegionInfo {

        // Format
        val url =
            "https://ws.geonorge.no/adresser/v1/punktsok?lat=$lat&lon=$lon&radius=100000&koordsys=4258&utkoordsys=4258&treffPerSide=1&side=0&asciiKompatibel=true"

        // Serialize using AddressInfo.kt-dataclasses
        return try {
            val serializedResponse: RegionOutput = ktorHttpClient.get(url).body()
            if (serializedResponse.addresses.isNotEmpty()) {
                serializedResponse.addresses[0]
            } else {
                throw IllegalArgumentException("Ingen region funnet")
            }
        } catch (_: Exception) {
            throw IllegalArgumentException("Ingen region funnet")
        }
    }
}