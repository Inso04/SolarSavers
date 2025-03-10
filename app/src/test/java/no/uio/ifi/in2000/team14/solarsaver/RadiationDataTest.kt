package no.uio.ifi.in2000.team14.solarsaver

import no.uio.ifi.in2000.team14.solarsaver.data.radiation.repository.RadiationRepository

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test


class RadiationDataTest {

    @Test
    fun test_Radiation_API_Request() = runTest{

        // Arrange
        val repo = RadiationRepository()
        val latitude = 40.0
        val longitude = 25.0

        // Act
        val averageRadiations = repo.getRadiationData(latitude, longitude)
        println(averageRadiations)

        // Assert
        assertEquals(averageRadiations.size, 3)
    }
}