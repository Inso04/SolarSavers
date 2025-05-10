package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.ResultsViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.LoadingScreen
import kotlin.math.roundToInt

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    navController: NavController,
    viewModel: FinanceViewModel,
    resultsViewModel: ResultsViewModel? = null
) {
    val uiState by viewModel.financeUIState.collectAsState()
    val scrollState = rememberScrollState()

    var power by remember { mutableStateOf(value = "") }
    var showDialog by remember { mutableStateOf(false) }  // Used for the "Informasjon" button

    // Check if inputs are empty
    val isButtonEnabled by remember {
        derivedStateOf {
            power.isNotEmpty()
        }
    }

    val gapIncrement = 10

    if (showDialog) {
        Information(
            onDismiss = { showDialog = false },
            infocardList = InformationCardList(
                informationList = listOf(
                    listOf(
                        "Finans",
                        R.drawable.finance,  // FIKS LOGO SENERE
                        "Denne skjermen tar for seg finans og estimert besparelse. SolarSaver regner ut estimert besparelse per mnd og Enovastøtte automatisk, men du må selv legge inn estimert forbruk for å se strømstøtte."
                    ),
                    listOf(
                        "Hva er estimert besparelse?",
                        null,
                        "Estimert besparlse tar den estimerte produksjonen og ganger dette med dagens strømpris. Merk at det antas at alt av egenprodusert strøm brukes opp for at dette tallet skal være realistisk. Besparelse kan også variere fra dag til dag, ettersom det baseres på dagens strømpris."
                    ),
                    listOf(
                        "Hva er strømstøtte?",
                        R.drawable.logo_regjeringen,
                        "Ved å skrive inn estimert forbruk per måned, vil SolarSaver kunne regne ut hvor mye du får i strømstøtte per måned, fra staten. Dette tallet er uavhengig av produksjonen og må derfor tastes inn manuelt.\n\nDu kan lese mer på: https://www.regjeringen.no/no/tema/energi/regjeringens-stromtiltak/id2900232/?expand=factbox2900261"
                    ),
                    listOf(
                        "Hva er Enovastøtte?",
                        R.drawable.logo_enova, // LEGG TIL BILDE AV HJELP-IKONET,
                        "Enovastøtte er noe som gis til folk som ønsker å være mer miljøvennlig. Støtte for solpanel kan aldri overstige kr 32 500. Man får dekket inntil kr 7 500 for installasjon av panelene. Etter dette avhenger videre støtte av hvor mye kapasitet anlegget har.\n" +
                                "\n" +
                                "Du kan lese mer på: https://www.enova.no/privat/alle-energitiltak/solenergi/solcelleanlegg/"
                    )
                )
            )
        )
    }


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate(LocationScreen(false))
                        resultsViewModel?.resetUIStates()

                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            tint = Color.Black,
                            contentDescription = "Home"
                        )
                    }
                },
                title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
                colors = TopAppBarColors(
                    scrolledContainerColor = topBarColor, //uses topBarColor
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.Black,
                    containerColor = topBarColor  //uses topBarColor
                ),
                actions = {
                    IconButton(onClick = { showDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Informasjon"
                        )
                    }
                }
            )
        },
        bottomBar = {
            CustomBottomAppBar(
                listOf(
                    Triple(
                        "Results",
                        { Icon(painterResource(R.drawable.results), "Results") },
                        { navController.navigate(ProductionScreen) }
                    ),
                    Triple(
                        "Finance",
                        { Icon(painterResource(R.drawable.finance), "Finance") },
                        { navController.navigate(no.uio.ifi.in2000.team14.solarsaver.FinanceScreen) }
                    ),
                    Triple(
                        "Weather",
                        { Icon(painterResource(R.drawable.weather), "Weather") },
                        { navController.navigate(WeatherScreen) }
                    )
                ), 1
            )
        },
        content = { innerPadding ->

            if (!uiState.finished) {
                LoadingScreen()

            } else if (uiState.internationalPointer) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Spacer(modifier = Modifier.height(50.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(.9f),
                        elevation = CardDefaults.cardElevation(5.dp)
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
                                text = "Denne skjermen er ikke tilgjengelig fordi adressen er utenfor Norge",
                                textAlign = TextAlign.Center,
                                fontSize = TextUnit(20F, TextUnitType.Sp)
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding)
                        .padding(8.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    OutlinedTextField(
                        value = power,
                        onValueChange = { if (it.isDigitsOnly()) power = it },
                        label = { Text(text = "Estimert forbruk/mnd") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.padding(bottom = gapIncrement.dp)
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(.9f),
                        elevation = CardDefaults.cardElevation(5.dp)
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
                                text = uiState.savingsPerMonth.roundToInt().toString(),
                                textAlign = TextAlign.Center,
                                //fontWeight = FontWeight.Bold,
                                fontSize = TextUnit(46F, TextUnitType.Sp)
                            )
                            Text(
                                text = "kr",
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
                            ),
                            elevation = CardDefaults.cardElevation(5.dp)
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
                                    text = "Strømstøtte",
                                    textAlign = TextAlign.Center,
                                    //fontWeight = FontWeight.Bold,
                                    fontSize = TextUnit(20F, TextUnitType.Sp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = (uiState.governmentalSupport.roundToInt()).toString(),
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
                            ),
                            elevation = CardDefaults.cardElevation(5.dp)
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
                                    text = uiState.enovaSupport.toString(),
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
                    Button(
                        onClick = {
                            viewModel.calculateGovernmentalSupport(
                                estimatedPowerConsumption = power.toInt()
                            )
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
                }
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FinanceScreenPreview() {
    FinanceScreen(navController = rememberNavController(), viewModel = FinanceViewModel())
}
