package no.uio.ifi.in2000.team14.solarsaver.ui.weather

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.ResultsViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomSnackBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationDialog
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.LoadingScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.appBarHeight
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.isOnline

// Composable for weather-screen within the result-screens
@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    navController: NavController,
    viewModel: WeatherViewModel,
    resultsViewModel: ResultsViewModel? = null
) {

    val state by viewModel.weatherUIState.collectAsState()
    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val snackBarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Check internet-connection
    LaunchedEffect(Unit) {
        if (!isOnline(context)) {
            viewModel.setOnline(false)
            viewModel.setSnackBarMessage("Ingen internett-tilkobling. Vennligst sjekk forbindelsen din")
        }
    }
    // Display snackBarMessage
    LaunchedEffect(state.snackBarMessage) {
        state.snackBarMessage?.let {
            scope.launch {
                snackBarHostState.showSnackbar(it)
                viewModel.setSnackBarMessage(null)
            }
        }
    }

    if (state.showDialog) {
        InformationDialog(
            onDismiss = { viewModel.hideDialog() }, InformationCardList(
                informationList = listOf(
                    listOf(
                        "Hva er denne skjermen til?",
                        null,
                        "Vær og klima spiller en stor rolle når det kommer til effekten av solceller. \n\n" + "Ved hjelp av METs værdata, henter vi derfor ut de mest relevante værvariablene for valgt lokasjon. " + "Disse brukes videre i beregningen av solcellenes effekt på ditt tak. \n\nDenne skjermen er til for at du" + " skal kunne få en oversikt over disse variablene, og hvordan de potensielt kan være med på å bestemme effekten av eventuelle solcellepaneler.  "

                    ),
                    listOf(
                        "Verdier",
                        null,
                        "Foruten temperatur, så vil verdien for en gitt variabel vises som henholdsvis 'lav', 'middels' eller 'høy'.\n\n" + "For skydekke og snø, så vil en lav verdi være optimalt. \n\n" + "For solstråling, så vil en høy verdi være optimalt. \n\n" + "For temperatur, så vil alt mellom -10°C og 10°C være optimalt."
                    ),
                    listOf(
                        "Skydekke",
                        R.drawable.clouds,
                        "Skydekke handler om hvor mye skydekke et område har i gjennomsnitt, i løpet av en lenger periode. \n\n" + "Skyer har en relativt lav påvirkning på solceller - men en skyfri himmel vil alltid" + " være å foretrekke ovenfor en overskyet himmel. \n\nForskjellene på skydekke innad i Norge er generelt veldig lave, så de fleste områder" + " vil ha en normal måling av skydekke."
                    ),
                    listOf(
                        "Solstråling",
                        R.drawable.radiation,
                        "Solstråling handler om hvor mye solstråling som faktisk treffer et gitt område. \n\n" + "Dette måles som oftest i Kilowatt-timer (kw/h), og er den absolutt viktigste variabelen av de alle. \n\n" + "Jo lenger sør en bor, desto mer solstråling vil komme frem. Jo mer solstråling som kommer frem, desto" + " mer energi kan et solcellepanel ta utnytte av. "

                    ),
                    listOf(
                        "Snø",
                        R.drawable.snow,
                        "Snø baserer seg på mengden snø som ligger på bakkenivå. \n\nGenerelt så vil ikke snø som nedbør være en påvirkningsfaktor " + "for solcellene, men et tykt lag snø som legger seg oppå solcellepanelene vil kunne redusere effektiviteten. \n\n" + "Disse snø-verdiene er som regel høyere desto lenger nord man befinner seg."
                    ),
                    listOf(
                        "Temperatur",
                        R.drawable.temperature,
                        "Temperatur vil kun ha en negativ påvirkning på solceller dersom gradene overstiger 25°C eller " + "synker under -40°C. \n\nDet er faktisk slik at solcellene er mest effektive når det er kaldt, noe som gjør " + "at Norge er et effektivt solcelle-land, selv på vinteren! "
                    ),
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
                scrolledContainerColor = topBarColor,
                navigationIconContentColor = Color.Black,
                titleContentColor = Color.Black,
                actionIconContentColor = Color.Black,
                containerColor = topBarColor
            ),
            actions = {
                IconButton(onClick = { viewModel.showDialog() }) {
                    Icon(
                        imageVector = Icons.Outlined.Info, contentDescription = "Informasjon"
                    )
                }
            })
    }, snackbarHost = { CustomSnackBar(snackBarHostState) }, bottomBar = {
        CustomBottomAppBar(
            listOf(
                Triple(
                    "",
                    { Icon(painterResource(R.drawable.results), "Results") },
                    { navController.navigate(ProductionScreen) }), Triple(
                    "",
                    { Icon(painterResource(R.drawable.finance), "Finance") },
                    { navController.navigate(FinanceScreen) }), Triple(
                    "",
                    { Icon(painterResource(R.drawable.weather), "Weather") },
                    { navController.navigate(WeatherScreen) })
            ), 2
        )
    }) { innerPadding ->

        if (state.radiation == 0.0) {
            LoadingScreen()
        } else {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .padding(horizontal = 15.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Gjennomsnittlige værvariabler for din lokasjon i løpet av et år",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                        bottom = if (isLandscape) 10.dp else 20.dp,
                        top = if (isLandscape) 10.dp else 20.dp
                    )
                )
                HorizontalDivider(
                    modifier = Modifier.padding(bottom = 0.dp)
                )
                val weatherCardHeight = if (isLandscape) 75 else 92
                LazyColumn(
                    modifier = Modifier.padding(0.dp)
                ) {
                    item {
                        WeatherCard(
                            R.drawable.clouds,
                            "Skydekke",
                            viewModel.calculateCloudLevel(),
                            weatherCardHeight,
                            1f
                        )
                    }
                    item {
                        HorizontalDivider(modifier = Modifier.height(5.dp))
                    }
                    item {
                        WeatherCard(
                            R.drawable.radiation,
                            "Solstråling",
                            viewModel.calculateRadiationLevel(),
                            weatherCardHeight,
                            1f
                        )
                    }
                    item {
                        HorizontalDivider(modifier = Modifier.height(5.dp))
                    }
                    item {
                        WeatherCard(
                            R.drawable.snow,
                            "Snø",
                            viewModel.calculateSnowLevel(),
                            weatherCardHeight,
                            1f
                        )
                    }
                    item {
                        HorizontalDivider(modifier = Modifier.height(5.dp))
                    }
                    item {
                        WeatherCard(
                            R.drawable.temperature,
                            "Temperatur",
                            "${String.format("%.1f", state.temperature)} °C",
                            weatherCardHeight,
                            0.7f
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherCard(
    painter: Int, headline: String, value: String, hgt: Int, wdt: Float
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(0.4f)
        ) {
            Text(
                text = headline,
                textAlign = TextAlign.Justify,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Image(
                modifier = Modifier
                    .fillMaxWidth(wdt)
                    .padding(horizontal = 8.dp)
                    .height(hgt.dp),
                painter = painterResource(painter),
                contentDescription = null,
                contentScale = ContentScale.Fit
            )
        }
        Text(
            text = value,
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.3f)
        )
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WeatherScreenPreview() {
    WeatherScreen(navController = rememberNavController(), viewModel = WeatherViewModel())
}