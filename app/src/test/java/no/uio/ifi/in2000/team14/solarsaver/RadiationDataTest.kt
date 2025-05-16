package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.repository.RadiationRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test


// Testing API-requests and values for PVGIS (radiation-data)
class RadiationDataTest {

    @Test
    fun test_radiation_API_request() = runTest {

        // Arrange
        val repo = RadiationRepository()
        val latitude = 59.221
        val longitude = 10.949

        // Act
        val averageRadiations = repo.getRadiationData(latitude, longitude)
        val averageRadiationForJune = repo.getRadiationDataForMonth(59.221, 10.949, 6)
        val averageRadiationForDecember = repo.getRadiationDataForMonth(59.221, 10.949, 12)

        // Assert
        assertEquals(averageRadiations.size, 3)
        assertTrue(averageRadiationForJune > averageRadiationForDecember)
    }
}