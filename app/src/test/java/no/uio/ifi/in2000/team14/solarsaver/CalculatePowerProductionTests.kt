package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PowerProductionCalculationTest {

    @Test
    fun test_calculatePowerProduction_optimalConditions() = runTest {
        // Arrange
        val radiation = 1000.0
        val temperature = 15.0
        val roofArea = 50.0
        val roofDegrees = 30.0
        val roofDirection = "SØR"

        // Act
        val result =
            calculatePowerProduction(radiation, temperature, roofArea, roofDegrees, roofDirection)

        // Assert
        assertEquals(1000.0 * 50.0 * 1.0 * 1.0 * 1.0 * 0.2175, result)
    }

    @Test
    fun test_calculatePowerProduction_coldTemperature() = runTest {
        // Arrange
        val radiation = 1000.0
        val temperature = -15.0
        val roofArea = 50.0
        val roofDegrees = 30.0
        val roofDirection = "SØR"

        // Act
        val result =
            calculatePowerProduction(radiation, temperature, roofArea, roofDegrees, roofDirection)

        // Assert
        assertEquals(1000.0 * 50.0 * 1.0 * 1.0 * 0.9 * 0.2175, result)
    }

    @Test
    fun test_calculatePowerProduction_hotTemperature() = runTest {
        // Arrange
        val radiation = 1000.0
        val temperature = 30.0
        val roofArea = 50.0
        val roofDegrees = 30.0
        val roofDirection = "SØR"

        // Act
        val result =
            calculatePowerProduction(radiation, temperature, roofArea, roofDegrees, roofDirection)

        // Assert
        assertEquals(1000.0 * 50.0 * 1.0 * 1.0 * 0.9 * 0.2175, result)
    }

    @Test
    fun test_calculatePowerProduction_nonOptimalDirection() = runTest {
        // Arrange
        val radiation = 1000.0
        val temperature = 15.0
        val roofArea = 50.0
        val roofDegrees = 30.0
        val roofDirection = "VEST"

        // Act
        val result =
            calculatePowerProduction(radiation, temperature, roofArea, roofDegrees, roofDirection)

        // Assert
        assertEquals(1000.0 * 50.0 * 0.9 * 1.0 * 1.0 * 0.2175, result)
    }

    @Test
    fun test_calculatePowerProduction_nonOptimalAngle() = runTest {
        // Arrange
        val radiation = 1000.0
        val temperature = 15.0
        val roofArea = 50.0
        val roofDegrees = 10.0
        val roofDirection = "SØR"

        // Act
        val result =
            calculatePowerProduction(radiation, temperature, roofArea, roofDegrees, roofDirection)

        // Assert
        assertEquals(1000.0 * 50.0 * 1.0 * 0.9 * 1.0 * 0.2175, result)
    }
}