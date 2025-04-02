package no.uio.ifi.in2000.team14.solarsaver.ui.start

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.toColorInt
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCard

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
                painter = painterResource(id = R.drawable.solarsaver_lilla_med_tekst_outlined),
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
                    .width(buttonWidth.dp),
                onClick = { showDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,  // Makes the background transparent
                    contentColor = themeColor
                ),
                border = BorderStroke(  // Makes a border around the button with the color set to themeColor
                    1.dp,
                    themeColor
                )
            ) {
                Text(text = "Informasjon")
            }

            if (showDialog) {
                Information(onDismiss = { showDialog = false })
            }

            Spacer(
                modifier = Modifier.padding(7.dp)
            )

            // "Kom i gang"-button
            Button(
                modifier = Modifier
                    .width(buttonWidth.dp),
                onClick = { navController.navigate(LocationScreen) },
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

@Composable
fun Information(onDismiss: () -> Unit) {
    val informationCardList = InformationCardList()
    var index: Int by remember { mutableIntStateOf(value = 0) }
    val indexMax: Int = informationCardList.informationList.size
    val showDialog by remember { mutableStateOf(true) }

    if (showDialog) {
        Dialog(onDismissRequest = onDismiss) {
            Card {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row {
                        Box(
                            modifier = Modifier
                                .align(alignment = Alignment.CenterVertically)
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
                        }
                        InformationCard(
                            title = informationCardList.informationList[index][0].toString(),
                            image = informationCardList.informationList[index][1] as Int?,
                            information = informationCardList.informationList[index][2].toString()
                        )
                        Box(
                            modifier = Modifier
                                .align(alignment = Alignment.CenterVertically)
                        ) {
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

                    Spacer(modifier = Modifier.size(15.dp))
                    HorizontalDivider(thickness = 2.dp)
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(text = "${index + 1}/$indexMax")
                    Spacer(modifier = Modifier.size(5.dp))
                    TextButton(onClick = onDismiss) {  // Closes the dialog/card
                        Text("Lukk")
                    }
                }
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