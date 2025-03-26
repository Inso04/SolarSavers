package no.uio.ifi.in2000.team14.solarsaver.ui.start

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.R

@Composable
fun StartScreen(
    navController: NavController
) {
    val themeColor = Color(0xFFffde59)  // The shade of yellow used in the
    val backgroundColor = Color(0xFF313030)
    val buttonWidth = 300

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = backgroundColor),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(
            modifier = Modifier.padding(50.dp)
        )

        // The logo of SolarSaver
        Box(content = {
            Image(
                painter = painterResource(id = R.drawable.solarsaver_med_tekst),
                contentDescription = "SolarSaver sin logo med tekst under",
                modifier = Modifier.size((buttonWidth + 25).dp)
            )
        })

        Column(
            modifier = Modifier.fillMaxHeight(.7f),
            verticalArrangement = Arrangement.Bottom
        ) {
            OutlinedButton(
                modifier = Modifier
                    .width(buttonWidth.dp),
                onClick = { },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = themeColor
                ),
                border = BorderStroke(1.dp, themeColor)
            ) {
                Text(text = "Informasjon")
            }

            Spacer(
                modifier = Modifier.padding(7.dp)
            )

            Button(
                modifier = Modifier
                    .width(buttonWidth.dp),
                onClick = { navController.navigate(LocationScreen) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = themeColor,
                    contentColor = backgroundColor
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
}