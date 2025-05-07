package no.uio.ifi.in2000.team14.solarsaver

import android.util.Log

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

    return calculatePowerOutput(
        radiation,
        roofArea,
        directionAdjustment,
        angleAdjustment,
        temperatureAdjustment
    )
}

// Function to calculate temperature adjustment based on optimal range
private fun getTemperatureAdjustment(temperature: Double): Double {
    return if (isTemperatureOutsideOptimalRange(temperature)) {
        0.9
    } else {
        1.0
    }
}

// Helper function to check if temperature is outside the optimal range
private fun isTemperatureOutsideOptimalRange(temperature: Double): Boolean {
    val optimalTempMin = -10.0
    val optimalTempMax = 25.0
    return temperature < optimalTempMin || temperature > optimalTempMax
}

// Function to calculate the direction adjustment based on given direction
private fun getDirectionAdjustment(roofDirection: String): Double {
    val directionAdjustments = mapOf(
        "NORD" to 0.7,
        "ØST" to 0.9,
        "VEST" to 0.9,
        "SØR" to 1.0
    )

    val normalizedDirection = normalizeDirection(roofDirection)
    //Log.d("Direction", normalizedDirection)

    val adjustment = directionAdjustments.getOrDefault(normalizedDirection, 1.0)
    //Log.d("DirectionAdjusted", adjustment.toString())
    return adjustment
}

// Helper function to normalize the direction input
private fun normalizeDirection(roofDirection: String): String {
    return roofDirection.uppercase()
}

// Function to calculate angle adjustment based on roof degrees
private fun getAngleAdjustment(roofDegrees: Double): Double {
    return if (isAngleWithinOptimalRange(roofDegrees)) {
        1.0
    } else {
        0.9
    }
}

// Helper function to check if angle is within the optimal range
private fun isAngleWithinOptimalRange(roofDegrees: Double): Boolean {
    val optimalAngleMin = 15.0
    val optimalAngleMax = 40.0
    return roofDegrees in optimalAngleMin..optimalAngleMax
}

// Function to compute the final power output based on various adjustments
private fun calculatePowerOutput(
    radiation: Double,
    roofArea: Double,
    directionAdjustment: Double,
    angleAdjustment: Double,
    temperatureAdjustment: Double
): Double {
    val efficiencyFactor = 0.2175
    return radiation * roofArea * directionAdjustment * angleAdjustment * temperatureAdjustment * efficiencyFactor
}