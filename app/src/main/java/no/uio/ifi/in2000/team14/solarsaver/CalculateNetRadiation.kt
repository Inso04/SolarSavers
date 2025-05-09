package no.uio.ifi.in2000.team14.solarsaver

fun calculateNetRadiation(
    radiation: Double,
    cloudiness: Double,
    snowLevel: Double
): Double{

    // Very simplified calculations for MVP purposes

    val cloudAdjustment = 1 - (cloudiness/8 * 0.05)
    val snowAdjustment = 1 - (snowLevel/4 * 0.25)

    return radiation*cloudAdjustment*snowAdjustment
}