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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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
import no.uio.ifi.in2000.team14.solarsaver.FavoriteScreen
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar

// Favorite screen showing a list of saved favorite addresses and allowing users to add new ones
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    navController: NavController,
    viewModel: FavoriteScreenViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    // When navigated to update favorites from database
    LaunchedEffect(Unit) {
        viewModel.updateFavorites()
    }

    Scaffold(topBar = {
        CenterAlignedTopAppBar(
            modifier = Modifier.fillMaxWidth(),
            title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
            colors = TopAppBarColors(
                scrolledContainerColor = topBarColor,
                navigationIconContentColor = Color.Black,
                titleContentColor = Color.Black,
                actionIconContentColor = Color.White,
                containerColor = topBarColor
            ),
            actions = {
                IconButton(onClick = { viewModel.setShowDialog() }) {
                    Icon(
                        imageVector = Icons.Outlined.Info, contentDescription = "Informasjon"
                    )
                }
            })
    }, snackbarHost = { CustomSnackbar(snackbarHostState = snackBarHostState) }, bottomBar = {
        CustomBottomAppBar(
            listOf(
                Triple("Kart", {
                    Icon(
                        painterResource(R.drawable.kart2), "Kart", tint = Color.Unspecified
                    )
                }, { navController.navigate(LocationScreen(false)) }), Triple("Favoritter", {
                    Icon(
                        painterResource(R.drawable.favoritter),
                        "Favoritter",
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

            Text(
                "Favoritter",
                fontSize = 24.sp,
                modifier = Modifier.padding(bottom = 16.dp, top = 15.dp),
                textAlign = TextAlign.Justify
            )

            Spacer(modifier = Modifier.height(16.dp))

            // If no favorites are stored
            if (uiState.favorites.isEmpty()) {
                Text(
                    "Ingen favoritter ennå – legg til noen!",
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                // Show list of stored favorites
                LazyColumn {
                    items(uiState.favorites) { fav ->
                        FavoriteCard(
                            viewModel,
                            fav = fav,
                            onEdit = { viewModel.setEditDialog() },
                            onDelete = {
                                viewModel.onDeleteFavorite(fav)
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
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text("+ Legg til favoritt")
            }
        }
    }
}

// Card UI for displaying a single favorite entry
@Composable
fun FavoriteCard(
    viewModel: FavoriteScreenViewModel,
    fav: Favorite,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    navController: NavController,
) {

    var isExpanded by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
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
                        enabled = uiState.labelInput.isNotBlank(), onClick = {
                            viewModel.onChangedLabel(fav.label, uiState.labelInput)
                        }) {
                        Text("Fullfør")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            viewModel.setEditDialog()
                            viewModel.resetInput()

                        }) {
                        Text("Avbryt")
                    }
                })
        }

        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = fav.label, fontSize = 20.sp, textAlign = TextAlign.Center)
            Text(
                text = fav.address,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            if (isExpanded) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 15.dp)
                ) {
                    Text(
                        text = "Tak-informasjon", fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .weight(1.5f)
                            .height(3.dp)
                            .padding(top = 5.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        Modifier.padding(10.dp), horizontalArrangement = Arrangement.Center

                    ) {
                        Column(
                            Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "Areal")
                            Text(text = fav.roofArea.toString())
                        }
                        Column(Modifier.padding(10.dp)) {
                            Text(text = "Vinkel")
                            Text(text = fav.roofDegrees.toString())
                        }
                        Column(Modifier.padding(10.dp)) {
                            Text(text = "Retning")
                            Text(
                                text = fav.roofDirection.fetchName()
                            )
                        }
                    }
                    Spacer(Modifier.height(15.dp))
                    Text(
                        text = "Naviger til dine resultater", fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .weight(1.5f)
                            .padding(top = 5.dp)
                            .height(3.dp)
                            .fillMaxWidth(0.9f)
                    )
                    Row(Modifier.padding(top = 15.dp, bottom = 4.dp)) {
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(fav)
                                navController.navigate(ProductionScreen)
                            }, modifier = Modifier.padding(3.dp)
                        ) {
                            Text(text = "Produksjon")
                        }
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(fav)
                                navController.navigate(FinanceScreen)
                            }, modifier = Modifier.padding(3.dp)
                        ) {
                            Text(text = "Finans")
                        }
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(fav)
                                navController.navigate(WeatherScreen)
                            }, modifier = Modifier.padding(3.dp)
                        ) {
                            Text(text = "Værvariabler")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(onClick = onEdit) {
                            Text("Rediger kallenavn")

                        }
                        TextButton(onClick = onDelete) {
                            Text("Slett favoritt")
                        }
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
