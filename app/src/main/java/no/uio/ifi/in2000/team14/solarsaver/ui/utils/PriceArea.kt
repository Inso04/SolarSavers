package no.uio.ifi.in2000.team14.solarsaver.ui.utils

enum class PriceArea(private val area: String) : Name {
    NO1("Oslo / Øst-Norge"),
    NO2("Kristiansand / Sør-Norge"),
    NO3("Trondheim / Midt-Norge"),
    NO4("Tromsø / Nord-Norge"),
    NO5("Bergen / Vest-Norge");

    override fun fetchName() = this.area
}