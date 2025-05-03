package no.uio.ifi.in2000.team14.solarsaver.ui.datascreen

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationUIState
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.DropDownMenu
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.MapIconButton
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.mapStyle
import org.maplibre.android.geometry.LatLng
import org.ramani.compose.CameraPosition
import org.ramani.compose.MapLibre
import org.ramani.compose.MapProperties
import org.ramani.compose.Symbol
import org.ramani.compose.UiSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataScreen(
    navController: NavController,
    viewModel: DataViewModel,
    modifier: Modifier = Modifier
) {

    var expanded: Boolean by remember { mutableStateOf(false) }

    val uiState by viewModel.dataUIState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // controller for closing keyboard
    val keyboardController = LocalSoftwareKeyboardController.current


    // Check if inputs are empty
    val isButtonEnabled by remember {
        derivedStateOf {
            uiState.roofArea.isNotBlank() && uiState.roofDegrees.isNotBlank()
        }
    }

    LaunchedEffect(uiState.jobFinished) {
        if (uiState.jobFinished) {
            navController.navigate(ProductionScreen)
            viewModel.updateJobFinished()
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

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(LocationScreen(uiState.isFavourited)) }) {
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
                    actionIconContentColor = Color.White,
                    containerColor = topBarColor
                ),
                // puts icon button on right side
                actions = {
                    IconButton(onClick = { viewModel.showDialog() }) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Informasjon"
                        )
                    }
                    IconButton(onClick = { viewModel.onFavorited() }) {
                        if (!uiState.isFavourited) {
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

            if (uiState.showNicknameDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.updateNicknameDialog() },
                    title = { Text("Velg kallenavn som vil vises i favoritter") },
                    text = {
                        Column {
                            if (uiState.errorMessage != null) {
                                Text(
                                    text = uiState.errorMessage.toString(),
                                    textAlign = TextAlign.Center
                                )
                            }
                            TextField(
                                value = uiState.nickname,
                                onValueChange = { viewModel.updateNickname(it) },
                                label = { Text("navn") }
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.onChangedNickname()
                            }
                        ) {
                            Text("Fullfør")
                        }
                    },
                    dismissButton = {
                        Button(onClick = { viewModel.updateNicknameDialog() }) {
                            Text("Avbryt")
                        }
                    }
                )
            }
            // logic for info/help button
            if (uiState.showDialog) {
                Information(
                    onDismiss = { viewModel.hideDialog() },
                    InformationCardList(
                        informationList = listOf(
                            listOf(
                                "Hva er denne skjermen til?",
                                null,
                                "Denne skjermen er avgjørende for å vite alt fra strømproduksjon til antall paneler mulig å plassere på taket.\n\n" +
                                        "Det er viktig at verdiene skrevet/valgt i de ulike feltene er så nøyaktig som mulig for å få en korrekt beregning videre i appen."
                            ),
                            listOf(
                                "Takareal",
                                null,
                                "Angir takets totale overfalteareal.\n\n" +
                                        "Detet hjelper deg med å beregne energieffektiviteten, materialbehov og andre relaterte beregninger. \n\n" +
                                        "Takarealet måles i kvadratmeter. Ta hensyn til taktes lengde og bredde."
                            ),
                            listOf(
                                "Takets vinkel",
                                null,
                                "Angir vinkelen på taktes helling. Denne vinkelen er avgjørende for beregninger som solpanelorientering og snølast."
                            ),
                            listOf(
                                "Takretning",
                                null,
                                "Velg hvilken retning taket vender. \n\n" +
                                        "Dette er viktig for å optimalisere enegiproduksjonen og eksponering for været.\n\n" +
                                        "Velg den primære retningen taket vender mot for å få en korrekt analyse."
                            ),
                        )
                    )
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = uiState.address,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            MiniMapComposable(
                dataViewModel = viewModel,
                lat = uiState.latitude,
                lon = uiState.longitude,
                zoom = uiState.zoom,
                zoomIn = { viewModel.zoomIn() },
                zoomOut = { viewModel.zoomOut() }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.padding(8.dp),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Takareal:"
                    )
                    OutlinedTextField(
                        value = uiState.roofArea,
                        onValueChange = { if (it.isDigitsOnly()) viewModel.updateArea(it) },
                        modifier = Modifier
                            .width(130.dp)
                            .focusable(),
                        label = { Text(text = "Areal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        suffix = { Text(text = "m\u00B2") })
                }
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Takets vinkel:")
                    OutlinedTextField(
                        value = uiState.roofDegrees,
                        onValueChange = { if (it.isDigitsOnly()) viewModel.updateDegrees(it) },
                        modifier = Modifier.width(130.dp),
                        label = { Text(text = "Grader") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        suffix = { Text(text = "\u00B0") })
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            DropDownMenu(
                nameList = Direction.entries,
                chosenOption = uiState.roofDirection,
                onOptionChange = { viewModel.updateDirection(it) },
                expanded = expanded,
                setExpanded = { expanded = it },
                label = "Velg retning"
            )
            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = {
                    if (!uiState.isFavourited) {
                        viewModel.onButtonClick()
                    } else {
                        viewModel.updateNicknameDialog()
                    }
                    keyboardController?.hide() // closes the keyboard
                }, enabled = isButtonEnabled, colors = ButtonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.White
                ), modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 50.dp, end = 50.dp)
            ) {
                Text(text = "Beregn estimert energi")
            }
        }
    }
}

@Composable
fun MiniMapComposable(
    dataViewModel: DataViewModel? = null,
    productionViewModel: ProductionScreenViewModel? = null,
    lat: Double,
    lon: Double,
    zoom: Double,
    zoomIn: () -> Unit,
    zoomOut: () -> Unit,
) {

    val viewModel = dataViewModel ?: productionViewModel
    Box(
        modifier = Modifier
            .fillMaxWidth(.9f)
            .height(200.dp)
            .clip(shape = RoundedCornerShape(10.dp)),
    ) {

        val coordinate = LatLng(lat, lon)
        MapLibre(
            modifier = Modifier.fillMaxSize(),
            cameraPosition = CameraPosition(target = coordinate, zoom = zoom),
            styleBuilder = mapStyle,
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
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Column(
                    modifier = Modifier.padding(3.dp),
                ) {
                    MapIconButton(
                        onClick = zoomIn
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "zoom inn",
                            tint = Color.White
                        )
                    }
                    MapIconButton(
                        onClick = zoomOut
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
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    //DataScreen(navController = rememberNavController(), viewModel = DataViewModel())
}
