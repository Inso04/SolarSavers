package no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository

import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.datasource.GeoNorgeDatasource

class CoordinateRepository {

    private val datasource = GeoNorgeDatasource()

    // Returns a list of size 2, where list[0] = latitude, list[1] = longitude
    suspend fun convertAddressToCoordinates(address: String): List<Double>{

        return try {
            val result = datasource.convertAddressIntoCoordinates(address)
            listOf(result.lat, result.lon)
        } catch (e: IllegalArgumentException){
            throw e
        } catch (e: Exception){
            throw e
        }
    }
}


