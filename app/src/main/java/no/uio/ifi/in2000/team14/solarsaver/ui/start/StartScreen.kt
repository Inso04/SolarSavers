package no.uio.ifi.in2000.team14.solarsaver.ui.start

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalContext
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

// Composable for the start-screen, shown on app-startup
@Composable
fun StartScreen(
    navController: NavController
) {
    val isPortrait =
        LocalContext.current.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    val themeColor = Color.White  // Button color, alongside primary background color
    val gradientColors = listOf(
        // Primary color
        themeColor,
        // Secondary color (dark-ish purple)
        Color("#9E75FF".toColorInt()),
    )

    var showDialog by remember { mutableStateOf(false) }  // Used for the "Informasjon" button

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
    // Draw background-gradient
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val brush = if (isPortrait) Brush.verticalGradient(
                    colors = gradientColors
                )
                else Brush.horizontalGradient(
                    colors = gradientColors
                )
                onDrawBehind {
                    drawRoundRect(
                        brush, cornerRadius = CornerRadius(0.dp.toPx())
                    )
                }
            })

    Box(
        modifier = Modifier
            .fillMaxHeight(if (isPortrait) 0.8f else 1f)
            .fillMaxWidth(if (isPortrait) 1f else 0.8f), contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.solarsaver_lilla_med_tekst_endelig_design),
            contentDescription = "SolarSaver sin logo med tekst under",
            modifier = Modifier.fillMaxSize(0.9f)
        )

    }

    // The two buttons
    Column(
        modifier = Modifier
            .fillMaxHeight(if (isPortrait) 0.9f else 1f)
            .fillMaxWidth(if (isPortrait) 1f else 0.95f),
        verticalArrangement = if (isPortrait) Arrangement.Bottom else Arrangement.Center,
        horizontalAlignment = if (isPortrait) Alignment.CenterHorizontally else Alignment.End
    ) {
        // "Informasjon"-button
        OutlinedButton(
            modifier = Modifier
                .height(48.dp)
                .fillMaxWidth(if (isPortrait) 0.9f else 0.25f),
            onClick = { showDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,  // Makes the background transparent
                contentColor = Color.Black
            ),
            border = BorderStroke(  // Makes a border around the button with the color set to themeColor
                1.dp, themeColor
            )
        ) {
            Text(text = "Informasjon")
        }

        Spacer(
            modifier = Modifier.padding(7.dp)
        )

        // "Kom i gang"-button
        Button(
            modifier = Modifier
                .height(48.dp)
                .fillMaxWidth(if (isPortrait) 0.9f else 0.25f),
            onClick = { navController.navigate(LocationScreen(false)) },
            colors = ButtonDefaults.buttonColors(
                containerColor = themeColor, contentColor = Color.Black
            )
        ) {
            Text(text = "Kom i gang")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun StartScreenPreview() {
    StartScreen(rememberNavController())
    //Information()
}