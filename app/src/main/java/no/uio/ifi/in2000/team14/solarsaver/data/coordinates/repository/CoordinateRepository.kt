package no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository

import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.datasource.GeoNorgeDatasource
import org.maplibre.android.geometry.LatLng

open class CoordinateRepository {

    private val datasource = GeoNorgeDatasource()

    // Returns a list of size 2, where list[0] = latitude, list[1] = longitude
    suspend fun convertAddressToCoordinates(address: String): LatLng? {

        return try {
            val result = datasource.convertAddressIntoCoordinates(address)
            LatLng(result.lat, result.lon)
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }

    open suspend fun convertCoordinatesToAddress(lat: Double, lon: Double): String? {

        return try {
            val result = datasource.convertCoordinatesIntoAddress(lat, lon)
            result.addressText
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun getRegionFromCoordinates(lat: Double, lon: Double): String? {

        // Ranges for which region the coordinate belongs to (manually written)
        val regions = listOf(
            Pair(0..1299, 3000..3999),   // Oslo / Øst-Norge
            Pair(4000..4999, 0..0),      // Kristiansand / Sør-Norge
            Pair(2000..2999, 5000..5299), // Trondheim / Midt-Norge
            Pair(5500..5599, 5600..5639), // Tromsø / Nord-Norge
            Pair(4600..4699, 4600..4699)  // Bergen / Vest-Norge
        )

        // The different regions used in HvaKosterStrommen
        val regionValue = listOf(
            "NO1", "NO2", "NO3", "NO4", "NO5"
        )

        val result = try {
            datasource.getRegionFromCoordinates(lat, lon).municipality
        } catch (e: Exception) {
            throw e
        }

        var indexFound = 0

        // Check what region the response outputs, if none it defaults to 0 ("NO1")
        regions.forEachIndexed { count, pair ->
            if (result.toInt() in pair.first || result.toInt() in pair.second) {
                indexFound = count
            }
        }

        return regionValue[indexFound]

    }
}


