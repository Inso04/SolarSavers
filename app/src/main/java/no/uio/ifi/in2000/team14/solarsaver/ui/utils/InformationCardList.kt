package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import no.uio.ifi.in2000.team14.solarsaver.R

data class InformationCardList(

    val informationList: List<List<Any?>> = listOf(
        listOf(
            "Hva er SolarSaver?",
            R.drawable.solarsaver_med_tekst,
            "SolarSaver er en solcellepanel-app med fokus på informasjon til brukeren. Ved bruk av vær- og strømdata vil den estimere strømproduksjon og forventet økonomisk besparrelse."
        ),
        listOf(
            "Legge til adresse",
            null,
            "Trykk på 'Kom i gang'-knappen for å bli tatt til kartet. Skriv inn din ønskede adresse i adressefeltet. Etter dette, trykk på 'ferdig'."
        ),
        listOf(
            "Legge inn areal for tak",
            null,
            "Skriv inn antall kvadratmeter du ønsker å legge solceller på. Du trenger ikke å oppgi hele taket ditt, men kun antall kvadratmeter du ønsker å dekke med solcellepaneler."
        ),
        listOf(
            "Legge inn vinkel på tak",
            null,
            "Legg inn antall grader på taket ditt, hvor 0 er et helt flatt tak. Du trenger ikke å være 100% nøyaktig, så et estimat er helt greit."
        ),
        listOf(
            "Velge himmelretning",
            null,
            "Trykk på 'Velg retning', hvor nord er standard, for å velge himmelretning. Velg den retningen taket ditt står mest mot."
        ),
        listOf(
            "Vis resultat",
            null,
            "Trykk på knappen 'Beregn estimert energi' og resultatet vil vises i kWh/måned."
        )
    )
) {
    companion object {
        fun forFavorites(): InformationCardList = InformationCardList(
            listOf(
                listOf(
                    "Hva er favoritter?",
                    null,
                    "Her kan du lagre og administrere dine favorittlokasjoner for rask tilgang."
                ),
                listOf(
                    "Hvordan legge til favoritt?",
                    null,
                    "På kartskjermen, trykk på hjertet for å lagre en adresse som favoritt."
                ),
                listOf(
                    "Hvordan fjerne favoritt?",
                    null,
                    "På denne siden, trykk på fjern-knappen ved siden av adressen."
                )
            )
        )
    }
}