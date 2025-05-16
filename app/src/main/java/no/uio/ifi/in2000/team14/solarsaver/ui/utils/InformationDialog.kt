package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor

// The outer informative card which are presented when the info-icon is clicked on every screen
// Consists of one or more informationcards in a list.
@Composable
fun InformationDialog(
    onDismiss: () -> Unit, infocardList: InformationCardList = InformationCardList()
) {
    var index: Int by rememberSaveable { mutableIntStateOf(value = 0) }
    val indexMax: Int = infocardList.informationList.size

    Dialog(onDismissRequest = onDismiss) {
        Card {
            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(15.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            modifier = Modifier,
                            onClick = { index -= 1 },
                            enabled = index != 0  // Will be disabled if index is at the first page
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = ""
                            )
                        }
                        InformationContent(
                            title = infocardList.informationList[index][0].toString(),
                            image = infocardList.informationList[index][1] as Int?,
                            information = infocardList.informationList[index][2].toString(),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            modifier = Modifier,
                            onClick = { index += 1 },
                            enabled = index != (indexMax - 1)  // Will be disabled if index is at the last page
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = ""
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.size(15.dp))
                }
                item {
                    HorizontalDivider(thickness = 2.dp)
                }
                item {
                    Spacer(modifier = Modifier.size(5.dp))
                }
                item {
                    Text(text = "${index + 1}/$indexMax")
                }
                item {
                    Spacer(modifier = Modifier.size(5.dp))
                }
                item {
                    TextButton(onClick = onDismiss) {  // Closes the dialog/card
                        Text("Lukk", color = buttonColor)
                    }
                }
            }
        }
    }
}

// A single "page" of information shown on the InfoCards
@Composable
fun InformationContent(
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
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth()
                            .height(80.dp)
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
    InformationContent(
        title = "SolarSaver sin logo",
        image = R.drawable.solarsaver_med_tekst,
        information = "Test for å se hvordan dette funker\nSjekk hva som skjer hvis jeg skriver en lang setning"
    )
}