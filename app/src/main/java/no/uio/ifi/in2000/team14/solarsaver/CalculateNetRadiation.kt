package no.uio.ifi.in2000.team14.solarsaver

// Calculates the net-radiation based on cloud- and snow-levels.
fun calculateNetRadiation(
    radiation: Double, snowLevel: Double
): Double {

    // Simplified values to match real-life results (one member has access to solar panel data)

    val snowAdjustment = 1 - (snowLevel / 4 * 0.25)

    return radiation * snowAdjustment
}