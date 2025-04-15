package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinanceInfo
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.PriceArea

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    navController: NavController,
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {

    val uiState by viewModel.financeUIState.collectAsState()

    var year by remember { mutableStateOf(value = "") }
    var month by remember { mutableStateOf(value = "") }
    var day by remember { mutableStateOf(value = "") }
    var areas: Name by remember { mutableStateOf(PriceArea.NO1) }
    var financeData by remember { mutableStateOf<List<FinanceInfo>>(emptyList()) }

    var areasExpanded: Boolean by remember { mutableStateOf(false) }
    var dateExpanded: Boolean by remember { mutableStateOf(false) }

    // Check if inputs are empty
    val isButtonEnabled by remember {
        derivedStateOf {
            year.isNotEmpty() &&
                    month.isNotEmpty() &&
                    day.isNotEmpty()
        }
    }

    val gapIncrement = 10

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
                colors = TopAppBarColors(
                    scrolledContainerColor = topBarColor, //uses topBarColor
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.White,
                    containerColor = topBarColor  //uses topBarColor
                ),
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(.9f)
//                        .shadow(
//                            elevation = 15.dp
//                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 15.dp,
                                bottom = 15.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Estimert besparelse per mnd",
                            textAlign = TextAlign.Center,
                            //fontWeight = FontWeight.Bold,
                            fontSize = TextUnit(20F, TextUnitType.Sp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "4 324",//uiState.savingsPerMonth.toString(),
                            textAlign = TextAlign.Center,
                            //fontWeight = FontWeight.Bold,
                            fontSize = TextUnit(46F, TextUnitType.Sp)
                        )
                        Text(
                            text = "kr",//uiState.savingsPerMonth.toString(),
                            textAlign = TextAlign.Center,
                            //fontWeight = FontWeight.Bold,
                            fontSize = TextUnit(32F, TextUnitType.Sp)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(.9f)) {
                    Card(
                        modifier = Modifier.padding(
                            top = gapIncrement.dp,
                            end = gapIncrement.dp
                        )
//                            .fillMaxWidth()
//                        .shadow(
//                            elevation = 15.dp
//                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(.5f)
                                .padding(
                                    top = 15.dp,
                                    bottom = 15.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Strømmstøtte",
                                textAlign = TextAlign.Center,
                                //fontWeight = FontWeight.Bold,
                                fontSize = TextUnit(20F, TextUnitType.Sp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "500",//uiState.governmentalSupport.toString(),
                                textAlign = TextAlign.Center,
                                //fontWeight = FontWeight.Bold,
                                fontSize = TextUnit(36F, TextUnitType.Sp)
                            )
                            Text(
                                text = "kr",
                                textAlign = TextAlign.Center,
                                //fontWeight = FontWeight.Bold,
                                fontSize = TextUnit(28F, TextUnitType.Sp)
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.padding(
                            top = gapIncrement.dp,
                            bottom = gapIncrement.dp
                        )
//                            .fillMaxWidth()
//                        .shadow(
//                            elevation = 15.dp
//                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = 15.dp,
                                    bottom = 15.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Enovastøtte",
                                textAlign = TextAlign.Center,
                                //fontWeight = FontWeight.Bold,
                                fontSize = TextUnit(20F, TextUnitType.Sp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "0",//uiState.enovaSupport.toString(),
                                textAlign = TextAlign.Center,
                                //fontWeight = FontWeight.Bold,
                                fontSize = TextUnit(36F, TextUnitType.Sp)
                            )
                            Text(
                                text = "kr",
                                textAlign = TextAlign.Center,
                                //fontWeight = FontWeight.Bold,
                                fontSize = TextUnit(28F, TextUnitType.Sp)
                            )
                        }
                    }
                }
            }
            /*
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(innerPadding)
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,

                            ) {
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(text = "Skriv inn din dag, måned og år")
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = day,

                                    onValueChange = { if (it.isDigitsOnly()) day = it },
                                    label = { Text(text = "dag") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = month,
                                    onValueChange = { if (it.isDigitsOnly()) month = it },
                                    label = { Text(text = "måned") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = year,
                                    onValueChange = { if (it.isDigitsOnly()) year = it },
                                    label = { Text(text = "år") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(text = "Velg området du tilhører til")
                            DropDownMenu(
                                nameList = PriceArea.entries,
                                chosenOption = areas,
                                onOptionChange = { areas = it },
                                expanded = areasExpanded,
                                setExpanded = { areasExpanded = it },
                                label = "Velg tidsintervall"

                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                // TODO: onClick funksjon
                                onClick = {
                                    /*viewModel.onButtonClick(
                                        address,
                                        textArea.toDouble(),
                                        textDegrees.toDouble(),
                                        chosenOption
                                    )*/
                                },
                                enabled = isButtonEnabled,
                                colors = ButtonColors(
                                    containerColor = buttonColor, // uses buttonColor
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.Gray,
                                    disabledContentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp, end = 50.dp)
                            ) {
                                Text(text = "Beregn estimert energi")
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text("Output:")
                            Text(uiState.dailyDataList.toString())
                        }
                    }
                )
             */
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FinanceScreenPreview() {
    FinanceScreen(navController = rememberNavController(), viewModel = FinanceViewModel())
}
