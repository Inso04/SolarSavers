package no.uio.ifi.in2000.team14.solarsaver

fun calculateNetRadiation(
    radiation: Double,
    temperature: Double,
    cloudiness: Double,
    snowLevel: Double
): Double{

    // Very simplified calculations for MVP purposes

    val optimalTempMin = -10.0
    val optimalTempMax = 25.0
    val temperatureAdjustment = when {
        temperature < optimalTempMin || temperature > optimalTempMax -> 0.9
        else -> 1.0
    }

    val cloudAdjustment = 1 - (cloudiness * 0.05)
    val snowAdjustment = 1 - (snowLevel * 0.1)

    return radiation*temperatureAdjustment*cloudAdjustment*snowAdjustment
}