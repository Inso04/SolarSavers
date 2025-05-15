package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RadiationCalculationTest {

    @Test
    fun test_calculateNetRadiation_noCloudNoSnow() = runTest {
        // Arrange
        val radiation = 100.0
        val cloudiness = 0.0
        val snowLevel = 0.0

        // Act
        val result = calculateNetRadiation(radiation, cloudiness, snowLevel)

        // Assert
        assertEquals(result, 100.0)
    }

    @Test
    fun test_calculateNetRadiation_withCloudiness() = runTest {
        // Arrange
        val radiation = 100.0
        val cloudiness = 4.0
        val snowLevel = 0.0

        // Act
        val result = calculateNetRadiation(radiation, cloudiness, snowLevel)

        // Assert
        val expectedCloudAdjustment = 1 - (cloudiness / 8 * 0.05)
        assertEquals(100.0 * expectedCloudAdjustment, result)
    }

    @Test
    fun test_calculateNetRadiation_withSnow() = runTest {
        // Arrange
        val radiation = 100.0
        val cloudiness = 0.0
        val snowLevel = 2.0

        // Act
        val result = calculateNetRadiation(radiation, cloudiness, snowLevel)

        // Assert
        val expectedSnowAdjustment = 1 - (snowLevel / 4 * 0.25)
        assertEquals(100.0 * expectedSnowAdjustment, result)
    }

    @Test
    fun test_calculateNetRadiation_withCloudinessAndSnow() = runTest {
        // Arrange
        val radiation = 100.0
        val cloudiness = 4.0
        val snowLevel = 2.0

        // Act
        val result = calculateNetRadiation(radiation, cloudiness, snowLevel)

        // Assert
        val expectedCloudAdjustment = 1 - (cloudiness / 8 * 0.05)
        val expectedSnowAdjustment = 1 - (snowLevel / 4 * 0.25)
        assertEquals(100.0 * expectedCloudAdjustment * expectedSnowAdjustment, result)
    }
}