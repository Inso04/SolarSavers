package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.ResultsViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.LoadingScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.appBarHeight
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.isOnline
import kotlin.math.roundToInt

// Composable for the finance-screen within the result-screens
@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    navController: NavController,
    viewModel: FinanceViewModel,
    resultsViewModel: ResultsViewModel? = null
) {
    val uiState by viewModel.financeUIState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Check internet-connection
    LaunchedEffect(Unit){
        if (!isOnline(context)){
            viewModel.setOnline(false)
            viewModel.setSnackbarMessage("Ingen internett-tilkobling. Vennligst sjekk forbindelsen din")
        }
    }

    // Display snackbar-message
    LaunchedEffect(uiState.snackBarMessage) {
        uiState.snackBarMessage?.let {
            scope.launch {
                snackBarHostState.showSnackbar(it)
                viewModel.setSnackbarMessage(null)
            }
        }
    }

    val gapIncrement = 15
    // Screen-size-value
    val isLandscape =
        LocalContext.current.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (uiState.showDialog) {
        Information(
            onDismiss = { viewModel.hideDialog() }, infocardList = InformationCardList(
                informationList = listOf(
                    listOf(
                        "Finans",
                        R.drawable.finance,
                        "Denne skjermen tar for seg finans og estimert besparelse. SolarSaver regner ut estimert besparelse per mnd og Enovastøtte automatisk, men du må selv legge inn estimert forbruk for å se strømstøtte."
                    ), listOf(
                        "Hva er estimert besparelse?",
                        null,
                        "Estimert besparelse tar den estimerte produksjonen av solcellenes kWh, og ganger dette med dagens strømpris. Merk at det antas at alt av egenprodusert strøm brukes opp for at dette tallet skal være realistisk. Besparelse kan også variere fra dag til dag, ettersom det baseres på dagens strømpris."
                    ), listOf(
                        "Hva er strømstøtte?",
                        R.drawable.logo_regjeringen,
                        "Ved å skrive inn estimert forbruk per måned, vil SolarSaver kunne regne ut hvor mye du får i strømstøtte per måned, fra staten. Dette tallet er uavhengig av produksjonen og må derfor tastes inn manuelt.\n\nDu kan lese mer på: https://www.regjeringen.no/no/tema/energi/regjeringens-stromtiltak/id2900232/?expand=factbox2900261"
                    ), listOf(
                        "Hva er Enovastøtte?",
                        R.drawable.logo_enova, // LEGG TIL BILDE AV HJELP-IKONET,
                        "Enovastøtte er noe som gis til folk som ønsker å være mer miljøvennlig. Støtte for solpanel kan aldri overstige kr 32 500. Man får dekket inntil kr 7 500 for installasjon av panelene. Etter dette avhenger videre støtte av hvor mye kapasitet anlegget har.\n" + "\n" + "Du kan lese mer på: https://www.enova.no/privat/alle-energitiltak/solenergi/solcelleanlegg/"
                    )
                )
            )
        )
    }


    Scaffold(topBar = {
        CenterAlignedTopAppBar(
            modifier = Modifier
                .fillMaxWidth()
                .height(appBarHeight()),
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
                actionIconContentColor = Color.White,
                containerColor = topBarColor  //uses topBarColor
            ),
            actions = {
                IconButton(onClick = { viewModel.showDialog() }) {
                    Icon(
                        imageVector = Icons.Outlined.Info, contentDescription = "Informasjon"
                    )
                }
            })
    }, snackbarHost = { CustomSnackbar(snackBarHostState) },
        bottomBar = {
        CustomBottomAppBar(
            listOf(
                Triple(
                    "",
                    { Icon(painterResource(R.drawable.results), "Results") },
                    { navController.navigate(ProductionScreen) }),
                Triple(
                    "",
                    { Icon(painterResource(R.drawable.finance), "Finance") },
                    { navController.navigate(no.uio.ifi.in2000.team14.solarsaver.FinanceScreen) }),
                Triple(
                    "",
                    { Icon(painterResource(R.drawable.weather), "Weather") },
                    { navController.navigate(WeatherScreen) })
            ), 1
        )
    }) { innerPadding ->

        if (!uiState.finished || !uiState.hasInternet) {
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
                    modifier = Modifier.padding(
                        top = gapIncrement.dp, end = gapIncrement.dp
                    ), elevation = CardDefaults.cardElevation(5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(.5f)
                            .padding(
                                top = 15.dp, bottom = 15.dp
                            ), horizontalAlignment = Alignment.CenterHorizontally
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                item {
                    OutlinedTextField(
                        value = uiState.power,
                        onValueChange = {
                            if (it.isDigitsOnly()) {
                                viewModel.setPower(it)
                                viewModel.calculateGovernmentalSupport()
                            }
                        },
                        label = { Text(text = "Estimert forbruk/mnd") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.padding(bottom = gapIncrement.dp)
                    )
                }
                if (isLandscape) {
                    item {
                        LazyRow {
                            item {
                                FinanceCard(
                                    "Estimert besparelse per mnd",
                                    uiState.savingsPerMonth.roundToInt(),
                                    true
                                )
                            }
                            item {
                                FinanceCard(
                                    "Månedlig strømstøtte",
                                    uiState.governmentalSupport.roundToInt(),
                                    true
                                )
                            }
                            item {
                                FinanceCard("Enovastøtte", uiState.enovaSupport, true)
                            }
                        }

                    }
                } else {
                    item {
                        FinanceCard(
                            "Estimert besparelse per mnd",
                            uiState.savingsPerMonth.roundToInt(),
                            false
                        )
                    }
                    item {
                        FinanceCard(
                            "Månedlig strømstøtte", uiState.governmentalSupport.roundToInt(), false
                        )
                    }
                    item {
                        FinanceCard("Enovastøtte", uiState.enovaSupport, false)
                    }
                }
            }
        }
    }
}

@Composable
fun FinanceCard(description: String, amount: Int, isLandscape: Boolean) {
    Card(
        modifier = if (isLandscape) Modifier.padding(8.dp)
        else Modifier
            .fillMaxWidth(0.8f)
            .padding(10.dp),
        elevation = CardDefaults.cardElevation(5.dp)
    ) {
        Column(
            modifier = if (isLandscape) Modifier.padding(vertical = 8.dp) else Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = description,
                textAlign = TextAlign.Center,
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (amount >= 0) amount.toString() else "-",
                textAlign = TextAlign.Center,
                fontSize = 36.sp
            )
            Text(
                text = "kr", textAlign = TextAlign.Center, fontSize = 28.sp
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FinanceScreenPreview() {
    FinanceScreen(navController = rememberNavController(), viewModel = FinanceViewModel())
}
