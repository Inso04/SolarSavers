package no.uio.ifi.in2000.team14.solarsaver.ui.location

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.ZoomButton
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.appBarHeight
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.isOnline
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.mapStyle
import org.ramani.compose.MapLibre
import org.ramani.compose.MapProperties
import org.ramani.compose.Symbol
import org.ramani.compose.UiSettings
import kotlin.reflect.jvm.internal.impl.descriptors.Visibilities.Local

// Composable for the Map / LocationScreen where users can choose their location
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen(navController: NavController, viewModel: LocationScreenViewModel) {

    val state by viewModel.locationUIState.collectAsState()
    val favState = rememberSaveable { mutableStateOf(state.isFavorited) }

    val keyboardController = LocalSoftwareKeyboardController.current

    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Display snackbar-message
    LaunchedEffect(state.snackBarMessage) {
        state.snackBarMessage?.let {
            coroutineScope.launch {
                snackBarHostState.showSnackbar(it)
                viewModel.clearSnackBarMessage()
            }
        }
    }

    // Check for internet-connection
    LaunchedEffect(Unit){
        if (!isOnline(context)){
            viewModel.setOnline(false)
            viewModel.setSnackBarMessage("Ingen internett-tilkobling. Vennligst sjekk forbindelsen din")
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(appBarHeight()),
                title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
                colors = TopAppBarColors(
                    scrolledContainerColor = topBarColor, //uses topBarColor
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.Black,
                    containerColor = topBarColor  //uses topBarColor
                ),
                // puts icon button on right side
                actions = {
                    IconButton(onClick = { viewModel.showDialog() }) {
                        Icon(
                            imageVector = Icons.Outlined.Info, contentDescription = "Informasjon"
                        )
                    }
                    IconButton(onClick = { favState.value = !favState.value }) {
                        if (!favState.value) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                tint = Color.Black,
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
                })
        },
        bottomBar = {
            CustomBottomAppBar(
                listOf(
                    Triple("", {
                        Icon(
                            painterResource(R.drawable.kart2), "Kart", tint = Color.Unspecified
                        )
                    }, { navController.navigate(LocationScreen(false)) }), Triple("", {
                        Icon(
                            painterResource(R.drawable.favoritter), "Favoritter", tint = Color.Red
                        )
                    }, { navController.navigate(FavoriteScreen) })
                ), 0
            )
        },
        snackbarHost = { CustomSnackbar(snackbarHostState = snackBarHostState) },
    ) { innerPadding ->
        // logic for info/help button
        if (state.showDialog) {
            Information(
                onDismiss = { viewModel.hideDialog() }, InformationCardList(
                    informationList = listOf(
                        listOf(
                            "Hva er denne skjermen til?",
                            null,
                            "Her velger du stedet du ønsker å undersøke solceller."
                        ), listOf(
                            "Hvordan søke opp en adresse?",
                            null,
                            "Skriv inn adresse i feltet øverst på skjermen eller finn stedet på kartet og trykk der. Dra på markøren for å finjustere."
                        ), listOf(
                            "Hvordan navigere herfra?",
                            null,
                            "Trykk på hjertet nederst til høyre for å se favoritter eller trykk på ferdig nederst på skjermen for å gå videre med valgt lokasjon."
                        ), listOf(
                            "Hvordan interagere med kartet?",
                            null,
                            "Dra på kartet for å bevege det, zoom ved å knipe eller knappene nederst til høyre."
                        )
                    )
                )
            )
        }
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            LocationScreenMap(
                state, viewModel, navController, keyboardController, favState.value
            )
        }
    }
}

// Composable for the actual map, using MapLibre
@Composable
fun LocationScreenMap(
    state: LocationUIState,
    viewModel: LocationScreenViewModel,
    navController: NavController,
    keyboardController: SoftwareKeyboardController?,
    isFavorited: Boolean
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
            styleBuilder = mapStyle,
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
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = if (LocalContext.current.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) Alignment.TopEnd else Alignment.TopCenter
        ) {
            TextField(
                value = state.address,
                onValueChange = { viewModel.onAddressChange(it) },
                label = { Text(text = "Adresse") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(if (LocalContext.current.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.4f else 0.9f)
                    .padding(top = 10.dp, end = 5.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide(); viewModel.onAddressCommitted() }),
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = if (LocalContext.current.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) Alignment.BottomEnd else Alignment.BottomCenter
        ) {
            Button(
                onClick = {
                    navController.navigate(
                        DataScreen(
                            state.coordinate!!.latitude,
                            state.coordinate.longitude,
                            state.address,
                            isFavorited
                        )
                    )
                }, modifier = Modifier
                    .padding(
                        bottom = 5.dp,
                        end = if (LocalContext.current.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 70.dp else 0.dp
                    )
                    .fillMaxWidth(if (LocalContext.current.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.2f else 0.5f)
                    .height(48.dp), colors = ButtonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.5f),
                    disabledContentColor = Color.Black.copy(alpha = 0.5f),
                ), enabled = state.hasLocation && state.hasInternet
            ) {
                Text("Ferdig")
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.99f)
                .fillMaxHeight(),
            contentAlignment = Alignment.BottomEnd
        ) {
            ZoomButton(onClickIn = { viewModel.zoomIn() }, onClickOut = { viewModel.zoomOut() })
        }
    }
}
