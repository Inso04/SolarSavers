package no.uio.ifi.in2000.team14.solarsaver.ui.location

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.DataScreen
import no.uio.ifi.in2000.team14.solarsaver.FavoriteScreen
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.MapIconButton
import org.maplibre.android.maps.Style
import org.ramani.compose.MapLibre
import org.ramani.compose.MapProperties
import org.ramani.compose.Symbol
import org.ramani.compose.UiSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen(navController: NavController, viewModel: LocationScreenViewModel) {

    val state by viewModel.locationUIState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(state.snackBarMessage) {
        state.snackBarMessage?.let {
            coroutineScope.launch {
                snackBarHostState.showSnackbar(it)
                viewModel.clearSnackBarMessage()
            }
        }
    }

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
                // puts icon button on right side
                actions = {
                    IconButton(onClick = {viewModel.showDialog()}) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Informasjon"
                        )
                    }
                    IconButton(onClick = {viewModel.onFavorited()}) {
                        if (!state.isFavorited) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                tint = Color.White,
                                contentDescription = "Favorisering"
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                tint = Color.Red,
                                contentDescription = "Favorisert"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            CustomBottomAppBar(
                listOf(
                    Triple(
                        "Kart",
                        { Icon(painterResource(R.drawable.kart2), "Kart") },
                        { navController.navigate(no.uio.ifi.in2000.team14.solarsaver.LocationScreen) }
                    ),
                    Triple(
                        "Favoritter",
                        { Icon(painterResource(R.drawable.favoritter), "Favoritter") },
                        { navController.navigate(FavoriteScreen) }
                    )
                ), 0
            )
        },
        snackbarHost = { CustomSnackbar(snackbarHostState = snackBarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // logic for info/help button
            if (state.showDialog) {
                Information(onDismiss = { viewModel.hideDialog() })
            }
            MapLibre(
                state, viewModel, navController, keyboardController
            )
        }
    }
}

@Composable
fun MapLibre(
    state: LocationUIState,
    viewModel: LocationScreenViewModel,
    navController: NavController,
    keyboardController: SoftwareKeyboardController?,
) {
    // Box containing map and the overlaying content
    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        MapLibre(
            modifier = Modifier.fillMaxSize(),
            onMapClick = {
                viewModel.onCoordinateChange(it)
            },
            cameraPosition = state.cameraPosition,
            styleBuilder = Style.Builder()
                .fromUri("https://api.maptiler.com/maps/basic-v2/style.json?key=D9c6YaVwQPc9K4edMDf1"),
            properties = MapProperties(
                maxPitch = 0.0, minZoom = LocationUIState().cameraPosition.zoom
            ),
            uiSettings = UiSettings(
                isLogoEnabled = false, isAttributionEnabled = false, rotateGesturesEnabled = false
            )
        ) {
            val coordinate = state.coordinate
            coordinate?.let {
                Symbol(
                    center = coordinate, isDraggable = true, onDragFinished = { newCenter ->
                        viewModel.onCoordinateChange(newCenter)
                    }

                )
            }
        }
        // Column containing the content on top of the map.
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            TextField(
                value = state.address,
                onValueChange = { viewModel.onAddressChange(it) },
                label = { Text(text = "Adresse") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(top = 10.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide(); viewModel.onAddressCommitted() }),
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End
                ) {
                    //Column(
                    //modifier = Modifier.padding(end = 7.dp), horizontalAlignment = Alignment.End
                    //) {

                    MapIconButton(
                        onClick = { viewModel.zoomOut() },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(45.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.remove_24px),
                            contentDescription = "zoom ut",
                            tint = Color.White
                        )
                    }
                    MapIconButton(
                        onClick = { viewModel.zoomIn() },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(45.dp)
                    ) {
                        Icon(
                            Icons.Filled.Add, contentDescription = "zoom inn", tint = Color.White
                        )
                    }
                    //}
                }
                Button(
                    onClick = {
                        navController.navigate(
                            DataScreen(
                                state.coordinate!!.latitude,
                                state.coordinate.longitude,
                                state.address,
                                state.isFavorited
                            )
                        )
                    },
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .fillMaxWidth(0.9f)
                        .height(60.dp),
                    colors = ButtonColors(
                        containerColor = buttonColor,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray.copy(alpha = 0.5f),
                        disabledContentColor = Color.Black.copy(alpha = 0.5f),
                    ),
                    enabled = state.hasLocation
                ) {
                    Text("Ferdig")
                }
            }
        }
    }
}
