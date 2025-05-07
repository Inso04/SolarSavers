package no.uio.ifi.in2000.team14.solarsaver

import org.junit.jupiter.api.Assertions.assertEquals
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertTrue
import org.maplibre.android.geometry.LatLng

class CoordinateDataTest {

    @Test
    fun test_address_to_coordinate_conversion_from_api() = runTest{

        // Arrange
        val repo = CoordinateRepository()
        val exampleAddress = "Langøyfaret 4"

        // Act
        val result = repo.convertAddressToCoordinates(exampleAddress)

        // Assert
        assertTrue(result is LatLng)
        if (result != null) {
            assertEquals(result.latitude, 59.189226730697875)
        }
        if (result != null) {
            assertEquals(result.longitude, 10.898242148045991)
        }
    }

    @Test
    fun test_invalid_address_conversion() = runTest{

        // Arrange
        val repo = CoordinateRepository()
        val exampleAddress = "Langøyæfaret 4"

        // Act
        val result = repo.convertAddressToCoordinates(exampleAddress)

        // Assert
        assertTrue(result is LatLng)
        if (result != null) {
            assertEquals(result.latitude, 59.189226730697875)
        }
        if (result != null) {
            assertEquals(result.longitude, 10.898242148045991)
        }
    }
}