package no.uio.ifi.in2000.team14.solarsaver.ui.favourite


import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.FavouriteScreen
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.data.database.model.Favourite
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomSnackBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationDialog
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.SplitButton
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.appBarHeight
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.isOnline

// Composable for the favorites-screen
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FavouriteScreen(
    navController: NavController,
    viewModel: FavouriteScreenViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current


    // When navigated to update favorites from database
    LaunchedEffect(Unit) {
        viewModel.updateFavourites()
    }

    // Check internet-connection
    LaunchedEffect(Unit) {
        if (!isOnline(context)) {
            viewModel.setOnline(false)
            viewModel.setSnackBarMessage("Ingen internett-tilkobling. Vennligst sjekk forbindelsen din")
        }
    }

    // Display snackbar
    LaunchedEffect(uiState.snackBarMessage) {
        uiState.snackBarMessage?.let {
            scope.launch {
                snackBarHostState.showSnackbar(it)
                viewModel.setSnackBarMessage(null)
            }
        }
    }

    Scaffold(topBar = {
        CenterAlignedTopAppBar(
            modifier = Modifier
                .fillMaxWidth()
                .height(appBarHeight()),
            title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
            colors = TopAppBarColors(
                scrolledContainerColor = topBarColor,
                navigationIconContentColor = Color.Black,
                titleContentColor = Color.Black,
                actionIconContentColor = Color.Black,
                containerColor = topBarColor

            ),
            actions = {
                IconButton(onClick = { viewModel.setShowInfoDialog(true) }) {
                    Icon(Icons.Outlined.Info, contentDescription = "Informasjon")
                }
            })
    }, snackbarHost = { CustomSnackBar(snackBarHostState) }, bottomBar = {
        CustomBottomAppBar(
            listOf(
                Triple("", {
                    Icon(
                        painterResource(R.drawable.kart2), "Kart", tint = Color.Unspecified
                    )
                }, { navController.navigate(LocationScreen(false)) }), Triple("", {
                    Icon(
                        painterResource(R.drawable.favoritter), "favoritter", tint = Color.Red
                    )
                }, { navController.navigate(FavouriteScreen) })
            ), 1
        )
    }) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) 5.dp else 16.dp
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = buttonColor
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Favoritter",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold, color = buttonColor
                    ),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // If no favorites are stored
            if (uiState.favorites.isEmpty()) {
                Text(
                    "Ingen favoritter ennå – legg til noen!",
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { navController.navigate(LocationScreen(true)) },
                    modifier = Modifier
                        .padding(vertical = 30.dp)
                        .fillMaxWidth(0.9f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
                ) {
                    Text("+ Legg til favoritter")
                }
            } else {
                // Show list of stored favorites and button
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        // Make grid with one or two columns, depending on the size of the cards.
                        // The cards will be a little less than half max width in landscape and a
                        //  little less than full width in portrait
                        FlowRow(
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            uiState.favorites.forEach {
                                FavouriteCard(
                                    viewModel,
                                    favourite = it,
                                    onRemove = { viewModel.setFavouriteToDelete(it) },
                                    onEdit = {
                                        viewModel.setFavouriteToEdit(it)
                                        viewModel.setEditDialog(true)
                                    },
                                    navController,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                    }
                    item {

                        Button(
                            onClick = { navController.navigate(LocationScreen(true)) },
                            modifier = Modifier
                                .padding(vertical = 30.dp)
                                .fillMaxWidth(0.9f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
                        ) {
                            Text("+ Legg til favoritter")
                        }
                    }
                }
            }
        }
    }

    // Information dialog
    if (uiState.showInfoDialog) {
        InformationDialog(
            onDismiss = { viewModel.setShowInfoDialog(false) },
            infocardList = InformationCardList.forFavorites()
        )
    }

    // Delete confirmation dialog
    uiState.itemToDelete?.let { fav ->
        AlertDialog(
            onDismissRequest = { viewModel.setFavouriteToDelete(null) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onDeleteFavourite(fav)
                    viewModel.setFavouriteToDelete(null)
                    scope.launch {
                        snackBarHostState.showSnackbar("Favoritt slettet.")
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = buttonColor)) {
                    Text("Ja, slett")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.setFavouriteToDelete(null)
                }, colors = ButtonDefaults.buttonColors(containerColor = buttonColor)) {
                    Text("Avbryt")
                }
            },
            title = { Text("Bekreft sletting") },
            text = { Text("Er du sikker på at du vil slette denne favoritten?") })
    }

    // Delete-dialog
    uiState.itemToEdit?.let { fav ->
        AlertDialog(
            onDismissRequest = { viewModel.setFavouriteToEdit(null) },
            title = { Text("Velg nytt kallenavn") },
            text = {
                Column(Modifier.padding(10.dp)) {
                    if (uiState.snackBarMessage != null) {
                        Text(
                            text = uiState.snackBarMessage.toString(), textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    TextField(
                        value = uiState.labelInput,
                        onValueChange = { viewModel.onInputChange(it) },
                        label = { Text("navn") })
                }

            },
            confirmButton = {
                Button(
                    modifier = Modifier.height(48.dp),
                    enabled = uiState.labelInput.isNotBlank(),
                    onClick = {
                        viewModel.onChangedLabel(fav.nickname, uiState.labelInput)
                    }) {
                    Text("Fullfør")
                }
            },
            dismissButton = {
                Button(
                    modifier = Modifier.height(48.dp), onClick = {
                        viewModel.setFavouriteToEdit(null)
                        viewModel.onInputChange("")
                        viewModel.setSnackBarMessage(null)
                    }, colors = ButtonDefaults.buttonColors(containerColor = buttonColor)) {
                    Text("Avbryt")
                }
            })
    }
}

// Cards for each of the favorites displayed
@Composable
fun FavouriteCard(
    viewModel: FavouriteScreenViewModel,
    favourite: Favourite,
    onRemove: () -> Unit,
    onEdit: () -> Unit,
    navController: NavController,
) {
    // RememberSavable to save during config-changes
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth(
                if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.48f else 0.98f
            )
            .padding(8.dp)
            .clickable { isExpanded = !isExpanded },
        elevation = if (isExpanded) CardDefaults.cardElevation(8.dp) else CardDefaults.cardElevation(
            2.dp
        ),
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            // Header -> Title, Address, Arrow
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = favourite.nickname, fontSize = 18.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = favourite.address,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Skjul detaljer" else "Vis detaljer"
                )
            }
        }
        // Expanded content
        if (isExpanded) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(top = 15.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Tak-informasjon",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))

                HorizontalDivider(
                    thickness = 2.dp, modifier = Modifier.fillMaxWidth(0.8f)

                )

                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth(),

                    ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Areal", fontWeight = FontWeight.Medium
                        )
                        Text("${favourite.area} m² ")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Vinkel", fontWeight = FontWeight.Medium)
                        Text("${favourite.degrees}°")
                    }


                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Retning", fontWeight = FontWeight.Medium)
                        Text(favourite.direction)
                    }
                }
                Spacer(Modifier.height(40.dp))
                Text(
                    text = "Naviger til dine resultater",
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                HorizontalDivider(
                    thickness = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .padding(vertical = 8.dp)
                )
                SplitButton(
                    listOf(
                        Triple("", {
                            Icon(
                                painterResource(R.drawable.results),
                                "Produksjon",
                                modifier = Modifier.height(45.dp)
                            )
                        }, {
                            viewModel.onChosenFavourite(favourite)
                            navController.navigate(
                                ProductionScreen
                            )
                        }), Triple("", {
                            Icon(
                                painterResource(R.drawable.finance),
                                "Finans",
                                modifier = Modifier.height(45.dp)
                            )
                        }, {
                            viewModel.onChosenFavourite(favourite)
                            navController.navigate(FinanceScreen)
                        }), Triple("", {
                            Icon(
                                painterResource(R.drawable.weather),
                                "Vær",
                                modifier = Modifier.height(45.dp)
                            )
                        }, {
                            viewModel.onChosenFavourite(favourite)
                            navController.navigate(WeatherScreen)
                        })
                    ), -1
                )
            }
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,


                ) {
                TextButton(onClick = { onEdit() }) {
                    Text(
                        "Rediger Kallenavn",
                        fontWeight = FontWeight.SemiBold,
                        color = buttonColor
                    )
                }
                TextButton(onClick = { onRemove() }) {
                    Text(
                        "Slett favoritt",
                        fontWeight = FontWeight.SemiBold,
                        color = buttonColor
                    )
                }
            }
        }
    }
}
