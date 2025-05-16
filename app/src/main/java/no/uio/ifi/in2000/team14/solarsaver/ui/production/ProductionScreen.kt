package no.uio.ifi.in2000.team14.solarsaver.ui.production

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.ResultsViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomSnackBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationDialog
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.LoadingScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.MiniMapComposable
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.ProductionCard
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.appBarHeight
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.isOnline
import kotlin.math.roundToInt

// Composable for the production screen within the result-screens
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductionScreen(
    navController: NavController,
    viewModel: ProductionScreenViewModel,
    resultsViewModel: ResultsViewModel? = null
) {

    val uiState by viewModel.productionUIState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Check internet-connection
    LaunchedEffect(Unit) {
        if (!isOnline(context)) {
            viewModel.setOnline(false)
            viewModel.setSnackBarMessage("Ingen internett-tilkobling. Vennligst sjekk forbindelsen din")
        }
    }

    // Launches the snackBarMessage if it is not null on recomposition
    LaunchedEffect(uiState.snackBarMessage) {
        uiState.snackBarMessage?.let {
            coroutineScope.launch {
                snackBarHostState.showSnackbar(it)
                viewModel.clearSnackBarMessage()
            }
        }
    }

    // logic for info/help button
    if (uiState.showDialog) {
        InformationDialog(
            onDismiss = { viewModel.hideDialog() }, InformationCardList(
                informationList = listOf(
                    listOf(
                        "Hva er denne skjermen til?",
                        null,
                        "Her kan du se et estimat for hvor mye strøm som kan produseres i løpet av ett år.  Merk at disse kun er estimater basert på gjennomsnitt, som betyr at verdiene kan variere fra år til år."
                    ), listOf(
                        "Netto innstråling per panel?",
                        null,
                        "Under ideelle forhold, er dette tallet et estimat på hvor mange kilowattimer med innstråling hvert panel vil bli truffet med i løpet av en måned.\n\nPanelene har ikke 100% effektivitet, og kan derfor ikke ta imot all denne strømmen.  Ulike paneltyper kan ta imot ulike mengder stråling, men de tar ofte ikke imot mer enn 30-40% av strålingen."
                    ), listOf(
                        "Hvor mange paneler kan jeg ha på taket mitt?",
                        null,
                        "Hvert standard panel er på ca. 1,6 kvadratmeter, og tallet du ser er maks antall paneler du kan ha plass til på ditt tak, gitt takarealet ditt og optimale forhold.  Avhengig av takets fasong kan det reelle tallet være lavere.\n\nTa kontakt med en lokal installatør av solceller eller bruk solkart.no for nærmere informasjon om installasjon av paneler og assosierte kostnader."
                    ), listOf(
                        "Hva betyr 'Virkningsgrad'?",
                        null,
                        "Virkningsgrad er basert på retningen på taket du valgte da du la inn informasjonen, sammen med arealet og vinkelen på taket.  Generelt anbefales det å ha solceller på et tak vendt mot sør, men dersom du har et hus med øst/vest-vinklet tak, er vest et bedre alternativ."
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
                scrolledContainerColor = topBarColor,
                navigationIconContentColor = Color.Black,
                titleContentColor = Color.Black,
                actionIconContentColor = Color.Black,
                containerColor = topBarColor
            ),
            // puts icon button on right side
            actions = {
                IconButton(onClick = { viewModel.showDialog() }) {
                    Icon(
                        imageVector = Icons.Outlined.Info, contentDescription = "Informasjon"
                    )
                }
            })
    }, snackbarHost = { CustomSnackBar(snackBarHostState = snackBarHostState) }, bottomBar = {
        CustomBottomAppBar(
            listOf(
                Triple(
                    "",
                    { Icon(painterResource(R.drawable.results), "Results") },
                    { navController.navigate(no.uio.ifi.in2000.team14.solarsaver.ProductionScreen) }),
                Triple(
                    "",
                    { Icon(painterResource(R.drawable.finance), "Finance") },
                    { navController.navigate(no.uio.ifi.in2000.team14.solarsaver.FinanceScreen) }),
                Triple(
                    "",
                    { Icon(painterResource(R.drawable.weather), "Weather") },
                    { navController.navigate(WeatherScreen) })
            ), 0
        )
    }) { innerPadding ->

        if (uiState.expectedPowerProduction == 0.0) LoadingScreen()
        else if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) ProductionScreenLandscape(
            viewModel,
            uiState,
            innerPadding
        )
        else ProductionScreenPortrait(viewModel, uiState, innerPadding)

    }
}

// For larger devices/screens
@Composable
fun ProductionScreenLandscape(
    viewModel: ProductionScreenViewModel, uiState: ProductionUIState, innerPadding: PaddingValues
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth(0.45f)
                .fillMaxHeight(0.95f)
                .clip(RoundedCornerShape(percent = 2))
        ) {

            MiniMapComposable(
                lat = uiState.latitude,
                lon = uiState.longitude,
                zoom = uiState.zoom,
                zoomIn = { viewModel.zoomIn() },
                zoomOut = { viewModel.zoomOut() })
        }

        LazyVerticalGrid(
            modifier = Modifier.fillMaxWidth(0.9f),
            columns = GridCells.Fixed(2),
        ) {
            item {
                ProductionCard(
                    "Årlig produksjon", "${uiState.expectedPowerProduction.roundToInt()}", "kWh"
                )
            }
            item {
                ProductionCard(
                    "Netto innstråling per panel", "${uiState.perPanel}", "kWh/panel/måned"
                )
            }
            item {
                ProductionCard("Antall paneler", "${uiState.numPanels}", null)
            }
            item {
                ProductionCard("Virkningsgrad", uiState.affectDegree.degree, null)
            }
        }
    }
}

// For smaller devices/screens
@Composable
fun ProductionScreenPortrait(
    viewModel: ProductionScreenViewModel, uiState: ProductionUIState, innerPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.3f)
                .clip(RoundedCornerShape(percent = 2))
                .padding(top = 20.dp)
        ) {

            MiniMapComposable(
                lat = uiState.latitude,
                lon = uiState.longitude,
                zoom = uiState.zoom,
                zoomIn = { viewModel.zoomIn() },
                zoomOut = { viewModel.zoomOut() })
        }

        LazyVerticalGrid(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 50.dp),
            columns = GridCells.Fixed(2),
        ) {
            item {
                ProductionCard(
                    "Årlig produksjon", "${uiState.expectedPowerProduction.roundToInt()}", "kWh"
                )
            }
            item {
                ProductionCard(
                    "Netto innstråling per panel", "${uiState.perPanel}", "kWh/panel/måned"
                )
            }
            item {
                ProductionCard("Antall paneler", "${uiState.numPanels}", null)
            }
            item {
                ProductionCard("Virkningsgrad", uiState.affectDegree.degree, null)
            }
        }
    }
}


@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    ProductionScreen(
        navController = rememberNavController(), viewModel = ProductionScreenViewModel()
    )
}
