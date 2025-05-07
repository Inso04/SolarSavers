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

    //Log.d("Direction", roofDirection)
    //Log.d("DirectionAdjusted", directionAdjustment.toString())

    return calculatePowerOutput(radiation, roofArea, directionAdjustment, angleAdjustment, temperatureAdjustment)
}

private fun calculateTemperatureAdjustment(temperature: Double): Double {
    val (optimalTempMin, optimalTempMax) = -10.0 to 25.0
    return if (temperature < optimalTempMin || temperature > optimalTempMax) 0.9 else 1.0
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
    val optimalAngleRange = 15.0..40.0
    return if (roofDegrees in optimalAngleRange) 1.0 else 0.9
}

private fun calculatePowerOutput(
    radiation: Double,
    roofArea: Double,
    directionAdjustment: Double,
    angleAdjustment: Double,
    temperatureAdjustment: Double
): Double {
    return (radiation * roofArea * directionAdjustment * angleAdjustment * temperatureAdjustment) * 0.2175
}