package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


import java.util.UUID

data class Favorite(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val address: String)
