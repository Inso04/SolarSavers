package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationScreenViewModel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.maplibre.android.geometry.LatLng


// Overrides function to return without having to retrieve api-data
class TestCoordinateRepository : CoordinateRepository() {
    override suspend fun convertCoordinatesToAddress(lat: Double, lon: Double): String {
        return if (lat == 59.221 && lon == 10.949) {
            "Langøyfaret 4"
        } else {
            throw RuntimeException("Could not retrieve address")
        }
    }
}

class AddressConversionTest {

    private val vm: LocationScreenViewModel = LocationScreenViewModel()

    @BeforeEach
    fun setUp() {
        vm.coordinateRepository = TestCoordinateRepository()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun test_onCoordinateChange_successfulAddressConversion() = runTest {

        val testCoordinate = LatLng(59.221, 10.949)
        val expectedAddress = "Langøyfaret 4"

        val job = vm.onCoordinateChange(testCoordinate)

        job.join()


        // Assert
        assertEquals(testCoordinate, vm.locationUIState.value.coordinate)
        assertEquals(expectedAddress, vm.locationUIState.value.address)
        assertEquals(true, vm.locationUIState.value.hasLocation)
    }
}