package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team14.solarsaver.R

// A single "page" of information shown on the InfoCards
@Composable
fun InformationCard(
    modifier: Modifier = Modifier,
    title: String,
    image: Int? = null,
    information: String,

) {
    Card(
        modifier = modifier.fillMaxWidth(0.9f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = TextUnit(20F, TextUnitType.Sp)
            )
            HorizontalDivider(
                modifier = Modifier
                    .height(5.dp)
                    .padding(top = 10.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (image != null) {
                Box(content = {
                    Image(
                        painter = painterResource(id = image),
                        contentDescription = "SolarSaver sin logo med tekst under",
                        modifier = Modifier.padding(10.dp).fillMaxWidth().height(80.dp)
                    )
                })
            }

            Spacer(
                modifier = Modifier.padding(7.dp)
            )

            Text(text = information, textAlign = TextAlign.Start)
        }
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
fun InformationCardPreview() {
    InformationCard(
        title = "SolarSaver sin logo",
        image = R.drawable.solarsaver_med_tekst,
        information = "Test for å se hvordan dette funker\nSjekk hva som skjer hvis jeg skriver en lang setning"
    )
}
