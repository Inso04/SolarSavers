package no.uio.ifi.in2000.team14.solarsaver

fun calculatePowerProduction(
    radiation: Double,
    temperature: Double,
    roofArea: Double,
    roofDegrees: Double,
    roofDirection: String
): Double {
    val temperatureAdjustment = getTemperatureAdjustment(temperature)
    val directionAdjustment = getDirectionAdjustment(roofDirection)
    val angleAdjustment = getAngleAdjustment(roofDegrees)

    // Log adjustments if needed, but commented out for tests

    return computeFinalProduction(radiation, roofArea, listOf(directionAdjustment, angleAdjustment, temperatureAdjustment))
}

private fun getTemperatureAdjustment(temperature: Double): Double {
    return if (isTemperatureOptimal(temperature)) 1.0 else 0.9
}

private fun isTemperatureOptimal(temperature: Double): Boolean {
    val optimalTempRange = -10.0..25.0
    return temperature in optimalTempRange
}

private fun getDirectionAdjustment(roofDirection: String): Double {
    return when (roofDirection.uppercase()) {
        "NORD" -> 0.7
        "ØST" -> 0.9
        "VEST" -> 0.9
        "SØR" -> 1.0
        else -> 1.0
    }
}

private fun getAngleAdjustment(roofDegrees: Double): Double {
    return if (isAngleOptimal(roofDegrees)) 1.0 else 0.9
}

private fun isAngleOptimal(roofDegrees: Double): Boolean {
    val optimalAngleRange = 15.0..40.0
    return roofDegrees in optimalAngleRange
}

private fun computeFinalProduction(
    radiation: Double,
    roofArea: Double,
    adjustments: List<Double>
): Double {
    val totalAdjustment = adjustments.reduce { acc, adjustment -> acc * adjustment }
    return (radiation * roofArea * totalAdjustment) * 0.2175
}
