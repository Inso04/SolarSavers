package no.uio.ifi.in2000.team14.solarsaver

import org.junit.jupiter.api.Assertions.assertEquals
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertTrue

class CoordinateDataTest {

    @Test
    fun test_address_to_coordinate_conversion_from_api() = runTest{

        // Arrange
        val repo = CoordinateRepository()
        val exampleAddress = "Langøyfaret 4"
        val addressSplit = exampleAddress.split(" ")

        // Do this when using the coordinate-repo to send name and number separately
        val addressName = addressSplit[0]
        val addressNumber = try {
            addressSplit[1].toInt()
        } catch (e: NumberFormatException){
            e.printStackTrace()
            0
        }

        // Act
        val result = repo.convertAddressToCoordinates(addressName, addressNumber)
        val lat = result[0]
        val lon = result[1]

        // Assert
        assertTrue(result.size == 2)
        assertEquals(lat, 59.189226730697875)
        assertEquals(lon, 10.898242148045991)
    }

    @Test
    fun test_invalid_address_conversion() = runTest{

        // Arrange
        val repo = CoordinateRepository()
        val exampleAddress = "Langøyæfaret 4"
        val addressSplit = exampleAddress.split(" ")

        // Do this when using the coordinate-repo to send name and number separately
        val addressName = addressSplit[0]
        val addressNumber = try {
            addressSplit[1].toInt()
        } catch (e: NumberFormatException){
            e.printStackTrace()
            0
        }

        // Act
        val result = repo.convertAddressToCoordinates(addressName, addressNumber)
        val lat = result[0]
        val lon = result[1]

        // Assert
        assertTrue(result.size == 2)
        assertEquals(lat, 0.0)
        assertEquals(lon, 0.0)
    }
}