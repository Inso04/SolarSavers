package no.uio.ifi.in2000.team14.solarsaver.ui.utils

// Enum class for directions (used in data-screen and favorites)
enum class Direction(private val retning: String): Name {

    NORTH("Nord"),
    SOUTH("Sør"),
    EAST("Øst"),
    WEST("Vest");

    override fun fetchName() = this.retning
}