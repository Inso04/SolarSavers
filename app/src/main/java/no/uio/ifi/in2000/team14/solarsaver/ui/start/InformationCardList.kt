package no.uio.ifi.in2000.team14.solarsaver.ui.start

import no.uio.ifi.in2000.team14.solarsaver.R

data class InformationCardList(
    val informationList: List<List<Any?>> = listOf(
        listOf(
            "Hva er SolarSaver?",
            null,
            "Skriv noe fancy information som SolarSaver"
        ),
        listOf(
            "Legge til adresse",
            null,
            "Dette er sånn du legger til adresse..."
        )
    )
)
