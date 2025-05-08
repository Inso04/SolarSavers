package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.FavoriteScreen
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.SplitButton
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.appBarHeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    navController: NavController,
    viewModel: FavoriteScreenViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val showInfoDialog by viewModel.showInfoDialog.collectAsState()
    // For delete confirmation
    val itemToDelete by viewModel.itemToDelete.collectAsState()
    // For editing — could later show an edit dialog
    val itemToEdit by viewModel.itemToEdit.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()


    // When navigated to update favorites from database
    LaunchedEffect(Unit) {
        viewModel.updateFavorites()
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
    }, snackbarHost = { CustomSnackbar(snackBarHostState) }, bottomBar = {
        CustomBottomAppBar(
            listOf(
                Triple("", {
                    Icon(
                        painterResource(R.drawable.kart2), "Kart", tint = Color.Unspecified
                    )
                }, { navController.navigate(LocationScreen(false)) }), Triple("", {
                    Icon(
                        painterResource(R.drawable.favoritter),
                        "favoritter",
                        tint = Color.Red
                    )
                }, { navController.navigate(FavoriteScreen) })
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
                modifier = Modifier.padding(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Favoritter",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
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
            } else {
                // Show list of stored favorites
                LazyColumn {
                    items(uiState.favorites) { fav ->
                        FavoriteCard(
                            viewModel,
                            favourite = fav,
                            onRemove = { viewModel.setItemToDelete(fav) },
                            onEdit = {
                                viewModel.setItemToEdit(fav)
                                viewModel.setEditDialog()
                            },
                            navController,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate(LocationScreen(true)) },
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth(0.9f)
                    .height(48.dp),
            ) {
                Text("+ Legg til favoritter")
            }
        }
    }


    // Information dialog
    if (showInfoDialog) {
        Information(
            onDismiss = { viewModel.setShowInfoDialog(false) },
            infocardList = InformationCardList.forFavorites()
        )
    }

    // Delete confirmation dialog
    itemToDelete?.let { fav ->
        AlertDialog(
            onDismissRequest = { viewModel.setItemToDelete(fav) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onDeleteFavorite(fav)
                    viewModel.setItemToDelete(null)
                    scope.launch {
                        snackBarHostState.showSnackbar("Favoritt slettet.")
                    }
                }) {
                    Text("Ja, slett")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.setItemToDelete(null)
                }) {
                    Text("Avbryt")
                }
            },
            title = { Text("Bekreft sletting") },
            text = { Text("Er du sikker på at du vil slette denne favoritten?") })
    }

}

@Composable
fun FavoriteCard(
    viewModel: FavoriteScreenViewModel,
    favourite: Favorite,
    onRemove: () -> Unit,
    onEdit: () -> Unit,
    navController: NavController,
) {
    var isExpanded by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { isExpanded = !isExpanded },
        elevation = if (isExpanded) CardDefaults.cardElevation(8.dp) else CardDefaults.cardElevation(
            2.dp
        ),
    ) {
        if (uiState.showEditDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setEditDialog() },
                title = { Text("Velg nytt kallenavn") },
                text = {
                    Column(Modifier.padding(10.dp)) {
                        if (uiState.snackbarMessage != null) {
                            Text(
                                text = uiState.snackbarMessage.toString(),
                                textAlign = TextAlign.Center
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
                            viewModel.onChangedLabel(favourite.label, uiState.labelInput)
                        }) {
                        Text("Fullfør")
                    }
                },
                dismissButton = {
                    Button(
                        modifier = Modifier.height(48.dp), onClick = {
                            viewModel.setEditDialog()
                            viewModel.resetInput()

                        }) {
                        Text("Avbryt")
                    }
                })
        }
        // Card content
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
                        text = favourite.label, fontSize = 18.sp, fontWeight = FontWeight.Bold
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
            // When collapsed state
            if (!isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { onEdit() }) {
                        Text(
                            "Rediger Kallenavn",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(onClick = { onRemove() }) {
                        Text(
                            "Slett favoritt",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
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
                            Text("${favourite.roofArea} m² ")
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Vinkel", fontWeight = FontWeight.Medium)
                            Text("${favourite.roofDegrees}°")
                        }


                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Retning", fontWeight = FontWeight.Medium)
                            Text(favourite.roofDirection.fetchName())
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
                            Triple(
                                "",
                                {
                                    Icon(
                                        painterResource(R.drawable.results),
                                        "Produksjon",
                                        modifier = Modifier.height(45.dp)
                                    )
                                },
                                { navController.navigate(ProductionScreen) }),
                            Triple(
                                "",
                                {
                                    Icon(
                                        painterResource(R.drawable.finance),
                                        "Finans",
                                        modifier = Modifier.height(45.dp)
                                    )
                                },
                                { navController.navigate(FinanceScreen) }),
                            Triple(
                                "",
                                {
                                    Icon(
                                        painterResource(R.drawable.weather),
                                        "Vær",
                                        modifier = Modifier.height(45.dp)
                                    )
                                },
                                { navController.navigate(WeatherScreen) })
                        ), -1
                    )
                    /*
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(favourite)
                                navController.navigate(ProductionScreen)
                            }, modifier = Modifier
                                .padding(3.dp)
                                .height(48.dp)
                        ) {
                            Text(text = "Produksjon")
                        }
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(favourite)
                                navController.navigate(FinanceScreen)
                            }, modifier = Modifier
                                .padding(3.dp)
                                .height(48.dp)
                        ) {
                            Text(text = "Finans")
                        }
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(favourite)
                                navController.navigate(WeatherScreen)
                            }, modifier = Modifier
                                .padding(3.dp)
                                .height(48.dp)
                        ) {
                            Text(text = "Værvariabler")
                        }
                    }
                */
                }
                Spacer(Modifier.height(12.dp))

                // Edit /remove buttons flowing with expanded contents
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
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(onClick = { onRemove() }) {
                        Text(
                            "Slett favoritt",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

// Preview function showing a few demo favorites
@Preview(showBackground = true)
@Composable
fun FavoriteScreenPreview() {
}
