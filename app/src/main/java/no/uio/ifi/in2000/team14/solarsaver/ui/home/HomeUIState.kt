package no.uio.ifi.in2000.team14.solarsaver.ui.home

import kotlinx.serialization.Serializable

@Serializable
data class HomeUIState(
    val expectedPowerProduction: Double = 0.0,
    val incomingSolarEnergy: Double = 0.0
)
