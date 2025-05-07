package no.uio.ifi.in2000.team14.solarsaver

import android.util.Log

fun calculatePowerProduction(
    radiation: Double,
    temperature: Double,
    roofArea: Double,
    roofDegrees: Double,
    roofDirection: String
): Double {
    val temperatureAdjustmentFactor = calculateTemperatureAdjustment(temperature)
    val directionAdjustmentFactor = calculateDirectionAdjustment(roofDirection)
    val angleAdjustmentFactor = calculateAngleAdjustment(roofDegrees)

    return calculatePowerOutput(radiation, roofArea, directionAdjustmentFactor, angleAdjustmentFactor, temperatureAdjustmentFactor)
}

private fun calculateTemperatureAdjustment(temperature: Double): Double {
    val optimalTempRange = -10.0..25.0
    return if (temperature < optimalTempRange.start || temperature > optimalTempRange.endInclusive) {
        0.9
    } else {
        1.0
    }
}

private fun calculateDirectionAdjustment(roofDirection: String): Double {
    val directionAdjustments = mapOf(
        "NORD" to 0.7,
        "ØST" to 0.9,
        "VEST" to 0.9,
        "SØR" to 1.0
    )

    val upperCaseDirection = roofDirection.uppercase()
    //Log.d("Direction", upperCaseDirection)

    return directionAdjustments.getOrDefault(upperCaseDirection, 1.0).also {
        //Log.d("DirectionAdjusted", it.toString())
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
    return radiation * roofArea * directionAdjustment * angleAdjustment * temperatureAdjustment * 0.2175
}