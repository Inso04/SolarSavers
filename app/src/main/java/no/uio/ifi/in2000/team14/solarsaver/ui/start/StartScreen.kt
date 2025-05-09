package no.uio.ifi.in2000.team14.solarsaver.ui.start

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList

@Composable
fun StartScreen(
    navController: NavController
) {
    val themeColor = Color.White  // Button color, alongside primary background color

    val buttonWidth = 300  // General width of buttons. Is also used for the width of logo
    var showDialog by remember { mutableStateOf(false) }  // Used for the "Informasjon" button

    // Background column (covers the entire screen)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val brush = Brush.linearGradient(
                    listOf(
                        // Primary color
                        themeColor,

                        // Secondary color (dark-ish purple)
                        Color("#9E75FF".toColorInt()),
                    )
                )
                onDrawBehind {
                    drawRoundRect(
                        brush,
                        cornerRadius = CornerRadius(0.dp.toPx())
                    )
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(
            modifier = Modifier.padding(50.dp)
        )

        // The logo of SolarSaver
        Box(content = {
            Image(
                painter = painterResource(id = R.drawable.solarsaver_lilla_med_tekst_endelig_design),
                contentDescription = "SolarSaver sin logo med tekst under",
                modifier = Modifier.size((buttonWidth + 25).dp)
            )
        })

        // The two buttons
        Column(
            modifier = Modifier.fillMaxHeight(.7f),
            verticalArrangement = Arrangement.Bottom
        ) {
            // "Informasjon"-button
            OutlinedButton(
                modifier = Modifier
                    .width(buttonWidth.dp)
                    .height(48.dp),
                onClick = { showDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,  // Makes the background transparent
                    contentColor = Color.Black
                ),
                border = BorderStroke(  // Makes a border around the button with the color set to themeColor
                    1.dp,
                    themeColor
                )
            ) {
                Text(text = "Informasjon")
            }

            if (showDialog) {
                Information(
                    onDismiss = { showDialog = false },
                    infocardList = InformationCardList(
                        informationList = listOf(
                            listOf(
                                "Hva er SolarSaver?",
                                R.drawable.solarsaver_lilla_med_tekst_endelig_design,  // FIKS LOGO SENERE
                                "SolarSaver er en solcellepanel-app med fokus på informasjon til brukeren. Ved bruk av vær- og strømdata vil den estimere strømproduksjon og forventet økonomisk besparrelse."
                            ),
                            listOf(
                                "Hvordan bruke SolarSaver",
                                null,
                                "For å bruke SolarSaver, vil du først måtte legge inn adressen til der du ønsker å finne informasjon. Etter dette må du legge inn noe data selv. Deretter, trykk på knappen 'Beregn' for å se all informasjon SolarSaver har å tilby!"
                            ),
                            listOf(
                                "Hjelp underveis",
                                R.drawable.hjelp_button_bilde, // LEGG TIL BILDE AV HJELP-IKONET,
                                "Skulle du på noe som helst tidspunkt sitte fast eller trenge hjelp, trykk på hjelp-ikonet oppe i hjørnet av skjermen for informasjon om hva du kan gjøre på skjermen."
                            )
                        )
                    )
                )
            }

            Spacer(
                modifier = Modifier.padding(7.dp)
            )

            // "Kom i gang"-button
            Button(
                modifier = Modifier
                    .width(buttonWidth.dp)
                    .height(48.dp),
                onClick = { navController.navigate(LocationScreen(false)) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = themeColor,
                    contentColor = Color.Black
                )
            ) {
                Text(text = "Kom i gang")
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun StartScreenPreview() {
    StartScreen(rememberNavController())
    //Information()
}