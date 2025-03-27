package no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository

import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.datasource.GeoNorgeDatasource
import org.maplibre.android.geometry.LatLng

class CoordinateRepository {

    private val datasource = GeoNorgeDatasource()

    // Returns a list of size 2, where list[0] = latitude, list[1] = longitude
    suspend fun convertAddressToCoordinates(address: String): LatLng?{

        return try {
            val result = datasource.convertAddressIntoCoordinates(address)
            LatLng(result.lat, result.lon)
        } catch (e: IllegalArgumentException){
            throw e
        } catch (e: Exception){
            throw e
        }
    }
}


