package no.uio.ifi.in2000.team14.solarsaver

import android.util.Log

fun calculateNetRadiation(
    radiation: Double,
    cloudiness: Double,
    snowLevel: Double
): Double{

    // Very simplified calculations for MVP purposes

    val cloudAdjustment = 1 - (cloudiness/8 * 0.05)
    val snowAdjustment = 1 - (snowLevel/4 * 0.25)

    Log.d("cloudAdj", cloudAdjustment.toString())
    Log.d("snowAdj", snowAdjustment.toString())
    Log.d("Skyverdi", cloudiness.toString())
    Log.d("Snøverdi", snowLevel.toString())

    return radiation*cloudAdjustment*snowAdjustment
}