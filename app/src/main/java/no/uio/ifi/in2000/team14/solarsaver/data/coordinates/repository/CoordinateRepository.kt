package no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository

import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.datasource.GeoNorgeDatasource

class CoordinateRepository {

    private val datasource = GeoNorgeDatasource()

    // Returns a list of size 2, where list[0] = latitude, list[1] = longitude
    suspend fun convertAddressToCoordinates(addressName: String, addressNumber: Int): List<Double>{
        val result = datasource.convertAddressIntoCoordinates(addressName, addressNumber)
        return listOf(result.lat, result.lon)
    }
}


