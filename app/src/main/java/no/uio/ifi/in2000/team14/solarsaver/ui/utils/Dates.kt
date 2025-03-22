package no.uio.ifi.in2000.team14.solarsaver.ui.utils

enum class Dates(private val date: String) : Name {
    DATE1("I dag"),
    DATE2("Siste uka"),
    DATE3("Siste 30 dagene"),
    DATE4("Siste 3 månedene"),
    DATE5("Siste 6 månedene"),
    DATE6("Siste året");

    override fun fetchName() = this.date
}