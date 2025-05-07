package no.uio.ifi.in2000.team14.solarsaver

fun calculatePowerProduction(
    radiation: Double,
    temperature: Double,
    roofArea: Double,
    roofDegrees: Double,
    roofDirection: String
): Double {
    // Defines optimal temperature for solar panels
    val optimalTempMin = -10.0
    val optimalTempMax = 25.0

    // Figures out if the temperature is optimal or not
    val temperatureAdjustment = when {
        temperature < optimalTempMin || temperature > optimalTempMax -> 0.9
        else -> 1.0
    }

    // Figures out if direction of solar panels is optimal or not
    val directionAdjustment = when (roofDirection.uppercase()) {
        "NORD" -> 0.7  // North is the least optimal direction
        "ØST" -> 0.9
        "VEST" -> 0.9
        "SØR" -> 1.0  // South is the most optimal direction
        else -> 1.0  // Will never be executed
    }

    // Defines optimal angle
    val angleOptimal = 15.0..40.0

    // Figures out if angle of the roof/solar panels is optimal or not
    val angleAdjustment = if (roofDegrees in angleOptimal) 1.0 else 0.9

    // Calculates and returns estimated power production
    return (radiation * roofArea * directionAdjustment * angleAdjustment * temperatureAdjustment) * 0.2175
}