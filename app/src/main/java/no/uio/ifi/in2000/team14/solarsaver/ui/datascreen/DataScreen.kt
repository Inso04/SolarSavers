package no.uio.ifi.in2000.team14.solarsaver.ui.datascreen

import android.content.res.Configuration
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomSnackBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.DropDownMenu
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationDialog
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.MiniMapComposable
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.appBarHeight
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.isOnline

// Composable for the datascreen, shown after a location on the map is chosen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataScreen(
    navController: NavController, viewModel: DataViewModel
) {

    var expanded: Boolean by rememberSaveable { mutableStateOf(false) }

    val uiState by viewModel.dataUIState.collectAsState()
    val favState = rememberSaveable { mutableStateOf(uiState.isFavourited) }

    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // controller for closing keyboard
    val keyboardController = LocalSoftwareKeyboardController.current


    // Check if inputs are empty
    val isButtonEnabled by remember {
        derivedStateOf {
            uiState.roofArea.isNotBlank() && uiState.roofDegrees.isNotBlank()
        }
    }

    // Checks if the device has internet-connection and shows snackbar if not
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

    // Dialog for creating nickname for the favorite
    if (uiState.showNicknameDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.updateNicknameDialog() },
            title = { Text("Velg kallenavn som vil vises i favoritter") },
            text = {
                Column {
                    if (uiState.errorMessage != null) {
                        Text(
                            text = uiState.errorMessage.toString(), textAlign = TextAlign.Center
                        )
                    }
                    TextField(value = uiState.nickname, onValueChange = {
                        viewModel.updateNickname(it)
                    }, label = { Text("navn") })
                }
            },

            // If the new nickname is unique, add favorite and navigate
            confirmButton = {
                Button(
                    modifier = Modifier.height(48.dp), onClick = {
                        coroutineScope.launch {
                            val isUnique = viewModel.onChangedNickname()
                            if (isUnique) {
                                navController.navigate(ProductionScreen)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                    enabled = uiState.nickname.isNotBlank()

                ) {
                    Text("Fullfør")
                }
            },
            dismissButton = {
                Button(
                    modifier = Modifier.height(48.dp), onClick = {
                        viewModel.updateNicknameDialog()
                    }, colors = ButtonDefaults.buttonColors(containerColor = buttonColor)) {
                    Text("Avbryt")
                }
            })
    }
    // logic for info/help button
    if (uiState.showDialog) {
        InformationDialog(
            onDismiss = { viewModel.hideDialog() }, InformationCardList(
                informationList = listOf(
                    listOf(
                        "Hva er denne skjermen til?",
                        null,
                        "Denne skjermen er avgjørende for å vite alt fra strømproduksjon til antall paneler mulig å plassere på taket.\n\n" + "Det er viktig at verdiene skrevet/valgt i de ulike feltene er så nøyaktig som mulig for å få en korrekt beregning videre i appen."
                    ),
                    listOf(
                        "Takareal",
                        null,
                        "Angir takets totale overfalteareal.\n\n" + "Detet hjelper deg med å beregne energieffektiviteten, materialbehov og andre relaterte beregninger. \n\n" + "Takarealet måles i kvadratmeter. Ta hensyn til taktes lengde og bredde."
                    ),
                    listOf(
                        "Takets vinkel",
                        null,
                        "Angir vinkelen på taktes helling. Denne vinkelen er avgjørende for beregninger som solpanelorientering og snølast."
                    ),
                    listOf(
                        "Takretning",
                        null,
                        "Velg hvilken retning taket vender. \n\n" + "Dette er viktig for å optimalisere enegiproduksjonen og eksponering for været.\n\n" + "Velg den primære retningen taket vender mot for å få en korrekt analyse."
                    ),
                )
            )
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(appBarHeight()),
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate(LocationScreen(uiState.isFavourited))
                        viewModel.resetUIState()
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
        snackbarHost = { CustomSnackBar(snackBarHostState = snackBarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,

            ) {
            // Display different UI's for different screen-sizes/configrations
            if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) DataScreenLandscape(
                viewModel,
                uiState,
                expanded,
                isButtonEnabled,
                keyboardController,
                navController,
                favState.value
            ) { expanded = it }
            else DataScreenPortrait(
                viewModel,
                uiState,
                expanded,
                isButtonEnabled,
                keyboardController,
                navController,
                favState.value
            ) { expanded = it }
        }
    }
}

// Smaller screens
@Composable
fun DataScreenPortrait(
    viewModel: DataViewModel,
    uiState: DataUIState,
    expanded: Boolean,
    isButtonEnabled: Boolean,
    keyboardController: SoftwareKeyboardController?,
    navController: NavController,
    favState: Boolean,
    setExpanded: (Boolean) -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp)
            .height(50.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()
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

    Box(
        modifier = Modifier
            .fillMaxHeight(0.3f)
            .fillMaxWidth(0.9f)
            .clip(RoundedCornerShape(percent = 2))
    ) {

        MiniMapComposable(
            lat = uiState.latitude,
            lon = uiState.longitude,
            zoom = uiState.zoom,
            zoomIn = { viewModel.zoomIn() },
            zoomOut = { viewModel.zoomOut() })
    }

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier.padding(8.dp),
    ) {
        Column(
            modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally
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
            modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally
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
        setExpanded = setExpanded,
        label = "Velg retning"
    )
    Spacer(modifier = Modifier.height(40.dp))
    Button(
        onClick = {
            if (uiState.roofArea.toDouble() <= 0) {
                viewModel.setSnackBarMessage("Areal må være større enn 0")
            } else if (uiState.roofDegrees.toDouble() > 90) {
                viewModel.setSnackBarMessage("Gradene må være mellom 0 og 90")
            } else {
                if (!favState) {
                    viewModel.onButtonClick()
                    navController.navigate(ProductionScreen)
                } else {
                    viewModel.updateNicknameDialog()
                }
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
            .height(48.dp)
    ) {
        Text(text = "Beregn estimert energi")
    }
}

// Larger screens
@Composable
fun DataScreenLandscape(
    viewModel: DataViewModel,
    uiState: DataUIState,
    expanded: Boolean,
    isButtonEnabled: Boolean,
    keyboardController: SoftwareKeyboardController?,
    navController: NavController,
    favState: Boolean,
    setExpanded: (Boolean) -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth(0.5f)
            .fillMaxHeight(0.15f)
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(10.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = uiState.address,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.5f)
                .clip(RoundedCornerShape(percent = 2))
        ) {
            MiniMapComposable(
                lat = uiState.latitude,
                lon = uiState.longitude,
                zoom = uiState.zoom,
                zoomIn = { viewModel.zoomIn() },
                zoomOut = { viewModel.zoomOut() })
        }

        Column(
            modifier = Modifier.fillMaxSize(0.97f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(

                    modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Takareal:"
                        )
                    }
                    OutlinedTextField(
                        value = uiState.roofArea,
                        onValueChange = { if (it.isDigitsOnly()) viewModel.updateArea(it) },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .focusable(),
                        label = { Text(text = "Areal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        suffix = { Text(text = "m\u00B2") })
                }
                Column(
                    modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Takets vinkel:")
                    }
                    OutlinedTextField(
                        value = uiState.roofDegrees,
                        onValueChange = { if (it.isDigitsOnly()) viewModel.updateDegrees(it) },
                        modifier = Modifier.fillMaxWidth(0.9f),
                        label = { Text(text = "Grader") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        suffix = { Text(text = "\u00B0") })
                }
            }
            DropDownMenu(
                nameList = Direction.entries,
                chosenOption = uiState.roofDirection,
                onOptionChange = { viewModel.updateDirection(it) },
                expanded = expanded,
                setExpanded = setExpanded,
                label = "Velg retning"
            )

            Button(
                onClick = {
                    if (uiState.roofArea.toDouble() <= 0) {
                        viewModel.setSnackBarMessage("Areal må være større enn 0")
                    } else {
                        if (!favState) {
                            viewModel.onButtonClick()
                            navController.navigate(ProductionScreen)
                        } else {
                            viewModel.updateNicknameDialog()
                        }
                    }
                    keyboardController?.hide() // closes the keyboard
                }, enabled = isButtonEnabled, colors = ButtonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.White
                ), modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Beregn estimert energi")
            }
        }
    }
}
