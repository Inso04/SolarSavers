package no.uio.ifi.in2000.team14.solarsaver

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.AffectDegree
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.math.floor
import kotlin.math.roundToInt

class ProductionScreenViewModelTest {

    private lateinit var viewModel: ProductionScreenViewModel

    // Setup mock-viewmodel
    @BeforeEach
    fun setUp() {
        viewModel = ProductionScreenViewModel()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun testCalculateNumPanels() = runTest {
        // Arrange
        val testArea = 10.0

        // Act
        viewModel.calculateNumPanels(testArea)

        advanceUntilIdle()

        // Assert
        val expectedPanels = floor(testArea / 1.6).toInt()
        assertEquals(expectedPanels, viewModel.productionUIState.value.numPanels)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun testCalculatePerPanel() = runTest {
        // Arrange
        val incomingEnergy = 500.0

        // Act
        viewModel.calculatePerPanel(incomingEnergy)

        advanceUntilIdle()

        // Assert
        val expectedPerPanel = (incomingEnergy * 1.6).roundToInt()
        assertEquals(expectedPerPanel, viewModel.productionUIState.value.perPanel)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun testSetAffectDegree() = runTest {
        // Arrange
        val direction = Direction.NORTH

        // Act
        viewModel.setAffectDegree(direction)

        advanceUntilIdle()

        // Assert
        val expectedAffectDegree = AffectDegree.BAD
        assertEquals(expectedAffectDegree, viewModel.productionUIState.value.affectDegree)
    }
}