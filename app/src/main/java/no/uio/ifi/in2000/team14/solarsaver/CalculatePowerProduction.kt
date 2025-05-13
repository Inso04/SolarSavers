package no.uio.ifi.in2000.team14.solarsaver

// Function to calculate the kWh-production based on radiation, temperature, area, degrees and direction.
fun calculatePowerProduction(
    radiation: Double,
    temperature: Double,
    roofArea: Double,
    roofDegrees: Double,
    roofDirection: String
): Double {

    // Optimal-values based on sources within the project-websites
    val optimalTempMin = -10.0
    val optimalTempMax = 25.0
    val temperatureAdjustment = when {
        temperature < optimalTempMin || temperature > optimalTempMax -> 0.9
        else -> 1.0
    }

    val directionAdjustment = when (roofDirection.uppercase()) {
        "NORD" -> 0.7
        "ØST" -> 0.8
        "VEST" -> 0.9
        "SØR" -> 1.0
        else -> 1.0
    }

    val angleOptimal = 15.0..40.0
    val angleAdjustment = if (roofDegrees in angleOptimal) 1.0 else 0.9

    return (radiation * roofArea * directionAdjustment * angleAdjustment * temperatureAdjustment) * 0.2175
}