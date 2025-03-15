package no.uio.ifi.in2000.team14.solarsaver

fun calculatePowerProduction(
    radiation: Double,
    roofArea: Double,
    roofDegrees: Double,
    roofDirection: String
): Double {

    // Very simplified for MVP purposes

    val directionAdjustment = when (roofDirection.uppercase()) {
        "NORTH" -> 0.7
        "EAST" -> 0.9
        "WEST" -> 0.9
        "SOUTH" -> 1.0
        else -> 1.0
    }

    val angleOptimal = 20.0..40.0
    val angleAdjustment = if (roofDegrees in angleOptimal) 1.0 else 0.9

    return (radiation * roofArea * directionAdjustment * angleAdjustment) * 0.2175
}