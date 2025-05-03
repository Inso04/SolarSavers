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
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.MapIconButton
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.mapStyle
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
                    IconButton(onClick = { viewModel.showDialog() }) {
                        Icon(
                            imageVector = Icons.Outlined.Info, contentDescription = "Informasjon"
                        )
                    }
                    IconButton(onClick = { viewModel.onFavorited() }) {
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
                })
        },
        bottomBar = {
            CustomBottomAppBar(
                listOf(
                    Triple(
                        "Kart",
                        {
                            Icon(
                                painterResource(R.drawable.kart2), "Kart", tint = Color.Unspecified
                            )
                        },
                        { navController.navigate(no.uio.ifi.in2000.team14.solarsaver.LocationScreen) }),
                    Triple("Favoritter", {
                        Icon(
                            painterResource(R.drawable.favoritter), "Favoritter", tint = Color.Red
                        )
                    }, { navController.navigate(FavoriteScreen) })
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
                Information(
                    onDismiss = { viewModel.hideDialog() }, InformationCardList(
                        informationList = listOf(
                            listOf(
                                "Hva er denne skjermen til?",
                                null,
                                "På denne skjermen kan du finne en lokasjon som du ønsker å legge til i favoritter eller å direkte undersøke resultatene solcellepaneler kan produsere her.\n\nTrykk deg videre gjennom kortene for å lese en forklaring av hva som kan gjøres på skjermen."
                            ),
                            listOf(
                                "Hvordan søke opp en addresse?",
                                null,
                                "Dersom du har en spesifikk addresse du vil undersøke, er det bare å skrive inn gatenavn og nummer i tekst-feltet merket med 'Addresse' øverst på skjermen. Det vil da komme opp en markør.\n\nDet går også an å trykke på kartet for å velge en lokasjon. Da vil markøren flyttes til eller dukke opp der du trykket. Markøren kan også dras på for å flytte den nøyaktig der sollcellene skal være."
                            ),
                            listOf(
                                "Hvordan navigere herfra?",
                                null,
                                "Hvis du har lagt inn stedet du vil undersøke, trykk på 'Ferdig' nederst på skjermen. Om du vil legge det markerte stedet til i favoritter, trykk på hjertet øverst til høyre på skjermen så det er rødt.\n\nHvis du vil se en oversikt over eksisterende favoritter og undersøke disse, trykk på hjertet nederst til høyre på skjermen."
                            ),
                            listOf(
                                "Hvordan interagere med kartet?",
                                null,
                                "Du kan bevege kartet ved å dra på det. Pass på at om du drar på lokasjonsmarkøren beveger du den og ikke kartet.\nDu kan zoome ved knappene nederst til høyre eller ved å knipe på kartet."
                            )
                        )
                    )
                )
            }
            LocationScreenMap(
                state, viewModel, navController, keyboardController
            )
        }
    }
}

@Composable
fun LocationScreenMap(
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
