package no.uio.ifi.in2000.team14.solarsaver

import android.util.Log

fun calculatePowerProduction(
    radiation: Double,
    temperature: Double,
    roofArea: Double,
    roofDegrees: Double,
    roofDirection: String
): Double {

    // Very simplified for MVP purposes

    val optimalTempMin = -10.0
    val optimalTempMax = 25.0
    val temperatureAdjustment = when {
        temperature < optimalTempMin || temperature > optimalTempMax -> 0.9
        else -> 1.0
    }

    val directionAdjustment = when (roofDirection.uppercase()) {
        "NORD" -> 0.7
        "ØST" -> 0.9
        "VEST" -> 0.9
        "SØR" -> 1.0
        else -> 1.0
    }

    // Log.d("Direction", roofDirection)
    // Log.d("DirectionAdjusted", directionAdjustment.toString())

    val angleOptimal = 15.0..40.0
    val angleAdjustment = if (roofDegrees in angleOptimal) 1.0 else 0.9

    return (radiation * roofArea * directionAdjustment * angleAdjustment * temperatureAdjustment) * 0.2175
}