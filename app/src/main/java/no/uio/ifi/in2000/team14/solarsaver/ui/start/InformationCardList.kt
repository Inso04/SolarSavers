package no.uio.ifi.in2000.team14.solarsaver.ui.start

import no.uio.ifi.in2000.team14.solarsaver.R

data class InformationCardList(
    val informationList: List<List<Any?>> = listOf(
        listOf(
            "Hva er SolarSaver?",
            R.drawable.solarsaver_med_tekst,
            "Skriv noe fancy information som SolarSaver"
        ),
        listOf(
            "Legge til adresse",
            null,
            "Dette er sånn du legger til adresse..."
        ),
        listOf(
            "Legge inn areal for tak",
            null,
            "Dette er sånn du legger inn areal for tak..."
        ),
        listOf(
            "Legge inn vinkel på tak",
            null,
            "Dette er sånn du legger inn vinkel på tak..."
        ),
        listOf(
            "Velge himmelretning",
            null,
            "Dette er sånn du velger himmelretning på taket ditt..."
        ),
        listOf(
            "Vis resultat",
            null,
            "Trykk på knappen og resultatet vil vises i kWh/måned"
        )
    )
)
