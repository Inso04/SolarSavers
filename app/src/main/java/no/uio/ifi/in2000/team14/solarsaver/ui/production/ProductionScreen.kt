package no.uio.ifi.in2000.team14.solarsaver.ui.production

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.datascreen.DataViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationUIState
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.MapIconButton
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.ProductionCard
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.Style
import org.ramani.compose.CameraPosition
import org.ramani.compose.MapLibre
import org.ramani.compose.MapProperties
import org.ramani.compose.Symbol
import org.ramani.compose.UiSettings
import kotlin.math.roundToInt

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductionScreen(
    navController: NavController,
    viewModel: ProductionScreenViewModel,
    modifier: Modifier = Modifier
) {

    val uiState by viewModel.productionUIState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()


    // Launches the snackBarMessage if it is not null on recomposition
    LaunchedEffect(uiState.snackBarMessage) {
        uiState.snackBarMessage?.let {
            coroutineScope.launch {
                snackBarHostState.showSnackbar(it)
                viewModel.clearSnackBarMessage()
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp),
                title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
                colors = TopAppBarColors(
                    scrolledContainerColor = topBarColor,
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.White,
                    containerColor = topBarColor
                ),
                // puts icon button on right side
                actions = {
                    IconButton(onClick = {viewModel.showDialog()}) {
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
                        { navController.navigate(no.uio.ifi.in2000.team14.solarsaver.ProductionScreen) } // Change to Result-screen when available
                    ),
                    Triple(
                        "Finance",
                        { Icon(painterResource(R.drawable.finance), "Finance") },
                        { navController.navigate(FinanceScreen) } // Change to Finance-screen when available
                    ),
                    Triple(
                        "Weather",
                        { Icon(painterResource(R.drawable.weather), "Weather") },
                        { navController.navigate(WeatherScreen) }
                    )
                ), 0
            )
        },
        containerColor = Color(0xFFD0BCFF),
        snackbarHost = { CustomSnackbar(snackbarHostState = snackBarHostState) },

    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // logic for info/help button
            if (uiState.showDialog) {
                Information(onDismiss = { viewModel.hideDialog() })
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(.9f)
                    .height(200.dp)
                    .clip(shape = RoundedCornerShape(10.dp)),
            ) {
                // TODO: Card is here as replacement for MapLibre in preview
//                Card(
//                    modifier = Modifier.fillMaxSize()
//                ) {
//                    Text("Ayooooo")
//                }
                val coordinate = LatLng(uiState.latitude, uiState.longitude)
                MapLibre(
                    modifier = Modifier.fillMaxSize(),
                    cameraPosition = CameraPosition(target = coordinate, zoom = uiState.zoom),
                    styleBuilder = Style.Builder()
                        .fromUri("https://api.maptiler.com/maps/basic-v2/style.json?key=D9c6YaVwQPc9K4edMDf1"),
                    properties = MapProperties(
                        maxPitch = 0.0,
                        minZoom = LocationUIState().cameraPosition.zoom
                    ),
                    uiSettings = UiSettings(
                        isLogoEnabled = false,
                        isAttributionEnabled = false,
                        rotateGesturesEnabled = false,
                        scrollGesturesEnabled = false,
                        zoomGesturesEnabled = false,
                    )
                ) {
                    Symbol(
                        center = coordinate
                    )
                }
                Column (
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Bottom
                ){
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ){
                        Column(
                            modifier = Modifier.padding(3.dp),
                        ) {
                            MapIconButton(
                                onClick = { viewModel.zoomIn() }
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = "zoom inn",
                                    tint = Color.White
                                )
                            }
                            MapIconButton(
                                onClick = { viewModel.zoomOut() }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.remove_24px),
                                    contentDescription = "zoom ut",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.padding(10.dp))

            LazyVerticalGrid(
                modifier = Modifier.fillMaxWidth(),
                columns = GridCells.Fixed(2),
            ) {
                item {
                    ProductionCard("Årlig produksjon", "${(uiState.expectedPowerProduction*12).roundToInt()}", "kWh")
                }
                item {
                    ProductionCard("Virkningsgrad", uiState.affectDegree.navn, null)
                }
                item {
                    ProductionCard("Antall paneler", "${uiState.numPanels}", null)
                }
                item {
                    ProductionCard("Netto strøm per panel", "${uiState.perPanel}", "kWh/p/m")
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    ProductionScreen(navController = rememberNavController(), viewModel = ProductionScreenViewModel())
}
