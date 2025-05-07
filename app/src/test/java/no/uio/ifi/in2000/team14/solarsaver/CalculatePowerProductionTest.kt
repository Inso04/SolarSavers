package no.uio.ifi.in2000.team14.solarsaver
import no.uio.ifi.in2000.team14.solarsaver.calculatePowerProduction

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CalculatePowerProductionTest {

        @Test
        fun test_radiation_API_request() = runTest{

            val result = calculatePowerProduction(
                400.0,
                4.5,
                20.0,
                20.0,
                "sør"
            )

            assertTrue(result > 0)
            assertTrue(result < 4000)
    }
}
