package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CoordinateDataTest {

    @Test
    fun test_address_to_coordinate_conversion_from_api() = runTest {

        // Arrange
        val repo = CoordinateRepository()
        val address = "Langøyfaret 4"

        // Act
        val result = repo.convertAddressToCoordinates(address)

        if (result != null) {
            assertEquals(result.latitude, 59.189226730697875)
            assertEquals(result.longitude, 10.898242148045991)
        }
    }

    @Test
    fun test_invalid_address_conversion() = runTest {

        // Arrange
        val repo = CoordinateRepository()
        val address = "Langøyæfaret 4"

        // Act

        assertThrows<Exception> {
            repo.convertAddressToCoordinates(address)
        }
    }
}