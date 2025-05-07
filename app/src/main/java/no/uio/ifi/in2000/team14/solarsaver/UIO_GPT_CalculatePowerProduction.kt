package no.uio.ifi.in2000.team14.solarsaver

import android.util.Log

fun calculatePowerProduction(
    radiation: Double,
    temperature: Double,
    roofArea: Double,
    roofDegrees: Double,
    roofDirection: String
): Double {
    val temperatureAdjustment = calculateTemperatureAdjustment(temperature)
    val directionAdjustment = calculateDirectionAdjustment(roofDirection)
    val angleAdjustment = calculateAngleAdjustment(roofDegrees)

    logAdjustments(roofDirection, directionAdjustment)

    return calculateFinalProduction(radiation, roofArea, directionAdjustment, angleAdjustment, temperatureAdjustment)
}

private fun calculateTemperatureAdjustment(temperature: Double): Double {
    val optimalTempRange = -10.0..25.0
    return if (temperature in optimalTempRange) 1.0 else 0.9
}

private fun calculateDirectionAdjustment(roofDirection: String): Double {
    return when (roofDirection.uppercase()) {
        "NORD" -> 0.7
        "ØST" -> 0.9
        "VEST" -> 0.9
        "SØR" -> 1.0
        else -> 1.0
    }
}

private fun calculateAngleAdjustment(roofDegrees: Double): Double {
    val angleOptimal = 15.0..40.0
    return if (roofDegrees in angleOptimal) 1.0 else 0.9
}

private fun logAdjustments(roofDirection: String, directionAdjustment: Double) {
    //Log.d("Direction", roofDirection)
    //Log.d("DirectionAdjusted", directionAdjustment.toString())
}

private fun calculateFinalProduction(
    radiation: Double,
    roofArea: Double,
    directionAdjustment: Double,
    angleAdjustment: Double,
    temperatureAdjustment: Double
): Double {
    return (radiation * roofArea * directionAdjustment * angleAdjustment * temperatureAdjustment) * 0.2175
}